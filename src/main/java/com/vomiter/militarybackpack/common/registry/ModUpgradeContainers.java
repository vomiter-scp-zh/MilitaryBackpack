package com.vomiter.militarybackpack.common.registry;

import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeContainer;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

public final class ModUpgradeContainers {

    public static void register(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.MENU)) {
            return;
        }

        UpgradeContainerRegistry.register(
                ModItems.AMMO_RELOAD_UPGRADE.getId(),
                AmmoUpgradeContainer.CONTAINER_TYPE
        );
    }
}