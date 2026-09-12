package com.vomiter.militarybackpack.mixin.stonecutter;

import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Slot.class)
public abstract class StonecutterSlotMixin {
    @Shadow
    @Final
    public Container container;

    @Inject(method = "onTake", at = @At("HEAD"))
    private void militarybackpack$take(Player player, ItemStack p_150646_, CallbackInfo ci){
        if(this.container instanceof ClearCamouflageStonecuttingRecipe.StonecutterResultSlot resultSlot){
            ItemStack extraResult = resultSlot.militarybackpack$getExtraResult();
            if (!player.level().isClientSide() && !extraResult.isEmpty()) {
                if (!player.addItem(extraResult)) {
                    player.drop(extraResult, false);
                }
                resultSlot.militarybackpack$setExtraResult(ItemStack.EMPTY);
            }
        }
    }
}
