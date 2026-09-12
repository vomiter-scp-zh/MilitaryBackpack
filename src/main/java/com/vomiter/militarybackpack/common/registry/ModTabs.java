package com.vomiter.militarybackpack.common.registry;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.util.ItemBase;

import java.util.Objects;

public class ModTabs {
    public static DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(),
            MilitaryBackpack.MODID
    );

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> MOD_TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .icon(() -> {
                var backpack = ModItems.BACKPACK.get().getDefaultInstance();
                CamouflageUtil.set(backpack, Camouflage.JUNGLE);
                return backpack;
            })
            .title(Component.translatable("itemGroup.militarybackpack"))
            .displayItems((featureFlags, output) -> {
                for (Camouflage camouflage : Camouflage.values()) {
                    var backpack = ModItems.BACKPACK.get().getDefaultInstance();
                    CamouflageUtil.set(backpack, camouflage);
                    output.accept(backpack);
                }
                com.vomiter.militarybackpack.common.registry.ModItems
                        .ITEMS.getEntries().forEach(item -> output.accept(item.get()));
            })
            .build());
}
