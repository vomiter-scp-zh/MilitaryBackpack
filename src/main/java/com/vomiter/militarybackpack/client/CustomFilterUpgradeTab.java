package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeContainer;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogicControl;

public class CustomFilterUpgradeTab extends UpgradeSettingsTab<AmmoUpgradeContainer> {

    private final FilterLogicControl.Basic filterLogicControl;

    public CustomFilterUpgradeTab(
            AmmoUpgradeContainer upgradeContainer,
            Position position,
            StorageScreenBase<?> screen,
            int slotsPerRow
    ) {
        super(
                upgradeContainer,
                position,
                screen,
                Component.translatable(
                        "gui.militarybackpack.upgrade.custom_filter"
                ),
                Component.translatable(
                        "gui.militarybackpack.upgrade.custom_filter.tooltip"
                )
        );

        filterLogicControl = addHideableChild(
                new FilterLogicControl.Basic(
                        screen,
                        new Position(x + 3, y + 24),
                        getContainer().getFilterLogicContainer(),
                        slotsPerRow
                )
        );
    }

    @Override
    protected void moveSlotsToTab() {
        filterLogicControl.moveSlotsToView();
    }
}