package com.vomiter.militarybackpack;

import com.mojang.logging.LogUtils;
import com.vomiter.militarybackpack.client.ClientUpgradeTabs;
import com.vomiter.militarybackpack.common.MilitaryBackpackCommand;
import com.vomiter.militarybackpack.common.registry.ModItems;
import com.vomiter.militarybackpack.common.registry.ModRecipeSerializers;
import com.vomiter.militarybackpack.common.registry.ModTabs;
import com.vomiter.militarybackpack.common.registry.ModUpgradeContainers;
import com.vomiter.militarybackpack.data.ModDataGenerator;
import com.vomiter.militarybackpack.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(MilitaryBackpack.MODID)
public class MilitaryBackpack {

    // Define mod id in a common place for everything to reference
    public static final String MODID = "militarybackpack";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    public static ResourceLocation modLoc(String path){return ResourceLocation.fromNamespaceAndPath(MODID, path);};

    public MilitaryBackpack() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modEventBus.addListener(ModDataGenerator::generateData);
        ModRecipeSerializers.SERIALIZERS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModTabs.TABS.register(modEventBus);
        modEventBus.addListener(ModUpgradeContainers::register);
        modEventBus.addListener(ModNetwork::onCommonSetup);
        MinecraftForge.EVENT_BUS.addListener(MilitaryBackpackCommand::register);

        if (FMLEnvironment.dist.isClient()){
            modEventBus.addListener(ClientUpgradeTabs::onClientSetup);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }
}
