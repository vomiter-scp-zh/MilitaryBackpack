package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = AbstractGunItem.class, remap = false)
public class AbstractGunItemMixin {
    @WrapMethod(method = "canReload")
    private boolean militarybackpack$canReload(LivingEntity shooter, ItemStack gun, Operation<Boolean> original) {
        Player previous = AmmoUpgradeWrapper.playerThreadLocal.get();
        try {
            if (shooter instanceof Player player) {
                AmmoUpgradeWrapper.playerThreadLocal.set(player);
                AmmoUpgradeWrapper.requestBackpackSync(player);
            } else {
                AmmoUpgradeWrapper.playerThreadLocal.remove();
            }
            return original.call(shooter, gun);
        } finally {
            if (previous == null) AmmoUpgradeWrapper.playerThreadLocal.remove();
            else AmmoUpgradeWrapper.playerThreadLocal.set(previous);
        }
    }
}
