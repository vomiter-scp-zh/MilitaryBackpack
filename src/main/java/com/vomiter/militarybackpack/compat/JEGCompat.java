package com.vomiter.militarybackpack.compat;

import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import ttv.migami.jeg.common.AmmoContext;
import ttv.migami.jeg.common.Gun;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class JEGCompat {
    public static ThreadLocal<Boolean> isJEGRenderingGUI = ThreadLocal.withInitial(() -> false);
    public static ThreadLocal<Boolean> isGunIncreaseMagAmmo = ThreadLocal.withInitial(() -> false);

    public static ItemStack[] findAmmoStack(Player player, ResourceLocation id, List<ItemStack> originalStacks){
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }

        AmmoUpgradeWrapper.getValidAmmo(player, stack -> {
            if (!Gun.isAmmo(stack, id)) {
                return false;
            }
            originalStacks.add(stack);
            return true;
        }, true);

        return originalStacks.toArray(ItemStack[]::new);
    }

    public static AmmoContext findAmmo(Player player, ResourceLocation id){
        AtomicReference<ItemStack> ammoStackAtomic = new AtomicReference<>(ItemStack.EMPTY);
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }
        ammoStackAtomic.set(AmmoUpgradeWrapper.getValidAmmo(player, stack ->  Gun.isAmmo(stack, id), false));
        return new AmmoContext(ammoStackAtomic.get(), null);
    }



}
