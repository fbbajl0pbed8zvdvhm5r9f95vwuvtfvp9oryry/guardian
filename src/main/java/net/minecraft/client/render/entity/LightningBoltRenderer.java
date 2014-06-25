package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.global.LightningBoltEntity;

@Environment(EnvType.CLIENT)
public class LightningBoltRenderer extends EntityRenderer {
    public LightningBoltRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(LightningBoltEntity var1, double var2, double var4, double var6, float var8, float var9) {
        Tesselator var10 = Tesselator.INSTANCE;
        GlStateManager.disableTexture();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        double[] var11 = new double[8];
        double[] var12 = new double[8];
        double var13 = 0.0;
        double var15 = 0.0;
        Random var17 = new Random(var1.seed);

        for (int var18 = 7; var18 >= 0; var18--) {
            var11[var18] = var13;
            var12[var18] = var15;
            var13 += var17.nextInt(11) - 5;
            var15 += var17.nextInt(11) - 5;
        }

        for (int var45 = 0; var45 < 4; var45++) {
            Random var46 = new Random(var1.seed);

            for (int var19 = 0; var19 < 3; var19++) {
                int var20 = 7;
                int var21 = 0;
                if (var19 > 0) {
                    var20 = 7 - var19;
                }

                if (var19 > 0) {
                    var21 = var20 - 2;
                }

                double var22 = var11[var20] - var13;
                double var24 = var12[var20] - var15;

                for (int var26 = var20; var26 >= var21; var26--) {
                    double var27 = var22;
                    double var29 = var24;
                    if (var19 == 0) {
                        var22 += var46.nextInt(11) - 5;
                        var24 += var46.nextInt(11) - 5;
                    } else {
                        var22 += var46.nextInt(31) - 15;
                        var24 += var46.nextInt(31) - 15;
                    }

                    var10.begin(5);
                    float var31 = 0.5F;
                    var10.color(0.9F * var31, 0.9F * var31, 1.0F * var31, 0.3F);
                    double var32 = 0.1 + var45 * 0.2;
                    if (var19 == 0) {
                        var32 *= var26 * 0.1 + 1.0;
                    }

                    double var34 = 0.1 + var45 * 0.2;
                    if (var19 == 0) {
                        var34 *= (var26 - 1) * 0.1 + 1.0;
                    }

                    for (int var36 = 0; var36 < 5; var36++) {
                        double var37 = var2 + 0.5 - var32;
                        double var39 = var6 + 0.5 - var32;
                        if (var36 == 1 || var36 == 2) {
                            var37 += var32 * 2.0;
                        }

                        if (var36 == 2 || var36 == 3) {
                            var39 += var32 * 2.0;
                        }

                        double var41 = var2 + 0.5 - var34;
                        double var43 = var6 + 0.5 - var34;
                        if (var36 == 1 || var36 == 2) {
                            var41 += var34 * 2.0;
                        }

                        if (var36 == 2 || var36 == 3) {
                            var43 += var34 * 2.0;
                        }

                        var10.vertex(var41 + var22, var4 + var26 * 16, var43 + var24);
                        var10.vertex(var37 + var27, var4 + (var26 + 1) * 16, var39 + var29);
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

