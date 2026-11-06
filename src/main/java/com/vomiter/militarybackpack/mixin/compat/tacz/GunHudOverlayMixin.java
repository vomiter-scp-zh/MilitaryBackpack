package com.vomiter.militarybackpack.mixin.compat.tacz;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.TACZCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GunHudOverlay.class, remap = false)
public class GunHudOverlayMixin {
    @Shadow
    private static int cacheInventoryAmmoCount;

    @Unique
    private static boolean militaryBackpack$backpackSynced = false;

    @Inject(method = "handleInventoryAmmo", at = @At("RETURN"), require = 0)
    private static void militarybackpack$handleInventoryAmmo(ItemStack gunItem, Inventory inventory, CallbackInfo ci){
        if(!militaryBackpack$backpackSynced && Minecraft.getInstance().player != null) {
            AmmoUpgradeWrapper.requestBackpackSync(Minecraft.getInstance().player);
            militaryBackpack$backpackSynced = true;
        }
        AmmoUpgradeWrapper.playerThreadLocal.set(inventory.player);
        int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                Minecraft.getInstance().player,
                Integer.MAX_VALUE,
                (ammoStack) -> TACZCompat.isCompatible(gunItem, ammoStack),
                (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, true)
        );
        AmmoUpgradeWrapper.playerThreadLocal.remove();
        cacheInventoryAmmoCount += backpackAvailable;
    }

    @Inject(method = "handleCacheCount",
            at = @At(value = "INVOKE_ASSIGN", target = "Lcom/tacz/guns/client/gameplay/ClientAmmoCount;getCached(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/IGun;)I", shift = At.Shift.AFTER),
            require = 0)
    private static void militarybackpack$handleInventoryAmmo(LocalPlayer player, ItemStack gunItem, GunData gunData, IGun iGun, CallbackInfo ci){
        if(!militaryBackpack$backpackSynced && Minecraft.getInstance().player != null) {
            AmmoUpgradeWrapper.requestBackpackSync(Minecraft.getInstance().player);
            militaryBackpack$backpackSynced = true;
        }
        AmmoUpgradeWrapper.playerThreadLocal.set(player);
        int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                Minecraft.getInstance().player,
                Integer.MAX_VALUE,
                (ammoStack) -> TACZCompat.isCompatible(gunItem, ammoStack),
                (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, true)
        );
        AmmoUpgradeWrapper.playerThreadLocal.remove();
        cacheInventoryAmmoCount += backpackAvailable;
    }

}
