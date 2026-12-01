package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.raiiiden.taczmagazines.client.MagazineSelectorOverlay;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineInventory;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazineSelector;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazinesCompat;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(value = MagazineSelectorOverlay.class, remap = false)
public class MagazineSelectorOverlayMixin {
    @Shadow @Final private static List<Integer> magazineSlots;
    @Shadow @Final private static List<ItemStack> magazineStacks;
    @Shadow private static boolean open;
    @Shadow private static int selectedIndex;

    @WrapMethod(method = "open")
    private static void militarybackpack$open(LocalPlayer player, Operation<Void> original) {
        int previousSlot = MagazineSelectorOverlay.getSelectedSlot();
        var previousEntry = TACZMagazineSelector.get(previousSlot);
        TACZMagazineSelector.clear();
        original.call(player);
        BackpackMagazineInventory backpacks = new BackpackMagazineInventory(player);
        ItemStack gun = player.getMainHandItem();
        for (int slot = 0; slot < backpacks.getSlots(); slot++) {
            ItemStack preview = TACZMagazinesCompat.peekMagazine(backpacks.getStackInSlot(slot), gun);
            if (preview.isEmpty()) continue;
            if (previousEntry != null && previousEntry.source().equals(backpacks.getSource(slot))) {
                selectedIndex = magazineSlots.size();
            }
            magazineSlots.add(TACZMagazineSelector.add(backpacks.getSource(slot), preview));
            magazineStacks.add(preview);
        }
        if (previousEntry == null && magazineSlots.contains(previousSlot)) {
            selectedIndex = magazineSlots.indexOf(previousSlot);
        }
        open = !magazineSlots.isEmpty();
    }
}
