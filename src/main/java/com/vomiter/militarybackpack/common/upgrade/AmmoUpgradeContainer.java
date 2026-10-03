package com.vomiter.militarybackpack.common.upgrade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogicContainer;
import org.jetbrains.annotations.NotNull;

public class AmmoUpgradeContainer extends UpgradeContainerBase<
        @NotNull AmmoUpgradeWrapper,
        @NotNull AmmoUpgradeContainer
        > {
    public static final UpgradeContainerType<
            @NotNull AmmoUpgradeWrapper,
            @NotNull AmmoUpgradeContainer
            > CONTAINER_TYPE = new UpgradeContainerType<>(
            AmmoUpgradeContainer::new
    );

    private final FilterLogicContainer<@NotNull FilterLogic> filterLogicContainer;

    public AmmoUpgradeContainer(
            Player player,
            int containerId,
            AmmoUpgradeWrapper wrapper,
            UpgradeContainerType<
                    @NotNull AmmoUpgradeWrapper,
                    @NotNull AmmoUpgradeContainer
                    > type
    ) {
        super(player, containerId, wrapper, type);

        filterLogicContainer = new FilterLogicContainer<>(
                supplyFromWrapper(AmmoUpgradeWrapper::getFilterLogic),
                this,
                slots::add
        );
    }

    public FilterLogicContainer<@NotNull FilterLogic> getFilterLogicContainer() {
        return filterLogicContainer;
    }

    @Override
    public void handlePacket(@NotNull CompoundTag data) {
        filterLogicContainer.handlePacket(data);
    }
}
