package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.world.entity.HumanoidArm;

@Environment(EnvType.CLIENT)
public class ItemInHandLayer<S extends ArmedEntityRenderState, M extends EntityModel<S> & ArmedModel> extends RenderLayer<S, M> {
    public ItemInHandLayer(RenderLayerParent<S, M> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, S armedEntityRenderState, float f, float g) {
        this.renderArmWithItem(armedEntityRenderState, armedEntityRenderState.rightHandItem, HumanoidArm.RIGHT, poseStack, multiBufferSource, i);
        this.renderArmWithItem(armedEntityRenderState, armedEntityRenderState.leftHandItem, HumanoidArm.LEFT, poseStack, multiBufferSource, i);
    }

    protected void renderArmWithItem(
        S armedEntityRenderState,
        ItemStackRenderState itemStackRenderState,
        HumanoidArm humanoidArm,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i
    ) {
        poseStack.pushPose();
        this.getParentModel().translateToHand(humanoidArm, poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        boolean bl = humanoidArm == HumanoidArm.LEFT;
        poseStack.translate((bl ? -1 : 1) / 16.0F, 0.125F, -0.625F);
        if (armedEntityRenderState instanceof PlayerRenderState playerRenderState && playerRenderState.isCampfirePlayer) {
            renderFireHands(0.5F, poseStack, multiBufferSource);
        }

        if (!itemStackRenderState.isEmpty()) {
            itemStackRenderState.render(poseStack, multiBufferSource, i, OverlayTexture.NO_OVERLAY);
        }

        poseStack.popPose();
    }

    public static void renderFireHands(float f, PoseStack poseStack, MultiBufferSource multiBufferSource) {
        TextureAtlasSprite textureAtlasSprite = ModelBakery.FIRE_0.sprite();
        TextureAtlasSprite textureAtlasSprite2 = ModelBakery.FIRE_1.sprite();
        poseStack.pushPose();
        poseStack.scale(f, f, f);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.translate(0.0, -0.2, 0.2);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.veryBrightVeryHotFire(TextureAtlas.LOCATION_BLOCKS));
        PoseStack.Pose pose = poseStack.last();
        float g = 0.5F;
        fireVertex(pose, vertexConsumer, -g, 0.0F, 0.0F, textureAtlasSprite.getU0(), textureAtlasSprite.getV1());
        fireVertex(pose, vertexConsumer, g, 0.0F, 0.0F, textureAtlasSprite.getU1(), textureAtlasSprite.getV1());
        fireVertex(pose, vertexConsumer, g, 1.4F, 0.0F, textureAtlasSprite.getU1(), textureAtlasSprite.getV0());
        fireVertex(pose, vertexConsumer, -g, 1.4F, 0.0F, textureAtlasSprite.getU0(), textureAtlasSprite.getV0());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        fireVertex(pose, vertexConsumer, -g, 0.0F, 0.0F, textureAtlasSprite2.getU0(), textureAtlasSprite2.getV1());
        fireVertex(pose, vertexConsumer, g, 0.0F, 0.0F, textureAtlasSprite2.getU1(), textureAtlasSprite2.getV1());
        fireVertex(pose, vertexConsumer, g, 1.4F, 0.0F, textureAtlasSprite2.getU1(), textureAtlasSprite2.getV0());
        fireVertex(pose, vertexConsumer, -g, 1.4F, 0.0F, textureAtlasSprite2.getU0(), textureAtlasSprite2.getV0());
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        fireVertex(pose, vertexConsumer, -g, 0.0F, 0.0F, textureAtlasSprite.getU0(), textureAtlasSprite.getV1());
        fireVertex(pose, vertexConsumer, g, 0.0F, 0.0F, textureAtlasSprite.getU1(), textureAtlasSprite.getV1());
        fireVertex(pose, vertexConsumer, g, 1.4F, 0.0F, textureAtlasSprite.getU1(), textureAtlasSprite.getV0());
        fireVertex(pose, vertexConsumer, -g, 1.4F, 0.0F, textureAtlasSprite.getU0(), textureAtlasSprite.getV0());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        fireVertex(pose, vertexConsumer, -g, 0.0F, 0.0F, textureAtlasSprite2.getU0(), textureAtlasSprite2.getV1());
        fireVertex(pose, vertexConsumer, g, 0.0F, 0.0F, textureAtlasSprite2.getU1(), textureAtlasSprite2.getV1());
        fireVertex(pose, vertexConsumer, g, 1.4F, 0.0F, textureAtlasSprite2.getU1(), textureAtlasSprite2.getV0());
        fireVertex(pose, vertexConsumer, -g, 1.4F, 0.0F, textureAtlasSprite2.getU0(), textureAtlasSprite2.getV0());
        poseStack.popPose();
    }

    private static void fireVertex(PoseStack.Pose pose, VertexConsumer vertexConsumer, float f, float g, float h, float i, float j) {
        vertexConsumer.addVertex(pose, f, g, h).setColor(-1).setUv(i, j).setUv1(0, 10).setLight(240).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}

