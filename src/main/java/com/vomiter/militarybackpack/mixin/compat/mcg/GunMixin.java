package com.vomiter.militarybackpack.mixin.compat.mcg;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mrcrayfish.guns.common.AmmoContext;
import com.mrcrayfish.guns.common.Gun;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import java.util.concurrent.atomic.AtomicReference;

@Mixin(Gun.class)
public class GunMixin {
    @WrapMethod(method = "findAmmo", remap = false)
    private static AmmoContext findAmmo(Player player, ResourceLocation id, Operation<AmmoContext> original){
        var og = original.call(player, id);
        if (!og.equals(AmmoContext.NONE)){
            return og;
        }

        AtomicReference<ItemStack> ammoStackAtomic = new AtomicReference<>(ItemStack.EMPTY);
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }
        ammoStackAtomic.set(AmmoUpgradeWrapper.getValidAmmo(player, stack ->  Gun.isAmmo(stack, id), false));
        return new AmmoContext(ammoStackAtomic.get());
    }

}
