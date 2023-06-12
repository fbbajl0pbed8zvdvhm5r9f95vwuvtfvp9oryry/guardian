package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class FishingHookRenderer extends EntityRenderer<FishingHook> {
    private static final ResourceLocation TEXTURE_LOCATION = new ResourceLocation("textures/entity/fishing_hook.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutout(TEXTURE_LOCATION);
    private static final double VIEW_BOBBING_SCALE = 960.0;

    public FishingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(FishingHook entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Player player = entity.getPlayerOwner();
        if (player != null) {
            poseStack.pushPose();
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f matrix4f = pose.pose();
            Matrix3f matrix3f = pose.normal();
            VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 0.0F, 0, 0, 1);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 1.0F, 0, 1, 1);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 1.0F, 1, 1, 0);
            vertex(vertexConsumer, matrix4f, matrix3f, packedLight, 0.0F, 1, 0, 0);
            poseStack.popPose();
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
            PoseStack.Pose pose2 = poseStack.last();
            int ab = 16;

            for (int bb = 0; bb <= 16; bb++) {
                stringVertex(x, y, z, vertexConsumer2, pose2, fraction(bb, 16), fraction(bb + 1, 16));
            }

            poseStack.popPose();
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        }
    }

    private static float fraction(int numerator, int denominator) {
        return (float)numerator / denominator;
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, int lightmapUV, float x, int y, int u, int v) {
        consumer.vertex(pose, x - 0.5F, y - 0.5F, 0.0F)
            .color(255, 255, 255, 255)
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(lightmapUV)
            .normal(normal, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    private static void stringVertex(float x, float y, float z, VertexConsumer consumer, PoseStack.Pose pose, float f, float g) {
        float h = x * f;
        float i = y * (f * f + f) * 0.5F + 0.25F;
        float j = z * f;
        float k = x * g - h;
        float l = y * (g * g + g) * 0.5F + 0.25F - i;
        float m = z * g - j;
        float n = Mth.sqrt(k * k + l * l + m * m);
        k /= n;
        l /= n;
        m /= n;
        consumer.vertex(pose.pose(), h, i, j).color(0, 0, 0, 255).normal(pose.normal(), k, l, m).endVertex();
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(FishingHook entity) {
        return TEXTURE_LOCATION;
    }
}

