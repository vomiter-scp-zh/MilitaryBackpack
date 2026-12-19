package com.vomiter.militarybackpack.mixin.compat.irons;

import com.llamalad7.mixinextras.sugar.Local;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.IronCompat;
import io.redspace.irons_artifice.item.GunplayManager;
import io.redspace.irons_artifice.utils.IronsArtificeTags;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GunplayManager.class, remap = false)
public class GunPlayManagerMixin {
    @Inject(method = "countBullets", at = @At("RETURN"), cancellable = true)
    private static void mbp$count(Player player, CallbackInfoReturnable<Integer> cir){
        AmmoUpgradeWrapper.requestBackpackSync(player);
        int originalResult = cir.getReturnValue();
        cir.setReturnValue(originalResult + AmmoUpgradeWrapper.processBackpackAmmo(
                player,
                Integer.MAX_VALUE,
                IronCompat::isCompatible,
                (ammoStack, requestedAmount) -> IronCompat.consumeAmmo(ammoStack, requestedAmount, true)
        ));
    }

    @Inject(method = "consumeBullets", at = @At("RETURN"))
    private static void mbp$consume(Player player, int amount, CallbackInfo ci, @Local(name = "remaining") int remaining){
        AmmoUpgradeWrapper.processBackpackAmmo(player, remaining, IronCompat::isCompatible, (ammoStack, requestedAmount) -> IronCompat.consumeAmmo(ammoStack, requestedAmount, false));
    }
}
