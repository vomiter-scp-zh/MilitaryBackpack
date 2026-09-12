package com.vomiter.militarybackpack.mixin;

import com.google.common.collect.ImmutableMap;
import com.vomiter.militarybackpack.client.BackpackModelsExtension;
import com.vomiter.militarybackpack.client.BakedMilitaryBackpackModels;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedBatteryUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade;
import org.jetbrains.annotations.Contract;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Mixin(value = BackpackDynamicModel.BackpackBakedModel.class, remap = false)
public abstract class BackpackBakedModelMixin implements BackpackModelsExtension {

    @Shadow
    @Final
    @Mutable
    private Map<?, BakedModel> models;

    @Shadow
    private boolean battery;
    @Shadow
    private ItemDisplayContext lastContext;
    @Shadow
    @Nullable
    private IRenderedTankUpgrade.TankRenderInfo leftTankRenderInfo;
    @Shadow
    @Nullable
    private IRenderedTankUpgrade.TankRenderInfo rightTankRenderInfo;
    @Shadow
    @Nullable
    private IRenderedBatteryUpgrade.BatteryRenderInfo batteryRenderInfo;
    @Shadow
    private boolean tankLeft;
    @Shadow
    private boolean tankRight;
    @Unique
    private static final ThreadLocal<Boolean> militarybackpack$isBuildingCamouflage
            = ThreadLocal.withInitial(() -> false);

    @Unique
    private Map<
            Camouflage,
            BackpackDynamicModel.BackpackBakedModel
            > militarybackpack$camouflages = null;

    @Override
    public BackpackDynamicModel.BackpackBakedModel militarybackpack$get(
            Camouflage camouflage
    ){
        return militarybackpack$camouflages.get(camouflage);
    }


    /*
    build a camouflage map for this baked model group
     */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void militarybackpack$init(
            Map models,
            Map partShapes,
            ItemTransforms itemTransforms,
            CallbackInfo ci){
        if (militarybackpack$isBuildingCamouflage.get()) {
            militarybackpack$isCamouflageVariant = true;
            return;
        }
        try{
            militarybackpack$isBuildingCamouflage.set(true);
            ImmutableMap.Builder<Camouflage,
                    BackpackDynamicModel.BackpackBakedModel> builder = new ImmutableMap.Builder<>();
            for (Camouflage camouflage : Camouflage.values()) {
                BackpackDynamicModel.BackpackBakedModel backpackBakedModel
                        = new BackpackDynamicModel.BackpackBakedModel(models, partShapes, itemTransforms);
                if((Object)backpackBakedModel instanceof BackpackModelsExtension extension){
                    for (BakedMilitaryBackpackModels.ModelPart modelPart
                            : BakedMilitaryBackpackModels.ModelPart.values()) {
                        extension.militarybackpack$replaceModel(
                                modelPart.name(),
                                BakedMilitaryBackpackModels.getModel(
                                        BakedMilitaryBackpackModels.getLoc(camouflage, modelPart)
                                )
                        );
                    }
                }
                builder.put(camouflage, backpackBakedModel);
            }
            militarybackpack$camouflages = builder.build();
        }
        finally {
            militarybackpack$isBuildingCamouflage.remove();
        }
    }

    @Override
    public void militarybackpack$replaceModel(
            String partName,
            BakedModel replacement
    ) {
        Map<Object, BakedModel> copy = new HashMap<>();

        for (Map.Entry<?, BakedModel> entry : models.entrySet()) {
            Object key = entry.getKey();
            BakedModel value = entry.getValue();

            if (key instanceof Enum<?> part
                    && part.name().equals(partName)) {
                value = replacement;
            }

            copy.put(key, value);
        }

        this.models = copy;
    }


    @Unique
    private static final ModelProperty<Camouflage>
            militarybackpack$camouflageProperty =
            new ModelProperty<>();
    @Unique
    private Camouflage militarybackpack$camouflagePropertyValue = null;

    @Unique
    private boolean militarybackpack$isCamouflageVariant = false;

    public Boolean militarybackpack$isCamouflage(){
        return militarybackpack$isCamouflageVariant;
    }

    /*
    pass camouflage model property into model data
    in this method, the backpack item is still accessible from the block entity
     */
    @Inject(method = "getModelData", at = @At(value = "RETURN"), cancellable = true, remap = false)
    private void militarybackpack$getModelData(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            ModelData modelData,
            CallbackInfoReturnable<ModelData> cir){
        if (!(level.getBlockEntity(pos) instanceof BackpackBlockEntity backpackBlockEntity)) {
            return;
        }
        ItemStack itemStack = backpackBlockEntity.getBackpackWrapper().getBackpack();
        Camouflage camouflage = Camouflage.getCamouflageFromBackpack(itemStack);
        if(camouflage == null) return;
        cir.setReturnValue(
                cir.getReturnValue()
                        .derive()
                        .with(militarybackpack$camouflageProperty, camouflage)
                        .build()
        );
    }

    /*
    read the camouflage property value for this class instance
     */
    @Inject(method = "setPropertiesFromModelData", at = @At("TAIL"), remap = false)
    private void militarybackpack$setProperties(ModelData extraData, CallbackInfo ci){
        militarybackpack$camouflagePropertyValue = extraData.get(militarybackpack$camouflageProperty);
    }

    /*
    If the camouflage property value is not null in this instance,
    switch the result to the result of corresponding camouflage baked model group
     */
    @Inject(method = "getQuads",
            at = @At(value = "INVOKE",
                    target = "Lnet/p3pp3rf1y/sophisticatedbackpacks/client/render/BackpackDynamicModel$BackpackBakedModel;" +
                            "setPropertiesFromModelData" +
                            "(Lnet/neoforged/neoforge/client/model/data/ModelData;)V",
                    shift = At.Shift.AFTER,
                    remap = false),
            cancellable = true,
            remap = false
    )
    private void militarybackpack$getQuads(
            BlockState state,
            Direction side,
            RandomSource rand,
            ModelData extraData,
            RenderType renderType,
            CallbackInfoReturnable<List<BakedQuad>> cir){
        if (this.militarybackpack$camouflagePropertyValue == null) return;
        if (this.militarybackpack$isCamouflageVariant) return;
        var camouflageQuads = militarybackpack$get(this.militarybackpack$camouflagePropertyValue).getQuads(state, side, rand, extraData, renderType);
        cir.setReturnValue(camouflageQuads);
    }


    @Contract(pure = true)
    @Unique
    public void militarybackpack$copy(BackpackDynamicModel.BackpackBakedModel other){
        if ((Object) other instanceof BackpackBakedModelMixin mixin){
            lastContext = mixin.lastContext;
            leftTankRenderInfo = mixin.leftTankRenderInfo;
            rightTankRenderInfo = mixin.rightTankRenderInfo;
            batteryRenderInfo = mixin.batteryRenderInfo;
            battery = mixin.battery;
            tankLeft = mixin.tankLeft;
            tankRight = mixin.tankRight;
        }
    }

}
