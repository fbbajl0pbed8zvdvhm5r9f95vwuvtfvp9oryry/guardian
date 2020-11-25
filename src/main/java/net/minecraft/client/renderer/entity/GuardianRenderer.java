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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class GuardianRenderer extends MobRenderer<Guardian, GuardianModel> {
    private static final ResourceLocation GUARDIAN_LOCATION = new ResourceLocation("textures/entity/guardian.png");
    private static final ResourceLocation GUARDIAN_BEAM_LOCATION = new ResourceLocation("textures/entity/guardian_beam.png");
    private static final RenderType BEAM_RENDER_TYPE;

    public GuardianRenderer(EntityRendererProvider.Context context) {
        this(context, 0.5F, ModelLayers.GUARDIAN);
    }

    protected GuardianRenderer(EntityRendererProvider.Context context, float f, ModelLayerLocation modelLayerLocation) {
        super(context, new GuardianModel(context.bakeLayer(modelLayerLocation)), f);
    }

    public boolean shouldRender(Guardian guardian, Frustum frustum, double d, double e, double f) {
        if (super.shouldRender((Mob)guardian, frustum, d, e, f)) {
            return true;
        } else {
            if (guardian.hasActiveAttackTarget()) {
                LivingEntity livingEntity = guardian.getActiveAttackTarget();
                if (livingEntity != null) {
                    Vec3 vec3 = this.getPosition(livingEntity, (double)livingEntity.getBbHeight() * 0.5, 1.0F);
                    Vec3 vec32 = this.getPosition(guardian, (double)guardian.getEyeHeight(), 1.0F);
                    return frustum.isVisible(new AABB(vec32.x, vec32.y, vec32.z, vec3.x, vec3.y, vec3.z));
                }
            }

            return false;
        }
    }

    private Vec3 getPosition(LivingEntity livingEntity, double d, float f) {
        double e = Mth.lerp((double)f, livingEntity.xOld, livingEntity.getX());
        double g = Mth.lerp((double)f, livingEntity.yOld, livingEntity.getY()) + d;
        double h = Mth.lerp((double)f, livingEntity.zOld, livingEntity.getZ());
        return new Vec3(e, g, h);
    }

    public void render(Guardian guardian, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        super.render((Mob)guardian, f, g, poseStack, multiBufferSource, i);
        LivingEntity livingEntity = guardian.getActiveAttackTarget();
        if (livingEntity != null) {
            float h = guardian.getAttackAnimationScale(g);
            float j = (float)guardian.level.getGameTime() + g;
            float k = j * 0.5F % 1.0F;
            float l = guardian.getEyeHeight();
            poseStack.pushPose();
            poseStack.translate(0.0, (double)l, 0.0);
            Vec3 vec3 = this.getPosition(livingEntity, (double)livingEntity.getBbHeight() * 0.5, g);
            Vec3 vec32 = this.getPosition(guardian, (double)l, g);
            Vec3 vec33 = vec3.subtract(vec32);
            float m = (float)(vec33.length() + 1.0);
            vec33 = vec33.normalize();
            float n = (float)Math.acos(vec33.y);
            float o = (float)Math.atan2(vec33.z, vec33.x);
            poseStack.mulPose(Vector3f.YP.rotationDegrees((1.5707964F - o) * 57.295776F));
            poseStack.mulPose(Vector3f.XP.rotationDegrees(n * 57.295776F));
            int p = true;
            float q = j * 0.05F * -1.5F;
            float r = h * h;
            int s = 64 + (int)(r * 191.0F);
            int t = 32 + (int)(r * 191.0F);
            int u = 128 - (int)(r * 64.0F);
            float v = 0.2F;
            float w = 0.282F;
            float x = Mth.cos(q + 2.3561945F) * 0.282F;
            float y = Mth.sin(q + 2.3561945F) * 0.282F;
            float z = Mth.cos(q + 0.7853982F) * 0.282F;
            float ab = Mth.sin(q + 0.7853982F) * 0.282F;
            float bb = Mth.cos(q + 3.926991F) * 0.282F;
            float cb = Mth.sin(q + 3.926991F) * 0.282F;
            float db = Mth.cos(q + 5.4977875F) * 0.282F;
            float eb = Mth.sin(q + 5.4977875F) * 0.282F;
            float fb = Mth.cos(q + 3.1415927F) * 0.2F;
            float gb = Mth.sin(q + 3.1415927F) * 0.2F;
            float hb = Mth.cos(q + 0.0F) * 0.2F;
            float ib = Mth.sin(q + 0.0F) * 0.2F;
            float jb = Mth.cos(q + 1.5707964F) * 0.2F;
            float kb = Mth.sin(q + 1.5707964F) * 0.2F;
            float lb = Mth.cos(q + 4.712389F) * 0.2F;
            float mb = Mth.sin(q + 4.712389F) * 0.2F;
            float ob = 0.0F;
            float pb = 0.4999F;
            float qb = -1.0F + k;
            float rb = m * 2.5F + qb;
            VertexConsumer vertexConsumer = multiBufferSource.getBuffer(BEAM_RENDER_TYPE);
            PoseStack.Pose pose = poseStack.last();
            Matrix4f matrix4f = pose.pose();
            Matrix3f matrix3f = pose.normal();
            vertex(vertexConsumer, matrix4f, matrix3f, fb, m, gb, s, t, u, 0.4999F, rb);
            vertex(vertexConsumer, matrix4f, matrix3f, fb, 0.0F, gb, s, t, u, 0.4999F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, hb, 0.0F, ib, s, t, u, 0.0F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, hb, m, ib, s, t, u, 0.0F, rb);
            vertex(vertexConsumer, matrix4f, matrix3f, jb, m, kb, s, t, u, 0.4999F, rb);
            vertex(vertexConsumer, matrix4f, matrix3f, jb, 0.0F, kb, s, t, u, 0.4999F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, lb, 0.0F, mb, s, t, u, 0.0F, qb);
            vertex(vertexConsumer, matrix4f, matrix3f, lb, m, mb, s, t, u, 0.0F, rb);
            float sb = 0.0F;
            if (guardian.tickCount % 2 == 0) {
                sb = 0.5F;
            }

            vertex(vertexConsumer, matrix4f, matrix3f, x, m, y, s, t, u, 0.5F, sb + 0.5F);
            vertex(vertexConsumer, matrix4f, matrix3f, z, m, ab, s, t, u, 1.0F, sb + 0.5F);
            vertex(vertexConsumer, matrix4f, matrix3f, db, m, eb, s, t, u, 1.0F, sb);
            vertex(vertexConsumer, matrix4f, matrix3f, bb, m, cb, s, t, u, 0.5F, sb);
            poseStack.popPose();
        }

    }

    private static void vertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, Matrix3f matrix3f, float f, float g, float h, int i, int j, int k, float l, float m) {
        vertexConsumer.vertex(matrix4f, f, g, h).color(i, j, k, 255).uv(l, m).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
    }

    public ResourceLocation getTextureLocation(Guardian guardian) {
        return GUARDIAN_LOCATION;
    }

    static {
        BEAM_RENDER_TYPE = RenderType.entityCutoutNoCull(GUARDIAN_BEAM_LOCATION);
    }
}

