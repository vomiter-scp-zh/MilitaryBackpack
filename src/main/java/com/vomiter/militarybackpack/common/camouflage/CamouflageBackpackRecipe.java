package com.vomiter.militarybackpack.common.camouflage;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class CamouflageBackpackRecipe extends ShapelessRecipe {
    public static final String CAMOUFLAGE_FIELD = "camouflage";
    public static final String CAMOUFLAGE_INGREDIENT_FIELD = "camouflage_ingredient";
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
                result,
                createIngredients(
                        camouflageIngredient,
                        backpackIngredient
                )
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
                NonNullList.withSize(2, Ingredient.EMPTY);

        ingredients.set(0, camouflageIngredient);
        ingredients.set(1, backpackIngredient);
        return ingredients;
    }

    private ItemStack findBackpack(CraftingContainer container) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);

            if (stack.getItem() instanceof BackpackItem
                    && backpackIngredient.test(stack)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(
            @NotNull CraftingContainer container,
            @NotNull Level level
    ) {
        return super.matches(container, level)
                && !findBackpack(container).isEmpty();
    }

    @Override
    public @NotNull ItemStack assemble(
            CraftingContainer container,
            @NotNull RegistryAccess registryAccess
    ) {
        ItemStack backpackStack = findBackpack(container);

        if (backpackStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack output = backpackStack.copy();
        output.setCount(1);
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
        public @NotNull CamouflageBackpackRecipe fromJson(
                @NotNull ResourceLocation recipeId,
                @NotNull JsonObject json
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
                @NotNull ResourceLocation recipeId,
                FriendlyByteBuf buffer
        ) {
            Camouflage camouflage = buffer.readEnum(Camouflage.class);
            Ingredient camouflageIngredient = Ingredient.fromNetwork(buffer);
            Ingredient backpackIngredient = Ingredient.fromNetwork(buffer);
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