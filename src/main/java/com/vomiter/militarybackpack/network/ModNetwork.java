package com.vomiter.militarybackpack.network;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import com.vomiter.militarybackpack.compat.SCGCompat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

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
            /*
            CHANNEL.messageBuilder(SCGS2CSyncReminder.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                    .encoder(SCGS2CSyncReminder::encode)
                    .decoder(SCGS2CSyncReminder::decode)
                    .consumerMainThread(SCGS2CSyncReminder::handle)
                    .add();

            /*
            CHANNEL.messageBuilder(ExtraAward.class, id++, NetworkDirection.PLAY_TO_SERVER)
                    .encoder(ExtraAward::encode)
                    .decoder(ExtraAward::decode)
                    .consumerMainThread(ExtraAward::handle)
                    .add();


             */
        });

    }

    public record SCGS2CSyncReminder(){
        public static void encode(SCGS2CSyncReminder pkt, FriendlyByteBuf buf) {
        }
        public static SCGS2CSyncReminder decode(FriendlyByteBuf buf) {
            return new SCGS2CSyncReminder();
        }
        public static void handle(SCGS2CSyncReminder pkt, Supplier<NetworkEvent.Context> ctx) {
            //SCGCompat.shouldSync = true;
            ctx.get().setPacketHandled(true);
        }

    }

    public record ExtraAward(UUID uuid, ItemStack stack) {
        public static void encode(ExtraAward pkt, FriendlyByteBuf buf) {
            buf.writeUUID(pkt.uuid);
            buf.writeItem(pkt.stack);
        }
        public static ExtraAward decode(FriendlyByteBuf buf) {
            return new ExtraAward(buf.readUUID(), buf.readItem());
        }
        public static void handle(ExtraAward pkt, Supplier<NetworkEvent.Context> ctx) {
            ClearCamouflageStonecuttingRecipe.awardsMap.put(pkt.uuid, pkt.stack);
            ctx.get().setPacketHandled(true);
        }
    }

}
