package com.vomiter.militarybackpack.common.registry;

import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeContainer;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

public final class ModUpgradeContainers {

    public static void register(RegisterEvent event) {
        if (!event.getRegistryKey().equals(ForgeRegistries.Keys.MENU_TYPES)) {
            return;
        }

        assert ModItems.AMMO_RELOAD_UPGRADE.getId() != null;
        UpgradeContainerRegistry.register(
                ModItems.AMMO_RELOAD_UPGRADE.getId(),
                AmmoUpgradeContainer.CONTAINER_TYPE
        );
    }
}