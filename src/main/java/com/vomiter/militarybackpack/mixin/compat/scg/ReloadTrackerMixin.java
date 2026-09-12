package com.vomiter.militarybackpack.mixin.compat.scg;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.SCGCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ribs.scguns.common.Gun;
import top.ribs.scguns.common.ReloadTracker;

import java.util.Optional;

@Mixin(value = ReloadTracker.class, remap = false)
public class ReloadTrackerMixin {

    @Shadow
    @Final
    private Gun gun;

    @WrapMethod(method = {"increaseMagAmmo", "reloadItem", "increaseAmmo"})
    private void militarybackpack$increaseMagAmmo(Player player, Operation<Void> original){
        try {
            SCGCompat.isGunIncreaseMagAmmo.set(true);
            original.call(player);
        } finally {
            SCGCompat.isGunIncreaseMagAmmo.remove();
            AmmoUpgradeWrapper.backpackAmmoContext.remove();
        }
    }

    @WrapMethod(method = "shrinkFromAmmoPool(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/world/item/Item;)V")
    private void militarybackpack$shrinkFromAmmoPoolWrapped(ItemStack ammoStack, Player player, int shrinkAmount, Item ammoItem, Operation<Void> original){
        if ((Object)ammoStack instanceof SCGCompat.AmmoInSCGAmmoBoxItem inSCGAmmoBoxItem && inSCGAmmoBoxItem.militarybackpack$getMarkSCGAmmoBox()){
            original.call(ItemStack.EMPTY, player, shrinkAmount, ammoItem);
        } else {
            original.call(ammoStack, player, shrinkAmount, ammoItem);
        }
    }

    @WrapMethod(method = "shrinkFromAmmoPool([Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/world/item/Item;)V")
    private void militarybackpack$shrinkFromAmmoPoolWrapped(ItemStack[] ammoStack, Player player, int shrinkAmount, Item ammoItem, Operation<Void> original){
        for (int i = 0; i < ammoStack.length; i++) {
            if ((Object)ammoStack[i] instanceof SCGCompat.AmmoInSCGAmmoBoxItem inSCGAmmoBoxItem) {
                if (inSCGAmmoBoxItem.militarybackpack$getMarkSCGAmmoBox()){
                    ammoStack[i] = ItemStack.EMPTY;
                }
            }
        }
        original.call(ammoStack, player, shrinkAmount, ammoItem);
    }


    @WrapOperation(
            method = {"shrinkFromAmmoPool*"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V", remap = true)
    )
    private void militarybackpack$shrink(ItemStack instance, int p_41775_, Operation<Void> original, @Local(name = "player") Player player){
        if ((Object)instance instanceof AmmoInBackpackItem backpackItem){
            Optional.ofNullable(backpackItem.militarybackpack$getMark()).ifPresent(inv -> {
                var item = inv.extractItem(instance, false);
                original.call(item, p_41775_);
                inv.insertItem(item, false);
            });
        }
        original.call(instance, p_41775_);
    }

    @Inject(method = "shrinkFromAmmoPool([Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/world/item/Item;)V", at = @At("RETURN"))
    private void militarybackpack$shrinkFromAmmoPool(ItemStack[] ammoStack, Player player, int shrinkAmount, Item ammoItem, CallbackInfo ci, @Local(name = "remaining") int remaining){
        if (this instanceof ReloadTrackerAccessor accessor){
            SCGCompat.handleAmmoBoxFinally(gun.getProjectile().getItem(), remaining, player);
        }
    }

    @Inject(method = "shrinkFromAmmoPool(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/world/item/Item;)V", at = @At("RETURN"))
    private void militarybackpack$shrinkFromAmmoPool(ItemStack ammoStack, Player player, int shrinkAmount, Item ammoItem, CallbackInfo ci, @Local(name = "remaining") int remaining){
        if (this instanceof ReloadTrackerAccessor accessor){
            SCGCompat.handleAmmoBoxFinally(gun.getProjectile().getItem(), remaining, player);
        }
    }

}
