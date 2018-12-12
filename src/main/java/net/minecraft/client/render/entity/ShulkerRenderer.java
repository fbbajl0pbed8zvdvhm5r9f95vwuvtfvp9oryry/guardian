package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.model.entity.ShulkerModel;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.HeadLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ShulkerRenderer extends MobRenderer<ShulkerEntity, ShulkerModel<ShulkerEntity>> {
    public static final Identifier DEFAULT_LOCATION = new Identifier("textures/entity/shulker/shulker.png");
    public static final Identifier[] SHULKER_LOCATIONS = new Identifier[]{
        new Identifier("textures/entity/shulker/shulker_white.png"),
        new Identifier("textures/entity/shulker/shulker_orange.png"),
        new Identifier("textures/entity/shulker/shulker_magenta.png"),
        new Identifier("textures/entity/shulker/shulker_light_blue.png"),
        new Identifier("textures/entity/shulker/shulker_yellow.png"),
        new Identifier("textures/entity/shulker/shulker_lime.png"),
        new Identifier("textures/entity/shulker/shulker_pink.png"),
        new Identifier("textures/entity/shulker/shulker_gray.png"),
        new Identifier("textures/entity/shulker/shulker_light_gray.png"),
        new Identifier("textures/entity/shulker/shulker_cyan.png"),
        new Identifier("textures/entity/shulker/shulker_purple.png"),
        new Identifier("textures/entity/shulker/shulker_blue.png"),
        new Identifier("textures/entity/shulker/shulker_brown.png"),
        new Identifier("textures/entity/shulker/shulker_green.png"),
        new Identifier("textures/entity/shulker/shulker_red.png"),
        new Identifier("textures/entity/shulker/shulker_black.png")
    };

    public ShulkerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ShulkerModel<>(), 0.0F);
        this.addLayer(new HeadLayer(this));
    }

    public void render(ShulkerEntity shulkerEntity, double d, double e, double f, float g, float h) {
        int i = shulkerEntity.getTeleportLerpTimer();
        if (i > 0 && shulkerEntity.isAttachedToBlock()) {
            BlockPos blockPos = shulkerEntity.getShulkerPos();
            BlockPos blockPos2 = shulkerEntity.getPrevAttachedBlock();
            double j = (i - h) / 6.0;
            j *= j;
            double k = (blockPos.getX() - blockPos2.getX()) * j;
            double l = (blockPos.getY() - blockPos2.getY()) * j;
            double m = (blockPos.getZ() - blockPos2.getZ()) * j;
            super.render(shulkerEntity, d - k, e - l, f - m, g, h);
        } else {
            super.render(shulkerEntity, d, e, f, g, h);
        }
    }

    public boolean shouldRender(ShulkerEntity shulkerEntity, Culler culler, double d, double e, double f) {
        if (super.shouldRender(shulkerEntity, culler, d, e, f)) {
            return true;
        }

        if (shulkerEntity.getTeleportLerpTimer() > 0 && shulkerEntity.isAttachedToBlock()) {
            BlockPos blockPos = shulkerEntity.getPrevAttachedBlock();
            BlockPos blockPos2 = shulkerEntity.getShulkerPos();
            Vec3d vec3d = new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            Vec3d vec3d2 = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            if (culler.isVisible(new Box(vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y, vec3d.z))) {
                return true;
            }
        }

        return false;
    }

    protected Identifier getTextureLocation(ShulkerEntity shulkerEntity) {
        return shulkerEntity.getColor() == null ? DEFAULT_LOCATION : SHULKER_LOCATIONS[shulkerEntity.getColor().getId()];
    }

    protected void applyRotation(ShulkerEntity shulkerEntity, float f, float g, float h) {
        super.applyRotation(shulkerEntity, f, g, h);
        switch (shulkerEntity.getAttachedFace()) {
            case DOWN:
            default:
                break;
            case EAST:
                GlStateManager.translatef(0.5F, 0.5F, 0.0F);
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case WEST:
                GlStateManager.translatef(-0.5F, 0.5F, 0.0F);
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case NORTH:
                GlStateManager.translatef(0.0F, 0.5F, -0.5F);
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case SOUTH:
                GlStateManager.translatef(0.0F, 0.5F, 0.5F);
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                break;
            case UP:
                GlStateManager.translatef(0.0F, 1.0F, 0.0F);
                GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
        }
    }

    protected void applyScale(ShulkerEntity shulkerEntity, float f) {
        float g = 0.999F;
        GlStateManager.scalef(0.999F, 0.999F, 0.999F);
    }
}

