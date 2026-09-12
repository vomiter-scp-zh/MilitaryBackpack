package com.vomiter.militarybackpack.mixin.stonecutter;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import com.vomiter.militarybackpack.common.registry.ModItems;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StonecutterMenu.class)
public abstract class StonecutterMixin extends AbstractContainerMenu {
    @Shadow
    private ItemStack input;

    @Shadow
    @Final
    private ResultContainer resultContainer;

    protected StonecutterMixin(@Nullable MenuType<?> p_38851_, int p_38852_) {
        super(p_38851_, p_38852_);
    }

    @Inject(method = "setupResultSlot", at = @At("HEAD"))
    private void militarybackpack$clearExtraResult(CallbackInfo ci) {
        ((ClearCamouflageStonecuttingRecipe.StonecutterResultSlot) resultContainer)
                .militarybackpack$setExtraResult(ItemStack.EMPTY);
    }


    @WrapOperation(method = "setupResultSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/world/item/crafting/RecipeHolder;)V"))
    private void militarybackpack$setupResultSlot(ResultContainer instance, RecipeHolder<?> recipeHolder, Operation<Void> original){
        original.call(instance, recipeHolder);

        Recipe<?> recipe = recipeHolder.value();
        if (recipe instanceof ClearCamouflageStonecuttingRecipe){
            if (input.getItem() instanceof BackpackItem && CamouflageUtil.get(input).isPresent()){
                var camouflage = CamouflageUtil.get(input).get();
                var item = ModItems.CAMOUFLAGES.get(camouflage).get().getDefaultInstance();
                ((ClearCamouflageStonecuttingRecipe.StonecutterResultSlot) instance)
                        .militarybackpack$setExtraResult(item);
            }
        }
    }
}
