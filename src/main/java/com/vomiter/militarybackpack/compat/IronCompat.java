package com.vomiter.militarybackpack.compat;

import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import io.redspace.irons_artifice.item.BulletContainerItem;
import io.redspace.irons_artifice.utils.IronsArtificeTags;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;

public class IronCompat {
    public static boolean isCompatible(ItemStack ammoStack){
        return ammoStack.is(IronsArtificeTags.AMMO) || ammoStack.getItem() instanceof BulletContainerItem;
    }

    public static int consumeAmmo(ItemStack ammoStack, int requestedAmount, boolean simulate){
        try{
            if (ammoStack.is(IronsArtificeTags.AMMO)){
                if (simulate){
                    return Math.min(requestedAmount, ammoStack.getCount());
                } else {
                    int taken = Math.min(requestedAmount, ammoStack.getCount());
                    ammoStack.shrink(taken);
                    return taken;
                }
            } else if (ammoStack.getItem() instanceof BulletContainerItem) {
                int ammoCount = BulletContainerItem.count(ammoStack);
                if (simulate){
                    return Math.min(requestedAmount, ammoCount);
                } else {
                    int taken = Math.min(requestedAmount, ammoCount);
                    BulletContainerItem.drain(ammoStack, taken);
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
