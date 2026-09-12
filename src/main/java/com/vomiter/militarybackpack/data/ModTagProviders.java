package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import com.vomiter.militarybackpack.common.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.data.ItemTagProvider;
import org.jetbrains.annotations.NotNull;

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


    class BlockTags extends BlockTagsProvider {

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
                camouflageTag.add(ModItems.CAMOUFLAGES.get(camouflage).get());
            }
            tag(net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems.BACKPACK_UPGRADE_TAG)
                    .add(ModItems.AMMO_RELOAD_UPGRADE.get());
        }
    }


}
