package com.vomiter.militarybackpack.common.registry;

import com.mojang.serialization.Codec;
import com.vomiter.militarybackpack.MilitaryBackpack;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public final class ModDataComponents {
    public static final DeferredRegister<@NotNull DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, MilitaryBackpack.MODID);

    public static final DeferredHolder<@NotNull DataComponentType<?>, @NotNull DataComponentType<String>> CAMOUFLAGE =
            DATA_COMPONENTS.register("camouflage", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build());

    private ModDataComponents() {
    }
}
