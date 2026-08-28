package com.vomiter.militarybackpack.mixin.stonecutter;

import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import net.minecraft.world.inventory.ResultContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ResultContainer.class)
public class StonecutterResultMixin implements ClearCamouflageStonecuttingRecipe.StonecutterResultSlot {
    @Unique
    private boolean militarybackpack$mark = false;

    @Override
    public boolean militarybackpack$mark() {
        return militarybackpack$mark;
    }

    @Override
    public void militarybackpack$mark(boolean b) {
        militarybackpack$mark = b;
    }





}
