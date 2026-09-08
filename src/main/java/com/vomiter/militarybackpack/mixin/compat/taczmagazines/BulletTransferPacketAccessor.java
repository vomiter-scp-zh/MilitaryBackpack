package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.raiiiden.taczmagazines.item.MagazineItem;
import com.raiiiden.taczmagazines.network.BulletTransferPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = BulletTransferPacket.class, remap = false)
public interface BulletTransferPacketAccessor {
    @Invoker("handleLoad")
    static void militarybackpack$load(ServerPlayer player, AbstractContainerMenu menu,
                                      ItemStack stack, MagazineItem magazine) {
        throw new UnsupportedOperationException("Implemented by Mixin");
    }

    @Invoker("handleUnload")
    static void militarybackpack$unload(ServerPlayer player, AbstractContainerMenu menu,
                                        ItemStack stack, MagazineItem magazine) {
        throw new UnsupportedOperationException("Implemented by Mixin");
    }
}
