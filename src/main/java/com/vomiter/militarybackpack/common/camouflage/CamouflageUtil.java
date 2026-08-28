package com.vomiter.militarybackpack.common.camouflage;

import com.vomiter.militarybackpack.MilitaryBackpack;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.Optional;

public final class CamouflageUtil {
    public static final String CAMOUFLAGE_KEY = "militarybackpack:camouflage";

    public static TagKey<Item> getItemTag(Camouflage camouflage){
        return ItemTags.create(MilitaryBackpack.modLoc(camouflage.name().toLowerCase(Locale.ROOT)+"_camouflage_ingredients"));
    }

    public static void set(ItemStack stack, Camouflage camouflage) {
        stack.getOrCreateTag().putString(CAMOUFLAGE_KEY, camouflage.name());
    }

    public static Optional<Camouflage> get(ItemStack stack) {
        if (!stack.hasTag()
                || !stack.getTag().contains(CAMOUFLAGE_KEY, Tag.TAG_STRING)) {
            return Optional.empty();
        }

        String value = stack.getTag().getString(CAMOUFLAGE_KEY);

        try {
            return Optional.of(Camouflage.valueOf(value));
        } catch (IllegalArgumentException ignored) {
            // 防止 enum 改名或外部修改 NBT 後造成崩潰
            return Optional.empty();
        }
    }

    /**
     * @return 原本是否存在 camouflage NBT
     */
    public static boolean clear(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(CAMOUFLAGE_KEY)) {
            return false;
        }

        stack.getTag().remove(CAMOUFLAGE_KEY);

        // 如果這是 ItemStack 唯一的 NBT，順便移除空 CompoundTag。
        if (stack.getTag().isEmpty()) {
            stack.setTag(null);
        }

        return true;
    }
}