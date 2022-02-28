package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public class BeeStingerLayer<T extends LivingEntity, M extends PlayerModel<T>> extends StuckInBodyLayer<T, M> {
    private static final ResourceLocation BEE_STINGER_LOCATION = new ResourceLocation("textures/entity/bee/bee_stinger.png");

    public BeeStingerLayer(LivingEntityRenderer<T, M> livingEntityRenderer) {
        super(livingEntityRenderer);
    }

    @Override
    protected int numStuck(T entity) {
        return entity.getStingerCount();
    }

    @Override
    protected void renderStuckItem(
        PoseStack poseStack, MultiBufferSource buffer, int packedLight, Entity entity, float f, float partialTick, float ageInTicks, float g
    ) {
        float h = Mth.sqrt(f * f + ageInTicks * ageInTicks);
        float i = (float)(Math.atan2(f, ageInTicks) * 180.0F / (float)Math.PI);
        float j = (float)(Math.atan2(partialTick, h) * 180.0F / (float)Math.PI);
        poseStack.translate(0.0, 0.0, 0.0);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(i - 90.0F));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(j));
        float k = 0.0F;
        float l = 0.125F;
        float m = 0.0F;
        float n = 0.0625F;
        float o = 0.03125F;
        poseStack.mulPose(Vector3f.XP.rotationDegrees(45.0F));
        poseStack.scale(0.03125F, 0.03125F, 0.03125F);
        poseStack.translate(2.5, 0.0, 0.0);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(BEE_STINGER_LOCATION));

        for (int p = 0; p < 4; p++) {
            poseStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f matrix4f = pose.pose();
            Matrix3f matrix3f = pose.normal();
            vertex(vertexConsumer, matrix4f, matrix3f, -4.5F, -1, 0.0F, 0.0F, packedLight);
            vertex(vertexConsumer, matrix4f, matrix3f, 4.5F, -1, 0.125F, 0.0F, packedLight);
            vertex(vertexConsumer, matrix4f, matrix3f, 4.5F, 1, 0.125F, 0.0625F, packedLight);
            vertex(vertexConsumer, matrix4f, matrix3f, -4.5F, 1, 0.0F, 0.0625F, packedLight);
        }
    }

    private static void vertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, Matrix3f matrix3f, float f, int i, float g, float h, int j) {
        vertexConsumer.vertex(matrix4f, f, i, 0.0F)
            .color(255, 255, 255, 255)
            .uv(g, h)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(j)
            .normal(matrix3f, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }
}

