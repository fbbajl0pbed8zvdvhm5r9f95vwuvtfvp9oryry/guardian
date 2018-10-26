package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.ShulkerModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ShulkerRenderer extends MobRenderer<ShulkerEntity> {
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
        super(entityRenderDispatcher, new ShulkerModel(), 0.0F);
        this.addLayer(new ShulkerRenderer.HeadLayer());
    }

    public ShulkerModel getModel() {
        return (ShulkerModel)super.getModel();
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
                GlStateManager.m_36201038(0.5F, 0.5F, 0.0F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.m_51248307(90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case WEST:
                GlStateManager.m_36201038(-0.5F, 0.5F, 0.0F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.m_51248307(-90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case NORTH:
                GlStateManager.m_36201038(0.0F, 0.5F, -0.5F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case SOUTH:
                GlStateManager.m_36201038(0.0F, 0.5F, 0.5F);
                GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.m_51248307(180.0F, 0.0F, 0.0F, 1.0F);
                break;
            case UP:
                GlStateManager.m_36201038(0.0F, 1.0F, 0.0F);
                GlStateManager.m_51248307(180.0F, 1.0F, 0.0F, 0.0F);
        }
    }

    protected void applyScale(ShulkerEntity shulkerEntity, float f) {
        float g = 0.999F;
        GlStateManager.m_77345436(0.999F, 0.999F, 0.999F);
    }

    @Environment(EnvType.CLIENT)
    class HeadLayer implements EntityRenderLayer<ShulkerEntity> {
        private HeadLayer() {
        }

        public void render(ShulkerEntity shulkerEntity, float f, float g, float h, float i, float j, float k, float l) {
            GlStateManager.m_55305366();
            switch (shulkerEntity.getAttachedFace()) {
                case DOWN:
                default:
                    break;
                case EAST:
                    GlStateManager.m_51248307(90.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.m_36201038(1.0F, -1.0F, 0.0F);
                    GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case WEST:
                    GlStateManager.m_51248307(-90.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.m_36201038(-1.0F, -1.0F, 0.0F);
                    GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case NORTH:
                    GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.m_36201038(0.0F, -1.0F, -1.0F);
                    break;
                case SOUTH:
                    GlStateManager.m_51248307(180.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.m_36201038(0.0F, -1.0F, 1.0F);
                    break;
                case UP:
                    GlStateManager.m_51248307(180.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.m_36201038(0.0F, -2.0F, 0.0F);
            }

            ModelPart modelPart = ShulkerRenderer.this.getModel().getHead();
            modelPart.rotationY = j * (float) (Math.PI / 180.0);
            modelPart.rotationX = k * (float) (Math.PI / 180.0);
            DyeColor dyeColor = shulkerEntity.getColor();
            if (dyeColor == null) {
                ShulkerRenderer.this.bindTexture(ShulkerRenderer.DEFAULT_LOCATION);
            } else {
                ShulkerRenderer.this.bindTexture(ShulkerRenderer.SHULKER_LOCATIONS[dyeColor.getId()]);
            }

            modelPart.render(l);
            GlStateManager.m_23590488();
        }

        @Override
        public boolean colorsWhenDamaged() {
            return false;
        }
    }
}

