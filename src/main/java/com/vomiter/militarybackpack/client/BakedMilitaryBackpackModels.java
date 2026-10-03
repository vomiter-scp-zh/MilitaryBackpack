package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class BakedMilitaryBackpackModels {
    public enum ModelPart {
        RIGHT_POUCH,
        LEFT_POUCH,
        STRAPS,
        FRONT_POUCH,
        BASE
    }

    private BakedMilitaryBackpackModels() {
    }

    public static Identifier getLoc(Camouflage camouflage, ModelPart part) {
        return MilitaryBackpack.modLoc(
                "block/" + camouflage.getSerializedName()
                        + "/backpack_" + part.name().toLowerCase(Locale.ROOT));
    }
}
