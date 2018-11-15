package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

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

    public void setLightColor(T mobEntity) {
        int i = mobEntity.getLightLevel();
        int j = i % 65536;
        int k = i / 65536;
        GLX.multiTexCoord(GLX.GL_TEXTURE1, j, k);
    }

    protected void renderRiders(T mobEntity, double d, double e, double f, float g, float h) {
        Entity entity = mobEntity.getLeashHolder();
        if (entity != null) {
            e -= (1.6 - mobEntity.height) * 0.5;
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            double i = MathHelper.m_59757993(entity.yaw, h * 0.5F, entity.lastYaw) * (float) (Math.PI / 180.0);
            double j = MathHelper.m_59757993(entity.pitch, h * 0.5F, entity.lastPitch) * (float) (Math.PI / 180.0);
            double k = Math.cos(i);
            double l = Math.sin(i);
            double m = Math.sin(j);
            if (entity instanceof DecorationEntity) {
                k = 0.0;
                l = 0.0;
                m = -1.0;
            }

            double n = Math.cos(j);
            double o = MathHelper.m_23874002(h, entity.lastX, entity.x) - k * 0.7 - l * 0.5 * n;
            double p = MathHelper.m_23874002(h, entity.lastY + entity.getEyeHeight() * 0.7, entity.y + entity.getEyeHeight() * 0.7) - m * 0.5 - 0.25;
            double q = MathHelper.m_23874002(h, entity.lastZ, entity.z) - l * 0.7 + k * 0.5 * n;
            double r = MathHelper.m_59757993(mobEntity.bodyYaw, h, mobEntity.lastBodyYaw) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            k = Math.cos(r) * mobEntity.width * 0.4;
            l = Math.sin(r) * mobEntity.width * 0.4;
            double s = MathHelper.m_23874002(h, mobEntity.lastX, mobEntity.x) + k;
            double t = MathHelper.m_23874002(h, mobEntity.lastY, mobEntity.y);
            double u = MathHelper.m_23874002(h, mobEntity.lastZ, mobEntity.z) + l;
            d += k;
            f += l;
            double v = (float)(o - s);
            double w = (float)(p - t);
            double x = (float)(q - u);
            GlStateManager.disableBoundTexture();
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

            tessellator.end();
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

            tessellator.end();
            GlStateManager.enableLighting();
            GlStateManager.enableBoundTexture();
            GlStateManager.enableCull();
        }
    }
}

