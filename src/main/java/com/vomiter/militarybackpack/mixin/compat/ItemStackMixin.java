package com.vomiter.militarybackpack.mixin.compat;

import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemResourceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemStack.class)
public class ItemStackMixin implements AmmoInBackpackItem {
    @Unique
    private ITrackedContentsItemResourceHandler militarybackpack$mark = null;

    @Override
    public void militarybackpack$mark(ITrackedContentsItemResourceHandler b) {
        militarybackpack$mark = b;
    }

    @Override
    public ITrackedContentsItemResourceHandler militarybackpack$getMark() {
        return militarybackpack$mark;
    }
}
