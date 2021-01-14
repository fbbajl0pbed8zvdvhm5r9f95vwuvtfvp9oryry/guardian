package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.layers.ShulkerHeadLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ShulkerRenderer extends MobRenderer<Shulker, ShulkerModel<Shulker>> {
    public static final ResourceLocation DEFAULT_TEXTURE_LOCATION = new ResourceLocation(
        "textures/" + Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION.texture().getPath() + ".png"
    );
    public static final ResourceLocation[] TEXTURE_LOCATION = Sheets.SHULKER_TEXTURE_LOCATION
        .stream()
        .map(material -> new ResourceLocation("textures/" + material.texture().getPath() + ".png"))
        .toArray(ResourceLocation[]::new);

    public ShulkerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ShulkerModel<>(), 0.0F);
        this.addLayer(new ShulkerHeadLayer(this));
    }

    public Vec3 getRenderOffset(Shulker entity, float partialTicks) {
        int i = entity.getClientSideTeleportInterpolation();
        if (i > 0 && entity.hasValidInterpolationPositions()) {
            BlockPos blockPos = entity.getAttachPosition();
            BlockPos blockPos2 = entity.getOldAttachPosition();
            double d = (i - partialTicks) / 6.0;
            d *= d;
            double e = (blockPos.getX() - blockPos2.getX()) * d;
            double f = (blockPos.getY() - blockPos2.getY()) * d;
            double g = (blockPos.getZ() - blockPos2.getZ()) * d;
            return new Vec3(-e, -f, -g);
        } else {
            return super.getRenderOffset(entity, partialTicks);
        }
    }

    public boolean shouldRender(Shulker livingEntity, Frustum camera, double camX, double camY, double camZ) {
        if (super.shouldRender(livingEntity, camera, camX, camY, camZ)) {
            return true;
        }

        if (livingEntity.getClientSideTeleportInterpolation() > 0 && livingEntity.hasValidInterpolationPositions()) {
            Vec3 vec3 = Vec3.atLowerCornerOf(livingEntity.getAttachPosition());
            Vec3 vec32 = Vec3.atLowerCornerOf(livingEntity.getOldAttachPosition());
            if (camera.isVisible(new AABB(vec32.x, vec32.y, vec32.z, vec3.x, vec3.y, vec3.z))) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Shulker entity) {
        return entity.getColor() == null ? DEFAULT_TEXTURE_LOCATION : TEXTURE_LOCATION[entity.getColor().getId()];
    }

    protected void setupRotations(Shulker entityLiving, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStack, ageInTicks, rotationYaw + 180.0F, partialTicks);
        matrixStack.translate(0.0, 0.5, 0.0);
        matrixStack.mulPose(entityLiving.getAttachFace().getOpposite().getRotation());
        matrixStack.translate(0.0, -0.5, 0.0);
    }
}

