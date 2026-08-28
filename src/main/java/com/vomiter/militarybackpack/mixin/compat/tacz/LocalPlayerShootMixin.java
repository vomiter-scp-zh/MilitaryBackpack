package com.vomiter.militarybackpack.mixin.compat.tacz;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.LocalPlayerShoot;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.TACZCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LocalPlayerShoot.class, remap = false)
public class LocalPlayerShootMixin {
    @WrapOperation(method = "preCheck", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/api/item/IGun;hasInventoryAmmo(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Z)Z"))
    private boolean militarybackpack$preCheckHasInventoryAmmo(IGun instance, LivingEntity living, ItemStack gunItem, boolean b, Operation<Boolean> original){
        var originalValue = original.call(instance, living, gunItem, b);
        if (originalValue) return true;
        if (!(living instanceof Player player)) return false;

        AmmoUpgradeWrapper.playerThreadLocal.set(player);
        int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                player,
                1,
                (ammoStack) -> TACZCompat.isCompatible(gunItem, ammoStack),
                (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, true)
        );
        AmmoUpgradeWrapper.playerThreadLocal.remove();
        return backpackAvailable >= 1;
    }
}
