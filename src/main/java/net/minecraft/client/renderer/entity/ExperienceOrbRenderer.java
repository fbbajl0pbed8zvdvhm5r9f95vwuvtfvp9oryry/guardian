package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class ExperienceOrbRenderer extends EntityRenderer<ExperienceOrb> {
    private static final ResourceLocation EXPERIENCE_ORB_LOCATION = new ResourceLocation("textures/entity/experience_orb.png");
    private static final RenderType RENDER_TYPE = RenderType.itemEntityTranslucentCull(EXPERIENCE_ORB_LOCATION);

    public ExperienceOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    protected int getBlockLightLevel(ExperienceOrb entity, BlockPos pos) {
        return Mth.clamp(super.getBlockLightLevel(entity, pos) + 7, 0, 15);
    }

    public void render(ExperienceOrb entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        matrixStack.pushPose();
        int i = entity.getIcon();
        float f = (i % 4 * 16 + 0) / 64.0F;
        float g = (i % 4 * 16 + 16) / 64.0F;
        float h = (i / 4 * 16 + 0) / 64.0F;
        float j = (i / 4 * 16 + 16) / 64.0F;
        float k = 1.0F;
        float l = 0.5F;
        float m = 0.25F;
        float n = 255.0F;
        float o = (entity.tickCount + partialTicks) / 2.0F;
        int p = (int)((Mth.sin(o + 0.0F) + 1.0F) * 0.5F * 255.0F);
        int q = 255;
        int r = (int)((Mth.sin(o + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * 255.0F);
        matrixStack.translate(0.0F, 0.1F, 0.0F);
        matrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        matrixStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        float s = 0.3F;
        matrixStack.scale(0.3F, 0.3F, 0.3F);
        VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
        PoseStack.Pose pose = matrixStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        vertex(vertexConsumer, matrix4f, matrix3f, -0.5F, -0.25F, p, 255, r, f, j, packedLight);
        vertex(vertexConsumer, matrix4f, matrix3f, 0.5F, -0.25F, p, 255, r, g, j, packedLight);
        vertex(vertexConsumer, matrix4f, matrix3f, 0.5F, 0.75F, p, 255, r, g, h, packedLight);
        vertex(vertexConsumer, matrix4f, matrix3f, -0.5F, 0.75F, p, 255, r, f, h, packedLight);
        matrixStack.popPose();
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
    }

    private static void vertex(
        VertexConsumer consumer,
        Matrix4f matrix,
        Matrix3f matrixNormal,
        float x,
        float y,
        int red,
        int green,
        int blue,
        float texU,
        float texV,
        int packedLight
    ) {
        consumer.vertex(matrix, x, y, 0.0F)
            .color(red, green, blue, 128)
            .uv(texU, texV)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(packedLight)
            .normal(matrixNormal, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(ExperienceOrb entity) {
        return EXPERIENCE_ORB_LOCATION;
    }
}

