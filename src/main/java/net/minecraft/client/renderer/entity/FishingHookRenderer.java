package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FishingHookRenderer extends EntityRenderer<FishingHook> {
    private static final ResourceLocation TEXTURE_LOCATION = new ResourceLocation("textures/entity/fishing_hook.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutout(TEXTURE_LOCATION);
    private static final double VIEW_BOBBING_SCALE = 960.0;

    public FishingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(FishingHook entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        Player player = entity.getPlayerOwner();
        if (player != null) {
            matrixStack.pushPose();
            matrixStack.pushPose();
            matrixStack.scale(0.5F, 0.5F, 0.5F);
            matrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
            PoseStack.Pose pose = matrixStack.last();
            Matrix4f matrix4f = pose.pose();
            Matrix3f matrix3f = pose.normal();
            VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 0.0F, 0, 0, 1);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 1.0F, 0, 1, 1);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 1.0F, 1, 1, 0);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 0.0F, 1, 0, 0);
            matrixStack.popPose();
            int i = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
            ItemStack itemStack = player.getMainHandItem();
            if (!itemStack.is(Items.FISHING_ROD)) {
                i = -i;
            }

            float f = player.getAttackAnim(partialTicks);
            float g = Mth.sin(Mth.sqrt(f) * (float) Math.PI);
            float h = Mth.lerp(partialTicks, player.yBodyRotO, player.yBodyRot) * (float) (Math.PI / 180.0);
            double d = Mth.sin(h);
            double e = Mth.cos(h);
            double j = i * 0.35;
            double k = 0.8;
            double q;
            double r;
            double s;
            float t;
            if ((this.entityRenderDispatcher.options == null || this.entityRenderDispatcher.options.getCameraType().isFirstPerson())
                && player == Minecraft.getInstance().player) {
                double p = 960.0 / this.entityRenderDispatcher.options.fov().get().intValue();
                Vec3 vec3 = this.entityRenderDispatcher.camera.getNearPlane().getPointOnPlane(i * 0.525F, -0.1F);
                vec3 = vec3.scale(p);
                vec3 = vec3.yRot(g * 0.5F);
                vec3 = vec3.xRot(-g * 0.7F);
                q = Mth.lerp(partialTicks, player.xo, player.getX()) + vec3.x;
                r = Mth.lerp(partialTicks, player.yo, player.getY()) + vec3.y;
                s = Mth.lerp(partialTicks, player.zo, player.getZ()) + vec3.z;
                t = player.getEyeHeight();
            } else {
                q = Mth.lerp(partialTicks, player.xo, player.getX()) - e * j - d * 0.8;
                r = player.yo + player.getEyeHeight() + (player.getY() - player.yo) * partialTicks - 0.45;
                s = Mth.lerp(partialTicks, player.zo, player.getZ()) - d * j + e * 0.8;
                t = player.isCrouching() ? -0.1875F : 0.0F;
            }

            double u = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double v = Mth.lerp(partialTicks, entity.yo, entity.getY()) + 0.25;
            double w = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            float x = (float)(q - u);
            float y = (float)(r - v) + t;
            float z = (float)(s - w);
            VertexConsumer vertexConsumer2 = buffer.getBuffer(RenderType.lineStrip());
            PoseStack.Pose pose2 = matrixStack.last();
            int ab = 16;

            for (int bb = 0; bb <= 16; bb++) {
                stringVertex(x, y, z, vertexConsumer2, pose2, fraction(bb, 16), fraction(bb + 1, 16));
            }

            matrixStack.popPose();
            super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        }
    }

    private static float fraction(int numerator, int denominator) {
        return (float)numerator / denominator;
    }

    private static void vertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, Matrix3f matrix3f, int i, float f, int j, int k, int l) {
        vertexConsumer.vertex(matrix4f, f - 0.5F, j - 0.5F, 0.0F)
            .color(255, 255, 255, 255)
            .uv(k, l)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(i)
            .normal(matrix3f, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    private static void stringVertex(float f, float g, float h, VertexConsumer vertexConsumer, PoseStack.Pose pose, float i, float j) {
        float k = f * i;
        float l = g * (i * i + i) * 0.5F + 0.25F;
        float m = h * i;
        float n = f * j - k;
        float o = g * (j * j + j) * 0.5F + 0.25F - l;
        float p = h * j - m;
        float q = Mth.sqrt(n * n + o * o + p * p);
        n /= q;
        o /= q;
        p /= q;
        vertexConsumer.vertex(pose.pose(), k, l, m).color(0, 0, 0, 255).normal(pose.normal(), n, o, p).endVertex();
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(FishingHook entity) {
        return TEXTURE_LOCATION;
    }
}

