package com.vomiter.militarybackpack.mixin;

import com.vomiter.militarybackpack.client.BackpackModelsExtension;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(value = BackpackBlockModel.BlockStateModel.class, remap = false)
public abstract class BackpackBakedModelMixin implements BackpackModelsExtension {
    @Shadow
    @Final
    private Map<BackpackBlockModel.ModelPart, QuadCollection> models;

    @Override
    public Map<BackpackBlockModel.ModelPart, QuadCollection> militarybackpack$getModels() {
        return models;
    }

    @Unique
    private Map<Camouflage, BackpackBlockModel.BlockStateModel> militarybackpack$camouflages = Map.of();

    @Override
    public BackpackBlockModel.BlockStateModel militarybackpack$get(Camouflage camouflage) {
        return militarybackpack$camouflages.get(camouflage);
    }

    @Override
    public void militarybackpack$setCamouflages(
            Map<Camouflage, BackpackBlockModel.BlockStateModel> camouflages) {
        militarybackpack$camouflages = camouflages;
    }

    @Inject(method = "collectParts", at = @At("HEAD"), cancellable = true)
    private void militarybackpack$collectCamouflageParts(
            BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
            List<BlockStateModelPart> parts, CallbackInfo ci) {
        // Variants have no children, so delegation cannot recurse.
        if (militarybackpack$camouflages.isEmpty() || level == null
                || !(level.getBlockEntity(pos) instanceof BackpackBlockEntity backpack)) {
            return;
        }
        Camouflage camouflage = Camouflage.getCamouflageFromBackpack(
                backpack.getBackpackWrapper().getBackpack());
        if (camouflage == null) {
            return;
        }
        BackpackBlockModel.BlockStateModel variant = militarybackpack$get(camouflage);
        if (variant != null) {
            // Let Sophisticated Backpacks read/reset every tank and battery property.
            variant.collectParts(level, pos, state, random, parts);
            ci.cancel();
        }
    }

    @Inject(method = "materialFlags", at = @At("RETURN"), cancellable = true)
    private void militarybackpack$includeVariantMaterials(CallbackInfoReturnable<Integer> cir) {
        int flags = cir.getReturnValue();
        for (BackpackBlockModel.BlockStateModel variant : militarybackpack$camouflages.values()) {
            flags |= variant.materialFlags();
        }
        cir.setReturnValue(flags);
    }
}
