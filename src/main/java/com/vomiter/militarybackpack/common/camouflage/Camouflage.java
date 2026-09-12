package com.vomiter.militarybackpack.common.camouflage;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public enum Camouflage implements StringRepresentable {
    JUNGLE,
    SAND,
    GRAVEL,
    SNOW,
    OCEAN,
    NETHER;

    public static Camouflage getCamouflageFromBackpack(ItemStack backpack){
        return CamouflageUtil.get(backpack).orElse(null);
    }

    public static final Codec<Camouflage> CODEC = StringRepresentable.fromEnum(Camouflage::values);

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

}
