package com.vomiter.militarybackpack.compat.taczmagazines;

import com.raiiiden.taczmagazines.client.ClientReloadKeyHandler;
import com.raiiiden.taczmagazines.client.MagazineSelectorOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/** Client-only selector entries. Retained through close() because the original key handler sends afterwards. */
public final class TACZMagazineSelector {
    public record Entry(BackpackMagazineInventory.Source source, ItemStack preview) {}

    private static final Map<Integer, Entry> entries = new HashMap<>();

    private TACZMagazineSelector() {}

    public static void refresh() {
        var player = Minecraft.getInstance().player;
        if (player != null && ClientReloadKeyHandler.isSelectorOpen()) MagazineSelectorOverlay.open(player);
    }

    public static void clear() {
        entries.clear();
    }

    public static int add(BackpackMagazineInventory.Source source, ItemStack preview) {
        int token = Integer.MAX_VALUE - entries.size();
        entries.put(token, new Entry(source, preview));
        return token;
    }

    public static Entry get(int token) {
        return entries.get(token);
    }
}
