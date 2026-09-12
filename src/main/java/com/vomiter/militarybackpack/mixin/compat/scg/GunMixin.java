package com.vomiter.militarybackpack.mixin.compat.scg;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.SCGCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import top.ribs.scguns.common.AmmoContext;
import top.ribs.scguns.common.Gun;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(value = Gun.class, remap = false)
public class GunMixin {
    @Shadow
    public static boolean isAmmo(ItemStack stack, Item item) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @WrapMethod(method = "getReserveAmmoCount(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/Item;)I")
    private static int militarybackpack$getReserveAmmoCount(Player player, Item item, Operation<Integer> original){
        int originalValue = original.call(player, item);
        AmmoUpgradeWrapper.requestBackpackSync(player);
        return originalValue + AmmoUpgradeWrapper.processBackpackAmmo(player, Integer.MAX_VALUE, stack ->  SCGCompat.isCompatible(stack, item), ((ammoStack, requestedAmount) -> SCGCompat.consumeAmmoSimulation(ammoStack, item, requestedAmount)));
    }

    @WrapMethod(method = "findAmmoStack(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/Item;)[Lnet/minecraft/world/item/ItemStack;")
    private static ItemStack[] militarybackpack$findAmmoStack(Player player, Item item, Operation<ItemStack[]> original){
        List<ItemStack> originalStacks = new ArrayList<>(Arrays.asList(original.call(player, item)));
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }
        SCGCompat.findAmmoStack(player, item, originalStacks);
        return originalStacks.toArray(ItemStack[]::new);
    }

    @WrapMethod(method = "findAmmo(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/Item;)Ltop/ribs/scguns/common/AmmoContext;")
    private static AmmoContext militarybackpack$findAmmo(Player player, Item item, Operation<AmmoContext> original){
        var originalContext = original.call(player, item);
        if(!originalContext.stack().isEmpty()) return originalContext;
        return SCGCompat.findAmmo(player, item);
    }

    @WrapMethod(
            method = "findAmmo(Lnet/minecraft/world/entity/player/Player;Ltop/ribs/scguns/common/Gun;)Ltop/ribs/scguns/common/AmmoContext;"
    )
    private static AmmoContext militarybackpack$findAmmoByGun(Player player, Gun gun, Operation<AmmoContext> original) {
        AmmoContext originalContext = original.call(player, gun);

        if (!originalContext.stack().isEmpty()) {
            return originalContext;
        }

        return SCGCompat.findAmmo(player, gun);
    }
}
