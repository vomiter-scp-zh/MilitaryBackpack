package com.vomiter.militarybackpack.mixin;

import net.minecraft.client.resources.model.BakedModel;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(BackpackDynamicModel.BackpackBakedModel.class)
public interface BackpackBackedModelAccessor {
    @Accessor("models")
    Map<?, BakedModel> getModels();
}
