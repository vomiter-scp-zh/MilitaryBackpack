package com.vomiter.militarybackpack.common.upgrade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogicContainer;

public class AmmoUpgradeContainer extends UpgradeContainerBase<
        AmmoUpgradeWrapper,
        AmmoUpgradeContainer
        > {
    public static final UpgradeContainerType<
            AmmoUpgradeWrapper,
            AmmoUpgradeContainer
            > CONTAINER_TYPE = new UpgradeContainerType<>(
            AmmoUpgradeContainer::new
    );

    private final FilterLogicContainer<FilterLogic> filterLogicContainer;

    public AmmoUpgradeContainer(
            Player player,
            int containerId,
            AmmoUpgradeWrapper wrapper,
            UpgradeContainerType<
                    AmmoUpgradeWrapper,
                    AmmoUpgradeContainer
                    > type
    ) {
        super(player, containerId, wrapper, type);

        filterLogicContainer = new FilterLogicContainer<>(
                supplyFromWrapper(AmmoUpgradeWrapper::getFilterLogic),
                this,
                slots::add
        );
    }

    public FilterLogicContainer<FilterLogic> getFilterLogicContainer() {
        return filterLogicContainer;
    }

    @Override
    public void handlePacket(CompoundTag data) {
        filterLogicContainer.handlePacket(data);
    }
}
