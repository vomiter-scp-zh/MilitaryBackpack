package com.vomiter.militarybackpack.mixin;

import com.mojang.datafixers.util.Either;
import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.client.BakedMilitaryBackpackModels;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

@Mixin(value = BackpackDynamicModel.class, remap = false)
public abstract class BackpackDynamicModelMixin {
    @Shadow
    protected abstract BlockModel createPartModel(ResourceLocation partModelLocation, IGeometryBakingContext context);

    @Shadow
    @Final
    private Map<String, Either<Material, String>> textures;

    @Unique
    private BlockModel militaryBackpack$createCamouflagePartModel(ResourceLocation partModelLocation, IGeometryBakingContext context, Camouflage camouflage) {
        Map<String, Either<Material, String>> resolvedTextures = new HashMap(this.textures);
        this.textures.forEach((textureName, texture) -> {
            if (context.hasMaterial(textureName)) {
                resolvedTextures.put(textureName, Either.left(context.getMaterial(textureName)));
            } else {
                resolvedTextures.put(textureName, texture);
            }
        });
        ResourceLocation clipTexture = resolvedTextures.get("clips").left().get().texture();
        var pathSplit = clipTexture.getPath().split("/");
        var lastPath = pathSplit[pathSplit.length-1];
        var textureLoc = MilitaryBackpack.modLoc("block/" + camouflage.name().toLowerCase(Locale.ROOT) + "/" + lastPath);
        var texture =((BackpackDynamicModelLoaderAccessor)(Object)BackpackDynamicModel.Loader.INSTANCE)
                .militarybackpack$parseTextureLocationOrReference(TextureAtlas.LOCATION_BLOCKS, textureLoc.toString());
        resolvedTextures.put("clips", texture);
        return new BlockModel(partModelLocation, Collections.emptyList(), resolvedTextures, true, (BlockModel.GuiLight)null, ItemTransforms.NO_TRANSFORMS, Collections.emptyList());
    }


    @Inject(method = "<init>", at=@At("TAIL"))
    private void debugLog(Map partModelLocations, Map textures, CallbackInfo ci){
    }

    /*
    bake partial models
     */
    @Inject(method = "bake", at = @At("HEAD"))
    private void militarybackpack$back(
            IGeometryBakingContext context,
            ModelBaker baker,
            Function<Material, TextureAtlasSprite> spriteGetter,
            ModelState modelTransform,
            ItemOverrides overrides,
            ResourceLocation modelLocation,
            CallbackInfoReturnable<BakedModel> cir){
        for (Camouflage camouflage : Camouflage.values()) {
            for (BakedMilitaryBackpackModels.ModelPart modelPart : BakedMilitaryBackpackModels.ModelPart.values()) {
                var loc = BakedMilitaryBackpackModels.getLoc(camouflage, modelPart);
                BlockModel blockModel = militaryBackpack$createCamouflagePartModel(
                        loc,
                        context,
                        camouflage
                );
                blockModel.resolveParents(baker::getModel);
                BakedModel bakedModel = blockModel.bake(baker, spriteGetter, modelTransform, modelLocation);
                BakedMilitaryBackpackModels.putModel(loc, bakedModel);
            }
        }
    }
}
