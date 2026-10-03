package com.vomiter.militarybackpack.mixin;

import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = BackpackBlockModel.BlockStateModel.class, remap = false)
public interface BackpackBackedModelAccessor {
    @Accessor("models")
    Map<BackpackBlockModel.ModelPart, QuadCollection> getModels();
}
