package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.raiiiden.taczmagazines.client.MagazineLoadingHandler;
import com.raiiiden.taczmagazines.network.BulletTransferPacket;
import com.vomiter.militarybackpack.compat.taczmagazines.MagazineMenuSlots;
import com.vomiter.militarybackpack.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MagazineLoadingHandler.class, remap = false)
public class MagazineLoadingHandlerMixin {
    @Shadow private static int containerSlot;
    @Shadow private static boolean unloading;
    @Unique private static AbstractContainerMenu militarybackpack$menu;

    @WrapMethod(method = {"startLoading", "startUnloading"})
    private static void militarybackpack$start(int slot, Operation<Void> original) {
        var player = Minecraft.getInstance().player;
        militarybackpack$menu = slot >= MagazineMenuSlots.OFFSET && player != null ? player.containerMenu : null;
        original.call(slot);
    }

    @WrapMethod(method = "cancel")
    private static void militarybackpack$cancel(Operation<Void> original) {
        try { original.call(); }
        finally { militarybackpack$menu = null; }
    }

    @WrapMethod(method = "isSessionStillValid")
    private static boolean militarybackpack$valid(LocalPlayer player, Operation<Boolean> original) {
        if (containerSlot >= MagazineMenuSlots.OFFSET) {
            if (militarybackpack$menu == null || player.containerMenu != militarybackpack$menu
                    || !(Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen)
                    || screen.getMenu() != militarybackpack$menu) return false;
        }
        return original.call(player);
    }

    @WrapOperation(method = "isSessionStillValid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/NonNullList;size()I", remap = true))
    private static int militarybackpack$slotRange(NonNullList<?> items, Operation<Integer> original) {
        return militarybackpack$menu == null ? original.call(items)
                : MagazineMenuSlots.OFFSET + militarybackpack$menu.slots.size();
    }

    @WrapOperation(method = "isSessionStillValid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;",
            remap = true))
    private static ItemStack militarybackpack$getMagazine(Inventory inventory, int index, Operation<ItemStack> original) {
        if (index < MagazineMenuSlots.OFFSET) return original.call(inventory, index);
        var slot = MagazineMenuSlots.getStorageSlot(inventory.player, militarybackpack$menu, index - MagazineMenuSlots.OFFSET);
        return slot == null ? ItemStack.EMPTY : slot.getItem();
    }

    @WrapOperation(method = "onClientTick", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/taczmagazines/network/PacketHandler;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private static void militarybackpack$send(CustomPacketPayload packet, Operation<Void> original) {
        if (packet instanceof BulletTransferPacket && containerSlot >= MagazineMenuSlots.OFFSET) {
            militarybackpack$sendMenuTransfer();
        } else {
            original.call(packet);
        }
    }

    @WrapMethod(method = "creativeTransferInventoryRound")
    private static void militarybackpack$creativeTransfer(LocalPlayer player, Operation<Void> original) {
        if (containerSlot >= MagazineMenuSlots.OFFSET) militarybackpack$sendMenuTransfer();
        else original.call(player);
    }

    @Unique
    private static void militarybackpack$sendMenuTransfer() {
        if (militarybackpack$menu != null) {
            ModNetwork.sendToServer(new ModNetwork.MenuMagazineTransferPacket(militarybackpack$menu.containerId,
                    containerSlot - MagazineMenuSlots.OFFSET, unloading));
        }
    }
}
