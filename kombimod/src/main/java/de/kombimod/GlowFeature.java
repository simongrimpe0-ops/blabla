package de.kombimod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Farbige Hülle um Spieler. Mit Tiefentest, also hinter Wänden nicht sichtbar. */
public class GlowFeature extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final Identifier WHITE = Identifier.of("kombimod", "textures/white.png");

    public GlowFeature(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light, AbstractClientPlayerEntity player,
                       float limbAngle, float limbDistance, float tickDelta, float progress, float headYaw, float headPitch) {
        Config c = Config.get;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!c.glow || mc.player == null || player.isInvisible()) return;
        if (player == mc.player && !c.glowSelf) return;
        if (mc.player.distanceTo(player) > c.range) return;
        Integer own = c.names.get(player.getGameProfile().getName().toLowerCase());
        if (own == null && c.glowOnlyList) return;
        int rgb = own != null ? own : java.awt.Color.HSBtoRGB(c.hue, c.sat, c.bright);

        matrices.push();
        matrices.translate(0, 0.75, 0);
        matrices.scale(1.06f, 1.04f, 1.06f);
        matrices.translate(0, -0.75, 0);
        getContextModel().render(matrices, vertices.getBuffer(RenderLayer.getEntityTranslucentEmissive(WHITE)),
                15728880, OverlayTexture.DEFAULT_UV, (rgb & 0xFFFFFF) | 0x66000000);
        matrices.pop();
    }
}
