package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.Camouflage;
import com.vomiter.militarybackpack.common.CamouflageUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class ModTagProviders {
    DataGenerator generator;
    PackOutput output;
    CompletableFuture<HolderLookup.Provider> lookupProvider;
    ExistingFileHelper helper;
    public ModTagProviders(GatherDataEvent event){
        generator = event.getGenerator();
        output = generator.getPackOutput();
        lookupProvider = event.getLookupProvider();
        helper = event.getExistingFileHelper();

        var blockTags = new BlockTags();
        var itemTags = new ItemTags(blockTags);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), itemTags);

    }


    class BlockTags extends BlockTagsProvider{

        public BlockTags() {
            super(output, lookupProvider, MilitaryBackpack.MODID, helper);
        }

        @Override
        protected void addTags(HolderLookup.@NotNull Provider lookupProvider) {
        }
    }

    class ItemTags extends ItemTagsProvider {
        public ItemTags(BlockTags blockTags) {
            super(output, lookupProvider, blockTags.contentsGetter(), MilitaryBackpack.MODID, helper);
        }
        static TagKey<Item> create(ResourceLocation id){
            return TagKey.create(
                    Registries.ITEM,
                    id
            );
        }

        @Override
        protected void addTags(HolderLookup.@NotNull Provider p_256380_) {
            for (Camouflage camouflage : Camouflage.values()) {
                var camouflageTag = tag(CamouflageUtil.getItemTag(camouflage));
                if(camouflage == Camouflage.SNOW){
                    camouflageTag.add(Items.SNOW);
                } else if(camouflage == Camouflage.JUNGLE){
                    camouflageTag.addTag(net.minecraft.tags.ItemTags.SAPLINGS);
                } else if (camouflage == Camouflage.NETHER) {
                    camouflageTag.add(Items.NETHERRACK);
                } else if (camouflage == Camouflage.SAND) {
                    camouflageTag.addTag(net.minecraft.tags.ItemTags.SAND);
                } else if (camouflage == Camouflage.GRAVEL) {
                    camouflageTag.add(Items.GRAVEL);
                } else if (camouflage == Camouflage.OCEAN){
                    camouflageTag.add(Items.PRISMARINE_SHARD);
                }
            }
        }
    }


}
