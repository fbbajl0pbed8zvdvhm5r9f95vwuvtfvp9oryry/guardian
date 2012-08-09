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
        Tesselator var9 = Tesselator.INSTANCE;
        GL11.glDisable(3553);
        GL11.glDisable(2896);
        GL11.glDepthMask(false);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 1);
        float var10 = var1.getBeamAngle();
        float var11 = var1.getWorld().getTimeOfDay(var8);
        float var12 = 0.102F + Math.max(0.0F, MathHelper.sin((var11 - 0.25F) * 2.0F * (float) Math.PI)) * 0.0F;

        for (int var13 = 0; var13 < 4; var13++) {
            var9.begin(5);
            var9.color(1.0F, 1.0F, 1.0F, var10 * var12);
            double var14 = 0.1 + var13 * 0.2;
            double var16 = 0.1 + var13 * 0.2;
            var16 *= 0.9;

            for (int var18 = 0; var18 < 5; var18++) {
                double var19 = -var14;
                double var21 = -var14;
                if (var18 == 1 || var18 == 2) {
                    var19 += var14 * 2.0;
                }

                if (var18 == 2 || var18 == 3) {
                    var21 += var14 * 2.0;
                }

                double var23 = -var16;
                double var25 = -var16;
                if (var18 == 1 || var18 == 2) {
                    var23 += var16 * 2.0;
                }

                if (var18 == 2 || var18 == 3) {
                    var25 += var16 * 2.0;
                }

                var9.vertex(var2 + 0.5 + var23, var4, var6 + 0.5 + var25);
                var9.vertex(var2 + 0.5 + var19 * 1.0 * var10, var4 + 256.0F * var10, var6 + 0.5 + var21 * 1.0 * var10);
            }

            var9.end();
        }

        GL11.glDisable(3042);
        GL11.glEnable(2896);
        GL11.glEnable(3553);
    }
}

