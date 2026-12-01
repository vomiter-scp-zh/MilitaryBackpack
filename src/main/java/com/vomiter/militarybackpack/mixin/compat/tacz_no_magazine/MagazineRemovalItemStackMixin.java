package com.vomiter.militarybackpack.mixin.compat.tacz_no_magazine;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.init.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/** Recover rounds from saved magazines when TaCZ Magazines has been removed. */
@Mixin(ItemStack.class)
public class MagazineRemovalItemStackMixin {
    @WrapMethod(method = "parseOptional")
    private static ItemStack militarybackpack$restoreAmmo(HolderLookup.Provider registries,
            CompoundTag tag, Operation<ItemStack> original) {
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("id"));
        if (id == null || !id.getNamespace().equals("taczmagazines") || !id.getPath().equals("magazine")) {
            return original.call(registries, tag);
        }
        CompoundTag data = tag.getCompound("components").getCompound("minecraft:custom_data");
        ResourceLocation ammoId = ResourceLocation.tryParse(data.getString("AmmoId"));
        if (ammoId == null) return original.call(registries, tag);
        int magazines = tag.contains("realCount", Tag.TAG_ANY_NUMERIC)
                ? tag.getInt("realCount") : tag.getInt("count");
        int totalAmmo = magazines * data.getInt("AmmoCount");
        if (tag.contains("realCount")) tag.putInt("realCount", Math.max(0, totalAmmo));
        if (totalAmmo <= 0) return ItemStack.EMPTY;
        ItemStack ammo = ModItems.AMMO.get().getDefaultInstance();
        IAmmo.getIAmmoOrNull(ammo).setAmmoId(ammo, ammoId);
        ammo.setCount(totalAmmo);
        return ammo;
    }
}
