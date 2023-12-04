package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderer<T extends Entity> {
    protected static final float NAMETAG_SCALE = 0.025F;
    protected final EntityRenderDispatcher entityRenderDispatcher;
    private final Font font;
    protected float shadowRadius;
    protected float shadowStrength = 1.0F;

    protected EntityRenderer(EntityRendererProvider.Context context) {
        this.entityRenderDispatcher = context.getEntityRenderDispatcher();
        this.font = context.getFont();
    }

    public final int getPackedLightCoords(T entity, float partialTicks) {
        BlockPos blockPos = BlockPos.containing(entity.getLightProbePosition(partialTicks));
        return LightTexture.pack(this.getBlockLightLevel(entity, blockPos), this.getSkyLightLevel(entity, blockPos));
    }

    protected int getSkyLightLevel(T entity, BlockPos pos) {
        return entity.level().getBrightness(LightLayer.SKY, pos);
    }

    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return entity.isOnFire() ? 15 : entity.level().getBrightness(LightLayer.BLOCK, pos);
    }

    public boolean shouldRender(T livingEntity, Frustum camera, double camX, double camY, double camZ) {
        if (!livingEntity.shouldRender(camX, camY, camZ)) {
            return false;
        }

        if (livingEntity.noCulling) {
            return true;
        }

        AABB aABB = livingEntity.getBoundingBoxForCulling().inflate(0.5);
        if (aABB.hasNaN() || aABB.getSize() == 0.0) {
            aABB = new AABB(
                livingEntity.getX() - 2.0,
                livingEntity.getY() - 2.0,
                livingEntity.getZ() - 2.0,
                livingEntity.getX() + 2.0,
                livingEntity.getY() + 2.0,
                livingEntity.getZ() + 2.0
            );
        }

        return camera.isVisible(aABB);
    }

    public Vec3 getRenderOffset(T entity, float partialTicks) {
        return Vec3.ZERO;
    }

    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (this.shouldShowName(entity)) {
            this.renderNameTag(entity, entity.getDisplayName(), poseStack, buffer, packedLight);
        }
    }

    protected boolean shouldShowName(T entity) {
        return entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity;
    }

    /**
     * Returns the location of an entity's texture.
     */
    public abstract ResourceLocation getTextureLocation(T entity);

    /**
     * Returns the font renderer from the set render manager
     */
    public Font getFont() {
        return this.font;
    }

    protected void renderNameTag(T entity, Component displayName, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        double d = this.entityRenderDispatcher.distanceToSqr(entity);
        if (!(d > 4096.0)) {
            boolean bl = !entity.isDiscrete();
            float f = entity.getNameTagOffsetY();
            int i = "deadmau5".equals(displayName.getString()) ? -10 : 0;
            poseStack.pushPose();
            poseStack.translate(0.0F, f, 0.0F);
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.scale(-0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = poseStack.last().pose();
            float g = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
            int j = (int)(g * 255.0F) << 24;
            Font font = this.getFont();
            float h = -font.width(displayName) / 2;
            font.drawInBatch(displayName, h, i, 553648127, false, matrix4f, buffer, bl ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, j, packedLight);
            if (bl) {
                font.drawInBatch(displayName, h, i, -1, false, matrix4f, buffer, Font.DisplayMode.NORMAL, 0, packedLight);
            }

            poseStack.popPose();
        }
    }
}

