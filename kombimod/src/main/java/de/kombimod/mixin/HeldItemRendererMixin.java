package de.kombimod.mixin;

import de.kombimod.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void kombimod$push(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                               ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider vertices,
                               int light, CallbackInfo ci) {
        matrices.push();
        if (!Config.get.hands) return;
        Config.Box box = hand == Hand.MAIN_HAND ? Config.get.mainHand : Config.get.offHand;
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1 : -1;
        float px = side * 0.56f, py = -0.52f, pz = -0.72f;
        // Bildschirmanteil -> Einheiten in Handtiefe (Hand-FOV 70)
        var window = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        float height = 1.008f, width = height * window.getScaledWidth() / window.getScaledHeight();
        matrices.translate(px + box.x * width, py - box.y * height, pz);
        matrices.scale(box.scale, box.scale, box.scale);
        matrices.translate(-px, -py, -pz);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void kombimod$pop(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                              ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider vertices,
                              int light, CallbackInfo ci) {
        matrices.pop();
    }

    /** 1.8-Optik: Item sinkt nach einem Schlag nicht durch den Cooldown ab. */
    @Redirect(method = "updateHeldItems", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getAttackCooldownProgress(F)F"))
    private float kombimod$oldHit(ClientPlayerEntity player, float baseTime) {
        return Config.get.oldHit ? 1f : player.getAttackCooldownProgress(baseTime);
    }
}
