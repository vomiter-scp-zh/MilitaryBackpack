package com.vomiter.militarybackpack.network;

import com.tacz.guns.api.item.IGun;
import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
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
            CHANNEL.messageBuilder(ExtraAward.class, id++, NetworkDirection.PLAY_TO_SERVER)
                    .encoder(ExtraAward::encode)
                    .decoder(ExtraAward::decode)
                    .consumerMainThread(ExtraAward::handle)
                    .add();


             */
        });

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
