package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput p_248933_, CompletableFuture<HolderLookup.Provider> registries) {
        super(p_248933_, registries);
    }

    void makeCamouflage(
            Ingredient item1,
            Ingredient item2,
            Ingredient item3,
            Camouflage camouflage,
            RecipeOutput output
    ){
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, com.vomiter.militarybackpack.common.registry.ModItems.CAMOUFLAGES.get(camouflage).get())
                .pattern(" a ")
                .pattern("blc")
                .pattern(" s ")
                .define('a', item1)
                .define('b', item2)
                .define('c', item3)
                .define('l', Tags.Items.LEATHERS)
                .define('s', Items.SLIME_BALL)
                .unlockedBy("air", has(Items.AIR))
                .save(output, MilitaryBackpack.modLoc("make_camouflage_" + camouflage.name().toLowerCase(Locale.ROOT)));
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput output) {

        assert com.vomiter.militarybackpack.common.registry.ModItems.AMMO_RELOAD_UPGRADE.getId() != null;
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC ,com.vomiter.militarybackpack.common.registry.ModItems.AMMO_RELOAD_UPGRADE.get())
                .pattern(" F ")
                .pattern("IRI")
                .pattern("GGG")
                .define('F', Items.FIRE_CHARGE)
                .define('I', Items.IRON_INGOT)
                .define('R', ModItems.ADVANCED_REFILL_UPGRADE.get())
                .define('G', Items.GUNPOWDER)
                .unlockedBy("air", has(Items.AIR))
                .save(output, com.vomiter.militarybackpack.common.registry.ModItems.AMMO_RELOAD_UPGRADE.getId());

        makeCamouflage(
                Ingredient.of(Items.GREEN_DYE),
                Ingredient.of(ItemTags.SAPLINGS),
                Ingredient.of(ItemTags.DIRT),
                Camouflage.JUNGLE,
                output
        );

        makeCamouflage(
                Ingredient.of(Items.GRAY_DYE),
                Ingredient.of(Items.GRAVEL),
                Ingredient.of(Items.FLINT),
                Camouflage.GRAVEL,
                output
        );

        makeCamouflage(
                Ingredient.of(Items.WHITE_DYE),
                Ingredient.of(Items.SNOWBALL),
                Ingredient.of(Items.LIGHT_BLUE_DYE),
                Camouflage.SNOW,
                output
        );

        makeCamouflage(
                Ingredient.of(Items.YELLOW_DYE),
                Ingredient.of(Items.SAND),
                Ingredient.of(Items.SAND),
                Camouflage.SAND,
                output
        );

        makeCamouflage(
                Ingredient.of(Items.RED_DYE),
                Ingredient.of(Items.NETHERRACK),
                Ingredient.of(Items.MAGMA_CREAM),
                Camouflage.NETHER,
                output
        );

        makeCamouflage(
                Ingredient.of(Items.BLUE_DYE),
                Ingredient.of(Items.KELP),
                Ingredient.of(Items.SEAGRASS),
                Camouflage.OCEAN,
                output
        );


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
