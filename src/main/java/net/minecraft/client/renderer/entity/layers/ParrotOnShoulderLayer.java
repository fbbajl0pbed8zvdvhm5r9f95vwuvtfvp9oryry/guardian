package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.animal.Parrot;

@Environment(EnvType.CLIENT)
public class ParrotOnShoulderLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
    private final ParrotModel model;

    public ParrotOnShoulderLayer(RenderLayerParent<PlayerRenderState, PlayerModel> renderLayerParent, EntityModelSet entityModelSet) {
        super(renderLayerParent);
        this.model = new ParrotModel(entityModelSet.bakeLayer(ModelLayers.PARROT));
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, PlayerRenderState playerRenderState, float f, float g) {
        Parrot.Variant variant = playerRenderState.parrotOnLeftShoulder;
        if (variant != null) {
            this.submitOnShoulder(poseStack, submitNodeCollector, i, playerRenderState, variant, f, g, true);
        }

        Parrot.Variant variant2 = playerRenderState.parrotOnRightShoulder;
        if (variant2 != null) {
            this.submitOnShoulder(poseStack, submitNodeCollector, i, playerRenderState, variant2, f, g, false);
        }
    }

    private void submitOnShoulder(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        PlayerRenderState playerRenderState,
        Parrot.Variant variant,
        float f,
        float g,
        boolean bl
    ) {
        poseStack.pushPose();
        poseStack.translate(bl ? 0.4F : -0.4F, playerRenderState.isCrouching ? -1.3F : -1.5F, 0.0F);
        ParrotRenderState parrotRenderState = new ParrotRenderState();
        parrotRenderState.pose = ParrotModel.Pose.ON_SHOULDER;
        parrotRenderState.ageInTicks = playerRenderState.ageInTicks;
        parrotRenderState.walkAnimationPos = playerRenderState.walkAnimationPos;
        parrotRenderState.walkAnimationSpeed = playerRenderState.walkAnimationSpeed;
        parrotRenderState.yRot = f;
        parrotRenderState.xRot = g;
        submitNodeCollector.submitModel(
            this.model,
            parrotRenderState,
            poseStack,
            this.model.renderType(ParrotRenderer.getVariantTexture(variant)),
            i,
            OverlayTexture.NO_OVERLAY,
            playerRenderState.outlineColor,
            null
        );
        poseStack.popPose();
    }
}

