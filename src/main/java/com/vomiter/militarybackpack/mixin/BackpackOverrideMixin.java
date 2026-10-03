package com.vomiter.militarybackpack.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vomiter.militarybackpack.client.BackpackModelsExtension;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackItemModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Mixin(value = BackpackItemModel.class, remap = false)
public abstract class BackpackOverrideMixin {
    @Shadow
    @Final
    private BackpackBlockModel.BlockStateModel baseModel;
    @Shadow
    @Final
    private ModelRenderProperties properties;
    @Shadow
    @Final
    private List<ItemTintSource> tints;

    @Unique
    private final Map<Camouflage, BackpackItemModel> militarybackpack$itemModels =
            new EnumMap<>(Camouflage.class);

    @WrapMethod(method = "update")
    private void militarybackpack$updateCamouflage(
            ItemStackRenderState renderState, ItemStack stack, ItemModelResolver resolver,
            ItemDisplayContext context, ClientLevel level, ItemOwner owner, int seed,
            Operation<Void> original) {
        Camouflage camouflage = Camouflage.getCamouflageFromBackpack(stack);
        if (camouflage != null) {
            BackpackBlockModel.BlockStateModel variant =
                    ((BackpackModelsExtension) (Object) baseModel).militarybackpack$get(camouflage);
            if (variant != null) {
                BackpackItemModel itemModel = militarybackpack$itemModels.computeIfAbsent(
                        camouflage, ignored -> new BackpackItemModel(variant, properties, tints));
                // This uses the complete upstream update: tints, extents, identity,
                // fluid/battery data, display items, foil and WORN transforms.
                // Variant base models have no children, so their update calls original.
                itemModel.update(renderState, stack, resolver, context, level, owner, seed);
                return;
            }
        }
        original.call(renderState, stack, resolver, context, level, owner, seed);
    }
}
