package com.vomiter.militarybackpack.mixin.compat.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(CrossbowItem.class)
public class CrossbowMixin {
    @WrapOperation(method = "loadProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;split(I)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack militarybackpack$shrink(ItemStack instance, int p_41775_, Operation<ItemStack> original){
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
        return instance;
    }

}
