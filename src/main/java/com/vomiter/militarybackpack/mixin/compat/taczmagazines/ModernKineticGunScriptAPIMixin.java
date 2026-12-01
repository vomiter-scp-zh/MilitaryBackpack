package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.raiiiden.taczmagazines.item.MagazineReloadSource;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineInventory;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazinesCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = ModernKineticGunScriptAPI.class, remap = false)
public abstract class ModernKineticGunScriptAPIMixin {
    @Shadow private LivingEntity shooter;
    @Shadow private ItemStack itemStack;
    @Shadow private AbstractGunItem abstractGunItem;
    @Shadow public abstract boolean isReloadingNeedConsumeAmmo();

    @WrapMethod(method = "consumeAmmoFromPlayer")
    private int militarybackpack$consumeAmmo(int neededAmount, Operation<Integer> original) {
        Player previous = AmmoUpgradeWrapper.playerThreadLocal.get();
        try {
            if (shooter instanceof Player player) AmmoUpgradeWrapper.playerThreadLocal.set(player);
            else AmmoUpgradeWrapper.playerThreadLocal.remove();
            return original.call(neededAmount);
        } finally {
            if (previous == null) AmmoUpgradeWrapper.playerThreadLocal.remove();
            else AmmoUpgradeWrapper.playerThreadLocal.set(previous);
        }
    }

    @WrapMethod(method = "hasAmmoToConsume")
    private boolean militarybackpack$hasAmmo(Operation<Boolean> original) {
        if (original.call()) return true;
        if (!(shooter instanceof Player player) || !TACZMagazinesCompat.isManagedGun(itemStack)
                || !isReloadingNeedConsumeAmmo() || abstractGunItem.useDummyAmmo(itemStack)) return false;
        AmmoUpgradeWrapper.requestBackpackSync(player);
        return MagazineReloadSource.hasUsableMagazine(new BackpackMagazineInventory(player), itemStack);
    }
}
