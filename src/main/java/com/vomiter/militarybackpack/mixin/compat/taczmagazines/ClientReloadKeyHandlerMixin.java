package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.raiiiden.taczmagazines.capability.GunMagazineCapability;
import com.raiiiden.taczmagazines.client.ClientReloadKeyHandler;
import com.raiiiden.taczmagazines.item.MagazineItem;
import com.raiiiden.taczmagazines.item.MagazineReloadSource;
import com.raiiiden.taczmagazines.magazine.SplitReloadGuns;
import com.raiiiden.taczmagazines.network.SelectMagazinePacket;
import com.tacz.guns.api.item.IGun;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineInventory;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineSelection;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazineSelector;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientReloadKeyHandler.class, remap = false)
public class ClientReloadKeyHandlerMixin {
    @WrapMethod(method = "onReloadKeyPressed()Z")
    private static boolean militarybackpack$requestSync(
            Operation<Boolean> original
    ) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }
        return original.call();
    }

    @WrapOperation(
            method = "onReloadKeyReleased()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;"
                            + "getItem(I)Lnet/minecraft/world/item/ItemStack;",
                    remap = true
            )
    )
    private static ItemStack militarybackpack$selectedPreview(
            Inventory inventory,
            int slot,
            Operation<ItemStack> original
    ) {
        var entry = TACZMagazineSelector.get(slot);
        return entry == null
                ? original.call(inventory, slot)
                : entry.preview().copy();
    }

    @WrapOperation(
            method = "onReloadKeyReleased()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/raiiiden/taczmagazines/network/PacketHandler;"
                            + "sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"
            )
    )
    private static void militarybackpack$sendSelection(
            CustomPacketPayload message,
            Operation<Void> original
    ) {
        if (message instanceof SelectMagazinePacket
                && message instanceof BackpackMagazineSelection selection) {
            int selectedSlot = selection.militarybackpack$getSlot();

            // -1 is an automatic reload, not a selector entry.
            if (selectedSlot >= 0) {
                var entry = TACZMagazineSelector.get(selectedSlot);
                if (entry != null) {
                    SelectMagazinePacket packet =
                            new SelectMagazinePacket(entry.source().slot());

                    ((BackpackMagazineSelection) (Object) packet)
                            .militarybackpack$setBackpackId(
                                    entry.source().backpackId()
                            );

                    message = packet;
                }
            }
        }

        original.call(message);
    }

    @Inject(
            method = "firstCompatibleMagazine("
                    + "Lnet/minecraft/world/item/ItemStack;"
                    + "Lnet/minecraft/world/entity/player/Inventory;"
                    + ")Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void militarybackpack$automaticMagazine(
            ItemStack gun,
            Inventory inventory,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        AmmoUpgradeWrapper.requestBackpackSync(inventory.player);

        IItemHandler playerInventory = inventory.player.getCapability(Capabilities.ItemHandler.ENTITY);
        if (playerInventory == null) playerInventory = new InvWrapper(inventory);

        ItemStackHandler playerPreview =
                militarybackpack$copyInventory(playerInventory);

        ItemStackHandler backpackPreview =
                militarybackpack$copyInventory(
                        new BackpackMagazineInventory(inventory.player)
                );

        CombinedInvWrapper previewInventory =
                new CombinedInvWrapper(playerPreview, backpackPreview);

        int minAmmo = militarybackpack$getPreviewMinAmmo(gun);

        // Extract only from copies. Return the whole magazine so upstream
        // freezeMagazine also receives its ammo count and reload-device data.
        cir.setReturnValue(MagazineReloadSource.extract(
                previewInventory,
                gun.copy(),
                -1,
                minAmmo
        ));
    }

    @Unique
    private static ItemStackHandler militarybackpack$copyInventory(
            IItemHandler inventory
    ) {
        ItemStackHandler copy = new ItemStackHandler(inventory.getSlots());

        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            copy.setStackInSlot(
                    slot,
                    inventory.getStackInSlot(slot).copy()
            );
        }

        return copy;
    }

    @Unique
    private static int militarybackpack$getPreviewMinAmmo(ItemStack gun) {
        // Clips/speed loaders top up or replace the gun's rounds through
        // a separate upstream path, rather than ordinary magazine swapping.
        if (SplitReloadGuns.managed(gun)) {
            return 0;
        }

        if (!(gun.getItem() instanceof IGun gunItem)) {
            return 0;
        }

        return GunMagazineCapability.of(gun)
                .map(capability -> {
                    if (!capability.hasMagazine()) {
                        return 0;
                    }

                    ItemStack stored = capability.getStoredMagazine().copy();
                    if (!(stored.getItem() instanceof MagazineItem magazineItem)) {
                        return 0;
                    }

                    // Mirror the server's update of the ejected magazine,
                    // including MagazineItem's ammo-count normalization.
                    magazineItem.setAmmoCount(
                            stored,
                            gunItem.getCurrentAmmoCount(gun)
                    );

                    return magazineItem.getAmmoCount(stored);
                })
                .orElse(0);
    }
}
