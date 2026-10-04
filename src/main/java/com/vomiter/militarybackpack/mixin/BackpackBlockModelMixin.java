package com.vomiter.militarybackpack.mixin;

import com.vomiter.militarybackpack.client.BackpackModelsExtension;
import com.vomiter.militarybackpack.client.BakedMilitaryBackpackModels;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.EnumMap;
import java.util.Map;

@Mixin(value = BackpackBlockModel.class, remap = false)
public abstract class BackpackBlockModelMixin {
    @Shadow
    @Final
    private ItemTransforms itemTransforms;

    // Models must enter the dependency graph before baking, including textures.
    @Inject(method = "resolveDependencies", at = @At("TAIL"))
    private void militarybackpack$resolveCamouflages(ResolvableModel.Resolver resolver, CallbackInfo ci) {
        for (Camouflage camouflage : Camouflage.values()) {
            for (BakedMilitaryBackpackModels.ModelPart part : BakedMilitaryBackpackModels.ModelPart.values()) {
                resolver.markDependency(BakedMilitaryBackpackModels.getLoc(camouflage, part));
            }
        }
    }

    @Inject(method = "bakeBlockStateModel", at = @At("RETURN"))
    private void militarybackpack$bakeCamouflageModels(
            ModelBaker baker, ResolvedModel resolvedModel, ModelState modelState,
            CallbackInfoReturnable<BackpackBlockModel.BlockStateModel> cir) {
        BackpackBlockModel.BlockStateModel original = cir.getReturnValue();
        if (!((Object)original instanceof BackpackModelsExtension extension)) return;
        Map<BackpackBlockModel.ModelPart, QuadCollection> originalParts = extension.militarybackpack$getModels();
        Map<Camouflage, BackpackBlockModel.BlockStateModel> variants = new EnumMap<>(Camouflage.class);

        for (Camouflage camouflage : Camouflage.values()) {
            Map<BackpackBlockModel.ModelPart, QuadCollection> parts = new EnumMap<>(BackpackBlockModel.ModelPart.class);
            parts.putAll(originalParts);
            for (BakedMilitaryBackpackModels.ModelPart part : BakedMilitaryBackpackModels.ModelPart.values()) {
                ResolvedModel model = baker.getModel(BakedMilitaryBackpackModels.getLoc(camouflage, part));
                parts.put(
                        BackpackBlockModel.ModelPart.valueOf(part.name()),
                        model.bakeTopGeometry(model.getTopTextureSlots(), baker, modelState)
                );
            }
            // Each bake keeps its own rotation, tier parts, fluid caches and reload lifetime.
            variants.put(
                    camouflage,
                    new BackpackBlockModel.BlockStateModel(
                            Map.copyOf(parts),
                            modelState,
                            itemTransforms,
                            original.particleMaterial()
                    ));
        }
        extension.militarybackpack$setCamouflages(Map.copyOf(variants));
    }
}
