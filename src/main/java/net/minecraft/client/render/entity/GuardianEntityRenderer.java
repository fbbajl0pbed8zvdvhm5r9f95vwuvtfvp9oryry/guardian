package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.GuardianEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix3f;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3f;

@Environment(EnvType.CLIENT)
public class GuardianEntityRenderer extends MobEntityRenderer<GuardianEntity, GuardianEntityModel> {
    private static final Identifier TEXTURE = new Identifier("textures/entity/guardian.png");
    private static final Identifier EXPLOSION_BEAM_TEXTURE = new Identifier("textures/entity/guardian_beam.png");
    private static final RenderLayer LAYER = RenderLayer.getEntityCutoutNoCull(EXPLOSION_BEAM_TEXTURE);

    public GuardianEntityRenderer(EntityRendererFactory.Context context) {
        this(context, 0.5F, EntityModelLayers.GUARDIAN);
    }

    protected GuardianEntityRenderer(EntityRendererFactory.Context ctx, float shadowRadius, EntityModelLayer layer) {
        super(ctx, new GuardianEntityModel(ctx.getPart(layer)), shadowRadius);
    }

    public boolean shouldRender(GuardianEntity guardianEntity, Frustum frustum, double d, double e, double f) {
        if (super.shouldRender(guardianEntity, frustum, d, e, f)) {
            return true;
        }

        if (guardianEntity.hasBeamTarget()) {
            LivingEntity livingEntity = guardianEntity.getBeamTarget();
            if (livingEntity != null) {
                Vec3d vec3d = this.fromLerpedPosition(livingEntity, livingEntity.getHeight() * 0.5, 1.0F);
                Vec3d vec3d2 = this.fromLerpedPosition(guardianEntity, guardianEntity.getStandingEyeHeight(), 1.0F);
                return frustum.isVisible(new Box(vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y, vec3d.z));
            }
        }

        return false;
    }

    private Vec3d fromLerpedPosition(LivingEntity entity, double yOffset, float delta) {
        double d = MathHelper.lerp(delta, entity.lastRenderX, entity.getX());
        double e = MathHelper.lerp(delta, entity.lastRenderY, entity.getY()) + yOffset;
        double f = MathHelper.lerp(delta, entity.lastRenderZ, entity.getZ());
        return new Vec3d(d, e, f);
    }

    public void render(GuardianEntity guardianEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        super.render(guardianEntity, f, g, matrixStack, vertexConsumerProvider, i);
        LivingEntity livingEntity = guardianEntity.getBeamTarget();
        if (livingEntity != null) {
            float h = guardianEntity.getBeamProgress(g);
            float j = (float)guardianEntity.world.getTime() + g;
            float k = j * 0.5F % 1.0F;
            float l = guardianEntity.getStandingEyeHeight();
            matrixStack.push();
            matrixStack.translate(0.0, l, 0.0);
            Vec3d vec3d = this.fromLerpedPosition(livingEntity, livingEntity.getHeight() * 0.5, g);
            Vec3d vec3d2 = this.fromLerpedPosition(guardianEntity, l, g);
            Vec3d vec3d3 = vec3d.subtract(vec3d2);
            float m = (float)(vec3d3.length() + 1.0);
            vec3d3 = vec3d3.normalize();
            float n = (float)Math.acos(vec3d3.y);
            float o = (float)Math.atan2(vec3d3.z, vec3d3.x);
            matrixStack.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(((float) (Math.PI / 2) - o) * (180.0F / (float)Math.PI)));
            matrixStack.multiply(Vec3f.POSITIVE_X.getDegreesQuaternion(n * (180.0F / (float)Math.PI)));
            int p = 1;
            float q = j * 0.05F * -1.5F;
            float r = h * h;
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
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(LAYER);
            MatrixStack.Entry entry = matrixStack.peek();
            Matrix4f matrix4f = entry.getPositionMatrix();
            Matrix3f matrix3f = entry.getNormalMatrix();
            method_23173(vertexConsumer, matrix4f, matrix3f, fb, nb, gb, s, t, u, 0.4999F, rb);
            method_23173(vertexConsumer, matrix4f, matrix3f, fb, 0.0F, gb, s, t, u, 0.4999F, qb);
            method_23173(vertexConsumer, matrix4f, matrix3f, hb, 0.0F, ib, s, t, u, 0.0F, qb);
            method_23173(vertexConsumer, matrix4f, matrix3f, hb, nb, ib, s, t, u, 0.0F, rb);
            method_23173(vertexConsumer, matrix4f, matrix3f, jb, nb, kb, s, t, u, 0.4999F, rb);
            method_23173(vertexConsumer, matrix4f, matrix3f, jb, 0.0F, kb, s, t, u, 0.4999F, qb);
            method_23173(vertexConsumer, matrix4f, matrix3f, lb, 0.0F, mb, s, t, u, 0.0F, qb);
            method_23173(vertexConsumer, matrix4f, matrix3f, lb, nb, mb, s, t, u, 0.0F, rb);
            float sb = 0.0F;
            if (guardianEntity.age % 2 == 0) {
                sb = 0.5F;
            }

            method_23173(vertexConsumer, matrix4f, matrix3f, x, nb, y, s, t, u, 0.5F, sb + 0.5F);
            method_23173(vertexConsumer, matrix4f, matrix3f, z, nb, ab, s, t, u, 1.0F, sb + 0.5F);
            method_23173(vertexConsumer, matrix4f, matrix3f, db, nb, eb, s, t, u, 1.0F, sb);
            method_23173(vertexConsumer, matrix4f, matrix3f, bb, nb, cb, s, t, u, 0.5F, sb);
            matrixStack.pop();
        }
    }

    private static void method_23173(
        VertexConsumer vertexConsumer,
        Matrix4f positionMatrix,
        Matrix3f normalMatrix,
        float x,
        float y,
        float z,
        int red,
        int green,
        int blue,
        float u,
        float v
    ) {
        vertexConsumer.vertex(positionMatrix, x, y, z)
            .color(red, green, blue, 255)
            .texture(u, v)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
            .normal(normalMatrix, 0.0F, 1.0F, 0.0F)
            .next();
    }

    public Identifier getTexture(GuardianEntity guardianEntity) {
        return TEXTURE;
    }
}

