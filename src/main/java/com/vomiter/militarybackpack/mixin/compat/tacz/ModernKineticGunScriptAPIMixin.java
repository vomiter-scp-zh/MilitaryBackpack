package com.vomiter.militarybackpack.mixin.compat.tacz;

import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.TACZCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModernKineticGunScriptAPI.class, remap = false)
public abstract class ModernKineticGunScriptAPIMixin {
    @Shadow
    private AbstractGunItem abstractGunItem;

    @Shadow
    private ItemStack itemStack;

    @Shadow
    public abstract boolean isReloadingNeedConsumeAmmo();

    @Shadow
    private LivingEntity shooter;

    @Inject(method = "consumeAmmoFromPlayer", at = @At("RETURN"), cancellable = true)
    private void militarybackpack$consumeAmmoFromPlayer(int neededAmount, CallbackInfoReturnable<Integer> cir){
        if (cir.getReturnValue() < neededAmount){
            if (!(this.shooter instanceof Player player)) return;
            int missingCount = neededAmount - cir.getReturnValue();
            if (player.level().isClientSide) {
                AmmoUpgradeWrapper.requestBackpackSync(player);
            }

            int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                    player,
                    missingCount,
                    (ammoStack) -> TACZCompat.isCompatible(itemStack, ammoStack),
                    (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, false)
            );
            MilitaryBackpack.LOGGER.info(
                    "[TACZ] method=consume side={} needed={} vanilla={} backpack={}",
                    player.level().isClientSide ? "CLIENT" : "SERVER",
                    neededAmount,
                    cir.getReturnValue(),
                    backpackAvailable
            );
            if(backpackAvailable > 0){
                cir.setReturnValue(cir.getReturnValue() + backpackAvailable);
            }
        }
    }


    @Inject(method = "hasAmmoToConsume", at = @At("RETURN"), cancellable = true)
    private void militarybackpack$hasAmmoToConsume(CallbackInfoReturnable<Boolean> cir){
        if (!(this.shooter instanceof Player player)) return;

        if (!this.isReloadingNeedConsumeAmmo()) {
            return;
        } else if (this.abstractGunItem.useDummyAmmo(this.itemStack)) {
            return;
        } else {
            if (player.level().isClientSide) {
                AmmoUpgradeWrapper.requestBackpackSync(player);
            }

            int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                    player,
                    1,
                    (ammoStack) -> TACZCompat.isCompatible(itemStack, ammoStack),
                    (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, true)
            );
            MilitaryBackpack.LOGGER.info(
                    "[TACZ] method=hasAmmoToConsume side={} needed={} vanilla={} backpack={}",
                    player.level().isClientSide ? "CLIENT" : "SERVER",
                    "inventory feed",
                    cir.getReturnValue(),
                    backpackAvailable
            );
            if (backpackAvailable > 0) cir.setReturnValue(true);
        }
    }
}
