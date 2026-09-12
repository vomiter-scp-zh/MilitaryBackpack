package com.vomiter.militarybackpack.common.camouflage;

import com.mojang.serialization.MapCodec;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import org.jetbrains.annotations.NotNull;

public class ClearCamouflageStonecuttingRecipe extends StonecutterRecipe {
    public interface StonecutterResultSlot {
        ItemStack militarybackpack$getExtraResult();

        void militarybackpack$setExtraResult(ItemStack stack);
    }

    public ClearCamouflageStonecuttingRecipe() {
        super("", Ingredient.EMPTY, ItemStack.EMPTY);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        ItemStack stack = input.getItem(0);
        return stack.getItem() instanceof BackpackItem && CamouflageUtil.get(stack).isPresent();
    }

    @Override
    public @NotNull ItemStack assemble(SingleRecipeInput input, @NotNull HolderLookup.Provider registries) {
        ItemStack source = input.getItem(0);
        if (!(source.getItem() instanceof BackpackItem)) {
            return ItemStack.EMPTY;
        }
        ItemStack output = source.copyWithCount(1);
        CamouflageUtil.clear(output);
        return output;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ModItems.BACKPACK.get().getDefaultInstance();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CLEAR_CAMOUFLAGE_STONECUTTING.get();
    }

    public static final class Serializer implements RecipeSerializer<ClearCamouflageStonecuttingRecipe> {
        private static final MapCodec<ClearCamouflageStonecuttingRecipe> CODEC =
                MapCodec.unit(ClearCamouflageStonecuttingRecipe::new);
        private static final StreamCodec<RegistryFriendlyByteBuf, ClearCamouflageStonecuttingRecipe> STREAM_CODEC =
                new StreamCodec<>() {
                    @Override
                    public ClearCamouflageStonecuttingRecipe decode(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
                        return new ClearCamouflageStonecuttingRecipe();
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf o, ClearCamouflageStonecuttingRecipe clearCamouflageStonecuttingRecipe) {

                    }
                };

        @Override
        public MapCodec<ClearCamouflageStonecuttingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ClearCamouflageStonecuttingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
