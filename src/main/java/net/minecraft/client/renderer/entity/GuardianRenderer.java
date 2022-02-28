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

    protected GuardianRenderer(EntityRendererProvider.Context context, float shadowRadius, ModelLayerLocation modelLayerLocation) {
        super(context, new GuardianModel(context.bakeLayer(modelLayerLocation)), shadowRadius);
    }

    public boolean shouldRender(Guardian livingEntity, Frustum camera, double camX, double camY, double camZ) {
        if (super.shouldRender(livingEntity, camera, camX, camY, camZ)) {
            return true;
        }

        if (livingEntity.hasActiveAttackTarget()) {
            LivingEntity livingEntity2 = livingEntity.getActiveAttackTarget();
            if (livingEntity2 != null) {
                Vec3 vec3 = this.getPosition(livingEntity2, livingEntity2.getBbHeight() * 0.5, 1.0F);
                Vec3 vec32 = this.getPosition(livingEntity, livingEntity.getEyeHeight(), 1.0F);
                return camera.isVisible(new AABB(vec32.x, vec32.y, vec32.z, vec3.x, vec3.y, vec3.z));
            }
        }

        return false;
    }

    private Vec3 getPosition(LivingEntity livingEntity, double yOffset, float partialTick) {
        double d = Mth.lerp(partialTick, livingEntity.xOld, livingEntity.getX());
        double e = Mth.lerp(partialTick, livingEntity.yOld, livingEntity.getY()) + yOffset;
        double f = Mth.lerp(partialTick, livingEntity.zOld, livingEntity.getZ());
        return new Vec3(d, e, f);
    }

    public void render(Guardian entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        LivingEntity livingEntity = entity.getActiveAttackTarget();
        if (livingEntity != null) {
            float f = entity.getAttackAnimationScale(partialTicks);
            float g = (float)entity.level.getGameTime() + partialTicks;
            float h = g * 0.5F % 1.0F;
            float i = entity.getEyeHeight();
            matrixStack.pushPose();
            matrixStack.translate(0.0, i, 0.0);
            Vec3 vec3 = this.getPosition(livingEntity, livingEntity.getBbHeight() * 0.5, partialTicks);
            Vec3 vec32 = this.getPosition(entity, i, partialTicks);
            Vec3 vec33 = vec3.subtract(vec32);
            float j = (float)(vec33.length() + 1.0);
            vec33 = vec33.normalize();
            float k = (float)Math.acos(vec33.y);
            float l = (float)Math.atan2(vec33.z, vec33.x);
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(((float) (Math.PI / 2) - l) * (180.0F / (float)Math.PI)));
            matrixStack.mulPose(Vector3f.XP.rotationDegrees(k * (180.0F / (float)Math.PI)));
            int m = 1;
            float n = g * 0.05F * -1.5F;
            float o = f * f;
            int p = 64 + (int)(o * 191.0F);
            int q = 32 + (int)(o * 191.0F);
            int r = 128 - (int)(o * 64.0F);
            float s = 0.2F;
            float t = 0.282F;
            float u = Mth.cos(n + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float v = Mth.sin(n + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float w = Mth.cos(n + (float) (Math.PI / 4)) * 0.282F;
            float x = Mth.sin(n + (float) (Math.PI / 4)) * 0.282F;
            float y = Mth.cos(n + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float z = Mth.sin(n + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float ab = Mth.cos(n + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float bb = Mth.sin(n + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float cb = Mth.cos(n + (float) Math.PI) * 0.2F;
            float db = Mth.sin(n + (float) Math.PI) * 0.2F;
            float eb = Mth.cos(n + 0.0F) * 0.2F;
            float fb = Mth.sin(n + 0.0F) * 0.2F;
            float gb = Mth.cos(n + (float) (Math.PI / 2)) * 0.2F;
            float hb = Mth.sin(n + (float) (Math.PI / 2)) * 0.2F;
            float ib = Mth.cos(n + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float jb = Mth.sin(n + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float kb = j;
            float lb = 0.0F;
            float mb = 0.4999F;
            float nb = -1.0F + h;
            float ob = j * 2.5F + nb;
            VertexConsumer vertexConsumer = buffer.getBuffer(BEAM_RENDER_TYPE);
            PoseStack.Pose pose = matrixStack.last();
            Matrix4f matrix4f = pose.pose();
            Matrix3f matrix3f = pose.normal();
            vertex(vertexConsumer, matrix4f, matrix3f, cb, kb, db, p, q, r, 0.4999F, ob);
            vertex(vertexConsumer, matrix4f, matrix3f, cb, 0.0F, db, p, q, r, 0.4999F, nb);
            vertex(vertexConsumer, matrix4f, matrix3f, eb, 0.0F, fb, p, q, r, 0.0F, nb);
            vertex(vertexConsumer, matrix4f, matrix3f, eb, kb, fb, p, q, r, 0.0F, ob);
            vertex(vertexConsumer, matrix4f, matrix3f, gb, kb, hb, p, q, r, 0.4999F, ob);
            vertex(vertexConsumer, matrix4f, matrix3f, gb, 0.0F, hb, p, q, r, 0.4999F, nb);
            vertex(vertexConsumer, matrix4f, matrix3f, ib, 0.0F, jb, p, q, r, 0.0F, nb);
            vertex(vertexConsumer, matrix4f, matrix3f, ib, kb, jb, p, q, r, 0.0F, ob);
            float pb = 0.0F;
            if (entity.tickCount % 2 == 0) {
                pb = 0.5F;
            }

            vertex(vertexConsumer, matrix4f, matrix3f, u, kb, v, p, q, r, 0.5F, pb + 0.5F);
            vertex(vertexConsumer, matrix4f, matrix3f, w, kb, x, p, q, r, 1.0F, pb + 0.5F);
            vertex(vertexConsumer, matrix4f, matrix3f, ab, kb, bb, p, q, r, 1.0F, pb);
            vertex(vertexConsumer, matrix4f, matrix3f, y, kb, z, p, q, r, 0.5F, pb);
            matrixStack.popPose();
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

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Guardian entity) {
        return GUARDIAN_LOCATION;
    }
}

