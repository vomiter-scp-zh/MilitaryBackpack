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

    public static ThreadLocal<ITrackedContentsItemHandler> backpackAmmoContext = new ThreadLocal<>();

    public static ItemStack[] findAmmoStack(Player player, ResourceLocation id, List<ItemStack> originalStacks){
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }

        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryName, identifier, backpackSlot) ->
            backpack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance()).map(backpackWrapper -> {
                List<AmmoUpgradeWrapper> upgrades = backpackWrapper.getUpgradeHandler().getTypeWrappers(AmmoUpgradeItem.TYPE);

                if (upgrades.isEmpty()) {
                    return false;
                }

                ITrackedContentsItemHandler inventory
                        = backpackWrapper.getInventoryForUpgradeProcessing();
                if (JEGCompat.isGunIncreaseMagAmmo.get()){
                    JEGCompat.backpackAmmoContext.set(inventory);
                }
                for (int slot = 0; slot < inventory.getSlots(); slot++) {
                    ItemStack stack = inventory.getStackInSlot(slot);

                    if (stack.isEmpty()) {
                        continue;
                    }

                    boolean matchesUpgradeFilter = upgrades.stream().anyMatch(
                            upgrade -> upgrade.getFilterLogic()
                                    .matchesFilter(stack)
                    );

                    if (!matchesUpgradeFilter) {
                        continue;
                    }

                    if (!Gun.isAmmo(stack, id)) {
                        continue;
                    }
                    if ((Object)stack instanceof AmmoInBackpackItem backpackItem){
                        backpackItem.militarybackpack$mark(true);
                    }
                    originalStacks.add(stack);
                    return true;
                }

                return true;
            })
            .orElse(false)
        );
        return originalStacks.toArray(ItemStack[]::new);
    }

    public static AmmoContext findAmmo(Player player, ResourceLocation id){
        AtomicReference<ItemStack> ammoStackAtomic = new AtomicReference<>(ItemStack.EMPTY);
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }

        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryName, identifier, backpackSlot) ->
            backpack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance()).map(backpackWrapper -> {
                List<AmmoUpgradeWrapper> upgrades = backpackWrapper.getUpgradeHandler().getTypeWrappers(AmmoUpgradeItem.TYPE);

                if (upgrades.isEmpty()) {
                    return false;
                }

                ITrackedContentsItemHandler inventory
                        = backpackWrapper.getInventoryForUpgradeProcessing();
                if (JEGCompat.isGunIncreaseMagAmmo.get()){
                    JEGCompat.backpackAmmoContext.set(inventory);
                }

                for (int slot = 0; slot < inventory.getSlots(); slot++) {
                    ItemStack stack = inventory.getStackInSlot(slot);

                    if (stack.isEmpty()) {
                        continue;
                    }

                    boolean matchesUpgradeFilter = upgrades.stream().anyMatch(
                            upgrade -> upgrade.getFilterLogic()
                                    .matchesFilter(stack)
                    );

                    if (!matchesUpgradeFilter) {
                        continue;
                    }

                    if (!Gun.isAmmo(stack, id)) {
                        continue;
                    }
                    if ((Object)stack instanceof AmmoInBackpackItem backpackItem){
                        backpackItem.militarybackpack$mark(true);
                    }

                    ammoStackAtomic.set(stack);
                    return true;
                }

                return true;
            })
            .orElse(false)
        );
        return new AmmoContext(ammoStackAtomic.get(), null);
    }



}
