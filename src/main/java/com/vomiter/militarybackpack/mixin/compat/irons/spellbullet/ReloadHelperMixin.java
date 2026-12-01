package com.vomiter.militarybackpack.mixin.compat.irons.spellbullet;

import com.ironsspellbullet.component.ModDataComponents;
import com.ironsspellbullet.component.SpellChamberData;
import com.ironsspellbullet.event.ActiveSpellBulletManager;
import com.ironsspellbullet.event.ReloadHelper;
import com.ironsspellbullet.spell.SpellProjectileFactory;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import io.redspace.irons_artifice.item.BulletContainerItem;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.item.MagazineContents;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ReloadHelper.class)
public class ReloadHelperMixin {
    @Shadow
    public static boolean isNormalBullet(ItemStack stack) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Shadow
    public static boolean isSpellBullet(ItemStack stack) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Shadow
    public static boolean matchesSpell(ItemStack stack, String spellId) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Shadow
    public static boolean isShotgun(ItemStack stack) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Shadow
    public static SpellData getSpellData(ItemStack stack) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @WrapMethod(method = "countSpecificBullets", remap = false)
    private static int mbp$countBullets(Player player, String activeBulletId, Operation<Integer> original){
        int og = original.call(player, activeBulletId);
        AmmoUpgradeWrapper.requestBackpackSync(player);
        return og + AmmoUpgradeWrapper.processBackpackAmmo(player, Integer.MAX_VALUE, true, stack -> {
            if ("normal".equals(activeBulletId)){
                return isNormalBullet(stack);
            } else {
                return  !stack.isEmpty() && isSpellBullet(stack) && matchesSpell(stack, activeBulletId);
            }
        });
    }

    @Inject(method = "smartConsumeAndRecord", remap = false, at = @At("RETURN"))
    private static void mbp$consume(Player player, ItemStack gunStack, int amount, CallbackInfo ci){
        if (gunStack.getItem() instanceof GunItem gunItem){
            MagazineContents magazine = GunItem.getMagazine(gunStack);
            int missing = magazine.missing(gunItem.magazineCapacity());
            SpellChamberData existingChamber = gunStack.getOrDefault(ModDataComponents.LOADED_SPELLS.get(), SpellChamberData.EMPTY);
            List<SpellChamberData.SpellSlotEntry> consumedEntries = new ArrayList();
            String activeSelected = ActiveSpellBulletManager.getSelectedSpell(player.getUUID());
            if (!"normal".equals(activeSelected) && isShotgun(gunStack)) {
                AbstractSpell spell = SpellRegistry.getSpell(ResourceLocation.parse(activeSelected));
                if (!SpellProjectileFactory.isAllowedInShotgun(spell)) {
                    activeSelected = "normal";
                }
            }

            String finalActiveSelected = activeSelected;
            AmmoUpgradeWrapper.processBackpackAmmo(player, missing, stack -> {
                if ("normal".equals(finalActiveSelected)){
                    return isNormalBullet(stack);
                } else {
                    return  isSpellBullet(stack) && matchesSpell(stack, finalActiveSelected);
                }
            }, ((ammoStack, requestedAmount) -> {
                int take = Math.min(requestedAmount, ammoStack.getCount());
                if ("normal".equals(finalActiveSelected)){
                    if (isNormalBullet(ammoStack)){
                        ammoStack.shrink(take);
                        for(int j = 0; j < take; ++j) {
                            consumedEntries.add(SpellChamberData.SpellSlotEntry.EMPTY);
                        }
                        return take;
                    } else if (ammoStack.getItem() instanceof BulletContainerItem){
                        int drained = BulletContainerItem.drain(ammoStack, requestedAmount);
                        for(int j = 0; j < drained; ++j) {
                            consumedEntries.add(SpellChamberData.SpellSlotEntry.EMPTY);
                        }
                        return drained;
                    }
                } else if (isSpellBullet(ammoStack) && matchesSpell(ammoStack, finalActiveSelected)) {
                        SpellData spellData = getSpellData(ammoStack);
                        SpellChamberData.SpellSlotEntry entry = SpellChamberData.SpellSlotEntry.fromSpellData(spellData);

                        for(int j = 0; j < take; ++j) {
                            consumedEntries.add(entry);
                        }

                        ammoStack.shrink(take);
                        return take;
                    }
                return 0;
            }));
            gunStack.set(ModDataComponents.LOADED_SPELLS.get(), existingChamber.withAdded(consumedEntries));
        }
    }
}
