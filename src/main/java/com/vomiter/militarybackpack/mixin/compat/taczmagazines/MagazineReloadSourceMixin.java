package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.raiiiden.taczmagazines.item.MagazineReloadSource;
import com.raiiiden.taczmagazines.util.StackData;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineInventory;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazinesCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MagazineReloadSource.class, remap = false)
public class MagazineReloadSourceMixin {
    @WrapMethod(
            method = "hasUsableMagazine("
                    + "Lnet/neoforged/neoforge/items/IItemHandler;"
                    + "Lnet/minecraft/world/item/ItemStack;"
                    + ")Z"
    )
    private static boolean militarybackpack$hasMagazine(
            IItemHandler inventory,
            ItemStack gun,
            Operation<Boolean> original
    ) {
        if (original.call(inventory, gun)) {
            return true;
        }

        if (inventory instanceof BackpackMagazineInventory) {
            return false;
        }

        Player player = AmmoUpgradeWrapper.playerThreadLocal.get();
        return player != null
                && original.call(
                new BackpackMagazineInventory(player),
                gun
        );
    }

    @WrapMethod(
            method = "extract("
                    + "Lnet/neoforged/neoforge/items/IItemHandler;"
                    + "Lnet/minecraft/world/item/ItemStack;"
                    + "II)Lnet/minecraft/world/item/ItemStack;"
    )
    private static ItemStack militarybackpack$extract(
            IItemHandler inventory,
            ItemStack gun,
            int selectedSlot,
            int minAmmo,
            Operation<ItemStack> original
    ) {
        if (inventory instanceof BackpackMagazineInventory) {
            return original.call(inventory, gun, selectedSlot, minAmmo);
        }

        Player player = AmmoUpgradeWrapper.playerThreadLocal.get();
        if (player == null || player.level().isClientSide) {
            return original.call(inventory, gun, selectedSlot, minAmmo);
        }

        BackpackMagazineInventory backpacks =
                new BackpackMagazineInventory(player);

        if (StackData.view(gun).hasUUID(TACZMagazinesCompat.SELECTED_BACKPACK)) {
            int backpackSlot = backpacks.findSlot(
                    StackData.view(gun).getUUID(
                            TACZMagazinesCompat.SELECTED_BACKPACK
                    ),
                    selectedSlot
            );

            StackData.remove(gun, TACZMagazinesCompat.SELECTED_BACKPACK);

            // A selector pick is authoritative. Do not fall back to another
            // magazine or reinterpret this as a player-inventory slot.
            if (backpackSlot < 0) {
                return ItemStack.EMPTY;
            }

            // Upstream validates the selected magazine/ammo box itself.
            // Explicit selection intentionally ignores minAmmo upstream.
            return original.call(
                    backpacks,
                    gun,
                    backpackSlot,
                    minAmmo
            );
        }

        // A manually selected player slot must remain a player slot.
        // Do not expose appended backpack indexes to this branch.
        if (selectedSlot >= 0) {
            return original.call(
                    inventory,
                    gun,
                    selectedSlot,
                    minAmmo
            );
        }

        if (inventory instanceof IItemHandlerModifiable playerInventory) {
            // Rank both sources together using upstream's direct/boxed
            // preference and highest-ammo selection.
            return original.call(
                    new CombinedInvWrapper(playerInventory, backpacks),
                    gun,
                    -1,
                    minAmmo
            );
        }

        // Preserve support for non-modifiable handlers. These cannot be
        // combined with CombinedInvWrapper, so this branch uses fallback.
        ItemStack result = original.call(
                inventory,
                gun,
                -1,
                minAmmo
        );

        return result.isEmpty()
                ? original.call(backpacks, gun, -1, minAmmo)
                : result;
    }

    @WrapMethod(
            method = "createCreativeReloadMagazine("
                    + "Lnet/neoforged/neoforge/items/IItemHandler;"
                    + "Lnet/minecraft/world/item/ItemStack;"
                    + "I)Lnet/minecraft/world/item/ItemStack;"
    )
    private static ItemStack militarybackpack$creativeMagazine(
            IItemHandler inventory,
            ItemStack gun,
            int selectedSlot,
            Operation<ItemStack> original
    ) {
        if (inventory instanceof BackpackMagazineInventory) {
            return original.call(inventory, gun, selectedSlot);
        }

        Player player = AmmoUpgradeWrapper.playerThreadLocal.get();
        if (player == null || player.level().isClientSide) {
            return original.call(inventory, gun, selectedSlot);
        }

        if (StackData.view(gun).hasUUID(TACZMagazinesCompat.SELECTED_BACKPACK)) {
            BackpackMagazineInventory backpacks =
                    new BackpackMagazineInventory(player);

            int backpackSlot = backpacks.findSlot(
                    StackData.view(gun).getUUID(
                            TACZMagazinesCompat.SELECTED_BACKPACK
                    ),
                    selectedSlot
            );

            StackData.remove(gun, TACZMagazinesCompat.SELECTED_BACKPACK);

            if (backpackSlot < 0) {
                return ItemStack.EMPTY;
            }

            return original.call(backpacks, gun, backpackSlot);
        }

        return original.call(inventory, gun, selectedSlot);
    }
}
