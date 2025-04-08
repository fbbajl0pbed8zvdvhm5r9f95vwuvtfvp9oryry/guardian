package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.state.pip.GuiSkinRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

@Environment(EnvType.CLIENT)
public class GuiSkinRenderer extends PictureInPictureRenderer<GuiSkinRenderState> {
    public GuiSkinRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    @Override
    public Class<GuiSkinRenderState> getRenderStateClass() {
        return GuiSkinRenderState.class;
    }

    protected void renderToTexture(GuiSkinRenderState guiSkinRenderState, PoseStack poseStack) {
        Lighting.setupForEntityInInventory(Axis.XP.rotationDegrees(guiSkinRenderState.rotationX()));
        poseStack.translate(0.0F, -0.0625F, 0.0F);
        poseStack.rotateAround(Axis.XP.rotationDegrees(-guiSkinRenderState.rotationX()), 0.0F, guiSkinRenderState.pivotY(), 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-guiSkinRenderState.rotationY()));
        poseStack.translate(0.0F, -1.501F, 0.0F);
        RenderType renderType = guiSkinRenderState.playerModel().renderType(guiSkinRenderState.texture());
        guiSkinRenderState.playerModel().renderToBuffer(poseStack, this.bufferSource.getBuffer(renderType), 15728880, OverlayTexture.NO_OVERLAY);
    }

    @Override
    protected String getTextureLabel() {
        return "player skin";
    }
}

