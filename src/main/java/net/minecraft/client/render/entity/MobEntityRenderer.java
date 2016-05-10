package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.mob.MobEntity;

@Environment(EnvType.CLIENT)
public abstract class MobEntityRenderer<T extends MobEntity> extends LivingEntityRenderer<T> {
    public MobEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, EntityModel entityModel, float f) {
        super(entityRenderDispatcher, entityModel, f);
    }

    protected boolean hasLabel(T mobEntity) {
        return super.hasLabel(mobEntity) && (mobEntity.shouldRenderName() || mobEntity.hasCustomName() && mobEntity == this.dispatcher.field_7998);
    }

    public boolean shouldRender(T mobEntity, CameraView cameraView, double d, double e, double f) {
        if (super.shouldRender(mobEntity, cameraView, d, e, f)) {
            return true;
        } else if (mobEntity.isLeashed() && mobEntity.getLeashOwner() != null) {
            Entity entity = mobEntity.getLeashOwner();
            return cameraView.isBoxInFrustum(entity.getVisibilityBoundingBox());
        } else {
            return false;
        }
    }

    public void render(T mobEntity, double d, double e, double f, float g, float h) {
        super.render(mobEntity, d, e, f, g, h);
        if (!this.field_13631) {
            this.method_5792(mobEntity, d, e, f, g, h);
        }
    }

    public void method_10261(T mobEntity, float f) {
        int i = mobEntity.getLightmapCoordinates(f);
        int j = i % 65536;
        int k = i / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, j, k);
    }

    private double method_5790(double d, double e, double f) {
        return d + (e - d) * f;
    }

    protected void method_5792(T mobEntity, double d, double e, double f, float g, float h) {
        Entity entity = mobEntity.getLeashOwner();
        if (entity != null) {
            e -= (1.6 - mobEntity.height) * 0.5;
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            double i = this.method_5790(entity.prevYaw, entity.yaw, h * 0.5F) * (float) (Math.PI / 180.0);
            double j = this.method_5790(entity.prevPitch, entity.pitch, h * 0.5F) * (float) (Math.PI / 180.0);
            double k = Math.cos(i);
            double l = Math.sin(i);
            double m = Math.sin(j);
            if (entity instanceof AbstractDecorationEntity) {
                k = 0.0;
                l = 0.0;
                m = -1.0;
            }

            double n = Math.cos(j);
            double o = this.method_5790(entity.prevX, entity.x, h) - k * 0.7 - l * 0.5 * n;
            double p = this.method_5790(entity.prevY + entity.getEyeHeight() * 0.7, entity.y + entity.getEyeHeight() * 0.7, h) - m * 0.5 - 0.25;
            double q = this.method_5790(entity.prevZ, entity.z, h) - l * 0.7 + k * 0.5 * n;
            double r = this.method_5790(mobEntity.prevBodyYaw, mobEntity.bodyYaw, h) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            k = Math.cos(r) * mobEntity.width * 0.4;
            l = Math.sin(r) * mobEntity.width * 0.4;
            double s = this.method_5790(mobEntity.prevX, mobEntity.x, h) + k;
            double t = this.method_5790(mobEntity.prevY, mobEntity.y, h);
            double u = this.method_5790(mobEntity.prevZ, mobEntity.z, h) + l;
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
            bufferBuilder.begin(5, VertexFormats.POSITION_COLOR);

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
                    .next();
                bufferBuilder.vertex(d + v * eb + 0.025, e + w * (eb * eb + eb) * 0.5 + ((24.0F - ab) / 18.0F + 0.125F) + 0.025, f + x * eb)
                    .color(bb, cb, db, 1.0F)
                    .next();
            }

            tessellator.draw();
            bufferBuilder.begin(5, VertexFormats.POSITION_COLOR);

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
                    .next();
                bufferBuilder.vertex(d + v * jb + 0.025, e + w * (jb * jb + jb) * 0.5 + ((24.0F - fb) / 18.0F + 0.125F), f + x * jb + 0.025)
                    .color(gb, hb, ib, 1.0F)
                    .next();
            }

            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableCull();
        }
    }
}

