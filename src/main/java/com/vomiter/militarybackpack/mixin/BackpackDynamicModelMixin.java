package com.vomiter.militarybackpack.mixin;

import com.vomiter.militarybackpack.client.BakedMilitaryBackpackModels;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Map;
import java.util.function.Function;

@Mixin(value = BackpackDynamicModel.class, remap = false)
public abstract class BackpackDynamicModelMixin {
    @Inject(method = "bake", at = @At("HEAD"))
    private void militarybackpack$bakeCamouflageModels(
            IGeometryBakingContext context,
            ModelBaker baker,
            Function<Material, TextureAtlasSprite> spriteGetter,
            ModelState modelTransform,
            ItemOverrides overrides,
            CallbackInfoReturnable<BakedModel> cir) {
        for (Camouflage camouflage : Camouflage.values()) {
            for (BakedMilitaryBackpackModels.ModelPart modelPart : BakedMilitaryBackpackModels.ModelPart.values()) {
                var modelLocation = BakedMilitaryBackpackModels.getLoc(camouflage, modelPart);
                BlockModel blockModel = new BlockModel(
                        modelLocation,
                        Collections.emptyList(),
                        Map.of(),
                        true,
                        null,
                        ItemTransforms.NO_TRANSFORMS,
                        Collections.emptyList()
                );
                blockModel.resolveParents(baker::getModel);
                BakedModel bakedModel = blockModel.bake(baker, spriteGetter, modelTransform);
                if (bakedModel != null) {
                    BakedMilitaryBackpackModels.putModel(modelLocation, bakedModel);
                }
            }
        }
    }
}
