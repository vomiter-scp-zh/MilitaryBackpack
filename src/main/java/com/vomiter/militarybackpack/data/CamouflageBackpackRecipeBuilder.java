package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageBackpackRecipe;
import net.minecraft.advancements.Criterion;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.Nullable;

public class CamouflageBackpackRecipeBuilder implements RecipeBuilder {
    private final Camouflage camouflage;
    private final Ingredient camouflageIngredient;
    private final Ingredient backpackIngredient;
    private final ItemStackTemplate result;

    private CamouflageBackpackRecipeBuilder(Camouflage camouflage,
            Ingredient camouflageIngredient, Ingredient backpackIngredient, ItemStack result) {
        this.camouflage = camouflage;
        this.camouflageIngredient = camouflageIngredient;
        this.backpackIngredient = backpackIngredient;
        this.result = ItemStackTemplate.fromNonEmptyStack(result);
    }

    public static CamouflageBackpackRecipeBuilder camouflageBackpack(Camouflage camouflage,
            Ingredient camouflageIngredient, Ingredient backpackIngredient, ItemStack result) {
        return new CamouflageBackpackRecipeBuilder(
                camouflage, camouflageIngredient, backpackIngredient, result);
    }

    @Override
    public CamouflageBackpackRecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        return this;
    }

    @Override
    public CamouflageBackpackRecipeBuilder group(@Nullable String group) {
        return this;
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(result);
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        output.accept(id, new CamouflageBackpackRecipe(
                camouflage, camouflageIngredient, backpackIngredient, result), null);
    }
}
