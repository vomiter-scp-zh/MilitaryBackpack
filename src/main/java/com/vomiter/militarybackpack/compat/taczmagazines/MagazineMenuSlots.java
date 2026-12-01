package com.vomiter.militarybackpack.compat.taczmagazines;

import com.raiiiden.taczmagazines.item.MagazineItem;
import com.vomiter.militarybackpack.mixin.compat.taczmagazines.BulletTransferPacketAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

public final class MagazineMenuSlots {
    // Existing sessions use 0..35 for player inventory. Larger values identify menu slots.
    public static final int OFFSET = 36;

    private MagazineMenuSlots() {}

    public static Slot getStorageSlot(Player player, AbstractContainerMenu menu, int slotId) {
        if (!(menu instanceof StorageContainerMenuBase<?> storage)
                || slotId < 0 || slotId >= menu.slots.size()
                || !storage.isStorageInventorySlot(slotId)) return null;
        Slot slot = menu.getSlot(slotId);
        return slot.isActive() && slot.mayPickup(player) ? slot : null;
    }

    public static void transfer(ServerPlayer player, int containerId, int slotId, boolean unload) {
        AbstractContainerMenu menu = player.containerMenu;
        if (player.isSpectator() || menu == null || menu.containerId != containerId
                || !menu.stillValid(player)) return;
        Slot slot = getStorageSlot(player, menu, slotId);
        if (slot == null) return;
        ItemStack stack = slot.getItem();
        if (!(stack.getItem() instanceof MagazineItem magazine) || stack.isEmpty()) return;
        ItemStack single = stack.copyWithCount(1);
        if (!slot.mayPlace(single)) return;

        // Reuse the original family/ammo/cursor/creative checks and one-round transfer.
        // Only split the stack after a transfer actually changes its magazine components.
        if (unload) BulletTransferPacketAccessor.militarybackpack$unload(player, menu, single, magazine);
        else BulletTransferPacketAccessor.militarybackpack$load(player, menu, single, magazine);
        if (ItemStack.isSameItemSameComponents(stack, single)) return;

        ItemStack extras = stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
        slot.set(single);
        if (!extras.isEmpty() && !player.getInventory().add(extras)) player.drop(extras, false);
        player.getInventory().setChanged();
        menu.broadcastChanges();
    }
}
