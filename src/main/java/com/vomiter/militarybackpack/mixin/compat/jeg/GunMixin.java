package com.vomiter.militarybackpack.mixin.compat.jeg;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.JEGCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import ttv.migami.jeg.common.AmmoContext;
import ttv.migami.jeg.common.Gun;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(value = Gun.class, remap = false)
public class GunMixin {
    @WrapMethod(method = "findAmmoStack")
    private static ItemStack[] militarybackpack$findAmmoStack(Player player, ResourceLocation id, Operation<ItemStack[]> original){
        List<ItemStack> originalStacks = new ArrayList<>(Arrays.asList(original.call(player, id)));
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }
        JEGCompat.findAmmoStack(player, id, originalStacks);
        return originalStacks.toArray(ItemStack[]::new);
    }

    @WrapMethod(method = "findAmmo")
    private static AmmoContext militarybackpack$findAmmo(Player player, ResourceLocation id, Operation<AmmoContext> original){
        var originalContext = original.call(player, id);
        if(!originalContext.stack().isEmpty()) return originalContext;
        return JEGCompat.findAmmo(player, id);
    }
}
