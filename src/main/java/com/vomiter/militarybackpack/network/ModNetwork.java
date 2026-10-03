package com.vomiter.militarybackpack.network;

import com.vomiter.militarybackpack.MilitaryBackpack;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.inventory.ContainerContents;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class ModNetwork {
    private static final String PROTOCOL = "1";

    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        // PayloadRegistrar runs handlers on the main thread by default.
        PayloadRegistrar registrar = event.registrar(PROTOCOL);
        registrar.playToServer(MBPSyncRequest.TYPE, MBPSyncRequest.STREAM_CODEC, MBPSyncRequest::handle);
        registrar.playToClient(MBPSyncResponse.TYPE, MBPSyncResponse.STREAM_CODEC, MBPSyncResponse::handle);
        registrar.playToServer(MenuMagazineTransferPacket.TYPE,
                MenuMagazineTransferPacket.STREAM_CODEC, MenuMagazineTransferPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ModNetworkClientHandler.sendToServer(payload);
    }

    public static void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public record MBPSyncResponse(UUID uuid, ContainerContents.InventoryData inventory,
            ContainerContents.UpgradeData upgrades) implements CustomPacketPayload {
        public static final Type<@NotNull MBPSyncResponse> TYPE =
                new Type<>(MilitaryBackpack.modLoc("mbp_sync_response"));
        public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull MBPSyncResponse> STREAM_CODEC =
                StreamCodec.composite(
                        UUIDUtil.STREAM_CODEC, MBPSyncResponse::uuid,
                        ContainerContents.InventoryData.STREAM_CODEC, MBPSyncResponse::inventory,
                        ContainerContents.UpgradeData.STREAM_CODEC, MBPSyncResponse::upgrades,
                        MBPSyncResponse::new);

        public static void encode(MBPSyncResponse packet, RegistryFriendlyByteBuf buffer) {
            STREAM_CODEC.encode(buffer, packet);
        }

        public static MBPSyncResponse decode(RegistryFriendlyByteBuf buffer) {
            return STREAM_CODEC.decode(buffer);
        }

        public static void handle(MBPSyncResponse packet, IPayloadContext context) {
            ModNetworkClientHandler.handleMBPSyncResponse(packet);
        }

        @Override
        public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record MBPSyncRequest(UUID uuid) implements CustomPacketPayload {
        public static final Type<@NotNull MBPSyncRequest> TYPE =
                new Type<>(MilitaryBackpack.modLoc("mbp_sync_request"));
        public static final StreamCodec<@NotNull FriendlyByteBuf, @NotNull MBPSyncRequest> STREAM_CODEC =
                StreamCodec.composite(UUIDUtil.STREAM_CODEC, MBPSyncRequest::uuid, MBPSyncRequest::new);

        public static void encode(MBPSyncRequest packet, FriendlyByteBuf buffer) {
            STREAM_CODEC.encode(buffer, packet);
        }

        public static MBPSyncRequest decode(FriendlyByteBuf buffer) {
            return STREAM_CODEC.decode(buffer);
        }

        public static void handle(MBPSyncRequest packet, IPayloadContext context) {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, handler, identifier, slot) -> {
                IBackpackWrapper wrapper = BackpackWrapper.fromStack(backpack);
                if (wrapper.getContentsUuid().filter(packet.uuid()::equals).isEmpty()) {
                    return false;
                }
                // Only read/create storage after confirming the player holds this UUID.
                ContainerContents source = BackpackStorage.get().getOrCreateBackpackContents(packet.uuid());
                sendToClient(player, new MBPSyncResponse(
                        packet.uuid(), source.inventory().copy(), source.upgrades().copy()));
                return true;
            });
        }

        @Override
        public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record MenuMagazineTransferPacket(int containerId, int slot, boolean unload)
            implements CustomPacketPayload {
        public static final Type<@NotNull MenuMagazineTransferPacket> TYPE =
                new Type<>(MilitaryBackpack.modLoc("menu_magazine_transfer"));
        public static final StreamCodec<@NotNull FriendlyByteBuf, @NotNull MenuMagazineTransferPacket> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, MenuMagazineTransferPacket::containerId,
                        ByteBufCodecs.VAR_INT, MenuMagazineTransferPacket::slot,
                        ByteBufCodecs.BOOL, MenuMagazineTransferPacket::unload,
                        MenuMagazineTransferPacket::new);

        public static void encode(MenuMagazineTransferPacket packet, FriendlyByteBuf buffer) {
            STREAM_CODEC.encode(buffer, packet);
        }

        public static MenuMagazineTransferPacket decode(FriendlyByteBuf buffer) {
            return STREAM_CODEC.decode(buffer);
        }

        public static void handle(MenuMagazineTransferPacket packet, IPayloadContext context) {
            // The supplied 26.1.2 sources do not include an active magazine-transfer implementation.
        }

        @Override
        public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
