package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.resources.model.BakedModel;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;

public interface BackpackModelsExtension {
    void militarybackpack$replaceModel(
            String partName,
            BakedModel replacement
    );

    BackpackDynamicModel.BackpackBakedModel militarybackpack$get(
            Camouflage camouflage
    );

    Boolean militarybackpack$isCamouflage();

    void militarybackpack$copy(BackpackDynamicModel.BackpackBakedModel other);
}