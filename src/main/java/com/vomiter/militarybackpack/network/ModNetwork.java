package com.vomiter.militarybackpack.network;

import com.vomiter.militarybackpack.MilitaryBackpack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static SimpleChannel CHANNEL;
    public static void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CHANNEL = NetworkRegistry.newSimpleChannel(
                    MilitaryBackpack.modLoc("main"),
                    () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
            );

            int id = 0;
            CHANNEL.messageBuilder(MBPSyncRequest.class, id++, NetworkDirection.PLAY_TO_SERVER)
                    .encoder(MBPSyncRequest::encode)
                    .decoder(MBPSyncRequest::decode)
                    .consumerMainThread(MBPSyncRequest::handle)
                    .add();
            CHANNEL.messageBuilder(MBPSyncResponse.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                    .encoder(MBPSyncResponse::encode)
                    .decoder(MBPSyncResponse::decode)
                    .consumerMainThread(MBPSyncResponse::handle)
                    .add();

        });

    }

    public record MBPSyncResponse(UUID uuid, CompoundTag tag){
        public static void encode(MBPSyncResponse pkt, FriendlyByteBuf buf){
            buf.writeUUID(pkt.uuid);
            buf.writeNbt(pkt.tag);
        }

        public static MBPSyncResponse decode(FriendlyByteBuf buf){
            return new MBPSyncResponse(buf.readUUID(), buf.readNbt());
        }

        public static void handle(MBPSyncResponse pkt, Supplier<NetworkEvent.Context> ctx) {
            BackpackStorage.get().setBackpackContents(pkt.uuid, pkt.tag);
            ModNetworkClientHandler.handleMBPSyncResponse(pkt);
            ctx.get().setPacketHandled(true);

        }
    }

    public record MBPSyncRequest(UUID uuid){
        public static void encode(MBPSyncRequest pkt, FriendlyByteBuf buf) {
            buf.writeUUID(pkt.uuid);
        }
        public static MBPSyncRequest decode(FriendlyByteBuf buf) {
            return new MBPSyncRequest(buf.readUUID());
        }
        public static void handle(MBPSyncRequest pkt, Supplier<NetworkEvent.Context> ctx) {
            var sourceContents = BackpackStorage.get()
                    .getOrCreateBackpackContents(
                            pkt.uuid
                    );

            CompoundTag responseContents =
                    copyInventoryContents(sourceContents);

            PlayerInventoryProvider.get().runOnBackpacks(Objects.requireNonNull(ctx.get().getSender()), ((backpack, s, s1, i) -> {
                backpack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance()).ifPresent(iBackpackWrapper -> {
                    iBackpackWrapper.getContentsUuid().ifPresent(uuid1 -> {
                        if (uuid1.equals(pkt.uuid)){
                            CHANNEL.send(
                                    PacketDistributor.PLAYER.with(() -> ctx.get().getSender()),
                                    new MBPSyncResponse(uuid1, responseContents)
                            );
                        }
                    });
                });
                return false;
            }));

            ctx.get().setPacketHandled(true);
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
    }

}
