package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;

import java.util.Map;

public interface BackpackModelsExtension {
    Map<BackpackBlockModel.ModelPart, QuadCollection> militarybackpack$getModels();

    BackpackBlockModel.BlockStateModel militarybackpack$get(Camouflage camouflage);

    void militarybackpack$setCamouflages(
            Map<Camouflage, BackpackBlockModel.BlockStateModel> camouflages);
}
