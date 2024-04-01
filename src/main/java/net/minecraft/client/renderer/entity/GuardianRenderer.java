package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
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
    private static final ResourceLocation TOXIFIN_LOCATION = new ResourceLocation("textures/entity/toxifin.png");
    private static final ResourceLocation GUARDIAN_BEAM_LOCATION = new ResourceLocation("textures/entity/guardian_beam.png");
    public static final ResourceLocation TOXIFIN_BEAM_LOCATION = new ResourceLocation("textures/entity/toxifin_beam.png");

    public GuardianRenderer(EntityRendererProvider.Context context, ModelLayerLocation modelLayerLocation) {
        this(context, 0.5F, modelLayerLocation);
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
        boolean bl = guardian.isToxic();
        if (livingEntity != null) {
            float h = guardian.getAttackAnimationScale(g);
            float j = guardian.getClientSideAttackTime() + g;
            float k = j * (bl ? 0.15F : 0.5F) % 1.0F;
            float l = guardian.getEyeHeight();
            poseStack.pushPose();
            poseStack.translate(0.0F, l, 0.0F);
            Vec3 vec3 = this.getPosition(livingEntity, livingEntity.getBbHeight() * 0.5, g);
            Vec3 vec32 = this.getPosition(guardian, l, g);
            Vec3 vec33 = vec3.subtract(vec32);
            float m = (float)(vec33.length() + (bl ? 0.1 : 1.0));
            vec33 = vec33.normalize();
            float n = (float)Math.acos(vec33.y);
            float o = (float)Math.atan2(vec33.z, vec33.x);
            poseStack.mulPose(Axis.YP.rotationDegrees(((float) (Math.PI / 2) - o) * (180.0F / (float)Math.PI)));
            poseStack.mulPose(Axis.XP.rotationDegrees(n * (180.0F / (float)Math.PI)));
            int p = 1;
            float q = j * 0.05F * -1.5F;
            float r = h * h;
            int s;
            int t;
            int u;
            if (bl) {
                s = 255 - (int)(r * 127.0F);
                t = 255;
                u = 255 - (int)(r * 127.0F);
            } else {
                s = 64 + (int)(r * 191.0F);
                t = 32 + (int)(r * 191.0F);
                u = 128 - (int)(r * 64.0F);
            }

            float y = 0.2F;
            float z = 0.282F;
            float ab = Mth.cos(q + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float bb = Mth.sin(q + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float cb = Mth.cos(q + (float) (Math.PI / 4)) * 0.282F;
            float db = Mth.sin(q + (float) (Math.PI / 4)) * 0.282F;
            float eb = Mth.cos(q + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float fb = Mth.sin(q + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float gb = Mth.cos(q + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float hb = Mth.sin(q + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float ib = Mth.cos(q + (float) Math.PI) * 0.2F;
            float jb = Mth.sin(q + (float) Math.PI) * 0.2F;
            float kb = Mth.cos(q + 0.0F) * 0.2F;
            float lb = Mth.sin(q + 0.0F) * 0.2F;
            float mb = Mth.cos(q + (float) (Math.PI / 2)) * 0.2F;
            float nb = Mth.sin(q + (float) (Math.PI / 2)) * 0.2F;
            float ob = Mth.cos(q + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float pb = Mth.sin(q + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float qb = m;
            float rb = 0.0F;
            float sb = 0.4999F;
            float tb = -1.0F + k;
            float ub = m * 2.5F + tb;
            VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull(bl ? TOXIFIN_BEAM_LOCATION : GUARDIAN_BEAM_LOCATION));
            PoseStack.Pose pose = poseStack.last();
            vertex(vertexConsumer, pose, ib, qb, jb, s, t, u, 0.4999F, ub);
            vertex(vertexConsumer, pose, ib, 0.0F, jb, s, t, u, 0.4999F, tb);
            vertex(vertexConsumer, pose, kb, 0.0F, lb, s, t, u, 0.0F, tb);
            vertex(vertexConsumer, pose, kb, qb, lb, s, t, u, 0.0F, ub);
            vertex(vertexConsumer, pose, mb, qb, nb, s, t, u, 0.4999F, ub);
            vertex(vertexConsumer, pose, mb, 0.0F, nb, s, t, u, 0.4999F, tb);
            vertex(vertexConsumer, pose, ob, 0.0F, pb, s, t, u, 0.0F, tb);
            vertex(vertexConsumer, pose, ob, qb, pb, s, t, u, 0.0F, ub);
            float vb = 0.0F;
            if (!bl && guardian.tickCount % 2 == 0) {
                vb = 0.5F;
            }

            vertex(vertexConsumer, pose, ab, qb, bb, s, t, u, 0.5F, vb + 0.5F);
            vertex(vertexConsumer, pose, cb, qb, db, s, t, u, 1.0F, vb + 0.5F);
            vertex(vertexConsumer, pose, gb, qb, hb, s, t, u, 1.0F, vb);
            vertex(vertexConsumer, pose, eb, qb, fb, s, t, u, 0.5F, vb);
            poseStack.popPose();
        }
    }

    private static void vertex(VertexConsumer vertexConsumer, PoseStack.Pose pose, float f, float g, float h, int i, int j, int k, float l, float m) {
        vertexConsumer.vertex(pose, f, g, h)
            .color(i, j, k, 255)
            .uv(l, m)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(15728880)
            .normal(pose, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    public ResourceLocation getTextureLocation(Guardian guardian) {
        return guardian.isToxic() ? TOXIFIN_LOCATION : GUARDIAN_LOCATION;
    }
}

