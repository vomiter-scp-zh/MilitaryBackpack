package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BakedMilitaryBackpackModels {
    public enum ModelPart {
        RIGHT_POUCH,
        LEFT_POUCH,
        STRAPS,
        FRONT_POUCH,
        BASE,
    }

    private static final Map<ResourceLocation, BakedModel> BAKED_MODELS = new HashMap<>();
    public static void putModel(ResourceLocation key, BakedModel model){
        BAKED_MODELS.put(key, model);
    }
    public static BakedModel getModel(ResourceLocation key) {
        return BAKED_MODELS.get(key);
    }
    public static ResourceLocation getLoc(Camouflage camouflage, ModelPart part){
        return MilitaryBackpack.modLoc(
                "block/" + camouflage.name().toLowerCase(Locale.ROOT)
                        + "/backpack_" + part.name().toLowerCase(Locale.ROOT));
    }
}
