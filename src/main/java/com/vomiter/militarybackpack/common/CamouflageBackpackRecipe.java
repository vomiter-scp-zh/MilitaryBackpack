package com.vomiter.militarybackpack.common;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.vomiter.militarybackpack.common.Camouflage;
import com.vomiter.militarybackpack.common.CamouflageUtil;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class CamouflageBackpackRecipe extends ShapedRecipe {
    public static final String CAMOUFLAGE_FIELD = "camouflage";
    public static final String CAMOUFLAGE_INGREDIENT_FIELD =
            "camouflage_ingredient";
    public static final String BACKPACK_FIELD = "backpack";
    public static final String RESULT_FIELD = "result";

    private static final int BACKPACK_SLOT = 4;

    private final Camouflage camouflage;
    private final Ingredient camouflageIngredient;
    private final Ingredient backpackIngredient;
    private final ItemStack recipeResult;

    public CamouflageBackpackRecipe(
            ResourceLocation id,
            Camouflage camouflage,
            Ingredient camouflageIngredient,
            Ingredient backpackIngredient,
            ItemStack result
    ) {
        super(
                id,
                "",
                CraftingBookCategory.MISC,
                3,
                3,
                createIngredients(
                        camouflageIngredient,
                        backpackIngredient
                ),
                result
        );

        this.camouflage = camouflage;
        this.camouflageIngredient = camouflageIngredient;
        this.backpackIngredient = backpackIngredient;
        this.recipeResult = result;
    }

    private static NonNullList<Ingredient> createIngredients(
            Ingredient camouflageIngredient,
            Ingredient backpackIngredient
    ) {
        NonNullList<Ingredient> ingredients =
                NonNullList.withSize(9, Ingredient.EMPTY);

        /*
         * " C "
         * "CBC"
         * " C "
         */
        ingredients.set(1, camouflageIngredient);
        ingredients.set(3, camouflageIngredient);
        ingredients.set(4, backpackIngredient);
        ingredients.set(5, camouflageIngredient);
        ingredients.set(7, camouflageIngredient);

        return ingredients;
    }

    @Override
    public boolean matches(
            CraftingContainer container,
            Level level
    ) {
        if (!super.matches(container, level)) {
            return false;
        }

        ItemStack backpackStack = container.getItem(BACKPACK_SLOT);

        return backpackIngredient.test(backpackStack)
                && backpackStack.getItem() instanceof BackpackItem;
    }

    @Override
    public ItemStack assemble(
            CraftingContainer container,
            RegistryAccess registryAccess
    ) {
        ItemStack backpackStack = container.getItem(BACKPACK_SLOT);
        ItemStack output = recipeResult.copy();

        if (backpackStack.hasTag()) {
            output.getOrCreateTag().merge(
                    backpackStack.getTag().copy()
            );
        }

        CamouflageUtil.set(output, camouflage);
        return output;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CAMOUFLAGE_BACKPACK.get();
    }

    public Camouflage getCamouflage() {
        return camouflage;
    }

    public Ingredient getCamouflageIngredient() {
        return camouflageIngredient;
    }

    public Ingredient getBackpackIngredient() {
        return backpackIngredient;
    }

    public ItemStack getRecipeResult() {
        return recipeResult;
    }

    public static class Serializer
            implements RecipeSerializer<CamouflageBackpackRecipe> {

        @Override
        public CamouflageBackpackRecipe fromJson(
                ResourceLocation recipeId,
                JsonObject json
        ) {
            String camouflageName = GsonHelper.getAsString(
                    json,
                    CAMOUFLAGE_FIELD
            );

            Camouflage camouflage;

            try {
                camouflage = Camouflage.valueOf(
                        camouflageName.toUpperCase(Locale.ROOT)
                );
            } catch (IllegalArgumentException exception) {
                throw new JsonParseException(
                        "Unknown camouflage type: " + camouflageName,
                        exception
                );
            }

            Ingredient camouflageIngredient = Ingredient.fromJson(
                    json.get(CAMOUFLAGE_INGREDIENT_FIELD)
            );

            Ingredient backpackIngredient = Ingredient.fromJson(
                    json.get(BACKPACK_FIELD)
            );

            ItemStack result = CraftingHelper.getItemStack(
                    GsonHelper.getAsJsonObject(json, RESULT_FIELD),
                    true
            );

            if (result.isEmpty()) {
                throw new JsonParseException(
                        "Camouflage backpack recipe result cannot be empty"
                );
            }

            return new CamouflageBackpackRecipe(
                    recipeId,
                    camouflage,
                    camouflageIngredient,
                    backpackIngredient,
                    result
            );
        }

        @Override
        public CamouflageBackpackRecipe fromNetwork(
                ResourceLocation recipeId,
                FriendlyByteBuf buffer
        ) {
            Camouflage camouflage =
                    buffer.readEnum(Camouflage.class);

            Ingredient camouflageIngredient =
                    Ingredient.fromNetwork(buffer);

            Ingredient backpackIngredient =
                    Ingredient.fromNetwork(buffer);

            ItemStack result = buffer.readItem();

            return new CamouflageBackpackRecipe(
                    recipeId,
                    camouflage,
                    camouflageIngredient,
                    backpackIngredient,
                    result
            );
        }

        @Override
        public void toNetwork(
                FriendlyByteBuf buffer,
                CamouflageBackpackRecipe recipe
        ) {
            buffer.writeEnum(recipe.camouflage);
            recipe.camouflageIngredient.toNetwork(buffer);
            recipe.backpackIngredient.toNetwork(buffer);
            buffer.writeItem(recipe.recipeResult);
        }
    }
}