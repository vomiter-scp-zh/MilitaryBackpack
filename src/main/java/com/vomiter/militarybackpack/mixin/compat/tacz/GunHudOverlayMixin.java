package com.vomiter.militarybackpack.mixin.compat.tacz;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.TACZCompat;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GunHudOverlay.class, remap = false)
public class GunHudOverlayMixin {
    @WrapOperation(method = "handleCacheCount", at = @At(value = "INVOKE",
            target = "Lcom/tacz/guns/client/gameplay/ClientAmmoCount;getCached(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/IGun;)I"))
    private static int militarybackpack$countBackpackAmmo(LocalPlayer player, ItemStack gun,
                                                          IGun gunItem, Operation<Integer> original) {
        int count = original.call(player, gun, gunItem);
        AmmoUpgradeWrapper.requestBackpackSync(player);
        Player previous = AmmoUpgradeWrapper.playerThreadLocal.get();
        try {
            AmmoUpgradeWrapper.playerThreadLocal.set(player);
            return count + AmmoUpgradeWrapper.processBackpackAmmo(player, Integer.MAX_VALUE,
                    ammo -> TACZCompat.isCompatible(gun, ammo),
                    (ammo, amount) -> TACZCompat.consumeAmmo(ammo, amount, true));
        } finally {
            if (previous == null) AmmoUpgradeWrapper.playerThreadLocal.remove();
            else AmmoUpgradeWrapper.playerThreadLocal.set(previous);
        }
    }
}
