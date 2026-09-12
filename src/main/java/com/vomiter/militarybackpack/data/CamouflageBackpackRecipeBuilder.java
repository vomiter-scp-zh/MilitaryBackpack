package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageBackpackRecipe;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;

public class CamouflageBackpackRecipeBuilder implements RecipeBuilder {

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
    public CamouflageBackpackRecipeBuilder unlockedBy(String s, Criterion<?> criterion) {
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
    public void save(RecipeOutput recipeOutput, ResourceLocation resourceLocation) {
        recipeOutput.accept(
                resourceLocation,
                new CamouflageBackpackRecipe(camouflage, camouflageIngredient, backpackIngredient, result),
                null
        );
    }
}