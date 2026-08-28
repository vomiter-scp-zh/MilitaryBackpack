package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeContainer;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

public final class ClientUpgradeTabs {
    private static final int FILTER_SLOTS_PER_ROW = 4;

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                UpgradeGuiManager.registerTab(
                        AmmoUpgradeContainer.CONTAINER_TYPE,
                        (
                                AmmoUpgradeContainer container,
                                Position position,
                                StorageScreenBase<?> screen
                        ) -> new CustomFilterUpgradeTab(
                                container,
                                position,
                                screen,
                                FILTER_SLOTS_PER_ROW
                        )
                )
        );
    }
}