package com.vomiter.militarybackpack.compat;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import top.ribs.scguns.common.AmmoContext;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.item.AmmoBoxItem;

import java.util.ArrayList;
import java.util.Arrays;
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
    public static ArrayList<AmmoBoxSource> ammoBoxContextSCG = new ArrayList<>();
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

    public record AmmoBoxSource(ITrackedContentsItemHandler inventory, int slot, ItemStack[] ammoContent){}

    public static int handleAmmoBoxFinally(Item ammoItem, int requestedAmount, Player player){
        AtomicInteger remaining = new AtomicInteger(requestedAmount);
        try{
            ammoBoxContextSCG.forEach((ammoBoxSource) -> {
                boolean shouldUpdate = false;
                for (ItemStack ammo : ammoBoxSource.ammoContent) {
                    if (ammo.is(ammoItem) && remaining.get() > 0){
                        int taken = Math.min(ammo.getCount(), remaining.get());
                        ammo.shrink(taken);
                        remaining.addAndGet(-taken);
                        shouldUpdate = true;
                    }
                }

                if (shouldUpdate){
                    var boxItem = ammoBoxSource.inventory.extractItem(ammoBoxSource.slot, 1, false);
                    AmmoBoxItem.setContents(boxItem, Arrays.stream(ammoBoxSource.ammoContent).toList(), player.registryAccess());
                    ammoBoxSource.inventory.insertItem(ammoBoxSource.slot, boxItem, false);
                }
            });
            return remaining.get();
        } finally {
            if(remaining.get() > 0){
                MilitaryBackpack.LOGGER.warn("[Scorched Gun Compat] Remaining Request Is NOT Zero");
            }
            ammoBoxContextSCG.clear();
        }
    }

    public static ItemStack[] findAmmoStack(Player player, Item ammoItem, List<ItemStack> originalStacks){
        if (player.level().isClientSide()) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        } else {
            ammoBoxContextSCG.clear();
        }
        AmmoUpgradeWrapper.getValidAmmo(
                player,
                stack -> isCompatible(stack, ammoItem),
                true,
                (slot, stack) -> {
                    if (Gun.isAmmo(stack, ammoItem)) {
                        originalStacks.add(stack);
                        return;
                    } else if (stack.getItem() instanceof AmmoBoxItem) {
                        List<ItemStack> stacksInAmmoBox = new ArrayList<>();
                        AmmoBoxItem.getContents(stack).filter(content -> isCompatible(content, ammoItem)).forEach(stacksInAmmoBox::add);
                        for (ItemStack inAmmoBox : stacksInAmmoBox) {
                            if ((Object)inAmmoBox instanceof AmmoInSCGAmmoBoxItem backpackItem){
                                backpackItem.militarybackpack$markSCGAmmoBox(true);
                            }
                        }
                        if (!stacksInAmmoBox.isEmpty()){
                            originalStacks.addAll(stacksInAmmoBox);
                            if ((Object)stack instanceof AmmoInBackpackItem ammoInBackpackItem && !player.level().isClientSide()){
                                ammoBoxContextSCG.add(new AmmoBoxSource(
                                        ammoInBackpackItem.militarybackpack$getMark(),
                                        slot,
                                        AmmoBoxItem.getContents(stack).toArray(ItemStack[]::new)
                                ));
                            }
                            return;
                        }
                    }
                }
        );

        return originalStacks.toArray(ItemStack[]::new);
    }

    public static AmmoContext findAmmo(Player player, Item ammoItem){
        AtomicReference<ItemStack> ammoStackAtomic = new AtomicReference<>(ItemStack.EMPTY);
        if (player.level().isClientSide) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }

        var found = AmmoUpgradeWrapper.getValidAmmo(player, stack -> isCompatible(stack, ammoItem), false);
        ammoStackAtomic.set(found);
        if (found.getItem() instanceof AmmoBoxItem) {
            AmmoBoxItem.getContents(found)
                    .filter(content -> content.is(ammoItem)).findAny().ifPresent(item -> {
                        if ((Object) item instanceof AmmoInSCGAmmoBoxItem backpackItem) {
                            backpackItem.militarybackpack$markSCGAmmoBox(true);
                        }
                        ammoStackAtomic.set(item);
                    });
        }
        return new AmmoContext(ammoStackAtomic.get(), null);
    }

    public static boolean isCompatible(ItemStack ammoStack, Gun gun) {
        if (!ammoStack.isEmpty()
                && gun.acceptsProjectileItem(ammoStack.getItem())) {
            return true;
        }

        if (ammoStack.getItem() instanceof AmmoBoxItem) {
            return AmmoBoxItem.getContents(ammoStack)
                    .anyMatch(stack ->
                            !stack.isEmpty()
                                    && gun.acceptsProjectileItem(stack.getItem())
                    );
        }

        return false;
    }

    public static AmmoContext findAmmo(Player player, Gun gun) {
        if (player.level().isClientSide()) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }

        ItemStack found = AmmoUpgradeWrapper.getValidAmmo(
                player,
                stack -> isCompatible(stack, gun),
                false
        );

        if (found.isEmpty()) {
            return AmmoContext.NONE;
        }

        if (found.getItem() instanceof AmmoBoxItem) {
            return AmmoBoxItem.getContents(found)
                    .filter(stack ->
                            !stack.isEmpty()
                                    && gun.acceptsProjectileItem(stack.getItem())
                    )
                    .findFirst()
                    .map(stack -> new AmmoContext(stack, null))
                    .orElse(AmmoContext.NONE);
        }

        return new AmmoContext(found, null);
    }
}
