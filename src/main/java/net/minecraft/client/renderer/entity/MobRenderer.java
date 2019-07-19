package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.culling.Culler;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.HangingEntity;

@Environment(EnvType.CLIENT)
public abstract class MobRenderer<T extends Mob, M extends EntityModel<T>> extends LivingEntityRenderer<T, M> {
    public MobRenderer(EntityRenderDispatcher entityRenderDispatcher, M entityModel, float f) {
        super(entityRenderDispatcher, entityModel, f);
    }

    protected boolean shouldShowName(T mob) {
        return super.shouldShowName(mob) && (mob.shouldShowName() || mob.hasCustomName() && mob == this.entityRenderDispatcher.crosshairPickEntity);
    }

    public boolean shouldRender(T mob, Culler culler, double d, double e, double f) {
        if (super.shouldRender(mob, culler, d, e, f)) {
            return true;
        }

        Entity entity = mob.getLeashHolder();
        return entity != null ? culler.isVisible(entity.getBoundingBoxForCulling()) : false;
    }

    public void render(T mob, double d, double e, double f, float g, float h) {
        super.render(mob, d, e, f, g, h);
        if (!this.solidRender) {
            this.renderLeash(mob, d, e, f, g, h);
        }
    }

    protected void renderLeash(T mob, double d, double e, double f, float g, float h) {
        Entity entity = mob.getLeashHolder();
        if (entity != null) {
            e -= (1.6 - mob.getBbHeight()) * 0.5;
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            double i = Mth.lerp(h * 0.5F, entity.yRot, entity.yRotO) * (float) (Math.PI / 180.0);
            double j = Mth.lerp(h * 0.5F, entity.xRot, entity.xRotO) * (float) (Math.PI / 180.0);
            double k = Math.cos(i);
            double l = Math.sin(i);
            double m = Math.sin(j);
            if (entity instanceof HangingEntity) {
                k = 0.0;
                l = 0.0;
                m = -1.0;
            }

            double n = Math.cos(j);
            double o = Mth.lerp(h, entity.xo, entity.x) - k * 0.7 - l * 0.5 * n;
            double p = Mth.lerp(h, entity.yo + entity.getEyeHeight() * 0.7, entity.y + entity.getEyeHeight() * 0.7) - m * 0.5 - 0.25;
            double q = Mth.lerp(h, entity.zo, entity.z) - l * 0.7 + k * 0.5 * n;
            double r = Mth.lerp(h, mob.yBodyRot, mob.yBodyRotO) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            k = Math.cos(r) * mob.getBbWidth() * 0.4;
            l = Math.sin(r) * mob.getBbWidth() * 0.4;
            double s = Mth.lerp(h, mob.xo, mob.x) + k;
            double t = Mth.lerp(h, mob.yo, mob.y);
            double u = Mth.lerp(h, mob.zo, mob.z) + l;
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
                    .endVertex();
                bufferBuilder.vertex(d + v * eb + 0.025, e + w * (eb * eb + eb) * 0.5 + ((24.0F - ab) / 18.0F + 0.125F) + 0.025, f + x * eb)
                    .color(bb, cb, db, 1.0F)
                    .endVertex();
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
                    .endVertex();
                bufferBuilder.vertex(d + v * jb + 0.025, e + w * (jb * jb + jb) * 0.5 + ((24.0F - fb) / 18.0F + 0.125F), f + x * jb + 0.025)
                    .color(gb, hb, ib, 1.0F)
                    .endVertex();
            }

            tesselator.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableCull();
        }
    }
}

