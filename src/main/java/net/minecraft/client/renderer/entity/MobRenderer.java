package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public abstract class MobRenderer<T extends Mob, M extends EntityModel<T>> extends LivingEntityRenderer<T, M> {
    public MobRenderer(EntityRenderDispatcher entityRenderDispatcher, M entityModel, float f) {
        super(entityRenderDispatcher, entityModel, f);
    }

    protected boolean shouldShowName(T entity) {
        return super.shouldShowName(entity) && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    public boolean shouldRender(T livingEntity, Frustum camera, double camX, double camY, double camZ) {
        if (super.shouldRender(livingEntity, camera, camX, camY, camZ)) {
            return true;
        }

        Entity entity = livingEntity.getLeashHolder();
        return entity != null ? camera.isVisible(entity.getBoundingBoxForCulling()) : false;
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        Entity entity2 = entity.getLeashHolder();
        if (entity2 != null) {
            this.renderLeash(entity, partialTicks, matrixStack, buffer, entity2);
        }
    }

    private <E extends Entity> void renderLeash(T entityLiving, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, E leashHolder) {
        matrixStack.pushPose();
        Vec3 vec3 = leashHolder.getRopeHoldPosition(partialTicks);
        double d = Mth.lerp(partialTicks, entityLiving.yBodyRot, entityLiving.yBodyRotO) * (float) (Math.PI / 180.0) + (Math.PI / 2);
        Vec3 vec32 = entityLiving.getLeashOffset();
        double e = Math.cos(d) * vec32.z + Math.sin(d) * vec32.x;
        double f = Math.sin(d) * vec32.z - Math.cos(d) * vec32.x;
        double g = Mth.lerp(partialTicks, entityLiving.xo, entityLiving.getX()) + e;
        double h = Mth.lerp(partialTicks, entityLiving.yo, entityLiving.getY()) + vec32.y;
        double i = Mth.lerp(partialTicks, entityLiving.zo, entityLiving.getZ()) + f;
        matrixStack.translate(e, vec32.y, f);
        float j = (float)(vec3.x - g);
        float k = (float)(vec3.y - h);
        float l = (float)(vec3.z - i);
        float m = 0.025F;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.leash());
        Matrix4f matrix4f = matrixStack.last().pose();
        float n = Mth.fastInvSqrt(j * j + l * l) * 0.025F / 2.0F;
        float o = l * n;
        float p = j * n;
        BlockPos blockPos = new BlockPos(entityLiving.getEyePosition(partialTicks));
        BlockPos blockPos2 = new BlockPos(leashHolder.getEyePosition(partialTicks));
        int q = this.getBlockLightLevel(entityLiving, blockPos);
        int r = this.entityRenderDispatcher.getRenderer(leashHolder).getBlockLightLevel(leashHolder, blockPos2);
        int s = entityLiving.level.getBrightness(LightLayer.SKY, blockPos);
        int t = entityLiving.level.getBrightness(LightLayer.SKY, blockPos2);
        renderSide(vertexConsumer, matrix4f, j, k, l, q, r, s, t, 0.025F, 0.025F, o, p);
        renderSide(vertexConsumer, matrix4f, j, k, l, q, r, s, t, 0.025F, 0.0F, o, p);
        matrixStack.popPose();
    }

    public static void renderSide(
        VertexConsumer vertexConsumer, Matrix4f matrix4f, float f, float g, float h, int i, int j, int k, int l, float m, float n, float o, float p
    ) {
        int q = 24;

        for (int r = 0; r < 24; r++) {
            float s = r / 23.0F;
            int t = (int)Mth.lerp(s, i, j);
            int u = (int)Mth.lerp(s, k, l);
            int v = LightTexture.pack(t, u);
            addVertexPair(vertexConsumer, matrix4f, v, f, g, h, m, n, 24, r, false, o, p);
            addVertexPair(vertexConsumer, matrix4f, v, f, g, h, m, n, 24, r + 1, true, o, p);
        }
    }

    public static void addVertexPair(
        VertexConsumer vertexConsumer, Matrix4f matrix4f, int i, float f, float g, float h, float j, float k, int l, int m, boolean bl, float n, float o
    ) {
        float p = 0.5F;
        float q = 0.4F;
        float r = 0.3F;
        if (m % 2 == 0) {
            p *= 0.7F;
            q *= 0.7F;
            r *= 0.7F;
        }

        float s = (float)m / l;
        float t = f * s;
        float u = g > 0.0F ? g * s * s : g - g * (1.0F - s) * (1.0F - s);
        float v = h * s;
        if (!bl) {
            vertexConsumer.vertex(matrix4f, t + n, u + j - k, v - o).color(p, q, r, 1.0F).uv2(i).endVertex();
        }

        vertexConsumer.vertex(matrix4f, t - n, u + k, v + o).color(p, q, r, 1.0F).uv2(i).endVertex();
        if (bl) {
            vertexConsumer.vertex(matrix4f, t + n, u + j - k, v - o).color(p, q, r, 1.0F).uv2(i).endVertex();
        }
    }
}

