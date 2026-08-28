package com.vomiter.militarybackpack.common.registry;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.CamouflageBackpackRecipe;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(
                    ForgeRegistries.RECIPE_SERIALIZERS,
                    MilitaryBackpack.MODID
            );

    public static final RegistryObject<
            RecipeSerializer<CamouflageBackpackRecipe>
            > CAMOUFLAGE_BACKPACK =
            SERIALIZERS.register(
                    "camouflage_backpack",
                    CamouflageBackpackRecipe.Serializer::new
            );

    public static final RegistryObject<
            RecipeSerializer<ClearCamouflageStonecuttingRecipe>
            > CLEAR_CAMOUFLAGE_STONECUTTING =
            SERIALIZERS.register(
                    "clear_camouflage_stonecutting",
                    ClearCamouflageStonecuttingRecipe.Serializer::new
            );
}