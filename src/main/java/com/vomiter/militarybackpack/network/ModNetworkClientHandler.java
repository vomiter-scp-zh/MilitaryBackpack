package com.vomiter.militarybackpack.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.inventory.ContainerContents;

public class ModNetworkClientHandler {
    static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    static void handleMBPSyncResponse(ModNetwork.MBPSyncResponse packet) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        BackpackStorage storage = BackpackStorage.get();
        ContainerContents current = storage.getOrCreateBackpackContents(packet.uuid());
        // This packet synchronizes only inventory/upgrades; preserve other local contents.
        ContainerContents updated = new ContainerContents(
                packet.inventory(), current.partitioner().copy(),
                packet.upgrades(), current.settings().copy());
        storage.setBackpackContents(packet.uuid(), updated);

        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, handler, identifier, slot) -> {
            IBackpackWrapper wrapper = BackpackWrapper.fromStack(backpack);
            if (wrapper.getContentsUuid().filter(packet.uuid()::equals).isPresent()) {
                wrapper.onContentsUpdated();
            }
            return false;
        });
    }
}
