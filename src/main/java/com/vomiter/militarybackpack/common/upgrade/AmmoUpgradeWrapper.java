package com.vomiter.militarybackpack.common.upgrade;

import com.vomiter.militarybackpack.network.ModNetwork;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IFilteredUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class AmmoUpgradeWrapper
        extends UpgradeWrapperBase<AmmoUpgradeWrapper, AmmoUpgradeItem>
        implements IFilteredUpgrade {

    public static ThreadLocal<ITrackedContentsItemResourceHandler> backpackAmmoContext = new ThreadLocal<>();
    private final FilterLogic filterLogic;

    public AmmoUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> saveHandler) {
        super(storageWrapper, upgrade, saveHandler);

        filterLogic = new FilterLogic(upgrade, saveHandler, upgradeItem.getFilterSlotCount(), ModCoreDataComponents.FILTER_ATTRIBUTES);
        filterLogic.setAllowByDefault(true);
        filterLogic.setEmptyAllowListMatchesEverything();
    }

    @Override
    public @NotNull FilterLogic getFilterLogic() {
        return filterLogic;
    }

    @FunctionalInterface
    public interface AmmoCompatible{
        boolean isCompatible(ItemStack stack);
    }
    @FunctionalInterface
    public interface ConsumeAmmo{
        int consume(ItemStack ammoStack, int requestedAmount);
    }

    /**
     *
     * @return Processed (Consumed) ammo count
     */
    public static int processBackpackAmmo(
            Player player,
            int amountLimit,
            boolean simulate,
            AmmoCompatible ammoCompatible
    ) {
        return processBackpackAmmo(player, amountLimit, ammoCompatible, ((ammoStack, requestedAmount) -> {
            if (simulate){
                return Math.min(requestedAmount, ammoStack.getCount());
            } else {
                int originalCount = ammoStack.getCount();
                ammoStack.shrink(requestedAmount);
                return Math.min(requestedAmount, originalCount);
            }
        }));
    }


    @FunctionalInterface
    public interface BackpackRunnable {
        boolean run(IBackpackWrapper backpackWrapper);
    }

    public static void runOnBackpack(Player player, BackpackRunnable runnable){
        PlayerInventoryProvider.get()
                .runOnBackpacks(
                        player,
                        (backpack,
                         inventoryName,
                         identifier,
                         backpackSlot
                        ) -> {
                            IBackpackWrapper backpackWrapper = BackpackWrapper.fromStack(backpack);
                            return runnable.run(backpackWrapper);
                        });
    }

    public static ItemStack getValidAmmo(
            Player player, AmmoCompatible ammoCompatible, boolean findAll
    ){
        return getValidAmmo(player, ammoCompatible, findAll, null);
    }

    public static ItemStack getValidAmmo(
            Player player, AmmoCompatible ammoCompatible, boolean findAll, @Nullable BiConsumer<Integer, ItemStack> contextConsumer
    ){
        AtomicReference<ItemStack> atomicReference = new AtomicReference<>(ItemStack.EMPTY);
        runOnBackpack(player, ((backpackWrapper) -> {
            var inv = backpackWrapper.getInventoryForUpgradeProcessing();
            var upgrades = backpackWrapper.getUpgradeHandler().getTypeWrappers(AmmoUpgradeItem.TYPE);
            for (int i = 0; i < inv.size(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (!allowedByFilter(upgrades, stack)){
                    continue;
                }

                if (atomicReference.get().isEmpty() || findAll){
                    if (ammoCompatible.isCompatible(stack)){
                        atomicReference.set(stack);
                        if ((Object)stack instanceof AmmoInBackpackItem ammoInBackpackItem){
                            ammoInBackpackItem.militarybackpack$mark(inv);
                        }
                        if (contextConsumer!=null){
                            contextConsumer.accept(i, stack);
                        }
                    }
                }
            }
            return !findAll && !atomicReference.get().isEmpty();
        }));
        return atomicReference.get();
    }

    public static boolean allowedByFilter(List<AmmoUpgradeWrapper> upgrades, ItemStack stack){
        if (upgrades.isEmpty()) {
            return false;
        }
        if (stack.isEmpty()) {
            return false;
        }

        return upgrades.stream().anyMatch(
                upgrade -> upgrade.getFilterLogic()
                        .matchesFilter(stack)
        );
    }

    /**
     *
     * @return Processed (Consumed) ammo count
     */
    public static int processBackpackAmmo(
        Player player,
        int amountLimit,
        AmmoCompatible ammoCompatible,
        ConsumeAmmo consumeAmmo
    ) {
        if (amountLimit <= 0) { return 0; }

        AtomicInteger remaining = new AtomicInteger(amountLimit);
        AtomicInteger processed = new AtomicInteger();
        runOnBackpack(player, ((backpackWrapper) -> {
            List<AmmoUpgradeWrapper> upgrades = backpackWrapper.getUpgradeHandler().getTypeWrappers(AmmoUpgradeItem.TYPE);

            if (upgrades.isEmpty()) {
                return false;
            }

            ITrackedContentsItemResourceHandler inventory = backpackWrapper.getInventoryForUpgradeProcessing();
            for (int slot = 0; slot < inventory.size() && remaining.get() > 0; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);

                if (!allowedByFilter(upgrades, stack)){
                    continue;
                }

                if (!ammoCompatible.isCompatible(stack)) {
                    continue;
                }

                ItemResource resource = ItemResource.of(stack);
                try(Transaction transaction = Transaction.openRoot()){
                    int countToProcess = inventory.extract(resource, stack.count(), transaction);
                    ItemStack stackToProcess = resource.toStack().copyWithCount(countToProcess);
                    int processedAmount = consumeAmmo.consume(stackToProcess, remaining.get());
                    if (ItemStack.isSameItemSameComponents(stackToProcess, stack) && stackToProcess.getCount() == stack.getCount()){
                        //pass
                    } else {
                        inventory.extract(resource, stack.count(), transaction);
                        inventory.insert(slot, resource, countToProcess - processedAmount, transaction);
                        transaction.commit();
                    }

                    if (processedAmount <= 0) {
                        continue;
                    }

                    processed.addAndGet(processedAmount);
                    remaining.addAndGet(-processedAmount);
                }
            }

            return remaining.get() <= 0;
        }));
        return processed.get();
    }

    public static ThreadLocal<Player> playerThreadLocal = new ThreadLocal<>();

    public static long lastRequestTime = -1;
    public static void requestBackpackSync() {
        Optional.ofNullable(playerThreadLocal.get()).ifPresent(AmmoUpgradeWrapper::requestBackpackSync);
    }

    public static void requestBackpackSync(Player player) {
        if (!player.level().isClientSide()) {
            return;
        }

        long now = Util.getMillis();

        if (lastRequestTime >= 0 && now - lastRequestTime < 1000L) {
            return;
        }

        lastRequestTime = now;
        runOnBackpack(player, (backpackWrapper -> {
            backpackWrapper.getContentsUuid().ifPresent(uuid -> ModNetwork.sendToServer(new ModNetwork.MBPSyncRequest(uuid)));
            return false;
        }));
    }
}