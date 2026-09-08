package com.vomiter.militarybackpack.compat.taczmagazines;

import com.raiiiden.taczmagazines.item.AmmoBoxMagazineStorage;
import com.raiiiden.taczmagazines.item.MagazineItem;
import com.raiiiden.taczmagazines.item.MagazineReloadSource;
import com.raiiiden.taczmagazines.magazine.MagazineFamilySystem;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.pojo.data.gun.FeedType;
import net.minecraft.world.item.ItemStack;

public final class TACZMagazinesCompat {
    public static final String SELECTED_BACKPACK = "militarybackpack:magazine_backpack";

    private TACZMagazinesCompat() {}

    public static boolean isManagedGun(ItemStack gun) {
        if (!(gun.getItem() instanceof IGun gunItem)) return false;
        var gunId = gunItem.getGunId(gun);
        return MagazineFamilySystem.getFamilyForGun(gunId) != null
                && TimelessAPI.getCommonGunIndex(gunId)
                .map(index -> index.getGunData().getReloadData().getType() == FeedType.MAGAZINE)
                .orElse(false);
    }

    public static boolean excludesLooseAmmo(ItemStack gun, ItemStack ammo) {
        return isManagedGun(gun) || ammo.getItem() instanceof MagazineItem;
    }

    public static ItemStack peekMagazine(ItemStack source, ItemStack gun) {
        if (source.getItem() instanceof MagazineItem magazine) {
            return magazine.isAmmoBoxOfGun(gun, source) && magazine.getAmmoCount(source) > 0
                    ? source.copyWithCount(1) : ItemStack.EMPTY;
        }
        if (!AmmoBoxMagazineStorage.isExternalAmmoBox(source)) return ItemStack.EMPTY;
        if (source.getItem() instanceof IAmmoBox box && box.isAllTypeCreative(source)) {
            return MagazineReloadSource.createFullMagazineForGun(gun);
        }
        return AmmoBoxMagazineStorage.peekBestCompatible(source, gun);
    }
}
