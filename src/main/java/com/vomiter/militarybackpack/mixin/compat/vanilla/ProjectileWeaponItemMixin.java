package com.vomiter.militarybackpack.mixin.compat.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.militarybackpack.common.upgrade.AmmoInBackpackItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProjectileWeaponItem.class)
public class ProjectileWeaponItemMixin {
    @WrapOperation(
            method = "useAmmo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;split(I)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private static ItemStack militarybackpack$consumeBackpackAmmo(
            ItemStack ammo,
            int amount,
            Operation<ItemStack> original
    ) {
        if ((Object) ammo instanceof AmmoInBackpackItem markedAmmo && markedAmmo.militarybackpack$getMark() != null) {
            var inventory = markedAmmo.militarybackpack$getMark();
            try (Transaction tx = Transaction.openRoot()) {
                var ammoResource = ItemResource.of(ammo);
                int extracted = inventory.extract(ammoResource, ammo.count(), tx);
                ItemStack projectile = original.call(extracted, amount);
                inventory.insert(ammoResource, extracted, tx);
                return projectile;
            }
        }
        return original.call(ammo, amount);
    }
}
