package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.living.mob.MobEntity;

@Environment(EnvType.CLIENT)
public abstract class MobRenderer extends LivingEntityRenderer {
    public MobRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
    }

    protected boolean shouldRenderNameTag(MobEntity var1) {
        return super.shouldRenderNameTag(var1) && (var1.shouldShowNameTag() || var1.hasCustomName() && var1 == this.dispatcher.targetEntity);
    }

    public boolean shouldRender(MobEntity var1, Culler var2, double var3, double var5, double var7) {
        if (super.shouldRender(var1, var2, var3, var5, var7)) {
            return true;
        } else if (var1.isLeashed() && var1.getLeashHolder() != null) {
            Entity var9 = var1.getLeashHolder();
            return var2.isVisible(var9.getShape());
        } else {
            return false;
        }
    }

    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
        this.renderRiders(var1, var2, var4, var6, var8, var9);
    }

    public void setLightColor(MobEntity var1, float var2) {
        int var3 = var1.getLightLevel(var2);
        int var4 = var3 % 65536;
        int var5 = var3 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var4 / 1.0F, var5 / 1.0F);
    }

    private double lerp(double var1, double var3, double var5) {
        return var1 + (var3 - var1) * var5;
    }

    protected void renderRiders(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        Entity var10 = var1.getLeashHolder();
        if (var10 != null) {
            var4 -= (1.6 - var1.height) * 0.5;
            Tesselator var11 = Tesselator.getInstance();
            BufferBuilder var12 = var11.getBuffer();
            double var13 = this.lerp(var10.lastYaw, var10.yaw, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var15 = this.lerp(var10.lastPitch, var10.pitch, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var17 = Math.cos(var13);
            double var19 = Math.sin(var13);
            double var21 = Math.sin(var15);
            if (var10 instanceof DecorationEntity) {
                var17 = 0.0;
                var19 = 0.0;
                var21 = -1.0;
            }

            double var23 = Math.cos(var15);
            double var25 = this.lerp(var10.lastX, var10.x, var9) - var17 * 0.7 - var19 * 0.5 * var23;
            double var27 = this.lerp(var10.lastY + var10.getEyeHeight() * 0.7, var10.y + var10.getEyeHeight() * 0.7, var9) - var21 * 0.5 - 0.25;
            double var29 = this.lerp(var10.lastZ, var10.z, var9) - var19 * 0.7 + var17 * 0.5 * var23;
            double var31 = this.lerp(var1.lastBodyYaw, var1.bodyYaw, var9) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            var17 = Math.cos(var31) * var1.width * 0.4;
            var19 = Math.sin(var31) * var1.width * 0.4;
            double var33 = this.lerp(var1.lastX, var1.x, var9) + var17;
            double var35 = this.lerp(var1.lastY, var1.y, var9);
            double var37 = this.lerp(var1.lastZ, var1.z, var9) + var19;
            var2 += var17;
            var6 += var19;
            double var39 = (float)(var25 - var33);
            double var41 = (float)(var27 - var35);
            double var43 = (float)(var29 - var37);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            byte var45 = 24;
            double var46 = 0.025;
            var12.begin(5);

            for (int var48 = 0; var48 <= 24; var48++) {
                if (var48 % 2 == 0) {
                    var12.color(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var12.color(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var49 = var48 / 24.0F;
                var12.vertex(
                    var2 + var39 * var49 + 0.0, var4 + var41 * (var49 * var49 + var49) * 0.5 + ((24.0F - var48) / 18.0F + 0.125F), var6 + var43 * var49
                );
                var12.vertex(
                    var2 + var39 * var49 + 0.025,
                    var4 + var41 * (var49 * var49 + var49) * 0.5 + ((24.0F - var48) / 18.0F + 0.125F) + 0.025,
                    var6 + var43 * var49
                );
            }

            var11.end();
            var12.begin(5);

            for (int var55 = 0; var55 <= 24; var55++) {
                if (var55 % 2 == 0) {
                    var12.color(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var12.color(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var56 = var55 / 24.0F;
                var12.vertex(
                    var2 + var39 * var56 + 0.0, var4 + var41 * (var56 * var56 + var56) * 0.5 + ((24.0F - var55) / 18.0F + 0.125F) + 0.025, var6 + var43 * var56
                );
                var12.vertex(
                    var2 + var39 * var56 + 0.025,
                    var4 + var41 * (var56 * var56 + var56) * 0.5 + ((24.0F - var55) / 18.0F + 0.125F),
                    var6 + var43 * var56 + 0.025
                );
            }

            var11.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableCull();
        }
    }
}

