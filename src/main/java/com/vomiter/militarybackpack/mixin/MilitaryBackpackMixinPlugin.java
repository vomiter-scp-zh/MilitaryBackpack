package com.vomiter.militarybackpack.mixin;

import com.vomiter.militarybackpack.compat.ScorchedGunsPort;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class MilitaryBackpackMixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith("com.vomiter.militarybackpack.mixin.compat.scg.")) {
            return LoadingModList.get().getModFileById("scguns") != null
                    && !ScorchedGunsPort.isElmoPort();
        }
        if (mixinClassName.contains(".compat.")){
            if (mixinClassName.contains(".compat.taczmagazines.") && LoadingModList.get().getModFileById("taczmagazines") == null){
                return false;
            }
            if (mixinClassName.contains("compat.tacz_no_magazine")){
                return LoadingModList.get().getModFileById("tacz") != null && LoadingModList.get().getModFileById("taczmagazines") == null;
            }
        }
        return true;
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
