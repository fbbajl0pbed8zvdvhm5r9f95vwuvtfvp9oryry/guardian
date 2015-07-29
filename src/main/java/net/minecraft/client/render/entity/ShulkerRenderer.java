package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.ShulkerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ShulkerRenderer extends MobRenderer<ShulkerEntity> {
    private static final Identifier f_50653427 = new Identifier("textures/entity/shulker/endergolem.png");
    private int f_26167143;

    public ShulkerRenderer(EntityRenderDispatcher entityRenderDispatcher, ShulkerModel shulkerModel) {
        super(entityRenderDispatcher, shulkerModel, 0.0F);
        this.addLayer(new ShulkerRenderer.HeadLayer());
        this.f_26167143 = shulkerModel.m_23612629();
        this.shadowSize = 0.0F;
    }

    public void render(ShulkerEntity shulkerEntity, double d, double e, double f, float g, float h) {
        if (this.f_26167143 != ((ShulkerModel)this.model).m_23612629()) {
            this.model = new ShulkerModel();
            this.f_26167143 = ((ShulkerModel)this.model).m_23612629();
        }

        int i = shulkerEntity.getTeleportLerpTimer();
        if (i > 0 && shulkerEntity.isAttachedToBlock()) {
            BlockPos blockPos = shulkerEntity.getShulkerPos();
            BlockPos blockPos2 = shulkerEntity.getPrevAttachedBlock();
            double j = (i - h) / 6.0;
            j *= j;
            double k = (blockPos.getX() - blockPos2.getX()) * j;
            double l = (blockPos.getY() - blockPos2.getY()) * j;
            double m = (blockPos.getZ() - blockPos2.getZ()) * j;
            GlStateManager.pushMatrix();
            super.render(shulkerEntity, d - k, e - l, f - m, g, h);
            GlStateManager.popMatrix();
        } else {
            GlStateManager.pushMatrix();
            super.render(shulkerEntity, d, e, f, g, h);
            GlStateManager.popMatrix();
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
            if (culler.isVisible(Box.of(vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y, vec3d.z))) {
                return true;
            }
        }

        return false;
    }

    protected Identifier getTextureLocation(ShulkerEntity shulkerEntity) {
        return f_50653427;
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
        float g = 0.99F;
        GlStateManager.scalef(0.99F, 0.99F, 0.99F);
    }

    @Environment(EnvType.CLIENT)
    class HeadLayer implements EntityRenderLayer<ShulkerEntity> {
        private HeadLayer() {
        }

        public void render(ShulkerEntity shulkerEntity, float f, float g, float h, float i, float j, float k, float l) {
            GlStateManager.pushMatrix();
            switch (shulkerEntity.getAttachedFace()) {
                case DOWN:
                default:
                    break;
                case EAST:
                    GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.translatef(1.0F, -1.0F, 0.0F);
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case WEST:
                    GlStateManager.rotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.translatef(-1.0F, -1.0F, 0.0F);
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case NORTH:
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.translatef(0.0F, -1.0F, -1.0F);
                    break;
                case SOUTH:
                    GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.translatef(0.0F, -1.0F, 1.0F);
                    break;
                case UP:
                    GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.translatef(0.0F, -2.0F, 0.0F);
            }

            ModelPart modelPart = ((ShulkerModel)ShulkerRenderer.this.getModel()).head;
            modelPart.rotationY = j / (180.0F / (float)Math.PI);
            modelPart.rotationX = k / (180.0F / (float)Math.PI);
            modelPart.render(l);
            GlStateManager.popMatrix();
        }

        @Override
        public boolean colorsWhenDamaged() {
            return false;
        }
    }
}

