package com.vomiter.militarybackpack.data;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

import java.util.concurrent.CompletableFuture;

import static com.vomiter.militarybackpack.common.registry.ModItems.AMMO_RELOAD_UPGRADE;
import static com.vomiter.militarybackpack.common.registry.ModItems.CAMOUFLAGES;

public class ModTagProviders {
    public ModTagProviders(GatherDataEvent event) {
        event.createProvider(ItemTags::new);
    }

    private static class ItemTags extends ItemTagsProvider {
        ItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider, MilitaryBackpack.MODID);
        }

        @Override
        protected void addTags(HolderLookup.Provider lookupProvider) {
            for (Camouflage camouflage : Camouflage.values()) {
                tag(CamouflageUtil.getItemTag(camouflage)).add(CAMOUFLAGES.get(camouflage).get());
            }
            tag(ModItems.BACKPACK_UPGRADE_TAG).add(AMMO_RELOAD_UPGRADE.get());
        }
    }
}
