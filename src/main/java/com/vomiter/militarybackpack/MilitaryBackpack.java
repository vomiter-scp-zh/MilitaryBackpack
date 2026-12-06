package com.vomiter.militarybackpack;

import com.mojang.logging.LogUtils;
import com.vomiter.militarybackpack.client.ClientUpgradeTabs;
import com.vomiter.militarybackpack.common.MilitaryBackpackCommand;
import com.vomiter.militarybackpack.common.registry.*;
import com.vomiter.militarybackpack.data.ModDataGenerator;
import com.vomiter.militarybackpack.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(MilitaryBackpack.MODID)
public class MilitaryBackpack {

    // Define mod id in a common place for everything to reference
    public static final String MODID = "militarybackpack";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    public static ResourceLocation modLoc(String path){return ResourceLocation.fromNamespaceAndPath(MODID, path);};

    public MilitaryBackpack(ModContainer mod, IEventBus modEventBus) {
        modEventBus.addListener(this::commonSetup);
        mod.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        mod.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modEventBus.addListener(ModDataGenerator::generateData);
        ModRecipeSerializers.SERIALIZERS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModTabs.TABS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        modEventBus.addListener(ModUpgradeContainers::register);
        modEventBus.addListener(ModNetwork::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(MilitaryBackpackCommand::register);

        if (FMLEnvironment.dist.isClient()){
            modEventBus.addListener(ClientUpgradeTabs::onClientSetup);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }
}
