package com.vomiter.militarybackpack.mixin.compat.vanilla;

import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.JEGCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getProjectile", at = @At("RETURN"), cancellable = true)
    private void militarybackpack$getProjectile(ItemStack weapon, CallbackInfoReturnable<ItemStack> cir){
        if (!(weapon.getItem() instanceof ProjectileWeaponItem weaponItem)) return;
        if (!cir.getReturnValue().isEmpty()) return;
        var player = (Player)(Object)this;
        var ammoStackAtomic = new AtomicReference<>(ItemStack.EMPTY);

        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryName, identifier, backpackSlot) ->
            backpack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance()).map(backpackWrapper -> {
                List<AmmoUpgradeWrapper> upgrades = backpackWrapper.getUpgradeHandler().getTypeWrappers(AmmoUpgradeItem.TYPE);

                if (upgrades.isEmpty()) {
                    return false;
                }

                ITrackedContentsItemHandler inventory
                        = backpackWrapper.getInventoryForUpgradeProcessing();
                if (JEGCompat.isGunIncreaseMagAmmo.get()){
                    AmmoUpgradeWrapper.backpackAmmoContext.set(inventory);
                }

                for (int slot = 0; slot < inventory.getSlots(); slot++) {
                    if (!ammoStackAtomic.get().isEmpty()){
                        continue;
                    }

                    ItemStack stack = inventory.getStackInSlot(slot);

                    if (stack.isEmpty()) {
                        continue;
                    }

                    boolean matchesUpgradeFilter = upgrades.stream().anyMatch(
                            upgrade -> upgrade.getFilterLogic()
                                    .matchesFilter(stack)
                    );

                    if (!matchesUpgradeFilter) {
                        continue;
                    }

                    if (!weaponItem.getAllSupportedProjectiles().test(stack)) {
                        continue;
                    }

                    if ((Object)stack instanceof AmmoInBackpackItem backpackItem){
                        backpackItem.militarybackpack$mark(true);
                    }

                    ammoStackAtomic.set(stack);
                    return true;
                }

                    return true;
                })
                .orElse(false)
        );

        cir.setReturnValue(ammoStackAtomic.get());
    }
}
