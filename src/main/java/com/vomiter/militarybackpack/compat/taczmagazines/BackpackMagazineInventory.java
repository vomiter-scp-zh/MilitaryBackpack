package com.vomiter.militarybackpack.compat.taczmagazines;

import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** A per-call, filtered view of carried backpacks. Slot numbers never go over the network. */
public final class BackpackMagazineInventory implements IItemHandlerModifiable {
    public record Source(UUID backpackId, int slot) {}

    private record Slot(Source source, ITrackedContentsItemHandler inventory,
                        List<AmmoUpgradeWrapper> upgrades) {}

    private final List<Slot> slots = new ArrayList<>();
    private final boolean simulate;

    public BackpackMagazineInventory(Player player) {
        simulate = player.level().isClientSide;
        Set<UUID> visited = new HashSet<>();
        AmmoUpgradeWrapper.runOnBackpack(player, backpack -> {
            var upgrades = backpack.getUpgradeHandler().getTypeWrappers(AmmoUpgradeItem.TYPE);
            if (upgrades.isEmpty()) return false;
            backpack.getContentsUuid().ifPresent(uuid -> {
                if (!visited.add(uuid)) return;
                var inventory = backpack.getInventoryForUpgradeProcessing();
                for (int slot = 0; slot < inventory.getSlots(); slot++) {
                    slots.add(new Slot(new Source(uuid, slot), inventory, upgrades));
                }
            });
            return false;
        });
    }

    public Source getSource(int slot) {
        return slots.get(slot).source();
    }

    public int findSlot(UUID backpackId, int backpackSlot) {
        for (int i = 0; i < slots.size(); i++) {
            Source source = slots.get(i).source();
            if (source.backpackId().equals(backpackId) && source.slot() == backpackSlot) return i;
        }
        return -1;
    }

    @Override
    public int getSlots() {
        return slots.size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        Slot entry = slots.get(slot);
        ItemStack stack = entry.inventory().getStackInSlot(entry.source().slot());
        // TaCZMagazines edits boxed-magazine components before calling setStackInSlot.
        // Return a copy so that reads and client previews never mutate the backpack.
        return AmmoUpgradeWrapper.allowedByFilter(entry.upgrades(), stack) ? stack.copy() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (getStackInSlot(slot).isEmpty()) return ItemStack.EMPTY;
        Slot entry = slots.get(slot);
        return entry.inventory().extractItem(entry.source().slot(), amount, this.simulate || simulate);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (simulate || getStackInSlot(slot).isEmpty()) return;
        Slot entry = slots.get(slot);
        entry.inventory().setStackInSlot(entry.source().slot(), stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public int getSlotLimit(int slot) {
        Slot entry = slots.get(slot);
        return entry.inventory().getSlotLimit(entry.source().slot());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
}
