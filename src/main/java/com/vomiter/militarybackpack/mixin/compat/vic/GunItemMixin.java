package com.vomiter.militarybackpack.mixin.compat.vic;

import com.vicmatskiv.pointblank.item.FireModeInstance;
import com.vicmatskiv.pointblank.item.GunItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GunItem.class, remap = false)
public abstract class GunItemMixin {

    @Shadow
    private static boolean isCompatibleBullet(
            Item ammoItem,
            ItemStack gunStack,
            FireModeInstance fireModeInstance
    ) {
        throw new AssertionError();
    }

    /**
     * Point Blank 在客戶端開始換彈之前，會先呼叫這個方法。
     */
    @Inject(
            method = "canReloadGun(Lnet/minecraft/world/item/ItemStack;"
                    + "Lnet/minecraft/world/entity/player/Player;"
                    + "Lcom/vicmatskiv/pointblank/item/FireModeInstance;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private void militarybackpack$canReloadGun(
            ItemStack gunStack,
            Player player,
            FireModeInstance fireModeInstance,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (player.isCreative()) {
            return;
        }

        GunItem gunItem = (GunItem)(Object)this;

        if (gunStack.getItem() != gunItem || !gunItem.isEnabled()) {
            return;
        }

        int currentAmmo = GunItem.getAmmo(gunStack, fireModeInstance);
        int maxCapacity = gunItem.getMaxAmmoCapacity(
                gunStack,
                fireModeInstance
        );
        int missingAmmo = maxCapacity - currentAmmo;

        if (missingAmmo <= 0) {
            return;
        }

        int vanillaAvailable = cir.getReturnValue();

        if (vanillaAvailable >= missingAmmo) {
            return;
        }

        if (player.level().isClientSide()) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }

        int backpackAvailable = AmmoUpgradeWrapper.processBackpackAmmo(
                player,
                missingAmmo,
                true,
                ammoStack -> isCompatibleBullet(ammoStack.getItem(), gunStack, fireModeInstance)
        );

        cir.setReturnValue(
                Math.min(
                        missingAmmo,
                        vanillaAvailable + backpackAvailable
                )
        );
    }

    @Inject(
            method = "reloadGun(Lnet/minecraft/world/item/ItemStack;"
                    + "Lnet/minecraft/world/entity/player/Player;"
                    + "Lcom/vicmatskiv/pointblank/item/FireModeInstance;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private void militarybackpack$reloadGun(
            ItemStack gunStack,
            Player player,
            FireModeInstance fireModeInstance,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (player.level().isClientSide() || player.isCreative()) {
            return;
        }

        GunItem gunItem = (GunItem) (Object) this;

        if (gunStack.getItem() != gunItem || !gunItem.isEnabled()) {
            return;
        }

        //reloadGun 原方法已經先從玩家原版 Inventory 提取彈藥，
        int currentAmmo = GunItem.getAmmo(gunStack, fireModeInstance);
        int maxCapacity = gunItem.getMaxAmmoCapacity(gunStack, fireModeInstance);
        int missingAmmo = maxCapacity - currentAmmo;

        if (missingAmmo <= 0) {
            return;
        }

        if (player.level().isClientSide()) {
            AmmoUpgradeWrapper.requestBackpackSync(player);
        }

        int extracted = AmmoUpgradeWrapper.processBackpackAmmo(
                player,
                missingAmmo,
                false,
                ammoStack -> isCompatibleBullet(ammoStack.getItem(), gunStack, fireModeInstance)
        );

        if (extracted <= 0) {
            return;
        }

        int newAmmo = currentAmmo + extracted;

        GunItem.setAmmo(gunStack, fireModeInstance, newAmmo);

        cir.setReturnValue(newAmmo);
    }
}