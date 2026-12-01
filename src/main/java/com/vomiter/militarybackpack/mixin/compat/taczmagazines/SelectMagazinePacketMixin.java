package com.vomiter.militarybackpack.mixin.compat.taczmagazines;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.raiiiden.taczmagazines.network.SelectMagazinePacket;
import com.raiiiden.taczmagazines.util.StackData;
import com.vomiter.militarybackpack.compat.taczmagazines.BackpackMagazineSelection;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazinesCompat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Mixin(value = SelectMagazinePacket.class, remap = false)
public class SelectMagazinePacketMixin implements BackpackMagazineSelection {
    @Shadow @Final private int slot;
    @Unique private UUID militarybackpack$backpackId;

    @Override
    public int militarybackpack$getSlot() { return slot; }
    @Override
    public UUID militarybackpack$getBackpackId() { return militarybackpack$backpackId; }
    @Override
    public void militarybackpack$setBackpackId(UUID backpackId) { militarybackpack$backpackId = backpackId; }

    @WrapMethod(method = "encode")
    private static void militarybackpack$encode(SelectMagazinePacket packet, FriendlyByteBuf buffer,
                                               Operation<Void> original) {
        original.call(packet, buffer);
        UUID backpackId = ((BackpackMagazineSelection) (Object) packet).militarybackpack$getBackpackId();
        buffer.writeBoolean(backpackId != null);
        if (backpackId != null) buffer.writeUUID(backpackId);
    }

    @WrapMethod(method = "decode")
    private static SelectMagazinePacket militarybackpack$decode(FriendlyByteBuf buffer,
                                                                Operation<SelectMagazinePacket> original) {
        SelectMagazinePacket packet = original.call(buffer);
        if (buffer.readBoolean()) {
            ((BackpackMagazineSelection) (Object) packet).militarybackpack$setBackpackId(buffer.readUUID());
        }
        return packet;
    }

    @WrapOperation(method = "handle", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/handling/IPayloadContext;enqueueWork(Ljava/lang/Runnable;)Ljava/util/concurrent/CompletableFuture;"))
    private static CompletableFuture<Void> militarybackpack$handle(IPayloadContext context, Runnable work,
            Operation<CompletableFuture<Void>> original, @Local(argsOnly = true) SelectMagazinePacket packet) {
        return original.call(context, (Runnable) () -> {
            work.run(); // Preserve the upstream unblock, slot selection, and creative flag handling.
            ServerPlayer player = context.player() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
            if (player == null) return;
            var gun = player.getMainHandItem();
            UUID backpackId = ((BackpackMagazineSelection) (Object) packet).militarybackpack$getBackpackId();
            if (backpackId != null && TACZMagazinesCompat.isManagedGun(gun)) {
                StackData.edit(gun, tag -> tag.putUUID(TACZMagazinesCompat.SELECTED_BACKPACK, backpackId));
            } else {
                StackData.remove(gun, TACZMagazinesCompat.SELECTED_BACKPACK);
            }
        });
    }
}
