package com.vomiter.militarybackpack.compat;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.mixin.compat.scg.ReloadTrackerAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import top.ribs.scguns.common.AmmoContext;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.item.AmmoBoxItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;


/**
 * Note:
 * SCG 與 JEG 的架構類似，但實際扣除彈藥的位置集中在 shrinkFromAmmoPool，那條路線的上游是 findAmmoStack。
 * findAmmo 只剩下預檢部分的功能
 */
public class SCGCompat {
    public interface AmmoInSCGAmmoBoxItem {
        void militarybackpack$markSCGAmmoBox(boolean b);
        boolean militarybackpack$getMarkSCGAmmoBox();
    }


    public static ThreadLocal<Boolean> isSCGRenderingGUI = ThreadLocal.withInitial(() -> false);
    public static ThreadLocal<Boolean> isGunIncreaseMagAmmo = ThreadLocal.withInitial(() -> false);
    public static LinkedHashMap<Integer, ItemStack[]> ammoBoxContextSCG = new LinkedHashMap<>();
    //TODO: handle ammo box and ammo swap

    public static boolean isCompatible(ItemStack ammoStack, Item ammoItem){
        if (ammoStack.is(ammoItem)){
            return true;
        } else if (ammoStack.getItem() instanceof AmmoBoxItem) {
            return AmmoBoxItem.getContents(ammoStack).anyMatch(stack -> stack.is(ammoItem));
        }
        return false;
    }

    public static int consumeAmmoSimulation(ItemStack ammoStack, Item ammoItem, int requestedAmount){
        if (ammoStack.is(ammoItem)){
            return Math.min(requestedAmount, ammoStack.getCount());
        } else if (ammoStack.getItem() instanceof AmmoBoxItem) {
            AtomicInteger count = new AtomicInteger(0);
            AmmoBoxItem.getContents(ammoStack).filter(stack -> stack.is(ammoItem)).forEach(i -> count.addAndGet(i.getCount()));
            return count.get();
        }
        return 0;
    }

    public static int handleAmmoBoxFinally(Item ammoItem, int requestedAmount, ReloadTrackerAccessor accessor){
        AtomicInteger remaining = new AtomicInteger(requestedAmount);
        try{
            ammoBoxContextSCG.forEach((ammoBoxSlot, ammoContent) -> {
                boolean shouldUpdate = false;
                for (ItemStack ammo : ammoContent) {
                    if (ammo.is(ammoItem) && remaining.get() > 0){
                        int taken = Math.min(ammo.getCount(), remaining.get());
                        ammo.shrink(taken);
                        remaining.addAndGet(-taken);
                        shouldUpdate = true;
                    }
                }

                if (shouldUpdate && AmmoUpgradeWrapper.backpackAmmoContext.get() != null){
                    var boxItem = AmmoUpgradeWrapper.backpackAmmoContext.get().extractItem(ammoBoxSlot, 1, false);
                    accessor.militarybackpack$updateAmmoPouchContents(boxItem, Arrays.stream(ammoContent).toList());
                    AmmoUpgradeWrapper.backpackAmmoContext.get().insertItem(ammoBoxSlot, boxItem, false);
                }
            });
            return remaining.get();
        } finally {
            if(remaining.get() > 0){
                MilitaryBackpack.LOGGER.warn("[Scorched Gun Compat] Remaining Request Is NOT Zero");
                ammoBoxContextSCG.clear();
            }
        }
    }

    public static ItemStack[] findAmmoStack(Player player, Item ammoItem, List<ItemStack> originalStacks){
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
                if (isGunIncreaseMagAmmo.get()){
                    AmmoUpgradeWrapper.backpackAmmoContext.set(inventory);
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

                    if (Gun.isAmmo(stack, ammoItem)) {
                        if ((Object)stack instanceof AmmoInBackpackItem backpackItem){
                            backpackItem.militarybackpack$mark(true);
                        }
                        originalStacks.add(stack);
                    } else if (stack.getItem() instanceof AmmoBoxItem) {
                        List<ItemStack> stacksInAmmoBox = new ArrayList<>();
                        AmmoBoxItem.getContents(stack).filter(content -> content.is(ammoItem)).forEach(stacksInAmmoBox::add);
                        for (ItemStack inAmmoBox : stacksInAmmoBox) {
                            if ((Object)inAmmoBox instanceof AmmoInSCGAmmoBoxItem backpackItem){
                                backpackItem.militarybackpack$markSCGAmmoBox(true);
                            }
                        }
                        originalStacks.addAll(stacksInAmmoBox);
                        ammoBoxContextSCG.put(slot, AmmoBoxItem.getContents(stack).toArray(ItemStack[]::new));
                    }
                }

                return true;
            })
            .orElse(false)
        );
        return originalStacks.toArray(ItemStack[]::new);
    }

    public static AmmoContext findAmmo(Player player, Item ammoItem){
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
                if (isGunIncreaseMagAmmo.get()){
                    AmmoUpgradeWrapper.backpackAmmoContext.set(inventory);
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

                    if (Gun.isAmmo(stack, ammoItem)) {
                        if ((Object)stack instanceof AmmoInBackpackItem backpackItem){
                            backpackItem.militarybackpack$mark(true);
                        }
                        ammoStackAtomic.set(stack);
                        return true;
                    } else if (stack.getItem() instanceof AmmoBoxItem) {
                        AmmoBoxItem.getContents(stack)
                                .filter(content -> content.is(ammoItem)).findAny().ifPresent(item -> {
                                    if ((Object)item instanceof AmmoInSCGAmmoBoxItem backpackItem){
                                        backpackItem.militarybackpack$markSCGAmmoBox(true);
                                    }
                                    ammoStackAtomic.set(item);
                                });
                        if (!ammoStackAtomic.get().isEmpty()) return true;
                    }
                }

                return false;
            })
            .orElse(false)
        );
        return new AmmoContext(ammoStackAtomic.get(), null);
    }

}
