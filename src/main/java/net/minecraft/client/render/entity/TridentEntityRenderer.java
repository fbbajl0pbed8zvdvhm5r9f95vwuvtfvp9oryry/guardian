package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.model.TridentEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TridentEntityRenderer extends EntityRenderer<TridentEntity> {
    public static final Identifier SKIN = new Identifier("textures/entity/trident.png");
    private final TridentEntityModel model = new TridentEntityModel();

    public TridentEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_4133(TridentEntity tridentEntity, double d, double e, double f, float g, float h) {
        this.bindEntityTexture(tridentEntity);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.translatef((float)d, (float)e, (float)f);
        GlStateManager.rotatef(MathHelper.lerp(h, tridentEntity.prevYaw, tridentEntity.yaw) - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(MathHelper.lerp(h, tridentEntity.prevPitch, tridentEntity.pitch) + 90.0F, 0.0F, 0.0F, 1.0F);
        this.model.renderItem();
        GlStateManager.popMatrix();
        this.method_4131(tridentEntity, d, e, f, g, h);
        super.render(tridentEntity, d, e, f, g, h);
        GlStateManager.enableLighting();
    }

    protected Identifier method_4134(TridentEntity tridentEntity) {
        return SKIN;
    }

    protected void method_4131(TridentEntity tridentEntity, double d, double e, double f, float g, float h) {
        Entity entity = tridentEntity.getOwner();
        if (entity != null && tridentEntity.isNoClip()) {
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
            double i = MathHelper.lerp(h * 0.5F, entity.yaw, entity.prevYaw) * (float) (Math.PI / 180.0);
            double j = Math.cos(i);
            double k = Math.sin(i);
            double l = MathHelper.lerp(h, entity.prevX, entity.x);
            double m = MathHelper.lerp(h, entity.prevY + entity.getStandingEyeHeight() * 0.8, entity.y + entity.getStandingEyeHeight() * 0.8);
            double n = MathHelper.lerp(h, entity.prevZ, entity.z);
            double o = j - k;
            double p = k + j;
            double q = MathHelper.lerp(h, tridentEntity.prevX, tridentEntity.x);
            double r = MathHelper.lerp(h, tridentEntity.prevY, tridentEntity.y);
            double s = MathHelper.lerp(h, tridentEntity.prevZ, tridentEntity.z);
            double t = (float)(l - q);
            double u = (float)(m - r);
            double v = (float)(n - s);
            double w = Math.sqrt(t * t + u * u + v * v);
            int x = tridentEntity.getEntityId() + tridentEntity.age;
            double y = (x + h) * -0.1;
            double z = Math.min(0.5, w / 30.0);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, 255.0F, 255.0F);
            bufferBuilder.method_1328(5, VertexFormats.field_1576);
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
                if (db > tridentEntity.field_7649 * 2) {
                    break;
                }
            }

            tessellator.draw();
            bufferBuilder.method_1328(5, VertexFormats.field_1576);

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
                if (nb > tridentEntity.field_7649 * 2) {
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

