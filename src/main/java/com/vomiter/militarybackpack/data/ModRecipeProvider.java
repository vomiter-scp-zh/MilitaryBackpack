package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import com.vomiter.militarybackpack.common.registry.ModDataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static com.vomiter.militarybackpack.common.registry.ModItems.AMMO_RELOAD_UPGRADE;
import static com.vomiter.militarybackpack.common.registry.ModItems.CAMOUFLAGES;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    private void makeCamouflage(
            Ingredient item1,
            Ingredient item2,
            Ingredient item3,
            Camouflage camouflage,
            RecipeOutput output
    ){
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, CAMOUFLAGES.get(camouflage).get())
                .pattern(" a ")
                .pattern("blc")
                .pattern(" s ")
                .define('a', item1)
                .define('b', item2)
                .define('c', item3)
                .define('l', Tags.Items.LEATHERS)
                .define('s', Items.SLIME_BALL)
                .unlockedBy("air", has(Items.AIR))
                .save(output, ResourceKey.create(Registries.RECIPE,
                        MilitaryBackpack.modLoc("make_camouflage_" + camouflage.getSerializedName())));
    }

    @Override
    protected void buildRecipes() {

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, AMMO_RELOAD_UPGRADE.get())
                .pattern(" F ")
                .pattern("IRI")
                .pattern("GGG")
                .define('F', Items.FIRE_CHARGE)
                .define('I', Items.IRON_INGOT)
                .define('R', ModItems.ADVANCED_REFILL_UPGRADE.get())
                .define('G', Items.GUNPOWDER)
                .unlockedBy("air", has(Items.AIR))
                .save(output);

        makeCamouflage(
                Ingredient.of(Items.GREEN_DYE),
                Ingredient.of(items.getOrThrow(ItemTags.SAPLINGS)),
                Ingredient.of(items.getOrThrow(ItemTags.DIRT)),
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
                var resultItem = new ItemStackTemplate(backpack.get(),
                        DataComponentPatch.builder()
                                .set(ModDataComponents.CAMOUFLAGE.get(), camouflage.name())
                                .build());
                CamouflageBackpackRecipeBuilder
                        .camouflageBackpack(
                                camouflage,
                                Ingredient.of(items.getOrThrow(CamouflageUtil.getItemTag(camouflage))),
                                Ingredient.of(backpack.get()),
                                resultItem
                        ).save(output, ResourceKey.create(Registries.RECIPE, MilitaryBackpack.modLoc(
                                camouflage.name().toLowerCase(Locale.ROOT)
                                + "/" +
                                backpack.getId().getPath()
                        )));
            }
        });
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Military Backpack Recipes";
        }
    }
}
