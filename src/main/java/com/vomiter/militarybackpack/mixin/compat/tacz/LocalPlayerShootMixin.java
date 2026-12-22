package com.vomiter.militarybackpack.mixin.compat.tacz;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.ClientAmmoCount;
import com.tacz.guns.client.gameplay.LocalPlayerShoot;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.TACZCompat;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.atomic.AtomicInteger;

@Mixin(value = LocalPlayerShoot.class, remap = false)
public class LocalPlayerShootMixin {
    @WrapOperation(method = "preCheck", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/api/item/IGun;hasInventoryAmmo(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Z)Z"))
    private boolean militarybackpack$preCheckHasInventoryAmmo(IGun instance, LivingEntity living, ItemStack gunItem, boolean b, Operation<Boolean> original){
        var originalValue = original.call(instance, living, gunItem, b);
        if (originalValue) return true;
        if (!(living instanceof Player player)) return false;

        AmmoUpgradeWrapper.playerThreadLocal.set(player);
        int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                player,
                1,
                (ammoStack) -> TACZCompat.isCompatible(gunItem, ammoStack),
                (ammoStack, requestedAmount) -> TACZCompat.consumeAmmo(ammoStack, requestedAmount, true)
        );
        AmmoUpgradeWrapper.playerThreadLocal.remove();
        return backpackAvailable >= 1;
    }

    @WrapOperation(
            method = "doShoot",
            at = @At(value = "INVOKE", target = "Lcom/tacz/guns/client/gameplay/ClientAmmoCount;get(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/IGun;)I"),
            require = 0
    )
    private int militarybackpack$countShootAmmo(LocalPlayer player, ItemStack gunItem, IGun gun, Operation<Integer> original) {
        int inventoryAmmo = original.call(player, gunItem, gun);
        int remainingCapacity = ClientAmmoCount.MAX_DISPLAY_COUNT - inventoryAmmo;
        if (remainingCapacity <= 0 || gun.useDummyAmmo(gunItem)) {
            return inventoryAmmo;
        }

        return inventoryAmmo + militarybackpack$countBackpackAmmo(player, gunItem, remainingCapacity);
    }

    @Unique
    private static int militarybackpack$countBackpackAmmo(Player player, ItemStack gunItem, int limit) {
        AtomicInteger remaining = new AtomicInteger(limit);
        AmmoUpgradeWrapper.runOnBackpack(player, backpack -> {
            var upgrades = backpack.getUpgradeHandler().getTypeWrappers(AmmoUpgradeItem.TYPE);
            if (upgrades.isEmpty()) {
                return false;
            }

            var inventory = backpack.getInventoryForUpgradeProcessing();
            for (int slot = 0; slot < inventory.getSlots() && remaining.get() > 0; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (!AmmoUpgradeWrapper.allowedByFilter(upgrades, stack)) {
                    continue;
                }

                // Use only a simulated extraction; counting must not write anything back.
                ItemStack available = inventory.extractItem(slot, stack.getCount(), true);
                if (!TACZCompat.isCompatible(gunItem, available)) {
                    continue;
                }

                int count = available.getItem() instanceof IAmmo
                        ? available.getCount()
                        : ((IAmmoBox) available.getItem()).getAmmoCount(available);
                remaining.addAndGet(-Math.min(remaining.get(), Math.max(0, count)));
            }
            return remaining.get() == 0;
        });
        return limit - remaining.get();
    }
}
