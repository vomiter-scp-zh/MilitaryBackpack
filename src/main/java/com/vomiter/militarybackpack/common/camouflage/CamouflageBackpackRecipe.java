package com.vomiter.militarybackpack.common.camouflage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.jetbrains.annotations.NotNull;

public class CamouflageBackpackRecipe extends ShapelessRecipe {
    private final Camouflage camouflage;
    private final Ingredient camouflageIngredient;
    private final Ingredient backpackIngredient;
    private final ItemStack recipeResult;

    public CamouflageBackpackRecipe(Camouflage camouflage, Ingredient camouflageIngredient,
            Ingredient backpackIngredient, ItemStack result) {
        super("", CraftingBookCategory.MISC, result, createIngredients(camouflageIngredient, backpackIngredient));
        this.camouflage = camouflage;
        this.camouflageIngredient = camouflageIngredient;
        this.backpackIngredient = backpackIngredient;
        this.recipeResult = result;
    }

    private static NonNullList<Ingredient> createIngredients(Ingredient camouflageIngredient, Ingredient backpackIngredient) {
        NonNullList<Ingredient> ingredients = NonNullList.withSize(2, Ingredient.EMPTY);
        ingredients.set(0, camouflageIngredient);
        ingredients.set(1, backpackIngredient);
        return ingredients;
    }

    private ItemStack findBackpack(CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.getItem() instanceof BackpackItem && backpackIngredient.test(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        return super.matches(input, level) && !findBackpack(input).isEmpty();
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput input, @NotNull HolderLookup.Provider registries) {
        ItemStack backpack = findBackpack(input);
        if (backpack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack output = backpack.copyWithCount(1);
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

    public static final class Serializer implements RecipeSerializer<CamouflageBackpackRecipe> {
        private static final MapCodec<CamouflageBackpackRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Camouflage.CODEC.fieldOf("camouflage").forGetter(CamouflageBackpackRecipe::getCamouflage),
                Ingredient.CODEC_NONEMPTY.fieldOf("camouflage_ingredient").forGetter(CamouflageBackpackRecipe::getCamouflageIngredient),
                Ingredient.CODEC_NONEMPTY.fieldOf("backpack").forGetter(CamouflageBackpackRecipe::getBackpackIngredient),
                ItemStack.CODEC.fieldOf("result").forGetter(CamouflageBackpackRecipe::getRecipeResult)
        ).apply(instance, CamouflageBackpackRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CamouflageBackpackRecipe> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public CamouflageBackpackRecipe decode(RegistryFriendlyByteBuf buffer) {
                return new CamouflageBackpackRecipe(
                        buffer.readEnum(Camouflage.class),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                        ItemStack.STREAM_CODEC.decode(buffer)
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buffer, CamouflageBackpackRecipe recipe) {
                buffer.writeEnum(recipe.camouflage);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.camouflageIngredient);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.backpackIngredient);
                ItemStack.STREAM_CODEC.encode(buffer, recipe.recipeResult);
            }
        };

        @Override
        public MapCodec<CamouflageBackpackRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CamouflageBackpackRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
