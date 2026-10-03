package com.vomiter.militarybackpack.common.camouflage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CamouflageBackpackRecipe extends ShapelessRecipe {
    private final Camouflage camouflage;
    private final Ingredient camouflageIngredient;
    private final Ingredient backpackIngredient;
    private final ItemStackTemplate recipeResult;

    public CamouflageBackpackRecipe(Camouflage camouflage, Ingredient camouflageIngredient,
            Ingredient backpackIngredient, ItemStackTemplate result) {
        super(new Recipe.CommonInfo(true),
                new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                result, List.of(camouflageIngredient, backpackIngredient));
        this.camouflage = camouflage;
        this.camouflageIngredient = camouflageIngredient;
        this.backpackIngredient = backpackIngredient;
        this.recipeResult = result;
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
    public @NotNull ItemStack assemble(CraftingInput input) {
        ItemStack backpack = findBackpack(input);
        if (backpack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack output = backpack.copyWithCount(1);
        CamouflageUtil.set(output, camouflage);
        return output;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        // ShapelessRecipe fixes the generic return type; the registered codec decodes this subclass.
        return (RecipeSerializer<ShapelessRecipe>) (RecipeSerializer<?>)
                ModRecipeSerializers.CAMOUFLAGE_BACKPACK.get();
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

    public ItemStackTemplate getRecipeResult() {
        return recipeResult;
    }

    public static final class Serializer {
        public static final MapCodec<CamouflageBackpackRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Camouflage.CODEC.fieldOf("camouflage").forGetter(CamouflageBackpackRecipe::getCamouflage),
                Ingredient.CODEC.fieldOf("camouflage_ingredient").forGetter(CamouflageBackpackRecipe::getCamouflageIngredient),
                Ingredient.CODEC.fieldOf("backpack").forGetter(CamouflageBackpackRecipe::getBackpackIngredient),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(CamouflageBackpackRecipe::getRecipeResult)
        ).apply(instance, CamouflageBackpackRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, CamouflageBackpackRecipe> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public CamouflageBackpackRecipe decode(RegistryFriendlyByteBuf buffer) {
                return new CamouflageBackpackRecipe(
                        buffer.readEnum(Camouflage.class),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                        ItemStackTemplate.STREAM_CODEC.decode(buffer)
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buffer, CamouflageBackpackRecipe recipe) {
                buffer.writeEnum(recipe.camouflage);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.camouflageIngredient);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.backpackIngredient);
                ItemStackTemplate.STREAM_CODEC.encode(buffer, recipe.recipeResult);
            }
        };

        private Serializer() {
        }
    }
}
