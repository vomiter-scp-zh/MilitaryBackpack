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
        var ammoStack = AmmoUpgradeWrapper.getValidAmmo(player, (stack)-> weaponItem.getAllSupportedProjectiles().test(stack), false);
        cir.setReturnValue(ammoStack);
    }
}
