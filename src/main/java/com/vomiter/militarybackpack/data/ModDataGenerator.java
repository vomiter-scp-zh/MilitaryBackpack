package com.vomiter.militarybackpack.data;

import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ModDataGenerator {
    public static void generateData(GatherDataEvent.Server event) {
        addProviders(event);
    }

    public static void generateClientData(GatherDataEvent.Client event) {
        addProviders(event);
    }

    private static void addProviders(GatherDataEvent event) {
        new ModTagProviders(event);
        event.createProvider(ModRecipeProvider.Runner::new);
    }
}
