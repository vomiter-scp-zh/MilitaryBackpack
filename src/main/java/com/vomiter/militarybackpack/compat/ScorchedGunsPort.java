package com.vomiter.militarybackpack.compat;

import net.neoforged.fml.loading.LoadingModList;

import java.nio.file.Files;

public final class ScorchedGunsPort {
    private static final boolean ELMO_PORT = detectElmoPort();
    private static volatile boolean noticeSuppressed;

    private ScorchedGunsPort() {}

    private static boolean detectElmoPort() {
        var modFile = LoadingModList.get().getModFileById("scguns");
        return modFile != null && Files.exists(modFile.getFile().findResource(
                "top/ribs/scguns/util/NbtHelper.class"));
    }

    public static boolean isElmoPort() {
        return ELMO_PORT;
    }

    /**
     * Suppresses the notice for this launch only; does not enable the sadeast mixins.
     */
    public static void suppressElmoPortNotice() {
        noticeSuppressed = true;
    }

    public static boolean isElmoPortNoticeSuppressed() {
        return noticeSuppressed;
    }
}
