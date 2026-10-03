package com.vomiter.militarybackpack.common.registry;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.CamouflageBackpackRecipe;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(
                    BuiltInRegistries.RECIPE_SERIALIZER,
                    MilitaryBackpack.MODID
            );

    public static final Supplier<
            RecipeSerializer<CamouflageBackpackRecipe>
            > CAMOUFLAGE_BACKPACK =
            SERIALIZERS.register(
                    "camouflage_backpack",
                    () -> new RecipeSerializer<>(CamouflageBackpackRecipe.Serializer.CODEC,
                            CamouflageBackpackRecipe.Serializer.STREAM_CODEC)
            );

    public static final Supplier<
            RecipeSerializer<ClearCamouflageStonecuttingRecipe>
            > CLEAR_CAMOUFLAGE_STONECUTTING =
            SERIALIZERS.register(
                    "clear_camouflage_stonecutting",
                    () -> new RecipeSerializer<>(ClearCamouflageStonecuttingRecipe.Serializer.CODEC,
                            ClearCamouflageStonecuttingRecipe.Serializer.STREAM_CODEC)
            );
}
