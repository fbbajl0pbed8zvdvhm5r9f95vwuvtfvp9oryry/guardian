package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.mob.MobEntity;

@Environment(EnvType.CLIENT)
public abstract class MobEntityRenderer extends LivingEntityRenderer {
    public MobEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1, var2, var3);
    }

    protected boolean hasLabel(MobEntity var1) {
        return super.hasLabel(var1) && (var1.shouldRenderName() || var1.hasCustomName() && var1 == this.dispatcher.field_7998);
    }

    public boolean shouldRender(MobEntity var1, CameraView var2, double var3, double var5, double var7) {
        if (super.shouldRender(var1, var2, var3, var5, var7)) {
            return true;
        } else if (var1.isLeashed() && var1.getLeashOwner() != null) {
            Entity var9 = var1.getLeashOwner();
            return var2.isBoxInFrustum(var9.getBoundingBox());
        } else {
            return false;
        }
    }

    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
        this.method_5792(var1, var2, var4, var6, var8, var9);
    }

    public void method_10261(MobEntity var1, float var2) {
        int var3 = var1.getLightmapCoordinates(var2);
        int var4 = var3 % 65536;
        int var5 = var3 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var4 / 1.0F, var5 / 1.0F);
    }

    private double method_5790(double var1, double var3, double var5) {
        return var1 + (var3 - var1) * var5;
    }

    protected void method_5792(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        Entity var10 = var1.getLeashOwner();
        if (var10 != null) {
            var4 -= (1.6 - var1.height) * 0.5;
            Tessellator var11 = Tessellator.getInstance();
            BufferBuilder var12 = var11.getBuffer();
            double var13 = this.method_5790(var10.prevYaw, var10.yaw, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var15 = this.method_5790(var10.prevPitch, var10.pitch, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var17 = Math.cos(var13);
            double var19 = Math.sin(var13);
            double var21 = Math.sin(var15);
            if (var10 instanceof AbstractDecorationEntity) {
                var17 = 0.0;
                var19 = 0.0;
                var21 = -1.0;
            }

            double var23 = Math.cos(var15);
            double var25 = this.method_5790(var10.prevX, var10.x, var9) - var17 * 0.7 - var19 * 0.5 * var23;
            double var27 = this.method_5790(var10.prevY + var10.getEyeHeight() * 0.7, var10.y + var10.getEyeHeight() * 0.7, var9) - var21 * 0.5 - 0.25;
            double var29 = this.method_5790(var10.prevZ, var10.z, var9) - var19 * 0.7 + var17 * 0.5 * var23;
            double var31 = this.method_5790(var1.prevBodyYaw, var1.bodyYaw, var9) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            var17 = Math.cos(var31) * var1.width * 0.4;
            var19 = Math.sin(var31) * var1.width * 0.4;
            double var33 = this.method_5790(var1.prevX, var1.x, var9) + var17;
            double var35 = this.method_5790(var1.prevY, var1.y, var9);
            double var37 = this.method_5790(var1.prevZ, var1.z, var9) + var19;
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
            var12.method_9737(5);

            for (int var48 = 0; var48 <= 24; var48++) {
                if (var48 % 2 == 0) {
                    var12.method_9731(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var12.method_9731(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var49 = var48 / 24.0F;
                var12.method_9742(
                    var2 + var39 * var49 + 0.0, var4 + var41 * (var49 * var49 + var49) * 0.5 + ((24.0F - var48) / 18.0F + 0.125F), var6 + var43 * var49
                );
                var12.method_9742(
                    var2 + var39 * var49 + 0.025,
                    var4 + var41 * (var49 * var49 + var49) * 0.5 + ((24.0F - var48) / 18.0F + 0.125F) + 0.025,
                    var6 + var43 * var49
                );
            }

            var11.method_9927();
            var12.method_9737(5);

            for (int var55 = 0; var55 <= 24; var55++) {
                if (var55 % 2 == 0) {
                    var12.method_9731(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var12.method_9731(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var56 = var55 / 24.0F;
                var12.method_9742(
                    var2 + var39 * var56 + 0.0, var4 + var41 * (var56 * var56 + var56) * 0.5 + ((24.0F - var55) / 18.0F + 0.125F) + 0.025, var6 + var43 * var56
                );
                var12.method_9742(
                    var2 + var39 * var56 + 0.025,
                    var4 + var41 * (var56 * var56 + var56) * 0.5 + ((24.0F - var55) / 18.0F + 0.125F),
                    var6 + var43 * var56 + 0.025
                );
            }

            var11.method_9927();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.enableCull();
        }
    }
}

