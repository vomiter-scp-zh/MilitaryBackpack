package com.vomiter.militarybackpack.mixin.compat.irons.spellbullet;

import com.ironsspellbullet.client.ClientEvents;
import com.ironsspellbullet.client.gui.SpellWheelOption;
import com.ironsspellbullet.event.ReloadHelper;
import com.ironsspellbullet.spell.SpellBulletEffectHandler;
import com.ironsspellbullet.spell.SpellProjectileFactory;
import com.llamalad7.mixinextras.sugar.Local;
import com.vomiter.militarybackpack.common.upgrade.AmmoUpgradeWrapper;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mixin(ClientEvents.ClientGameEvents.class)
public class ISBClientEventMixin {

    @Shadow
    public static boolean isHoldingShotgun(Player player) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Inject(
            method = "getAvailableOptions",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getInventory()Lnet/minecraft/world/entity/player/Inventory;",
                    ordinal = 0,
                    remap = true
            )
    )
    private static void mbp$getOptions(
            Player player,
            CallbackInfoReturnable<List<SpellWheelOption>> cir,
            @Local(name = "distinctSpells") Map<String, SpellData> distinctSpells,
            @Local(name = "spellCounts") Map<String, Integer> spellCounts,
            @Local(name = "i") int inventoryIndex
    ) {
        if (inventoryIndex != 0) return;
        AmmoUpgradeWrapper.processBackpackAmmo(
                player,
                Integer.MAX_VALUE,
                ReloadHelper::isSpellBullet,
                ((ammoStack, requestedAmount) -> {
                    boolean holdingShotgun = isHoldingShotgun(player);
                    boolean isCreative = player.hasInfiniteMaterials();

                    SpellData data = ReloadHelper.getSpellData(ammoStack);
                    if (data != null && data.getSpell() != null && !SpellBulletEffectHandler.isMobilityOrTeleportSpell(data.getSpell())) {
                        AbstractSpell spell = data.getSpell();
                        if (!holdingShotgun || SpellProjectileFactory.isAllowedInShotgun(spell)) {
                            String id = spell.getSpellResource().toString();
                            distinctSpells.putIfAbsent(id, data);
                            spellCounts.put(id, spellCounts.getOrDefault(id, 0) + (isCreative ? 999 : ammoStack.getCount()));
                        }
                    }
                    return 0;
                })
        );
    }
}