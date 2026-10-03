package com.vomiter.militarybackpack.mixin.stonecutter;

import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// In 26.1.2 this is StonecutterMenu's anonymous result Slot, not its input container.
@Mixin(targets = "net.minecraft.world.inventory.StonecutterMenu$2")
public abstract class StonecutterSlotMixin extends Slot {
    protected StonecutterSlotMixin(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Inject(method = "onTake", at = @At("HEAD"))
    private void militarybackpack$take(Player player, ItemStack stack, CallbackInfo ci) {
        if (!player.level().isClientSide()
                && container instanceof ClearCamouflageStonecuttingRecipe.StonecutterResultSlot result) {
            ItemStack extra = result.militarybackpack$getExtraResult();
            // Clear before any inventory callbacks, and before vanilla rebuilds the result.
            result.militarybackpack$setExtraResult(ItemStack.EMPTY);
            if (!extra.isEmpty() && !player.addItem(extra)) {
                player.drop(extra, false);
            }
        }
    }
}
