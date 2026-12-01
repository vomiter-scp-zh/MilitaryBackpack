package com.vomiter.militarybackpack.network;

import net.minecraft.client.Minecraft;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazineSelector;
import net.neoforged.fml.ModList;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

public class ModNetworkClientHandler {
    static void handleMBPSyncResponse(){
        assert Minecraft.getInstance().player != null;
        PlayerInventoryProvider.get().runOnBackpacks(
                Minecraft.getInstance().player,
                ((backpack, s, s1, i) -> {
                    IBackpackWrapper backpackWrapper = BackpackWrapper.fromStack(backpack);
                    backpackWrapper.onContentsNbtUpdated();
                    return true;
        }));
        if (ModList.get().isLoaded("taczmagazines")) TACZMagazineSelector.refresh();
    }

}
