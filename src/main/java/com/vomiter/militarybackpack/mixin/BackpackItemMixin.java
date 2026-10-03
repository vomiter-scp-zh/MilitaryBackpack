package com.vomiter.militarybackpack.mixin;

import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {BackpackItem.class, BackpackWrapper.class}, remap = false)
public abstract class BackpackItemMixin {
    // Each target must match exactly one handler in this group.
    @Group(name = "militarybackpack$mainColor", min = 1, max = 1)
    @Inject(method = "getMainColor(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void militarybackpack$getItemMainColor(
            ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        militarybackpack$applyCamouflageTint(stack, cir);
    }

    // 26.1.2's item tint source and block colors read the wrapper directly.
    @Group(name = "militarybackpack$mainColor", min = 1, max = 1)
    @Inject(method = "getMainColor()I", at = @At("RETURN"),
            cancellable = true, require = 0)
    private void militarybackpack$getWrapperMainColor(CallbackInfoReturnable<Integer> cir) {
        militarybackpack$applyCamouflageTint(
                ((IBackpackWrapper) (Object) this).getBackpack(), cir);
    }

    @Unique
    private static void militarybackpack$applyCamouflageTint(
            ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (Camouflage.getCamouflageFromBackpack(stack) == null) {
            return;
        }
        if (!stack.has(ModCoreDataComponents.MAIN_COLOR.get())) {
            cir.setReturnValue(0xFFFFFFFF);
            return;
        }
        cir.setReturnValue(militarybackpack$fadeTint(cir.getReturnValue(), 0.1F));
    }

    @Unique
    private static int militarybackpack$fadeTint(int color, float strength) {
        strength = Mth.clamp(strength, 0.0F, 1.0F);
        int red = color >> 16 & 0xFF;
        int green = color >> 8 & 0xFF;
        int blue = color & 0xFF;
        red = Mth.floor(255.0F - (255.0F - red) * strength);
        green = Mth.floor(255.0F - (255.0F - green) * strength);
        blue = Mth.floor(255.0F - (255.0F - blue) * strength);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }
}
