package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.Camouflage;
import com.vomiter.militarybackpack.common.CamouflageUtil;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.Ingredient;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput p_248933_) {
        super(p_248933_);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> output) {
        List.of(
                ModItems.BACKPACK,
                ModItems.COPPER_BACKPACK,
                ModItems.DIAMOND_BACKPACK,
                ModItems.GOLD_BACKPACK,
                ModItems.IRON_BACKPACK,
                ModItems.NETHERITE_BACKPACK
        ).forEach(backpack -> {
            for (Camouflage camouflage : Camouflage.values()) {
                var resultItem = backpack.get().asItem().getDefaultInstance();
                CamouflageUtil.set(resultItem, camouflage);
                CamouflageBackpackRecipeBuilder
                        .camouflageBackpack(
                                camouflage,
                                Ingredient.of(CamouflageUtil.getItemTag(camouflage)),
                                Ingredient.of(backpack.get()),
                                resultItem
                        ).save(output, MilitaryBackpack.modLoc(
                                camouflage.name().toLowerCase(Locale.ROOT)
                                + "/" +
                                backpack.getId().getPath()
                        ));
            }
        });
    }
}
