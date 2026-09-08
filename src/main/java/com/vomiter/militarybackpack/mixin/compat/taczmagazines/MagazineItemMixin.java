package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.raiiiden.taczmagazines.item.MagazineItem;
import com.vomiter.militarybackpack.compat.taczmagazines.MagazineMenuSlots;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MagazineItem.class)
public class MagazineItemMixin {
    @WrapMethod(method = "findPlayerInventoryIndex", remap = false)
    private static int militarybackpack$resolveSlot(Slot slot, ItemStack expected, Player player,
                                                   Operation<Integer> original) {
        int index = original.call(slot, expected, player);
        if (index >= 0 || slot == null) return index;
        return MagazineMenuSlots.getStorageSlot(player, player.containerMenu, slot.index) == slot
                ? MagazineMenuSlots.OFFSET + slot.index : -1;
    }

    @WrapMethod(method = "overrideOtherStackedOnMe")
    private boolean militarybackpack$click(ItemStack magazine, ItemStack carried, Slot slot,
            ClickAction action, Player player, SlotAccess carriedAccess, Operation<Boolean> original) {
        if (slot == null || MagazineMenuSlots.getStorageSlot(player, player.containerMenu, slot.index) != slot) {
            return original.call(magazine, carried, slot, action, player, carriedAccess);
        }
        if (!slot.mayPlace(magazine)) return false;
        ItemStack working = magazine.copy();
        boolean handled = original.call(working, carried, slot, action, player, carriedAccess);
        if (handled) slot.set(working);
        return handled;
    }
}
