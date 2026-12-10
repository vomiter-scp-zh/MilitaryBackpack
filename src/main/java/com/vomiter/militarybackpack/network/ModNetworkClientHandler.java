package com.vomiter.militarybackpack.network;

import net.minecraft.client.Minecraft;
import com.vomiter.militarybackpack.compat.taczmagazines.TACZMagazineSelector;
import net.neoforged.fml.ModList;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

import java.util.UUID;

public class ModNetworkClientHandler {
    static void handleMBPSyncResponse(UUID uuid){
        assert Minecraft.getInstance().player != null;
        PlayerInventoryProvider.get().runOnBackpacks(
                Minecraft.getInstance().player,
                ((backpack, s, s1, i) -> {
                    IBackpackWrapper backpackWrapper = BackpackWrapper.fromStack(backpack);
                    if (backpackWrapper.getContentsUuid().map(uuid1 -> uuid1.equals(uuid)).orElse(false)){
                        backpackWrapper.onContentsNbtUpdated();
                        return true;
                    }
                    return false;
        }));
        if (ModList.get().isLoaded("taczmagazines")) TACZMagazineSelector.refresh();
    }

}
