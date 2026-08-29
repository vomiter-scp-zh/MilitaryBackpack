package com.vomiter.militarybackpack.mixin.compat.scg;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import top.ribs.scguns.common.ReloadTracker;

import java.util.List;

@Mixin(value = ReloadTracker.class, remap = false)
public interface ReloadTrackerAccessor {
    @Invoker("updateAmmoPouchContents")
    void militarybackpack$updateAmmoPouchContents(
            @NotNull ItemStack ammoPouch,
            @NotNull List<ItemStack> contents
    );
}
