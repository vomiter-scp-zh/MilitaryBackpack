package com.vomiter.militarybackpack.mixin.compat.jeg;

import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemStack.class)
public class ItemStackMixin implements AmmoInBackpackItem {
    @Unique
    private boolean militarybackpack$mark = false;

    @Override
    public void militarybackpack$mark(boolean b) {
        militarybackpack$mark = b;
    }

    @Override
    public boolean militarybackpack$getMark() {
        return militarybackpack$mark;
    }
}
