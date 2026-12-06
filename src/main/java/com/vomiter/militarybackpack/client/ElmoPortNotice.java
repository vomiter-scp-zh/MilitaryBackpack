package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.ClientConfig;
import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.compat.ScorchedGunsPort;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = MilitaryBackpack.MODID, value = Dist.CLIENT)
public final class ElmoPortNotice {
    private ElmoPortNotice() {}

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof TitleScreen titleScreen
                && ScorchedGunsPort.isElmoPort()
                && !ScorchedGunsPort.isElmoPortNoticeSuppressed()
                && ClientConfig.SHOW_ELMO_PORT_NOTICE.get()
                && !ClientConfig.ELMO_PORT_NOTICE_ACKNOWLEDGED.get()) {
            event.setNewScreen(new ElmoPortNoticeScreen(titleScreen));
        }
    }
}
