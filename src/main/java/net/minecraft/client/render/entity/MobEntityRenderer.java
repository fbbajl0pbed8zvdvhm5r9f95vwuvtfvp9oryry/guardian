package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VisibleRegion;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class MobEntityRenderer<T extends MobEntity, M extends EntityModel<T>> extends LivingEntityRenderer<T, M> {
    public MobEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, M entityModel, float f) {
        super(entityRenderDispatcher, entityModel, f);
    }

    protected boolean method_4071(T mobEntity) {
        return super.method_4055(mobEntity) && (mobEntity.shouldRenderName() || mobEntity.hasCustomName() && mobEntity == this.renderManager.targetedEntity);
    }

    public boolean method_4068(T mobEntity, VisibleRegion visibleRegion, double d, double e, double f) {
        if (super.isVisible(mobEntity, visibleRegion, d, e, f)) {
            return true;
        }

        Entity entity = mobEntity.getHoldingEntity();
        return entity != null ? visibleRegion.intersects(entity.getVisibilityBoundingBox()) : false;
    }

    public void method_4072(T mobEntity, double d, double e, double f, float g, float h) {
        super.method_4054(mobEntity, d, e, f, g, h);
        if (!this.renderOutlines) {
            this.method_4073(mobEntity, d, e, f, g, h);
        }
    }

    protected void method_4073(T mobEntity, double d, double e, double f, float g, float h) {
        Entity entity = mobEntity.getHoldingEntity();
        if (entity != null) {
            e -= (1.6 - mobEntity.getHeight()) * 0.5;
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
            double i = MathHelper.lerp(h * 0.5F, entity.yaw, entity.prevYaw) * (float) (Math.PI / 180.0);
            double j = MathHelper.lerp(h * 0.5F, entity.pitch, entity.prevPitch) * (float) (Math.PI / 180.0);
            double k = Math.cos(i);
            double l = Math.sin(i);
            double m = Math.sin(j);
            if (entity instanceof AbstractDecorationEntity) {
                k = 0.0;
                l = 0.0;
                m = -1.0;
            }

            double n = Math.cos(j);
            double o = MathHelper.lerp(h, entity.prevX, entity.x) - k * 0.7 - l * 0.5 * n;
            double p = MathHelper.lerp(h, entity.prevY + entity.getStandingEyeHeight() * 0.7, entity.y + entity.getStandingEyeHeight() * 0.7) - m * 0.5 - 0.25;
            double q = MathHelper.lerp(h, entity.prevZ, entity.z) - l * 0.7 + k * 0.5 * n;
            double r = MathHelper.lerp(h, mobEntity.field_6283, mobEntity.field_6220) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            k = Math.cos(r) * mobEntity.getWidth() * 0.4;
            l = Math.sin(r) * mobEntity.getWidth() * 0.4;
            double s = MathHelper.lerp(h, mobEntity.prevX, mobEntity.x) + k;
            double t = MathHelper.lerp(h, mobEntity.prevY, mobEntity.y);
            double u = MathHelper.lerp(h, mobEntity.prevZ, mobEntity.z) + l;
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

