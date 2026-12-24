package de.kombimod.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import de.kombimod.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Verschiebt und skaliert die Totem-Animation. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "renderFloatingItem", at = @At("HEAD"))
    private void kombimod$push(DrawContext context, float tickDelta, CallbackInfo ci) {
        context.draw();
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        if (Config.get.totemEdit) {
            Config.Box box = Config.get.totem;
            float cx = context.getScaledWindowWidth() / 2f, cy = context.getScaledWindowHeight() / 2f;
            stack.translate(cx + box.x * cx * 2, cy + box.y * cy * 2, 0);
            stack.scale(box.scale, box.scale, 1);
            stack.translate(-cx, -cy, 0);
        }
        RenderSystem.applyModelViewMatrix();
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"))
    private void kombimod$pop(DrawContext context, float tickDelta, CallbackInfo ci) {
        context.draw();
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
    }
}
