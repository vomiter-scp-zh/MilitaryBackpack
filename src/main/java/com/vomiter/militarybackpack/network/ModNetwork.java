package com.vomiter.militarybackpack.network;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.compat.taczmagazines.MagazineMenuSlots;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static void onRegisterPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(MilitaryBackpack.MODID).versioned(PROTOCOL);
        registrar.playToServer(MBPSyncRequest.TYPE, MBPSyncRequest.STREAM_CODEC, MBPSyncRequest::handle);
        registrar.playToClient(MBPSyncResponse.TYPE, MBPSyncResponse.STREAM_CODEC, MBPSyncResponse::handle);
        registrar.playToServer(MenuMagazineTransferPacket.TYPE, MenuMagazineTransferPacket.STREAM_CODEC, MenuMagazineTransferPacket::handle);
    }
    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }
    public static void sendToClient(ServerPlayer player, CustomPacketPayload payload) {PacketDistributor.sendToPlayer(player, payload);}

    public record MBPSyncResponse(UUID uuid, CompoundTag tag) implements CustomPacketPayload {
        public static void encode(MBPSyncResponse pkt, FriendlyByteBuf buf){
            buf.writeUUID(pkt.uuid);
            buf.writeNbt(pkt.tag);
        }

        public static MBPSyncResponse decode(FriendlyByteBuf buf){
            return new MBPSyncResponse(buf.readUUID(), buf.readNbt());
        }

        public static void handle(MBPSyncResponse pkt, final IPayloadContext ctx) {
            BackpackStorage.get().setBackpackContents(pkt.uuid, pkt.tag);
            ModNetworkClientHandler.handleMBPSyncResponse(pkt.uuid);
        }

        public static final CustomPacketPayload.Type<MBPSyncResponse> TYPE =
                new CustomPacketPayload.Type<>(MilitaryBackpack.modLoc("mbp_sync_response"));
        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
        static StreamCodec<FriendlyByteBuf, MBPSyncResponse> STREAM_CODEC =
                StreamCodec.composite(
                        UUIDUtil.STREAM_CODEC, MBPSyncResponse::uuid,
                        ByteBufCodecs.COMPOUND_TAG, MBPSyncResponse::tag,
                        MBPSyncResponse::new
                );



    }

    public record MBPSyncRequest(UUID uuid) implements CustomPacketPayload {
        public static void encode(MBPSyncRequest pkt, FriendlyByteBuf buf) {
            buf.writeUUID(pkt.uuid);
        }
        public static MBPSyncRequest decode(FriendlyByteBuf buf) {
            return new MBPSyncRequest(buf.readUUID());
        }
        public static void handle(MBPSyncRequest pkt, final IPayloadContext ctx) {
            var sourceContents = BackpackStorage.get()
                    .getOrCreateBackpackContents(
                            pkt.uuid
                    );

            CompoundTag responseContents =
                    copyInventoryContents(sourceContents);

            PlayerInventoryProvider.get().runOnBackpacks(Objects.requireNonNull(ctx.player()), ((backpack, s, s1, i) -> {
                IBackpackWrapper backpackWrapper = BackpackWrapper.fromStack(backpack);
                backpackWrapper.getContentsUuid().ifPresent(uuid1 -> {
                    if (uuid1.equals(pkt.uuid) && ctx.player() instanceof ServerPlayer serverPlayer){
                        sendToClient(
                                serverPlayer,
                                new MBPSyncResponse(uuid1, responseContents)
                        );
                    }
                });
                return false;
            }));
        }

        private static CompoundTag copyInventoryContents(
                CompoundTag source
        ) {
            CompoundTag result = new CompoundTag();
            result.put(
                    "inventory",
                    source.contains("inventory", Tag.TAG_COMPOUND)
                            ? source.getCompound("inventory").copy()
                            : new CompoundTag()
            );

            result.put(
                    "upgradeInventory",
                    source.contains("upgradeInventory", Tag.TAG_COMPOUND)
                            ? source.getCompound("upgradeInventory").copy()
                            : new CompoundTag()
            );

            return result;
        }

        public static final Type<MBPSyncRequest> TYPE =
                new Type<>(MilitaryBackpack.modLoc("mbp_sync_request"));
        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        static StreamCodec<FriendlyByteBuf, MBPSyncRequest> STREAM_CODEC =
                StreamCodec.composite(
                        UUIDUtil.STREAM_CODEC, MBPSyncRequest::uuid,
                        MBPSyncRequest::new
                );

    }

    public record MenuMagazineTransferPacket(int containerId, int slot, boolean unload) implements CustomPacketPayload {
        static StreamCodec<FriendlyByteBuf, MenuMagazineTransferPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, MenuMagazineTransferPacket::containerId,
                    ByteBufCodecs.VAR_INT, MenuMagazineTransferPacket::slot,
                    ByteBufCodecs.BOOL, MenuMagazineTransferPacket::unload,
                    MenuMagazineTransferPacket::new
            );

        public static void encode(MenuMagazineTransferPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.containerId);
            buffer.writeVarInt(packet.slot);
            buffer.writeBoolean(packet.unload);
        }

        public static MenuMagazineTransferPacket decode(FriendlyByteBuf buffer) {
            return new MenuMagazineTransferPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
        }

        public static void handle(MenuMagazineTransferPacket packet, final IPayloadContext context) {
            var player = context.player();
            if (player instanceof ServerPlayer serverPlayer && ModList.get().isLoaded("taczmagazines")) {
                MagazineMenuSlots.transfer(serverPlayer, packet.containerId, packet.slot, packet.unload);
            }
        }

        public static final Type<MenuMagazineTransferPacket> TYPE =
                new Type<>(MilitaryBackpack.modLoc("menu_magazine_transfer"));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
