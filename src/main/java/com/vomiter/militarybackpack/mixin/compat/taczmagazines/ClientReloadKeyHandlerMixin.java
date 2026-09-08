package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.raiiiden.taczmagazines.client.ClientReloadKeyHandler;
import com.raiiiden.taczmagazines.item.MagazineReloadSource;
import com.raiiiden.taczmagazines.network.SelectMagazinePacket;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineInventory;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineSelection;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazineSelector;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ClientReloadKeyHandler.class, remap = false)
public class ClientReloadKeyHandlerMixin {
    @Shadow
    private static int resolveExtLevel(ItemStack magazine) {
        throw new UnsupportedOperationException("Implemented by TaCZMagazines");
    }

    @WrapMethod(method = "onReloadKeyPressed")
    private static boolean militarybackpack$requestSync(Operation<Boolean> original) {
        var player = Minecraft.getInstance().player;
        if (player != null) AmmoUpgradeWrapper.requestBackpackSync(player);
        return original.call();
    }

    @WrapOperation(method = "onReloadKeyReleased", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;",
            remap = true))
    private static ItemStack militarybackpack$selectedPreview(Inventory inventory, int slot,
                                                              Operation<ItemStack> original) {
        var entry = TACZMagazineSelector.get(slot);
        return entry == null ? original.call(inventory, slot) : entry.preview();
    }

    @WrapOperation(method = "onReloadKeyReleased", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V"))
    private static void militarybackpack$sendSelection(SimpleChannel channel, Object message,
                                                        Operation<Void> original) {
        if (message instanceof SelectMagazinePacket && message instanceof BackpackMagazineSelection selection) {
            var entry = TACZMagazineSelector.get(selection.militarybackpack$getSlot());
            if (entry != null) {
                SelectMagazinePacket packet = new SelectMagazinePacket(entry.source().slot());
                ((BackpackMagazineSelection) (Object) packet).militarybackpack$setBackpackId(entry.source().backpackId());
                message = packet;
            }
        }
        original.call(channel, message);
    }

    @WrapMethod(method = "resolveFirstCompatibleExtLevel")
    private static int militarybackpack$automaticExtLevel(ItemStack gun, Inventory inventory,
                                                          Operation<Integer> original) {
        AmmoUpgradeWrapper.requestBackpackSync(inventory.player);
        BackpackMagazineInventory backpacks = new BackpackMagazineInventory(inventory.player);
        ItemStack magazine = inventory.player.getCapability(ForgeCapabilities.ITEM_HANDLER).map(handler -> {
            ItemStackHandler previewInventory = new ItemStackHandler(handler.getSlots());
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                previewInventory.setStackInSlot(slot, handler.getStackInSlot(slot).copy());
            }
            // Run upstream ranking on copies, so the animation matches the server's choice.
            return MagazineReloadSource.extract(new CombinedInvWrapper(previewInventory, backpacks), gun, -1);
        }).orElse(ItemStack.EMPTY);
        return magazine.isEmpty() ? original.call(gun, inventory) : resolveExtLevel(magazine);
    }
}
