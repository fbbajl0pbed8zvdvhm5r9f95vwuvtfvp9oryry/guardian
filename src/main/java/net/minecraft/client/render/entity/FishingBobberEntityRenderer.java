package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix3f;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3f;

@Environment(EnvType.CLIENT)
public class FishingBobberEntityRenderer extends EntityRenderer<FishingBobberEntity> {
    private static final Identifier TEXTURE = new Identifier("textures/entity/fishing_hook.png");
    private static final RenderLayer LAYER = RenderLayer.getEntityCutout(TEXTURE);

    public FishingBobberEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    public void render(FishingBobberEntity fishingBobberEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        PlayerEntity playerEntity = fishingBobberEntity.getPlayerOwner();
        if (playerEntity != null) {
            matrixStack.push();
            matrixStack.push();
            matrixStack.scale(0.5F, 0.5F, 0.5F);
            matrixStack.multiply(this.dispatcher.getRotation());
            matrixStack.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(180.0F));
            MatrixStack.Entry entry = matrixStack.peek();
            Matrix4f matrix4f = entry.getModel();
            Matrix3f matrix3f = entry.getNormal();
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(LAYER);
            method_23840(vertexConsumer, matrix4f, matrix3f, i, 0.0F, 0, 0, 1);
            method_23840(vertexConsumer, matrix4f, matrix3f, i, 1.0F, 0, 1, 1);
            method_23840(vertexConsumer, matrix4f, matrix3f, i, 1.0F, 1, 1, 0);
            method_23840(vertexConsumer, matrix4f, matrix3f, i, 0.0F, 1, 0, 0);
            matrixStack.pop();
            int j = playerEntity.getMainArm() == Arm.RIGHT ? 1 : -1;
            ItemStack itemStack = playerEntity.getMainHandStack();
            if (!itemStack.isOf(Items.FISHING_ROD)) {
                j = -j;
            }

            float h = playerEntity.getHandSwingProgress(g);
            float k = MathHelper.sin(MathHelper.sqrt(h) * (float) Math.PI);
            float l = MathHelper.lerp(g, playerEntity.prevBodyYaw, playerEntity.bodyYaw) * (float) (Math.PI / 180.0);
            double d = MathHelper.sin(l);
            double e = MathHelper.cos(l);
            double m = j * 0.35;
            double n = 0.8;
            double t;
            double u;
            double v;
            float w;
            if ((this.dispatcher.gameOptions == null || this.dispatcher.gameOptions.getPerspective().isFirstPerson())
                && playerEntity == MinecraftClient.getInstance().player) {
                double s = this.dispatcher.gameOptions.fov;
                s /= 100.0;
                Vec3d vec3d = new Vec3d(j * -0.36 * s, -0.045 * s, 0.4);
                vec3d = vec3d.rotateX(-MathHelper.lerp(g, playerEntity.prevPitch, playerEntity.pitch) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(-MathHelper.lerp(g, playerEntity.prevYaw, playerEntity.yaw) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(k * 0.5F);
                vec3d = vec3d.rotateX(-k * 0.7F);
                t = MathHelper.lerp(g, playerEntity.prevX, playerEntity.getX()) + vec3d.x;
                u = MathHelper.lerp(g, playerEntity.prevY, playerEntity.getY()) + vec3d.y;
                v = MathHelper.lerp(g, playerEntity.prevZ, playerEntity.getZ()) + vec3d.z;
                w = playerEntity.getStandingEyeHeight();
            } else {
                t = MathHelper.lerp(g, playerEntity.prevX, playerEntity.getX()) - e * m - d * 0.8;
                u = playerEntity.prevY + playerEntity.getStandingEyeHeight() + (playerEntity.getY() - playerEntity.prevY) * g - 0.45;
                v = MathHelper.lerp(g, playerEntity.prevZ, playerEntity.getZ()) - d * m + e * 0.8;
                w = playerEntity.isInSneakingPose() ? -0.1875F : 0.0F;
            }

            double x = MathHelper.lerp(g, fishingBobberEntity.prevX, fishingBobberEntity.getX());
            double y = MathHelper.lerp(g, fishingBobberEntity.prevY, fishingBobberEntity.getY()) + 0.25;
            double z = MathHelper.lerp(g, fishingBobberEntity.prevZ, fishingBobberEntity.getZ());
            float ab = (float)(t - x);
            float bb = (float)(u - y) + w;
            float cb = (float)(v - z);
            VertexConsumer vertexConsumer2 = vertexConsumerProvider.getBuffer(RenderLayer.method_34572());
            MatrixStack.Entry entry2 = matrixStack.peek();
            int db = 16;

            for (int eb = 0; eb <= 16; eb++) {
                method_23172(ab, bb, cb, vertexConsumer2, entry2, method_23954(eb, 16), method_23954(eb + 1, 17));
            }

            matrixStack.pop();
            super.render(fishingBobberEntity, f, g, matrixStack, vertexConsumerProvider, i);
        }
    }

    private static float method_23954(int i, int j) {
        return (float)i / j;
    }

    private static void method_23840(VertexConsumer vertexConsumer, Matrix4f matrix4f, Matrix3f matrix3f, int i, float f, int j, int k, int l) {
        vertexConsumer.vertex(matrix4f, f - 0.5F, j - 0.5F, 0.0F)
            .color(255, 255, 255, 255)
            .texture(k, l)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(i)
            .normal(matrix3f, 0.0F, 1.0F, 0.0F)
            .next();
    }

    private static void method_23172(float f, float g, float h, VertexConsumer vertexConsumer, MatrixStack.Entry entry, float i, float j) {
        float k = f * i;
        float l = g * (i * i + i) * 0.5F + 0.25F;
        float m = h * i;
        float n = f * j - k;
        float o = g * (j * j + j) * 0.5F + 0.25F - l;
        float p = h * j - m;
        float q = MathHelper.sqrt(n * n + o * o + p * p);
        n /= q;
        o /= q;
        p /= q;
        vertexConsumer.vertex(entry.getModel(), k, l, m).color(0, 0, 0, 255).normal(entry.getNormal(), n, o, p).next();
    }

    public Identifier getTexture(FishingBobberEntity fishingBobberEntity) {
        return TEXTURE;
    }
}

