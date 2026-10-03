package com.vomiter.militarybackpack.common.upgrade;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import java.util.List;
import java.util.function.IntSupplier;

public class AmmoUpgradeItem
        extends UpgradeItemBase<AmmoUpgradeWrapper> {

    public static final UpgradeType<AmmoUpgradeWrapper> TYPE =
            new UpgradeType<>(AmmoUpgradeWrapper::new);

    private final IntSupplier filterSlotCount;

    public AmmoUpgradeItem(IUpgradeCountLimitConfig upgradeTypeLimitConfig, Properties properties, IntSupplier filterSlotCount) {
        super(upgradeTypeLimitConfig, properties);

        this.filterSlotCount = filterSlotCount;
    }


    @Override
    public UpgradeType<AmmoUpgradeWrapper> getType() {
        return TYPE;
    }

    @Override
    public List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }

    public int getFilterSlotCount() {
        return filterSlotCount.getAsInt();
    }
}