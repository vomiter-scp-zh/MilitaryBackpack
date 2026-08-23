package com.vomiter.militarybackpack.data;

import com.google.gson.JsonObject;
import com.vomiter.militarybackpack.common.Camouflage;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class CamouflageBackpackRecipeBuilder
        implements RecipeBuilder {

    private final Camouflage camouflage;
    private final Ingredient camouflageIngredient;
    private final Ingredient backpackIngredient;
    private final ItemStack result;

    private CamouflageBackpackRecipeBuilder(
            Camouflage camouflage,
            Ingredient camouflageIngredient,
            Ingredient backpackIngredient,
            ItemStack result
    ) {
        this.camouflage = camouflage;
        this.camouflageIngredient = camouflageIngredient;
        this.backpackIngredient = backpackIngredient;
        this.result = result.copy();
    }

    public static CamouflageBackpackRecipeBuilder camouflageBackpack(
            Camouflage camouflage,
            Ingredient camouflageIngredient,
            Ingredient backpackIngredient,
            ItemStack result
    ) {
        return new CamouflageBackpackRecipeBuilder(
                camouflage,
                camouflageIngredient,
                backpackIngredient,
                result
        );
    }

    @Override
    public CamouflageBackpackRecipeBuilder unlockedBy(
            String criterionName,
            CriterionTriggerInstance criterion
    ) {
        return this;
    }

    @Override
    public CamouflageBackpackRecipeBuilder group(
            @Nullable String group
    ) {
        return this;
    }

    @Override
    public Item getResult() {
        return result.getItem();
    }

    @Override
    public void save(
            @NotNull Consumer<FinishedRecipe> consumer,
            @NotNull ResourceLocation recipeId
    ) {
        consumer.accept(new Result(
                recipeId,
                camouflage,
                camouflageIngredient,
                backpackIngredient,
                result
        ));
    }

    private record Result(
            ResourceLocation id,
            Camouflage camouflage,
            Ingredient camouflageIngredient,
            Ingredient backpackIngredient,
            ItemStack result
    ) implements FinishedRecipe {

        @Override
        public void serializeRecipeData(JsonObject json) {
            json.addProperty(
                    "camouflage",
                    camouflage.name().toLowerCase()
            );

            json.add(
                    "camouflage_ingredient",
                    camouflageIngredient.toJson()
            );

            json.add(
                    "backpack",
                    backpackIngredient.toJson()
            );

            JsonObject resultJson = new JsonObject();

            resultJson.addProperty(
                    "item",
                    BuiltInRegistries.ITEM
                            .getKey(result.getItem())
                            .toString()
            );

            if (result.getCount() != 1) {
                resultJson.addProperty(
                        "count",
                        result.getCount()
                );
            }

            if (result.hasTag()) {
                resultJson.addProperty(
                        "nbt",
                        result.getTag().toString()
                );
            }

            json.add("result", resultJson);
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return ModRecipeSerializers.CAMOUFLAGE_BACKPACK.get();
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return null;
        }
    }
}