package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LayeredVertexConsumerStorage;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.GuardianEntityModel;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class GuardianEntityRenderer extends MobEntityRenderer<GuardianEntity, GuardianEntityModel> {
    private static final Identifier SKIN = new Identifier("textures/entity/guardian.png");
    private static final Identifier EXPLOSION_BEAM_TEX = new Identifier("textures/entity/guardian_beam.png");

    public GuardianEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this(entityRenderDispatcher, 0.5F);
    }

    protected GuardianEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher, new GuardianEntityModel(), f);
    }

    public boolean method_3978(GuardianEntity guardianEntity, Frustum frustum, double d, double e, double f) {
        if (super.method_4068(guardianEntity, frustum, d, e, f)) {
            return true;
        }

        if (guardianEntity.hasBeamTarget()) {
            LivingEntity livingEntity = guardianEntity.getBeamTarget();
            if (livingEntity != null) {
                Vec3d vec3d = this.fromLerpedPosition(livingEntity, livingEntity.getHeight() * 0.5, 1.0F);
                Vec3d vec3d2 = this.fromLerpedPosition(guardianEntity, guardianEntity.getStandingEyeHeight(), 1.0F);
                if (frustum.method_23093(new Box(vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y, vec3d.z))) {
                    return true;
                }
            }
        }

        return false;
    }

    private Vec3d fromLerpedPosition(LivingEntity livingEntity, double d, float f) {
        double e = MathHelper.lerp(f, livingEntity.prevRenderX, livingEntity.x);
        double g = MathHelper.lerp(f, livingEntity.prevRenderY, livingEntity.y) + d;
        double h = MathHelper.lerp(f, livingEntity.prevRenderZ, livingEntity.z);
        return new Vec3d(e, g, h);
    }

    public void method_3977(
        GuardianEntity guardianEntity,
        double d,
        double e,
        double f,
        float g,
        float h,
        MatrixStack matrixStack,
        LayeredVertexConsumerStorage layeredVertexConsumerStorage
    ) {
        super.method_4072(guardianEntity, d, e, f, g, h, matrixStack, layeredVertexConsumerStorage);
        LivingEntity livingEntity = guardianEntity.getBeamTarget();
        if (livingEntity != null) {
            float i = guardianEntity.getBeamProgress(h);
            float j = (float)guardianEntity.world.getTime() + h;
            float k = j * 0.5F % 1.0F;
            float l = guardianEntity.getStandingEyeHeight();
            matrixStack.push();
            matrixStack.translate(0.0, l, 0.0);
            Vec3d vec3d = this.fromLerpedPosition(livingEntity, livingEntity.getHeight() * 0.5, h);
            Vec3d vec3d2 = this.fromLerpedPosition(guardianEntity, l, h);
            Vec3d vec3d3 = vec3d.subtract(vec3d2);
            float m = (float)(vec3d3.length() + 1.0);
            vec3d3 = vec3d3.normalize();
            float n = (float)Math.acos(vec3d3.y);
            float o = (float)Math.atan2(vec3d3.z, vec3d3.x);
            matrixStack.multiply(Vector3f.POSITIVE_Y.getRotationQuaternion(((float) (Math.PI / 2) - o) * (180.0F / (float)Math.PI), true));
            matrixStack.multiply(Vector3f.POSITIVE_X.getRotationQuaternion(n * (180.0F / (float)Math.PI), true));
            int p = 1;
            float q = j * 0.05F * -1.5F;
            float r = i * i;
            int s = 64 + (int)(r * 191.0F);
            int t = 32 + (int)(r * 191.0F);
            int u = 128 - (int)(r * 64.0F);
            float v = 0.2F;
            float w = 0.282F;
            float x = MathHelper.cos(q + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float y = MathHelper.sin(q + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
            float z = MathHelper.cos(q + (float) (Math.PI / 4)) * 0.282F;
            float ab = MathHelper.sin(q + (float) (Math.PI / 4)) * 0.282F;
            float bb = MathHelper.cos(q + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float cb = MathHelper.sin(q + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
            float db = MathHelper.cos(q + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float eb = MathHelper.sin(q + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
            float fb = MathHelper.cos(q + (float) Math.PI) * 0.2F;
            float gb = MathHelper.sin(q + (float) Math.PI) * 0.2F;
            float hb = MathHelper.cos(q + 0.0F) * 0.2F;
            float ib = MathHelper.sin(q + 0.0F) * 0.2F;
            float jb = MathHelper.cos(q + (float) (Math.PI / 2)) * 0.2F;
            float kb = MathHelper.sin(q + (float) (Math.PI / 2)) * 0.2F;
            float lb = MathHelper.cos(q + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float mb = MathHelper.sin(q + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
            float nb = m;
            float ob = 0.0F;
            float pb = 0.4999F;
            float qb = -1.0F + k;
            float rb = m * 2.5F + qb;
            VertexConsumer vertexConsumer = layeredVertexConsumerStorage.getBuffer(RenderLayer.method_23017(EXPLOSION_BEAM_TEX));
            OverlayTexture.clearDefaultOverlay(vertexConsumer);
            Matrix4f matrix4f = matrixStack.peek();
            method_23173(vertexConsumer, matrix4f, fb, nb, gb, s, t, u, 0.4999F, rb);
            method_23173(vertexConsumer, matrix4f, fb, 0.0F, gb, s, t, u, 0.4999F, qb);
            method_23173(vertexConsumer, matrix4f, hb, 0.0F, ib, s, t, u, 0.0F, qb);
            method_23173(vertexConsumer, matrix4f, hb, nb, ib, s, t, u, 0.0F, rb);
            method_23173(vertexConsumer, matrix4f, jb, nb, kb, s, t, u, 0.4999F, rb);
            method_23173(vertexConsumer, matrix4f, jb, 0.0F, kb, s, t, u, 0.4999F, qb);
            method_23173(vertexConsumer, matrix4f, lb, 0.0F, mb, s, t, u, 0.0F, qb);
            method_23173(vertexConsumer, matrix4f, lb, nb, mb, s, t, u, 0.0F, rb);
            float sb = 0.0F;
            if (guardianEntity.age % 2 == 0) {
                sb = 0.5F;
            }

            method_23173(vertexConsumer, matrix4f, x, nb, y, s, t, u, 0.5F, sb + 0.5F);
            method_23173(vertexConsumer, matrix4f, z, nb, ab, s, t, u, 1.0F, sb + 0.5F);
            method_23173(vertexConsumer, matrix4f, db, nb, eb, s, t, u, 1.0F, sb);
            method_23173(vertexConsumer, matrix4f, bb, nb, cb, s, t, u, 0.5F, sb);
            vertexConsumer.clearDefaultOverlay();
            matrixStack.pop();
        }
    }

    private static void method_23173(VertexConsumer vertexConsumer, Matrix4f matrix4f, float f, float g, float h, int i, int j, int k, float l, float m) {
        vertexConsumer.vertex(matrix4f, f, g, h).color(i, j, k, 255).texture(l, m).light(15728880).normal(0.0F, 1.0F, 0.0F).next();
    }

    public Identifier method_3976(GuardianEntity guardianEntity) {
        return SKIN;
    }
}

