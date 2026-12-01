package com.vomiter.militarybackpack.mixin.compat.mcg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mrcrayfish.guns.common.ReloadTracker;
import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(ReloadTracker.class)
public class ReloadTrackerMixin {
    @WrapOperation(
            method = "increaseAmmo",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V", remap = true),
            remap = false
    )
    private static void militarybackpack$shrink(ItemStack instance, int p_41775_, Operation<Void> original){
        if ((Object)instance instanceof AmmoInBackpackItem backpackItem){
            Optional.ofNullable(backpackItem.militarybackpack$getMark()).ifPresent(inv -> {
                var item = inv.extractItem(instance, false);
                original.call(item, p_41775_);
                inv.insertItem(item, false);
            });
        }
        original.call(instance, p_41775_);
    }


}
