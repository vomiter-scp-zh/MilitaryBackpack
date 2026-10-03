package com.vomiter.militarybackpack.common.camouflage;

import com.mojang.serialization.MapCodec;
import com.vomiter.militarybackpack.common.registry.ModDataComponents;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

import java.util.Arrays;

public class ClearCamouflageStonecuttingRecipe extends StonecutterRecipe {
    public interface StonecutterResultSlot {
        ItemStack militarybackpack$getExtraResult();
        void militarybackpack$setExtraResult(ItemStack stack);
    }

    public ClearCamouflageStonecuttingRecipe() {
        super(new Recipe.CommonInfo(true), camouflageBackpacks(),
                new ItemStackTemplate(ModItems.BACKPACK.get()));
    }

    private static Ingredient camouflageBackpacks() {
        Item[] backpacks = BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof BackpackItem).toArray(Item[]::new);
        // StonecutterMenu uses this ingredient on both server and client, not matches().
        // Non-strict component matching preserves inventory, upgrades, dyes and all other data.
        return CompoundIngredient.of(Arrays.stream(Camouflage.values())
                .map(camouflage -> DataComponentIngredient.of(false,
                        ModDataComponents.CAMOUFLAGE.get(), camouflage.name(), backpacks))
                .toArray(Ingredient[]::new));
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return input.item().getItem() instanceof BackpackItem
                && CamouflageUtil.get(input.item()).isPresent();
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        ItemStack source = input.item();
        if (!(source.getItem() instanceof BackpackItem) || CamouflageUtil.get(source).isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack output = source.copyWithCount(1);
        CamouflageUtil.clear(output);
        return output;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<StonecutterRecipe> getSerializer() {
        return (RecipeSerializer<StonecutterRecipe>) (RecipeSerializer<?>)
                ModRecipeSerializers.CLEAR_CAMOUFLAGE_STONECUTTING.get();
    }

    public static final class Serializer {
        // Keep the existing parameter-free recipe JSON format.
        public static final MapCodec<ClearCamouflageStonecuttingRecipe> CODEC =
                MapCodec.unit(ClearCamouflageStonecuttingRecipe::new);
        public static final StreamCodec<RegistryFriendlyByteBuf, ClearCamouflageStonecuttingRecipe> STREAM_CODEC =
                new StreamCodec<>() {
                    @Override
                    public ClearCamouflageStonecuttingRecipe decode(RegistryFriendlyByteBuf buffer) {
                        return new ClearCamouflageStonecuttingRecipe();
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf buffer, ClearCamouflageStonecuttingRecipe recipe) {
                    }
                };

        private Serializer() {
        }
    }
}
