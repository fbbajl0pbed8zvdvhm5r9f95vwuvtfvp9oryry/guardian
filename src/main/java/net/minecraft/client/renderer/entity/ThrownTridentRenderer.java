package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.TridentModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownTrident;

@Environment(EnvType.CLIENT)
public class ThrownTridentRenderer extends EntityRenderer<ThrownTrident> {
    public static final ResourceLocation TRIDENT_LOCATION = new ResourceLocation("textures/entity/trident.png");
    private final TridentModel model = new TridentModel();

    public ThrownTridentRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(ThrownTrident thrownTrident, double d, double e, double f, float g, float h) {
        this.bindTexture(thrownTrident);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.translatef((float)d, (float)e, (float)f);
        GlStateManager.rotatef(Mth.lerp(h, thrownTrident.yRotO, thrownTrident.yRot) - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(Mth.lerp(h, thrownTrident.xRotO, thrownTrident.xRot) + 90.0F, 0.0F, 0.0F, 1.0F);
        this.model.render();
        GlStateManager.popMatrix();
        this.renderLeash(thrownTrident, d, e, f, g, h);
        super.render(thrownTrident, d, e, f, g, h);
        GlStateManager.enableLighting();
    }

    protected ResourceLocation getTextureLocation(ThrownTrident thrownTrident) {
        return TRIDENT_LOCATION;
    }

    protected void renderLeash(ThrownTrident thrownTrident, double d, double e, double f, float g, float h) {
        Entity entity = thrownTrident.getOwner();
        if (entity != null && thrownTrident.isNoPhysics()) {
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            double i = Mth.lerp(h * 0.5F, entity.yRot, entity.yRotO) * (float) (Math.PI / 180.0);
            double j = Math.cos(i);
            double k = Math.sin(i);
            double l = Mth.lerp(h, entity.xo, entity.x);
            double m = Mth.lerp(h, entity.yo + entity.getEyeHeight() * 0.8, entity.y + entity.getEyeHeight() * 0.8);
            double n = Mth.lerp(h, entity.zo, entity.z);
            double o = j - k;
            double p = k + j;
            double q = Mth.lerp(h, thrownTrident.xo, thrownTrident.x);
            double r = Mth.lerp(h, thrownTrident.yo, thrownTrident.y);
            double s = Mth.lerp(h, thrownTrident.zo, thrownTrident.z);
            double t = (float)(l - q);
            double u = (float)(m - r);
            double v = (float)(n - s);
            double w = Math.sqrt(t * t + u * u + v * v);
            int x = thrownTrident.getId() + thrownTrident.tickCount;
            double y = (x + h) * -0.1;
            double z = Math.min(0.5, w / 30.0);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, 255.0F, 255.0F);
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
                bufferBuilder.vertex(hb, ib, jb).color(kb, lb, mb, 1.0F).endVertex();
                bufferBuilder.vertex(hb + 0.1 * gb, ib + 0.1 * gb, jb).color(kb, lb, mb, 1.0F).endVertex();
                if (db > thrownTrident.clientSideReturnTridentTickCount * 2) {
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
                bufferBuilder.vertex(rb, sb, tb).color(ub, vb, wb, 1.0F).endVertex();
                bufferBuilder.vertex(rb + 0.1 * qb, sb, tb + 0.1 * qb).color(ub, vb, wb, 1.0F).endVertex();
                if (nb > thrownTrident.clientSideReturnTridentTickCount * 2) {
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

