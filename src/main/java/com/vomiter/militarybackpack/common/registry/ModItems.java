package com.vomiter.militarybackpack.common.registry;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Objects;

public class ModItems {
    public static DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM.key(), MilitaryBackpack.MODID);

    public static final EnumMap<Camouflage, DeferredHolder<Item, Item>> CAMOUFLAGES
            = new EnumMap<>(Camouflage.class);
    static {
        for (Camouflage camouflage : Camouflage.values()) {
            CAMOUFLAGES.put(
                    camouflage,
                    ITEMS.register(camouflage.name().toLowerCase(Locale.ROOT) + "_camouflage", id -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))))
                    );
        }
    }

    public static final DeferredHolder<Item, Item> AMMO_RELOAD_UPGRADE
        = ITEMS.register(
        "ammo_reload_upgrade", id -> {
            ModConfigSpec.IntValue var10002 = Config.SERVER.advancedRefillUpgrade.filterSlots;
            Objects.requireNonNull(var10002);
            return new AmmoUpgradeItem(
                new IUpgradeCountLimitConfig() {
                    @Override
                    public int getMaxUpgradesPerStorage(String s, @Nullable Identifier Identifier) {
                        return Integer.MAX_VALUE;
                    }

                    @Override
                    public int getMaxUpgradesInGroupPerStorage(String s, UpgradeGroup upgradeGroup) {
                        return Integer.MAX_VALUE;
                    }
                },
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)),
                var10002::get);

        }
    );


}
