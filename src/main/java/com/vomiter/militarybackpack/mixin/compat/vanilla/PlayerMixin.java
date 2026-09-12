package com.vomiter.militarybackpack.mixin.compat.vanilla;

import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getProjectile", at = @At("RETURN"), cancellable = true)
    private void militarybackpack$getProjectile(ItemStack weapon, CallbackInfoReturnable<ItemStack> cir){
        if (!(weapon.getItem() instanceof ProjectileWeaponItem weaponItem)) return;
        if (!cir.getReturnValue().isEmpty()) return;
        var player = (Player)(Object)this;
        if (player.isLocalPlayer()){
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }
        var ammoStack = AmmoUpgradeWrapper.getValidAmmo(player, (stack)-> weaponItem.getAllSupportedProjectiles().test(stack), false);
        cir.setReturnValue(ammoStack);
    }
}
