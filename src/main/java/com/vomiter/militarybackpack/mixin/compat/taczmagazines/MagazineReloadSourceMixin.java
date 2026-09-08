package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.raiiiden.taczmagazines.item.MagazineReloadSource;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineInventory;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazinesCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MagazineReloadSource.class, remap = false)
public class MagazineReloadSourceMixin {
    @WrapMethod(method = "hasUsableMagazine")
    private static boolean militarybackpack$hasMagazine(IItemHandler inventory, ItemStack gun,
                                                        Operation<Boolean> original) {
        if (original.call(inventory, gun)) return true;
        Player player = AmmoUpgradeWrapper.playerThreadLocal.get();
        return !(inventory instanceof BackpackMagazineInventory) && player != null
                && original.call(new BackpackMagazineInventory(player), gun);
    }

    @WrapMethod(method = "extract")
    private static ItemStack militarybackpack$extract(IItemHandler inventory, ItemStack gun, int selectedSlot,
                                                     Operation<ItemStack> original) {
        if (inventory instanceof BackpackMagazineInventory) return original.call(inventory, gun, selectedSlot);
        Player player = AmmoUpgradeWrapper.playerThreadLocal.get();
        if (player == null || player.level().isClientSide) return original.call(inventory, gun, selectedSlot);
        BackpackMagazineInventory backpacks = new BackpackMagazineInventory(player);
        if (gun.hasTag() && gun.getTag().hasUUID(TACZMagazinesCompat.SELECTED_BACKPACK)) {
            int slot = backpacks.findSlot(gun.getTag().getUUID(TACZMagazinesCompat.SELECTED_BACKPACK), selectedSlot);
            gun.getTag().remove(TACZMagazinesCompat.SELECTED_BACKPACK);
            if (slot >= 0 && !TACZMagazinesCompat.peekMagazine(backpacks.getStackInSlot(slot), gun).isEmpty()) {
                ItemStack selected = original.call(backpacks, gun, slot);
                if (!selected.isEmpty()) return selected;
            }
            // A backpack slot must never accidentally select the same numbered player slot.
            selectedSlot = -1;
        }
        if (inventory instanceof IItemHandlerModifiable playerInventory) {
            // Include both sources in the upstream ranking. Otherwise an ejected partial
            // magazine in the player inventory would always hide full backpack magazines.
            return original.call(new CombinedInvWrapper(playerInventory, backpacks), gun, selectedSlot);
        }
        ItemStack result = original.call(inventory, gun, selectedSlot);
        return result.isEmpty() ? original.call(backpacks, gun, -1) : result;
    }

    @WrapMethod(method = "createCreativeReloadMagazine")
    private static ItemStack militarybackpack$creativeMagazine(IItemHandler inventory, ItemStack gun,
                                                               int selectedSlot, Operation<ItemStack> original) {
        Player player = AmmoUpgradeWrapper.playerThreadLocal.get();
        if (!(inventory instanceof BackpackMagazineInventory) && player != null
                && gun.hasTag() && gun.getTag().hasUUID(TACZMagazinesCompat.SELECTED_BACKPACK)) {
            BackpackMagazineInventory backpacks = new BackpackMagazineInventory(player);
            int slot = backpacks.findSlot(gun.getTag().getUUID(TACZMagazinesCompat.SELECTED_BACKPACK), selectedSlot);
            gun.getTag().remove(TACZMagazinesCompat.SELECTED_BACKPACK);
            if (slot >= 0) return original.call(backpacks, gun, slot);
            selectedSlot = -1;
        }
        return original.call(inventory, gun, selectedSlot);
    }
}
