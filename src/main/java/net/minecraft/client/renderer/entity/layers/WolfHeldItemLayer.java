package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

@Environment(EnvType.CLIENT)
public class WolfHeldItemLayer extends RenderLayer<WolfRenderState, WolfModel> {
    public WolfHeldItemLayer(RenderLayerParent<WolfRenderState, WolfModel> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, WolfRenderState wolfRenderState, float f, float g) {
        ItemStackRenderState itemStackRenderState = wolfRenderState.heldItem;
        if (!itemStackRenderState.isEmpty()) {
            boolean bl = wolfRenderState.isBaby;
            poseStack.pushPose();
            poseStack.translate(this.getParentModel().head.x / 16.0F, this.getParentModel().head.y / 16.0F, this.getParentModel().head.z / 16.0F);
            if (bl) {
                float h = 0.75F;
                poseStack.scale(0.75F, 0.75F, 0.75F);
            }

            poseStack.mulPose(Axis.ZP.rotation(wolfRenderState.headRollAngle));
            poseStack.mulPose(Axis.YP.rotationDegrees(f));
            poseStack.mulPose(Axis.XP.rotationDegrees(g));
            if (wolfRenderState.isBaby) {
                poseStack.translate(0.27F, 0.19F, -0.45F);
            } else {
                poseStack.translate(0.22F, 0.12F, -0.35F);
            }

            poseStack.mulPose(Axis.YP.rotationDegrees(30.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            itemStackRenderState.render(poseStack, multiBufferSource, i, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
    }
}

