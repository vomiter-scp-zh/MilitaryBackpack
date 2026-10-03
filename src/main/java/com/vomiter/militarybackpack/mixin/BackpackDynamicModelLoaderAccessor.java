package com.vomiter.militarybackpack.mixin;

import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = BackpackBlockModel.Loader.class, remap = false)
public interface BackpackDynamicModelLoaderAccessor {
}
