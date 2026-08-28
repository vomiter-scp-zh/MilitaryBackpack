package com.vomiter.militarybackpack.mixin.compat.jeg;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.JEGCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ttv.migami.jeg.common.Gun;
import ttv.migami.jeg.common.ReloadTracker;

import java.util.Optional;

@Mixin(value = ReloadTracker.class, remap = false)
public class ReloadTrackerMixin {
    @WrapMethod(method = "inventoryFeed")
    private static void militarybackpack$inventoryFeed(Player player, Gun gun, Operation<Void> original){
        try {
            JEGCompat.isGunIncreaseMagAmmo.set(true);
            original.call(player, gun);
        } finally {
            JEGCompat.isGunIncreaseMagAmmo.remove();
            AmmoUpgradeWrapper.backpackAmmoContext.remove();
        }

    }

    @WrapMethod(method = {"increaseMagAmmo", "reloadItem", "increaseAmmo"})
    private void militarybackpack$increaseMagAmmo(Player player, Operation<Void> original){
        try {
            JEGCompat.isGunIncreaseMagAmmo.set(true);
            original.call(player);
        } finally {
            JEGCompat.isGunIncreaseMagAmmo.remove();
            AmmoUpgradeWrapper.backpackAmmoContext.remove();
        }
    }

    @WrapOperation(
            method = {"shrinkFromAmmoPool", "reloadItem", "increaseAmmo", "inventoryFeed"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V", remap = true)
    )
    private static void militarybackpack$shrink(ItemStack instance, int p_41775_, Operation<Void> original){
        if ((Object)instance instanceof AmmoInBackpackItem backpackItem){
            if(backpackItem.militarybackpack$getMark()){
                Optional.ofNullable(AmmoUpgradeWrapper.backpackAmmoContext.get()).ifPresent(inv -> {
                    var item = inv.extractItem(instance, false);
                    original.call(item, p_41775_);
                    inv.insertItem(item, false);
                });
            }
        }
        original.call(instance, p_41775_);
    }
}
