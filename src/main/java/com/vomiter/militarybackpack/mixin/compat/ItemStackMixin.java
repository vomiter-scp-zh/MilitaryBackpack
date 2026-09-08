package com.vomiter.militarybackpack.mixin.compat;

import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemStack.class)
public class ItemStackMixin implements AmmoInBackpackItem {
    @Unique
    private ITrackedContentsItemHandler militarybackpack$mark = null;

    @Override
    public void militarybackpack$mark(ITrackedContentsItemHandler b) {
        militarybackpack$mark = b;
    }

    @Override
    public ITrackedContentsItemHandler militarybackpack$getMark() {
        return militarybackpack$mark;
    }
}
