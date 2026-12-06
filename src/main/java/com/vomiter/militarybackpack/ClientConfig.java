package com.vomiter.militarybackpack;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_ELMO_PORT_NOTICE;
    public static final ModConfigSpec.BooleanValue ELMO_PORT_NOTICE_ACKNOWLEDGED;

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("compatibilityNotices");
        SHOW_ELMO_PORT_NOTICE = builder
                .comment("Show the ELMO Scorched Guns port compatibility notice. Set false to disable it.")
                .define("showElmoPortNotice", true);
        ELMO_PORT_NOTICE_ACKNOWLEDGED = builder
                .comment("Set automatically after acknowledging the notice. Set false to show it again.")
                .define("elmoPortNoticeAcknowledged", false);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {}
}
