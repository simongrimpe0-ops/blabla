package de.kombimod.mixin;

import de.kombimod.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void kombimod$render(ItemEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                 VertexConsumerProvider vertices, int light, CallbackInfo ci) {
        if (!Config.get.loot) return;
        String id = Registries.ITEM.getId(entity.getStack().getItem()).toString();
        Config.Loot loot = Config.get.lootItems.getOrDefault(id, Config.get.lootAll);
        if (loot.mode == 0 && loot.scale == 1f) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        ModelTransformationMode mode = ModelTransformationMode.GROUND;

        matrices.push();
        matrices.translate(0, 0.25 * loot.scale, 0);
        if (loot.mode == 1) {          // 2D zur Kamera
            matrices.multiply(mc.gameRenderer.getCamera().getRotation());
            matrices.scale(0.5f, 0.5f, 0.5f);
            mode = ModelTransformationMode.GUI;
        } else if (loot.mode == 2) {   // 3D zur Kamera
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
        } else if (loot.mode == 3) {   // flach am Boden
            matrices.translate(0, -0.23 * loot.scale, 0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            matrices.scale(0.5f, 0.5f, 0.5f);
            mode = ModelTransformationMode.FIXED;
        } else {                       // normal, nur andere Größe
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(entity.getRotation(tickDelta)));
        }
        matrices.scale(loot.scale, loot.scale, loot.scale);
        mc.getItemRenderer().renderItem(entity.getStack(), mode, light, OverlayTexture.DEFAULT_UV,
                matrices, vertices, entity.getWorld(), entity.getId());
        matrices.pop();
        ci.cancel();
    }
}
