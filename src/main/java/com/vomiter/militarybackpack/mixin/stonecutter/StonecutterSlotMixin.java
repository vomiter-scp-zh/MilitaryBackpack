package com.vomiter.militarybackpack.mixin.stonecutter;

import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Slot.class)
public abstract class StonecutterSlotMixin {
    @Shadow
    @Final
    public Container container;

    @Shadow
    public abstract boolean mayPlace(ItemStack p_40231_);

    @Inject(method = "onTake", at = @At("HEAD"))
    private void militarybackpack$take(Player player, ItemStack p_150646_, CallbackInfo ci){
        if(this.container instanceof ClearCamouflageStonecuttingRecipe.StonecutterResultSlot resultSlot && resultSlot.militarybackpack$mark()){
            var award = ClearCamouflageStonecuttingRecipe.awardsMap.get(player.getUUID());
            MilitaryBackpack.LOGGER.info("award = {}", award);
            MilitaryBackpack.LOGGER.info("map ={}", ClearCamouflageStonecuttingRecipe.awardsMap);
            if(!player.level().isClientSide()){
                Optional.ofNullable(ClearCamouflageStonecuttingRecipe.awardsMap.get(player.getUUID()))
                        .ifPresent(player::addItem);
                ClearCamouflageStonecuttingRecipe.awardsMap.remove(player.getUUID());
            }

        }
    }
}
