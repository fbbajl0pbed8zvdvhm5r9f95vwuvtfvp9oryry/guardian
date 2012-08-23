package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer {
    public void render(BeaconBlockEntity var1, double var2, double var4, double var6, float var8) {
        float var9 = var1.getBeamAngle();
        if (var9 > 0.0F) {
            Tesselator var10 = Tesselator.INSTANCE;
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 1);

            for (int var11 = 0; var11 < 4; var11++) {
                var10.begin(5);
                var10.color(255, 255, 255, 32);
                double var12 = 0.1 + var11 * 0.2;
                double var14 = 0.1 + var11 * 0.2;
                var14 *= 0.9;

                for (int var16 = 0; var16 < 5; var16++) {
                    double var17 = -var12;
                    double var19 = -var12;
                    if (var16 == 1 || var16 == 2) {
                        var17 += var12 * 2.0;
                    }

                    if (var16 == 2 || var16 == 3) {
                        var19 += var12 * 2.0;
                    }

                    double var21 = -var14;
                    double var23 = -var14;
                    if (var16 == 1 || var16 == 2) {
                        var21 += var14 * 2.0;
                    }

                    if (var16 == 2 || var16 == 3) {
                        var23 += var14 * 2.0;
                    }

                    var10.vertex(var2 + 0.5 + var21, var4, var6 + 0.5 + var23);
                    var10.vertex(var2 + 0.5 + var17 * 1.0 * var9, var4 + 256.0F * var9, var6 + 0.5 + var19 * 1.0 * var9);
                }

                var10.end();
            }

            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glEnable(3553);
            GL11.glDepthMask(true);
        }
    }
}

