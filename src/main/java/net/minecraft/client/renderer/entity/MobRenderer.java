package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public abstract class MobRenderer<T extends Mob, M extends EntityModel<T>> extends LivingEntityRenderer<T, M> {
    public static final int LEASH_RENDER_STEPS = 24;

    public MobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context, model, shadowRadius);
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

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        Entity entity2 = entity.getLeashHolder();
        if (entity2 != null) {
            this.renderLeash(entity, partialTicks, poseStack, buffer, entity2);
        }
    }

    private <E extends Entity> void renderLeash(T entityLiving, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, E leashHolder) {
        poseStack.pushPose();
        Vec3 vec3 = leashHolder.getRopeHoldPosition(partialTicks);
        double d = Mth.lerp(partialTicks, entityLiving.yBodyRotO, entityLiving.yBodyRot) * (float) (Math.PI / 180.0) + (Math.PI / 2);
        Vec3 vec32 = entityLiving.getLeashOffset(partialTicks);
        double e = Math.cos(d) * vec32.z + Math.sin(d) * vec32.x;
        double f = Math.sin(d) * vec32.z - Math.cos(d) * vec32.x;
        double g = Mth.lerp(partialTicks, entityLiving.xo, entityLiving.getX()) + e;
        double h = Mth.lerp(partialTicks, entityLiving.yo, entityLiving.getY()) + vec32.y;
        double i = Mth.lerp(partialTicks, entityLiving.zo, entityLiving.getZ()) + f;
        poseStack.translate(e, vec32.y, f);
        float j = (float)(vec3.x - g);
        float k = (float)(vec3.y - h);
        float l = (float)(vec3.z - i);
        float m = 0.025F;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.leash());
        Matrix4f matrix4f = poseStack.last().pose();
        float n = Mth.invSqrt(j * j + l * l) * 0.025F / 2.0F;
        float o = l * n;
        float p = j * n;
        BlockPos blockPos = BlockPos.containing(entityLiving.getEyePosition(partialTicks));
        BlockPos blockPos2 = BlockPos.containing(leashHolder.getEyePosition(partialTicks));
        int q = this.getBlockLightLevel(entityLiving, blockPos);
        int r = this.entityRenderDispatcher.getRenderer(leashHolder).getBlockLightLevel(leashHolder, blockPos2);
        int s = entityLiving.level().getBrightness(LightLayer.SKY, blockPos);
        int t = entityLiving.level().getBrightness(LightLayer.SKY, blockPos2);

        for (int u = 0; u <= 24; u++) {
            addVertexPair(vertexConsumer, matrix4f, j, k, l, q, r, s, t, 0.025F, 0.025F, o, p, u, false);
        }

        for (int v = 24; v >= 0; v--) {
            addVertexPair(vertexConsumer, matrix4f, j, k, l, q, r, s, t, 0.025F, 0.0F, o, p, v, true);
        }

        poseStack.popPose();
    }

    private static void addVertexPair(
        VertexConsumer consumer,
        Matrix4f matrix,
        float f,
        float g,
        float h,
        int entityBlockLightLevel,
        int leashHolderBlockLightLevel,
        int entitySkyLightLevel,
        int leashHolderSkyLightLevel,
        float i,
        float j,
        float k,
        float l,
        int index,
        boolean bl
    ) {
        float m = index / 24.0F;
        int n = (int)Mth.lerp(m, entityBlockLightLevel, leashHolderBlockLightLevel);
        int o = (int)Mth.lerp(m, entitySkyLightLevel, leashHolderSkyLightLevel);
        int p = LightTexture.pack(n, o);
        float q = index % 2 == (bl ? 1 : 0) ? 0.7F : 1.0F;
        float r = 0.5F * q;
        float s = 0.4F * q;
        float t = 0.3F * q;
        float u = f * m;
        float v = g > 0.0F ? g * m * m : g - g * (1.0F - m) * (1.0F - m);
        float w = h * m;
        consumer.vertex(matrix, u - k, v + j, w + l).color(r, s, t, 1.0F).uv2(p).endVertex();
        consumer.vertex(matrix, u + k, v + i - j, w - l).color(r, s, t, 1.0F).uv2(p).endVertex();
    }

    protected float getShadowRadius(T entity) {
        return super.getShadowRadius(entity) * entity.getAgeScale();
    }
}

