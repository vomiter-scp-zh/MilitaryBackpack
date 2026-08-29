package com.vomiter.militarybackpack.mixin.compat.scg;

import com.vomiter.militarybackpack.compat.SCGCompat;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemStack.class)
public class ItemStackSCGMixin implements SCGCompat.AmmoInSCGAmmoBoxItem {
    @Unique
    private boolean militarybackpack$markSCGAmmoBox = false;

    @Override
    public void militarybackpack$markSCGAmmoBox(boolean b) {
        militarybackpack$markSCGAmmoBox = b;
    }

    @Override
    public boolean militarybackpack$getMarkSCGAmmoBox() {
        return militarybackpack$markSCGAmmoBox;
    }
}
