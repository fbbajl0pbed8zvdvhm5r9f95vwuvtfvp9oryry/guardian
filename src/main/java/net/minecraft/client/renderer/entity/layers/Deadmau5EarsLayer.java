package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class Deadmau5EarsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public Deadmau5EarsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        AbstractClientPlayer livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if ("deadmau5".equals(livingEntity.getName().getString()) && livingEntity.isSkinLoaded() && !livingEntity.isInvisible()) {
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entitySolid(livingEntity.getSkinTextureLocation()));
            int i = LivingEntityRenderer.getOverlayCoords(livingEntity, 0.0F);

            for (int j = 0; j < 2; j++) {
                float f = Mth.lerp(partialTicks, livingEntity.yRotO, livingEntity.getYRot())
                    - Mth.lerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot);
                float g = Mth.lerp(partialTicks, livingEntity.xRotO, livingEntity.getXRot());
                matrixStack.pushPose();
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(f));
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(g));
                matrixStack.translate(0.375F * (j * 2 - 1), 0.0, 0.0);
                matrixStack.translate(0.0, -0.375, 0.0);
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(-g));
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(-f));
                float h = 1.3333334F;
                matrixStack.scale(1.3333334F, 1.3333334F, 1.3333334F);
                this.getParentModel().renderEars(matrixStack, vertexConsumer, packedLight, i);
                matrixStack.popPose();
            }
        }
    }
}

