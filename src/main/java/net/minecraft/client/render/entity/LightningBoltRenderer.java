package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LightningBoltRenderer extends EntityRenderer {
    public LightningBoltRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(LightningBoltEntity var1, double var2, double var4, double var6, float var8, float var9) {
        Tesselator var10 = Tesselator.getInstance();
        BufferBuilder var11 = var10.getBuffer();
        GlStateManager.disableTexture();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        double[] var12 = new double[8];
        double[] var13 = new double[8];
        double var14 = 0.0;
        double var16 = 0.0;
        Random var18 = new Random(var1.seed);

        for (int var19 = 7; var19 >= 0; var19--) {
            var12[var19] = var14;
            var13[var19] = var16;
            var14 += var18.nextInt(11) - 5;
            var16 += var18.nextInt(11) - 5;
        }

        for (int var46 = 0; var46 < 4; var46++) {
            Random var47 = new Random(var1.seed);

            for (int var20 = 0; var20 < 3; var20++) {
                int var21 = 7;
                int var22 = 0;
                if (var20 > 0) {
                    var21 = 7 - var20;
                }

                if (var20 > 0) {
                    var22 = var21 - 2;
                }

                double var23 = var12[var21] - var14;
                double var25 = var13[var21] - var16;

                for (int var27 = var21; var27 >= var22; var27--) {
                    double var28 = var23;
                    double var30 = var25;
                    if (var20 == 0) {
                        var23 += var47.nextInt(11) - 5;
                        var25 += var47.nextInt(11) - 5;
                    } else {
                        var23 += var47.nextInt(31) - 15;
                        var25 += var47.nextInt(31) - 15;
                    }

                    var11.begin(5);
                    float var32 = 0.5F;
                    var11.color(0.9F * var32, 0.9F * var32, 1.0F * var32, 0.3F);
                    double var33 = 0.1 + var46 * 0.2;
                    if (var20 == 0) {
                        var33 *= var27 * 0.1 + 1.0;
                    }

                    double var35 = 0.1 + var46 * 0.2;
                    if (var20 == 0) {
                        var35 *= (var27 - 1) * 0.1 + 1.0;
                    }

                    for (int var37 = 0; var37 < 5; var37++) {
                        double var38 = var2 + 0.5 - var33;
                        double var40 = var6 + 0.5 - var33;
                        if (var37 == 1 || var37 == 2) {
                            var38 += var33 * 2.0;
                        }

                        if (var37 == 2 || var37 == 3) {
                            var40 += var33 * 2.0;
                        }

                        double var42 = var2 + 0.5 - var35;
                        double var44 = var6 + 0.5 - var35;
                        if (var37 == 1 || var37 == 2) {
                            var42 += var35 * 2.0;
                        }

                        if (var37 == 2 || var37 == 3) {
                            var44 += var35 * 2.0;
                        }

                        var11.vertex(var42 + var23, var4 + var27 * 16, var44 + var25);
                        var11.vertex(var38 + var28, var4 + (var27 + 1) * 16, var40 + var30);
                    }

                    var10.end();
                }
            }
        }

        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture();
    }

    protected Identifier getTextureLocation(LightningBoltEntity var1) {
        return null;
    }
}

