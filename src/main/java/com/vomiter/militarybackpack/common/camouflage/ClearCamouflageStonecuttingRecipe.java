package com.vomiter.militarybackpack.common.camouflage;

import com.google.gson.JsonObject;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClearCamouflageStonecuttingRecipe extends StonecutterRecipe {

    public static Map<UUID, ItemStack> awardsMap = new HashMap<>();

    public interface StonecutterResultSlot{
        boolean militarybackpack$mark();
        void militarybackpack$mark(boolean b);
    }

    public ClearCamouflageStonecuttingRecipe(ResourceLocation recipeId) {
        super(
                recipeId,
                "",
                Ingredient.EMPTY, //dummy for constructor
                ItemStack.EMPTY
        );
    }

    @Override
    public boolean matches(Container container, Level level) {
        if (container.isEmpty()) {
            return false;
        }

        ItemStack stack = container.getItem(0);

        return stack.getItem() instanceof BackpackItem
                && CamouflageUtil.get(stack).isPresent();
    }

    @Override
    public @NotNull ItemStack assemble(
            Container container,
            @NotNull RegistryAccess registryAccess
    ) {
        ItemStack input = container.getItem(0);

        if (!(input.getItem() instanceof BackpackItem)) {
            return ItemStack.EMPTY;
        }

        ItemStack output = input.copy();
        output.setCount(1);

        CamouflageUtil.clear(output);

        return output;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ModItems.BACKPACK.get().getDefaultInstance();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CLEAR_CAMOUFLAGE_STONECUTTING.get();
    }

    public static class Serializer
            implements RecipeSerializer<
                    ClearCamouflageStonecuttingRecipe
                    > {

        @Override
        public ClearCamouflageStonecuttingRecipe fromJson(
                ResourceLocation recipeId,
                JsonObject json
        ) {
            return new ClearCamouflageStonecuttingRecipe(recipeId);
        }

        @Override
        public ClearCamouflageStonecuttingRecipe fromNetwork(
                ResourceLocation recipeId,
                FriendlyByteBuf buffer
        ) {
            return new ClearCamouflageStonecuttingRecipe(recipeId);
        }

        @Override
        public void toNetwork(
                FriendlyByteBuf buffer,
                ClearCamouflageStonecuttingRecipe recipe
        ) {
        }
    }
}