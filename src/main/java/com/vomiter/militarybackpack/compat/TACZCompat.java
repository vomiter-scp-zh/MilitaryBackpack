package com.vomiter.militarybackpack.compat;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazinesCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;

public class TACZCompat {

    public static boolean isCompatible(ItemStack gun, ItemStack ammoStack){
        if (ModList.get().isLoaded("taczmagazines")
                && TACZMagazinesCompat.excludesLooseAmmo(gun, ammoStack)) return false;
        if (ammoStack.getItem() instanceof IAmmo iAmmo){
            return iAmmo.isAmmoOfGun(gun, ammoStack);
        } else if (ammoStack.getItem() instanceof IAmmoBox iAmmoBox) {
            return iAmmoBox.isAmmoBoxOfGun(gun, ammoStack);
        }
        return false;
    }

    public static int consumeAmmo(ItemStack ammoStack, int requestedAmount, boolean simulate){
        try{
            if (ammoStack.getItem() instanceof IAmmo){
                if (simulate){
                    return Math.min(requestedAmount, ammoStack.getCount());
                } else {
                    int taken = Math.min(requestedAmount, ammoStack.getCount());
                    ammoStack.shrink(taken);
                    return taken;
                }
            } else if (ammoStack.getItem() instanceof IAmmoBox ammoBox) {
                int ammoCount = ammoBox.getAmmoCount(ammoStack);
                if (simulate){
                    return Math.min(requestedAmount, ammoCount);
                } else {
                    int taken = Math.min(requestedAmount, ammoCount);
                    int remaining = ammoCount - taken;
                    ammoBox.setAmmoCount(ammoStack, remaining);
                    if (taken > 0 && remaining == 0
                            && !ammoBox.isCreative(ammoStack) && !ammoBox.isAllTypeCreative(ammoStack)) {
                        ammoBox.setAmmoId(ammoStack, DefaultAssets.EMPTY_AMMO_ID);
                    }
                    return taken;
                }

            }
            return 0;
        }finally {
            if (FMLEnvironment.dist.isClient()){
                AmmoUpgradeWrapper.requestBackpackSync();
            }
        }
    }
}
