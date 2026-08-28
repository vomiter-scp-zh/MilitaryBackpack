package com.vomiter.militarybackpack.mixin.compat.tacz;

import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.TACZCompat;
import net.minecraft.client.Minecraft;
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

    @Inject(method = "handleInventoryAmmo", at = @At("RETURN"))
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
}
