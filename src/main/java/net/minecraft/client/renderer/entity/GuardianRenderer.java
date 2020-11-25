package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class GuardianRenderer extends MobRenderer<Guardian, GuardianModel> {
    private static final ResourceLocation GUARDIAN_LOCATION = new ResourceLocation("textures/entity/guardian.png");
    private static final ResourceLocation GUARDIAN_BEAM_LOCATION = new ResourceLocation("textures/entity/guardian_beam.png");
    private static final RenderType BEAM_RENDER_TYPE = RenderType.entityCutoutNoCull(GUARDIAN_BEAM_LOCATION);

    public GuardianRenderer(EntityRendererProvider.Context context) {
        this(context, 0.5F, ModelLayers.GUARDIAN);
    }

    protected GuardianRenderer(EntityRendererProvider.Context context, float f, ModelLayerLocation modelLayerLocation) {
        super(context, new GuardianModel(context.bakeLayer(modelLayerLocation)), f);
    }

    public boolean shouldRender(Guardian guardian, Frustum frustum, double d, double e, double f) {
        if (super.shouldRender(guardian, frustum, d, e, f)) {
            return true;
        }

        if (guardian.hasActiveAttackTarget()) {
            LivingEntity livingEntity = guardian.getActiveAttackTarget();
            if (livingEntity != null) {
                Vec3 vec3 = this.getPosition(livingEntity, livingEntity.getBbHeight() * 0.5, 1.0F);
                Vec3 vec32 = this.getPosition(guardian, guardian.getEyeHeight(), 1.0F);
                return frustum.isVisible(new AABB(vec32.x, vec32.y, vec32.z, vec3.x, vec3.y, vec3.z));
            }
        }

        return false;
    }

    private Vec3 getPosition(LivingEntity livingEntity, double d, float f) {
        double e = Mth.lerp(f, livingEntity.xOld, livingEntity.getX());
        double g = Mth.lerp(f, livingEntity.yOld, livingEntity.getY()) + d;
        double h = Mth.lerp(f, livingEntity.zOld, livingEntity.getZ());
        return new Vec3(e, g, h);
    }

    public void render(Guardian guardian, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        super.render(guardian, f, g, poseStack, multiBufferSource, i);
        LivingEntity livingEntity = guardian.getActiveAttackTarget();
        if (livingEntity != null) {
            float h = guardian.getAttackAnimationScale(g);
            float j = (float)guardian.level.getGameTime() + g;
            float k = j * 0.5F % 1.0F;
            float l = guardian.getEyeHeight();
            poseStack.pushPose();
            poseStack.translate(0.0, l, 0.0);
            Vec3 vec3 = this.getPosition(livingEntity, livingEntity.getBbHeight() * 0.5, g);
            Vec3 vec32 = this.getPosition(guardian, l, g);
            Vec3 vec33 = vec3.subtract(vec32);
            float m = (float)(vec33.length() + 1.0);
            vec33 = vec33.normalize();
            float n = (float)Math.acos(vec33.y);
            float o = (float)Math.atan2(vec33.z, vec33.x);
            poseStack.mulPose(Vector3f.YP.rotationDegrees(((float) (Math.PI / 2) - o) * (180.0F / (float)Math.PI)));
            poseStack.mulPose(Vector3f.XP.rotationDegrees(n * (180.0F / (float)Math.PI)));
            int p = 1;
            float q = j * 0.05F * -1.5F;
            float r = h * h;
            int s = 64 + (int)(r * 191.0F);
            int t = 32 + (int)(r * 191.0F);
            int u = 128 - (int)(r * 64.0F);
            float v = 0.2F;
            float w = 0.282F;
            float x = Mth.cos(q + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float y = Mth.sin(q + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float z = Mth.cos(q + (float) (Math.PI / 4)) * 0.282F;
            float ab = Mth.sin(q + (float) (Math.PI / 4)) * 0.282F;
            float bb = Mth.cos(q + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float cb = Mth.sin(q + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float db = Mth.cos(q + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float eb = Mth.sin(q + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float fb = Mth.cos(q + (float) Math.PI) * 0.2F;
            float gb = Mth.sin(q + (float) Math.PI) * 0.2F;
            float hb = Mth.cos(q + 0.0F) * 0.2F;
            float ib = Mth.sin(q + 0.0F) * 0.2F;
            float jb = Mth.cos(q + (float) (Math.PI / 2)) * 0.2F;
            float kb = Mth.sin(q + (float) (Math.PI / 2)) * 0.2F;
            float lb = Mth.cos(q + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float mb = Mth.sin(q + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float nb = m;
            float ob = 0.0F;
            float pb = 0.4999F;
            float qb = -1.0F + k;
            float rb = m * 2.5F + qb;
            VertexConsumer vertexConsumer = multiBufferSource.getBuffer(BEAM_RENDER_TYPE);
            PoseStack.Pose pose = poseStack.last();
            Matrix4f matrix4f = pose.pose();
            Matrix3f matrix3f = pose.normal();
            vertex(vertexConsumer, matrix4f, matrix3f, fb, nb, gb, s, t, u, 0.4999F, rb);
            vertex(vertexConsumer, matrix4f, matrix3f, fb, 0.0F, gb, s, t, u, 0.4999F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, hb, 0.0F, ib, s, t, u, 0.0F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, hb, nb, ib, s, t, u, 0.0F, rb);
            vertex(vertexConsumer, matrix4f, matrix3f, jb, nb, kb, s, t, u, 0.4999F, rb);
            vertex(vertexConsumer, matrix4f, matrix3f, jb, 0.0F, kb, s, t, u, 0.4999F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, lb, 0.0F, mb, s, t, u, 0.0F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, lb, nb, mb, s, t, u, 0.0F, rb);
            float sb = 0.0F;
            if (guardian.tickCount % 2 == 0) {
                sb = 0.5F;
            }

            vertex(vertexConsumer, matrix4f, matrix3f, x, nb, y, s, t, u, 0.5F, sb + 0.5F);
            vertex(vertexConsumer, matrix4f, matrix3f, z, nb, ab, s, t, u, 1.0F, sb + 0.5F);
            vertex(vertexConsumer, matrix4f, matrix3f, db, nb, eb, s, t, u, 1.0F, sb);
            vertex(vertexConsumer, matrix4f, matrix3f, bb, nb, cb, s, t, u, 0.5F, sb);
            poseStack.popPose();
        }
    }

    private static void vertex(
        VertexConsumer vertexConsumer, Matrix4f matrix4f, Matrix3f matrix3f, float f, float g, float h, int i, int j, int k, float l, float m
    ) {
        vertexConsumer.vertex(matrix4f, f, g, h)
            .color(i, j, k, 255)
            .uv(l, m)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(15728880)
            .normal(matrix3f, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    public ResourceLocation getTextureLocation(Guardian guardian) {
        return GUARDIAN_LOCATION;
    }
}

