package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.mob.MobEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class MobEntityRenderer extends LivingEntityRenderer {
    public MobEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    protected boolean method_5791(MobEntity var1) {
        return super.method_5781(var1) && (var1.method_5394() || var1.method_5392() && var1 == this.dispatcher.field_6483);
    }

    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
        this.method_5792(var1, var2, var4, var6, var8, var9);
    }

    private double method_5790(double var1, double var3, double var5) {
        return var1 + (var3 - var1) * var5;
    }

    protected void method_5792(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        Entity var10 = var1.getLeashOwner();
        if (var10 != null) {
            var4 -= (1.6 - var1.height) * 0.5;
            Tessellator var11 = Tessellator.INSTANCE;
            double var12 = this.method_5790(var10.prevYaw, var10.yaw, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var14 = this.method_5790(var10.prevPitch, var10.pitch, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var16 = Math.cos(var12);
            double var18 = Math.sin(var12);
            double var20 = Math.sin(var14);
            if (var10 instanceof AbstractDecorationEntity) {
                var16 = 0.0;
                var18 = 0.0;
                var20 = -1.0;
            }

            double var22 = Math.cos(var14);
            double var24 = this.method_5790(var10.prevX, var10.x, var9) - var16 * 0.7 - var18 * 0.5 * var22;
            double var26 = this.method_5790(var10.prevY + var10.getEyeHeight() * 0.7, var10.y + var10.getEyeHeight() * 0.7, var9) - var20 * 0.5 - 0.25;
            double var28 = this.method_5790(var10.prevZ, var10.z, var9) - var18 * 0.7 + var16 * 0.5 * var22;
            double var30 = this.method_5790(var1.prevBodyYaw, var1.bodyYaw, var9) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            var16 = Math.cos(var30) * var1.width * 0.4;
            var18 = Math.sin(var30) * var1.width * 0.4;
            double var32 = this.method_5790(var1.prevX, var1.x, var9) + var16;
            double var34 = this.method_5790(var1.prevY, var1.y, var9);
            double var36 = this.method_5790(var1.prevZ, var1.z, var9) + var18;
            var2 += var16;
            var6 += var18;
            double var38 = (float)(var24 - var32);
            double var40 = (float)(var26 - var34);
            double var42 = (float)(var28 - var36);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(2884);
            byte var44 = 24;
            double var45 = 0.025;
            var11.begin(5);

            for (int var47 = 0; var47 <= 24; var47++) {
                if (var47 % 2 == 0) {
                    var11.color(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var11.color(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var48 = var47 / 24.0F;
                var11.vertex(
                    var2 + var38 * var48 + 0.0, var4 + var40 * (var48 * var48 + var48) * 0.5 + ((24.0F - var47) / 18.0F + 0.125F), var6 + var42 * var48
                );
                var11.vertex(
                    var2 + var38 * var48 + 0.025,
                    var4 + var40 * (var48 * var48 + var48) * 0.5 + ((24.0F - var47) / 18.0F + 0.125F) + 0.025,
                    var6 + var42 * var48
                );
            }

            var11.end();
            var11.begin(5);

            for (int var54 = 0; var54 <= 24; var54++) {
                if (var54 % 2 == 0) {
                    var11.color(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var11.color(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var55 = var54 / 24.0F;
                var11.vertex(
                    var2 + var38 * var55 + 0.0, var4 + var40 * (var55 * var55 + var55) * 0.5 + ((24.0F - var54) / 18.0F + 0.125F) + 0.025, var6 + var42 * var55
                );
                var11.vertex(
                    var2 + var38 * var55 + 0.025,
                    var4 + var40 * (var55 * var55 + var55) * 0.5 + ((24.0F - var54) / 18.0F + 0.125F),
                    var6 + var42 * var55 + 0.025
                );
            }

            var11.end();
            GL11.glEnable(2896);
            GL11.glEnable(3553);
            GL11.glEnable(2884);
        }
    }
}

