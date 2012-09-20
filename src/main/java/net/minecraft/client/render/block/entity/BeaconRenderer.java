package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer {
    public void render(BeaconBlockEntity var1, double var2, double var4, double var6, float var8) {
        float var9 = var1.getBeamAngle();
        if (var9 > 0.0F) {
            Tesselator var10 = Tesselator.INSTANCE;
            this.bindTexture("/misc/beam.png");
            GL11.glTexParameterf(3553, 10242, 10497.0F);
            GL11.glTexParameterf(3553, 10243, 10497.0F);
            GL11.glDisable(2896);
            GL11.glDisable(2884);
            GL11.glDepthMask(true);
            float var11 = (float)var1.getWorld().getTime() + var8;
            float var12 = -var11 * 0.1F - MathHelper.floor(-var11 * 0.1F);

            for (int var13 = 1; var13 < 3; var13++) {
                double var14 = var11 * 0.05 * (1.0 - (var13 & 1) * 2.5);
                var10.begin();
                var10.color(255, 255, 255, 32);
                double var16 = var13 * 0.15;
                double var18 = 0.5 + Math.cos(var14 + (Math.PI * 3.0 / 4.0)) * var16;
                double var20 = 0.5 + Math.sin(var14 + (Math.PI * 3.0 / 4.0)) * var16;
                double var22 = 0.5 + Math.cos(var14 + (Math.PI / 4)) * var16;
                double var24 = 0.5 + Math.sin(var14 + (Math.PI / 4)) * var16;
                double var26 = 0.5 + Math.cos(var14 + (Math.PI * 5.0 / 4.0)) * var16;
                double var28 = 0.5 + Math.sin(var14 + (Math.PI * 5.0 / 4.0)) * var16;
                double var30 = 0.5 + Math.cos(var14 + (Math.PI * 7.0 / 4.0)) * var16;
                double var32 = 0.5 + Math.sin(var14 + (Math.PI * 7.0 / 4.0)) * var16;
                double var34 = 256.0F * var9;
                double var36 = 0.0;
                double var38 = 1.0;
                double var40 = -1.0F + var12;
                double var42 = 256.0F * var9 * (0.5 / var16) + var40;
                var10.vertex(var2 + var18, var4 + var34, var6 + var20, var38, var42);
                var10.vertex(var2 + var18, var4, var6 + var20, var38, var40);
                var10.vertex(var2 + var22, var4, var6 + var24, var36, var40);
                var10.vertex(var2 + var22, var4 + var34, var6 + var24, var36, var42);
                var10.vertex(var2 + var30, var4 + var34, var6 + var32, var38, var42);
                var10.vertex(var2 + var30, var4, var6 + var32, var38, var40);
                var10.vertex(var2 + var26, var4, var6 + var28, var36, var40);
                var10.vertex(var2 + var26, var4 + var34, var6 + var28, var36, var42);
                var10.vertex(var2 + var22, var4 + var34, var6 + var24, var38, var42);
                var10.vertex(var2 + var22, var4, var6 + var24, var38, var40);
                var10.vertex(var2 + var30, var4, var6 + var32, var36, var40);
                var10.vertex(var2 + var30, var4 + var34, var6 + var32, var36, var42);
                var10.vertex(var2 + var26, var4 + var34, var6 + var28, var38, var42);
                var10.vertex(var2 + var26, var4, var6 + var28, var38, var40);
                var10.vertex(var2 + var18, var4, var6 + var20, var36, var40);
                var10.vertex(var2 + var18, var4 + var34, var6 + var20, var36, var42);
                var10.end();
            }

            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glEnable(3553);
            GL11.glDepthMask(true);
        }
    }
}

