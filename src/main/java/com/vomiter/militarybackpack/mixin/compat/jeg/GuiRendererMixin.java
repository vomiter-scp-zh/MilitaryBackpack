package com.vomiter.militarybackpack.mixin.compat.jeg;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vomiter.militarybackpack.compat.JEGCompat;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import ttv.migami.jeg.client.render.GuiRenderer;

@Mixin(value = GuiRenderer.class, remap = false)
public class GuiRendererMixin {
    @WrapMethod(method = "onRenderGameOverlay")
    private static void militarybackpack$onRenderGameOverlay(RenderGuiOverlayEvent.Post event, Operation<Void> original){
        try {
            JEGCompat.isJEGRenderingGUI.set(true);
            original.call(event);
        } finally {
            JEGCompat.isJEGRenderingGUI.remove();
        }
    }
}
