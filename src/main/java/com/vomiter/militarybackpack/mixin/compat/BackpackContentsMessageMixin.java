package com.vomiter.militarybackpack.mixin.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackContentsMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = BackpackContentsMessage.class, remap = false)
public abstract class BackpackContentsMessageMixin {

    @Shadow
    @Final
    private UUID backpackUuid;

    //@Inject(method = "handleMessage", at = @At("RETURN"))
    private static void militarybackpack$refreshBackpackWrapper(
            BackpackContentsMessage message,
            CallbackInfo ci
    ) {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null) {
            return;
        }

        UUID syncedUuid = ((BackpackContentsMessageMixin) (Object) message).backpackUuid;

        PlayerInventoryProvider.get().runOnBackpacks(
            player, (backpack, inventoryName, identifier, slot) -> {
                backpack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance())
                    .ifPresent(wrapper ->
                        wrapper.getContentsUuid()
                            .filter(syncedUuid::equals)
                            .ifPresent(uuid -> wrapper.onContentsNbtUpdated())
                    );
                return false;
            }
        );
    }
}