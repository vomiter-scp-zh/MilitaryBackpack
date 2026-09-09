package com.vomiter.militarybackpack.mixin.compat.tacz_no_magazine;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.init.ModItems;
import com.vomiter.militarybackpack.MilitaryBackpack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public class MagazineRemovalItemStackMixin {
    private static final String AMMO_ID_TAG = "AmmoId";
    private static final String AMMO_COUNT_TAG = "AmmoCount";

    @WrapMethod(method = "of")
    private static ItemStack militarybackpack$ofItemStack(CompoundTag tag, Operation<ItemStack> original){
        try{
            var id = ResourceLocation.tryParse(tag.getString("id"));
            var count = tag.getByte("Count");
            if (id.getNamespace().equals("taczmagazines") && id.getPath().equals("magazine")){
                MilitaryBackpack.LOGGER.info("Loading magazine NBT: {}", tag);
                var innerTag = tag.getCompound("tag");
                int magazineCount = tag.contains("realCount")
                        ? tag.getInt("realCount")
                        : count;
                int totalAmmo = magazineCount * innerTag.getInt(AMMO_COUNT_TAG);

                if (totalAmmo <= 0) {
                    if (tag.contains("realCount")) {
                        tag.putInt("realCount", 0);
                    }
                    return ItemStack.EMPTY;
                }

                var ammoId = ResourceLocation.tryParse(innerTag.getString(AMMO_ID_TAG));
                if (ammoId == null) {
                    return original.call(tag);
                }

                var ammoStack = ModItems.AMMO.get().getDefaultInstance();
                IAmmo iAmmo = IAmmo.getIAmmoOrNull(ammoStack);
                iAmmo.setAmmoId(ammoStack, ammoId);
                ammoStack.setCount(totalAmmo);

                if (tag.contains("realCount")) {
                    tag.putInt("realCount", totalAmmo);
                }

                return ammoStack;
            }
        } catch (RuntimeException runtimeexception) {
            MilitaryBackpack.LOGGER.debug("Tried to load invalid magazine: {}", tag, runtimeexception);
        }
        return original.call(tag);
    }
}
