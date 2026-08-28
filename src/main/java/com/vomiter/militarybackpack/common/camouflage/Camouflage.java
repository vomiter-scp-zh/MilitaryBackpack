package com.vomiter.militarybackpack.common.camouflage;

import net.minecraft.world.item.ItemStack;

public enum Camouflage {
    JUNGLE,
    SAND,
    GRAVEL,
    SNOW,
    OCEAN,
    NETHER;

    public static Camouflage getCamouflageFromBackpack(ItemStack backpack){
        return CamouflageUtil.get(backpack).orElse(null);
    }
}
