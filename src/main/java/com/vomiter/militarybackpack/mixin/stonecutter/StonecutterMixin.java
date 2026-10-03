package com.vomiter.militarybackpack.mixin.stonecutter;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import com.vomiter.militarybackpack.common.registry.ModItems;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StonecutterMenu.class)
public abstract class StonecutterMixin {
    @Shadow
    private ItemStack input;
    @Shadow
    @Final
    private ResultContainer resultContainer;
    @Shadow
    @Final
    private Slot inputSlot;

    @Inject(method = "slotsChanged", at = @At("HEAD"))
    private void militarybackpack$migrateLegacyCamouflage(Container container, CallbackInfo ci) {
        // Component-aware ingredients must also recognize backpacks from older saves.
        CamouflageUtil.get(inputSlot.getItem());
    }

    @WrapOperation(
            method = "slotsChanged",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"
            )
    )
    private boolean militarybackpack$compareInputComponents(
            ItemStack stack,
            Object item,
            Operation<Boolean> original
    ) {
        return original.call(stack, item)
                && ItemStack.isSameItemSameComponents(stack, input);
    }

    @Inject(method = {"setupRecipeList", "setupResultSlot"}, at = @At("HEAD"))
    private void militarybackpack$clearExtraResult(CallbackInfo ci) {
        ((ClearCamouflageStonecuttingRecipe.StonecutterResultSlot) resultContainer)
                .militarybackpack$setExtraResult(ItemStack.EMPTY);
    }

    @Inject(method = "setupResultSlot", at = @At("TAIL"))
    private void militarybackpack$setupExtraResult(int index, CallbackInfo ci) {
        // The recipe holder is now assigned inside a lambda; read the resulting state.
        RecipeHolder<?> recipe = resultContainer.getRecipeUsed();
        if (recipe == null || !(recipe.value() instanceof ClearCamouflageStonecuttingRecipe)
                || resultContainer.isEmpty()) {
            return;
        }
        CamouflageUtil.get(inputSlot.getItem()).ifPresent(camouflage ->
                ((ClearCamouflageStonecuttingRecipe.StonecutterResultSlot) resultContainer)
                        .militarybackpack$setExtraResult(
                                ModItems.CAMOUFLAGES.get(camouflage).get().getDefaultInstance()));
    }
}
