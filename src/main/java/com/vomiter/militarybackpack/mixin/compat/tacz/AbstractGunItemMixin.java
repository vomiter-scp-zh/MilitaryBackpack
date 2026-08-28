package com.vomiter.militarybackpack.mixin.compat.tacz;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.util.AttachmentDataUtils;
import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.TACZCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractGunItem.class, remap = false)
public abstract class AbstractGunItemMixin implements IGun {

    @Inject(method = "canReload", at = @At("RETURN"), cancellable = true)
    private void militarybackpack$canReload(
            LivingEntity shooter, ItemStack gunItem, CallbackInfoReturnable<Boolean> cir){
        ResourceLocation gunId = this.getGunId(gunItem);
        if (cir.getReturnValue()) return;
        if (!(shooter instanceof Player player)) return;
        CommonGunIndex gunIndex = TimelessAPI.getCommonGunIndex(gunId).orElse(null);
        if (gunIndex == null) {
            return;
        } else {
            int currentAmmoCount = this.getCurrentAmmoCount(gunItem);
            int maxAmmoCount = AttachmentDataUtils.getAmmoCountWithAttachment(gunItem, gunIndex.getGunData());
            if (currentAmmoCount >= maxAmmoCount) {
                return;
            } else if (this.useInventoryAmmo(gunItem)) {
                return;
            } else if (gunIndex.getGunData().getReloadData().isInfinite()) {
                return;
            } else if (this.useDummyAmmo(gunItem)) {
                return;
            } else {
                if (player.level().isClientSide) {
                    AmmoUpgradeWrapper.requestBackpackSync(player);
                }

                int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                        player,
                        maxAmmoCount - currentAmmoCount,
                        (ammoStack) -> TACZCompat.isCompatible(gunItem, ammoStack),
                        (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, true)
                );
                MilitaryBackpack.LOGGER.info(
                        "[TACZ] method=canReload side={} player={} original={} backpack={}",
                        player.level().isClientSide ? "CLIENT" : "SERVER",
                        player.getScoreboardName(),
                        cir.getReturnValue(),
                        backpackAvailable
                );
                if (backpackAvailable > 0) cir.setReturnValue(true);
            }
        }

    }

    @Inject(method = "hasInventoryAmmo", at = @At("RETURN"), cancellable = true)
    private void militarybackpack$hasInventoryAmmo(
            LivingEntity shooter, ItemStack gunItem, boolean needCheckAmmo, CallbackInfoReturnable<Boolean> cir){
        ResourceLocation gunId = this.getGunId(gunItem);
        if (cir.getReturnValue()) return;
        if (!(shooter instanceof Player player)) return;
        CommonGunIndex gunIndex = TimelessAPI.getCommonGunIndex(gunId).orElse(null);
        if (gunIndex == null) {
            return;
        } else {
            if (!this.useInventoryAmmo(gunItem)) {
                return;
            }
            if (this.useDummyAmmo(gunItem)) {
                return;
            }
            else {
                if (player.level().isClientSide) {
                    AmmoUpgradeWrapper.requestBackpackSync(player);
                }

                int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                        player,
                        1,
                        (ammoStack) -> TACZCompat.isCompatible(gunItem, ammoStack),
                        (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, true)
                );
                MilitaryBackpack.LOGGER.info(
                        "[TACZ] method=hasInventoryAmmo side={} player={} original={} backpack={}",
                        player.level().isClientSide ? "CLIENT" : "SERVER",
                        player.getScoreboardName(),
                        cir.getReturnValue(),
                        backpackAvailable
                );
                if (backpackAvailable > 0) cir.setReturnValue(true);
            }
        }

    }

}
