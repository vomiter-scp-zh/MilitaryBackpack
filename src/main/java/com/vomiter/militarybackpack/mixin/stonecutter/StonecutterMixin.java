package com.vomiter.militarybackpack.mixin.stonecutter;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.militarybackpack.MilitaryBackpack;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import com.vomiter.militarybackpack.common.camouflage.ClearCamouflageStonecuttingRecipe;
import com.vomiter.militarybackpack.common.registry.ModItems;
import com.vomiter.militarybackpack.network.ModNetwork;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StonecutterMenu.class)
public abstract class StonecutterMixin extends AbstractContainerMenu {
    @Shadow
    private ItemStack input;

    @Shadow
    @Final
    private Slot inputSlot;

    @Shadow
    @Final
    private ResultContainer resultContainer;

    protected StonecutterMixin(@Nullable MenuType<?> p_38851_, int p_38852_) {
        super(p_38851_, p_38852_);
    }

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("RETURN")
    )
    private void militarybackpack$markResultContainer(
            int containerId,
            Inventory inventory,
            ContainerLevelAccess access,
            CallbackInfo ci
    ) {
        if(resultContainer instanceof ClearCamouflageStonecuttingRecipe.StonecutterResultSlot resultSlot){
            resultSlot.militarybackpack$mark(true);
        }
    }


    @WrapOperation(method = "setupResultSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/world/item/crafting/Recipe;)V"))
    private void militarybackpack$setupResultSlot(ResultContainer instance, Recipe<?> p_40157_, Operation<Void> original){
        original.call(instance, p_40157_);

        var player = militarybackpack$operator.get();
        if(player == null) return;
        if (p_40157_ instanceof ClearCamouflageStonecuttingRecipe){
            if (input.getItem() instanceof BackpackItem && CamouflageUtil.get(input).isPresent()){
                var camouflage = CamouflageUtil.get(input).get();
                MilitaryBackpack.LOGGER.info("CAMOUFLAGE = {}", camouflage);
                var item = ModItems.CAMOUFLAGES.get(camouflage).get().getDefaultInstance();
                MilitaryBackpack.LOGGER.info("ITEM = {}", item);
                ClearCamouflageStonecuttingRecipe.awardsMap.put(player.getUUID(), item);
                //ModNetwork.CHANNEL.sendToServer(new ModNetwork.ExtraAward(player.getUUID(), item));
                return;
            }
        } else{
            MilitaryBackpack.LOGGER.info("CLEARED");
            ClearCamouflageStonecuttingRecipe.awardsMap.remove(player.getUUID());
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.ExtraAward(player.getUUID(), ItemStack.EMPTY));
        }
    }

    @Unique
    ThreadLocal<Player> militarybackpack$operator = new ThreadLocal<>();

    @WrapMethod(method = "clickMenuButton")
    private boolean militarybackpack$clickMenuButton(Player p_40309_, int p_40310_, Operation<Boolean> original){
        try{
            militarybackpack$operator.set(p_40309_);
            return original.call(p_40309_, p_40310_);
        }finally {
            militarybackpack$operator.remove();
        }
    }
}
