package com.vomiter.militarybackpack.common.camouflage;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Locale;
import java.util.Optional;

public final class CamouflageUtil {
    public static final String CAMOUFLAGE_KEY = "militarybackpack:camouflage";

    public static TagKey<Item> getItemTag(Camouflage camouflage){
        return ItemTags.create(MilitaryBackpack.modLoc(camouflage.name().toLowerCase(Locale.ROOT)+"_camouflage_ingredients"));
    }

    public static void set(ItemStack stack, Camouflage camouflage) {
        stack.set(ModDataComponents.CAMOUFLAGE, camouflage.name());
        clearLegacyValue(stack);
    }

    public static Optional<Camouflage> get(ItemStack stack) {
        String value = stack.get(ModDataComponents.CAMOUFLAGE);
        if (value == null) {
            var customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData == null) {
                return Optional.empty();
            }
            value = customData.copyTag().getString(CAMOUFLAGE_KEY).orElse(null);
            if (value == null) {
                return Optional.empty();
            }
        }

        try {
            Camouflage camouflage = Camouflage.valueOf(value);
            if (!stack.has(ModDataComponents.CAMOUFLAGE)) {
                stack.set(ModDataComponents.CAMOUFLAGE, camouflage.name());
                clearLegacyValue(stack);
            }
            return Optional.of(camouflage);
        } catch (IllegalArgumentException ignored) {
            // 防止 enum 改名或外部修改 NBT 後造成崩潰
            return Optional.empty();
        }
    }

    /**
     * @return 原本是否存在 camouflage NBT
     */
    public static boolean clear(ItemStack stack) {
        boolean removed = stack.remove(ModDataComponents.CAMOUFLAGE) != null;
        return clearLegacyValue(stack) || removed;
    }

    private static boolean clearLegacyValue(ItemStack stack) {
        var customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || !customData.copyTag().contains(CAMOUFLAGE_KEY)) {
            return false;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(CAMOUFLAGE_KEY));
        return true;
    }
}
