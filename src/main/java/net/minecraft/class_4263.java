package net.minecraft;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class class_4263 extends EntityRenderer<TridentEntity> {
    public static final Identifier field_20946 = new Identifier("textures/entity/trident.png");
    private final class_4197 field_20947 = new class_4197();

    public class_4263(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(TridentEntity tridentEntity, double d, double e, double f, float g, float h) {
        this.bindTexture(tridentEntity);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.translate((float)d, (float)e, (float)f);
        GlStateManager.rotate(tridentEntity.prevYaw + (tridentEntity.yaw - tridentEntity.prevYaw) * h - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(tridentEntity.prevPitch + (tridentEntity.pitch - tridentEntity.prevPitch) * h + 90.0F, 0.0F, 0.0F, 1.0F);
        this.field_20947.method_18943();
        GlStateManager.popMatrix();
        this.method_19421(tridentEntity, d, e, f, g, h);
        super.render(tridentEntity, d, e, f, g, h);
        GlStateManager.enableLighting();
    }

    protected Identifier getTexture(TridentEntity tridentEntity) {
        return field_20946;
    }

    private double method_19418(double d, double e, double f) {
        return d + (e - d) * f;
    }

    protected void method_19421(TridentEntity tridentEntity, double d, double e, double f, float g, float h) {
        Entity entity = tridentEntity.method_15950();
        if (entity != null && tridentEntity.method_15953()) {
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            double i = this.method_19418(entity.prevYaw, entity.yaw, h * 0.5F) * (float) (Math.PI / 180.0);
            double j = Math.cos(i);
            double k = Math.sin(i);
            double l = this.method_19418(entity.prevX, entity.x, h);
            double m = this.method_19418(entity.prevY + entity.getEyeHeight() * 0.8, entity.y + entity.getEyeHeight() * 0.8, h);
            double n = this.method_19418(entity.prevZ, entity.z, h);
            double o = j - k;
            double p = k + j;
            double q = this.method_19418(tridentEntity.prevX, tridentEntity.x, h);
            double r = this.method_19418(tridentEntity.prevY, tridentEntity.y, h);
            double s = this.method_19418(tridentEntity.prevZ, tridentEntity.z, h);
            double t = (float)(l - q);
            double u = (float)(m - r);
            double v = (float)(n - s);
            double w = Math.sqrt(t * t + u * u + v * v);
            int x = tridentEntity.getEntityId() + tridentEntity.ticksAlive;
            double y = (x + h) * -0.1;
            double z = Math.min(0.5, w / 30.0);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, 255.0F, 255.0F);
            bufferBuilder.begin(5, VertexFormats.POSITION_COLOR);
            int ab = 37;
            int bb = 7 - x % 7;
            double cb = 0.1;

            for (int db = 0; db <= 37; db++) {
                double eb = db / 37.0;
                float fb = 1.0F - (db + bb) % 7 / 7.0F;
                double gb = eb * 2.0 - 1.0;
                gb = (1.0 - gb * gb) * z;
                double hb = d + t * eb + Math.sin(eb * Math.PI * 8.0 + y) * o * gb;
                double ib = e + u * eb + Math.cos(eb * Math.PI * 8.0 + y) * 0.02 + (0.1 + gb) * 1.0;
                double jb = f + v * eb + Math.sin(eb * Math.PI * 8.0 + y) * p * gb;
                float kb = 0.87F * fb + 0.3F * (1.0F - fb);
                float lb = 0.91F * fb + 0.6F * (1.0F - fb);
                float mb = 0.85F * fb + 0.5F * (1.0F - fb);
                bufferBuilder.vertex(hb, ib, jb).color(kb, lb, mb, 1.0F).next();
                bufferBuilder.vertex(hb + 0.1 * gb, ib + 0.1 * gb, jb).color(kb, lb, mb, 1.0F).next();
                if (db > tridentEntity.field_17105 * 2) {
                    break;
                }
            }

            tessellator.draw();
            bufferBuilder.begin(5, VertexFormats.POSITION_COLOR);

            for (int nb = 0; nb <= 37; nb++) {
                double ob = nb / 37.0;
                float pb = 1.0F - (nb + bb) % 7 / 7.0F;
                double qb = ob * 2.0 - 1.0;
                qb = (1.0 - qb * qb) * z;
                double rb = d + t * ob + Math.sin(ob * Math.PI * 8.0 + y) * o * qb;
                double sb = e + u * ob + Math.cos(ob * Math.PI * 8.0 + y) * 0.01 + (0.1 + qb) * 1.0;
                double tb = f + v * ob + Math.sin(ob * Math.PI * 8.0 + y) * p * qb;
                float ub = 0.87F * pb + 0.3F * (1.0F - pb);
                float vb = 0.91F * pb + 0.6F * (1.0F - pb);
                float wb = 0.85F * pb + 0.5F * (1.0F - pb);
                bufferBuilder.vertex(rb, sb, tb).color(ub, vb, wb, 1.0F).next();
                bufferBuilder.vertex(rb + 0.1 * qb, sb, tb + 0.1 * qb).color(ub, vb, wb, 1.0F).next();
                if (nb > tridentEntity.field_17105 * 2) {
                    break;
                }
            }

            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableCull();
        }
    }
}

