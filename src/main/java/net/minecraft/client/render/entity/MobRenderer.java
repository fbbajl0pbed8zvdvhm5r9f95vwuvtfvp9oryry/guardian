package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.living.mob.MobEntity;

@Environment(EnvType.CLIENT)
public abstract class MobRenderer<T extends MobEntity> extends LivingEntityRenderer<T> {
    public MobRenderer(EntityRenderDispatcher entityRenderDispatcher, Model model, float f) {
        super(entityRenderDispatcher, model, f);
    }

    protected boolean shouldRenderNameTag(T mobEntity) {
        return super.shouldRenderNameTag(mobEntity)
            && (mobEntity.shouldShowNameTag() || mobEntity.hasCustomName() && mobEntity == this.dispatcher.targetEntity);
    }

    public boolean shouldRender(T mobEntity, Culler culler, double d, double e, double f) {
        if (super.shouldRender(mobEntity, culler, d, e, f)) {
            return true;
        } else if (mobEntity.isLeashed() && mobEntity.getLeashHolder() != null) {
            Entity entity = mobEntity.getLeashHolder();
            return culler.isVisible(entity.getCullingShape());
        } else {
            return false;
        }
    }

    public void render(T mobEntity, double d, double e, double f, float g, float h) {
        super.render(mobEntity, d, e, f, g, h);
        if (!this.solidRender) {
            this.renderRiders(mobEntity, d, e, f, g, h);
        }
    }

    public void setLightColor(T mobEntity, float f) {
        int i = mobEntity.getLightLevel(f);
        int j = i % 65536;
        int k = i / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, j, k);
    }

    private double lerp(double d, double e, double f) {
        return d + (e - d) * f;
    }

    protected void renderRiders(T mobEntity, double d, double e, double f, float g, float h) {
        Entity entity = mobEntity.getLeashHolder();
        if (entity != null) {
            e -= (1.6 - mobEntity.height) * 0.5;
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            double i = this.lerp(entity.lastYaw, entity.yaw, h * 0.5F) * (float) (Math.PI / 180.0);
            double j = this.lerp(entity.lastPitch, entity.pitch, h * 0.5F) * (float) (Math.PI / 180.0);
            double k = Math.cos(i);
            double l = Math.sin(i);
            double m = Math.sin(j);
            if (entity instanceof DecorationEntity) {
                k = 0.0;
                l = 0.0;
                m = -1.0;
            }

            double n = Math.cos(j);
            double o = this.lerp(entity.lastX, entity.x, h) - k * 0.7 - l * 0.5 * n;
            double p = this.lerp(entity.lastY + entity.getEyeHeight() * 0.7, entity.y + entity.getEyeHeight() * 0.7, h) - m * 0.5 - 0.25;
            double q = this.lerp(entity.lastZ, entity.z, h) - l * 0.7 + k * 0.5 * n;
            double r = this.lerp(mobEntity.lastBodyYaw, mobEntity.bodyYaw, h) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            k = Math.cos(r) * mobEntity.width * 0.4;
            l = Math.sin(r) * mobEntity.width * 0.4;
            double s = this.lerp(mobEntity.lastX, mobEntity.x, h) + k;
            double t = this.lerp(mobEntity.lastY, mobEntity.y, h);
            double u = this.lerp(mobEntity.lastZ, mobEntity.z, h) + l;
            d += k;
            f += l;
            double v = (float)(o - s);
            double w = (float)(p - t);
            double x = (float)(q - u);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            int y = 24;
            double z = 0.025;
            bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

            for (int ab = 0; ab <= 24; ab++) {
                float bb = 0.5F;
                float cb = 0.4F;
                float db = 0.3F;
                if (ab % 2 == 0) {
                    bb *= 0.7F;
                    cb *= 0.7F;
                    db *= 0.7F;
                }

                float eb = ab / 24.0F;
                bufferBuilder.vertex(d + v * eb + 0.0, e + w * (eb * eb + eb) * 0.5 + ((24.0F - ab) / 18.0F + 0.125F), f + x * eb)
                    .color(bb, cb, db, 1.0F)
                    .nextVertex();
                bufferBuilder.vertex(d + v * eb + 0.025, e + w * (eb * eb + eb) * 0.5 + ((24.0F - ab) / 18.0F + 0.125F) + 0.025, f + x * eb)
                    .color(bb, cb, db, 1.0F)
                    .nextVertex();
            }

            tesselator.end();
            bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

            for (int fb = 0; fb <= 24; fb++) {
                float gb = 0.5F;
                float hb = 0.4F;
                float ib = 0.3F;
                if (fb % 2 == 0) {
                    gb *= 0.7F;
                    hb *= 0.7F;
                    ib *= 0.7F;
                }

                float jb = fb / 24.0F;
                bufferBuilder.vertex(d + v * jb + 0.0, e + w * (jb * jb + jb) * 0.5 + ((24.0F - fb) / 18.0F + 0.125F) + 0.025, f + x * jb)
                    .color(gb, hb, ib, 1.0F)
                    .nextVertex();
                bufferBuilder.vertex(d + v * jb + 0.025, e + w * (jb * jb + jb) * 0.5 + ((24.0F - fb) / 18.0F + 0.125F), f + x * jb + 0.025)
                    .color(gb, hb, ib, 1.0F)
                    .nextVertex();
            }

            tesselator.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableCull();
        }
    }
}

