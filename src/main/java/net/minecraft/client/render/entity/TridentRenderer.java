package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.ThrownTridentModel;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class TridentRenderer extends EntityRenderer<TridentEntity> {
    public static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/trident.png");
    private final ThrownTridentModel model = new ThrownTridentModel();

    public TridentRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(TridentEntity tridentEntity, double d, double e, double f, float g, float h) {
        this.bindTexture(tridentEntity);
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.m_55305366();
        GlStateManager.disableLighting();
        GlStateManager.m_36201038((float)d, (float)e, (float)f);
        GlStateManager.m_51248307(tridentEntity.lastYaw + (tridentEntity.yaw - tridentEntity.lastYaw) * h - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(tridentEntity.lastPitch + (tridentEntity.pitch - tridentEntity.lastPitch) * h + 90.0F, 0.0F, 0.0F, 1.0F);
        this.model.renderPole();
        GlStateManager.m_23590488();
        this.renderLeash(tridentEntity, d, e, f, g, h);
        super.render(tridentEntity, d, e, f, g, h);
        GlStateManager.enableLighting();
    }

    protected Identifier getTextureLocation(TridentEntity tridentEntity) {
        return TEXTURE_LOCATION;
    }

    private double lerp(double d, double e, double f) {
        return d + (e - d) * f;
    }

    protected void renderLeash(TridentEntity tridentEntity, double d, double e, double f, float g, float h) {
        Entity entity = tridentEntity.getEntity();
        if (entity != null && tridentEntity.isNoClip()) {
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            double i = this.lerp(entity.lastYaw, entity.yaw, h * 0.5F) * (float) (Math.PI / 180.0);
            double j = Math.cos(i);
            double k = Math.sin(i);
            double l = this.lerp(entity.lastX, entity.x, h);
            double m = this.lerp(entity.lastY + entity.getEyeHeight() * 0.8, entity.y + entity.getEyeHeight() * 0.8, h);
            double n = this.lerp(entity.lastZ, entity.z, h);
            double o = j - k;
            double p = k + j;
            double q = this.lerp(tridentEntity.lastX, tridentEntity.x, h);
            double r = this.lerp(tridentEntity.lastY, tridentEntity.y, h);
            double s = this.lerp(tridentEntity.lastZ, tridentEntity.z, h);
            double t = (float)(l - q);
            double u = (float)(m - r);
            double v = (float)(n - s);
            double w = Math.sqrt(t * t + u * u + v * v);
            int x = tridentEntity.getNetworkId() + tridentEntity.ticks;
            double y = (x + h) * -0.1;
            double z = Math.min(0.5, w / 30.0);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, 255.0F, 255.0F);
            bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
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
                bufferBuilder.vertex(hb, ib, jb).color(kb, lb, mb, 1.0F).nextVertex();
                bufferBuilder.vertex(hb + 0.1 * gb, ib + 0.1 * gb, jb).color(kb, lb, mb, 1.0F).nextVertex();
                if (db > tridentEntity.returnTimer * 2) {
                    break;
                }
            }

            tesselator.end();
            bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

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
                bufferBuilder.vertex(rb, sb, tb).color(ub, vb, wb, 1.0F).nextVertex();
                bufferBuilder.vertex(rb + 0.1 * qb, sb, tb + 0.1 * qb).color(ub, vb, wb, 1.0F).nextVertex();
                if (nb > tridentEntity.returnTimer * 2) {
                    break;
                }
            }

            tesselator.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableCull();
        }
    }
}

