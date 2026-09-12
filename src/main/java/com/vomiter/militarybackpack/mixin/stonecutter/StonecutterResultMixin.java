package com.vomiter.militarybackpack.mixin.stonecutter;

import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ResultContainer.class)
public class StonecutterResultMixin implements ClearCamouflageStonecuttingRecipe.StonecutterResultSlot {
    @Unique
    private ItemStack militarybackpack$extraResult = ItemStack.EMPTY;

    @Override
    public ItemStack militarybackpack$getExtraResult() {
        return militarybackpack$extraResult;
    }

    @Override
    public void militarybackpack$setExtraResult(ItemStack stack) {
        militarybackpack$extraResult = stack;
    }





}
