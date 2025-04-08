package net.minecraft.client.gui.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

@Environment(EnvType.CLIENT)
public class PlayerSkinGuiElementRenderer extends SpecialGuiElementRenderer<PlayerSkinGuiElementRenderState> {
    public PlayerSkinGuiElementRenderer(VertexConsumerProvider.Immediate immediate) {
        super(immediate);
    }

    @Override
    public Class<PlayerSkinGuiElementRenderState> getClass() {
        return PlayerSkinGuiElementRenderState.class;
    }

    protected void render(PlayerSkinGuiElementRenderState playerSkinGuiElementRenderState, MatrixStack matrixStack) {
        DiffuseLighting.rotateGuiShaderLighting(RotationAxis.POSITIVE_X.rotationDegrees(playerSkinGuiElementRenderState.xRotation()));
        matrixStack.translate(0.0F, -0.0625F, 0.0F);
        matrixStack.multiply(
            RotationAxis.POSITIVE_X.rotationDegrees(-playerSkinGuiElementRenderState.xRotation()), 0.0F, playerSkinGuiElementRenderState.yPivot(), 0.0F
        );
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-playerSkinGuiElementRenderState.yRotation()));
        matrixStack.translate(0.0F, -1.501F, 0.0F);
        RenderLayer renderLayer = playerSkinGuiElementRenderState.playerModel().getLayer(playerSkinGuiElementRenderState.texture());
        playerSkinGuiElementRenderState.playerModel().render(matrixStack, this.vertexConsumers.getBuffer(renderLayer), 15728880, OverlayTexture.DEFAULT_UV);
    }

    @Override
    protected String getName() {
        return "player skin";
    }
}

