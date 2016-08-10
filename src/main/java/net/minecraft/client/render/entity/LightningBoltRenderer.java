package net.minecraft.client.render.entity;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LightningBoltRenderer extends EntityRenderer<LightningBoltEntity> {
    public LightningBoltRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(LightningBoltEntity lightningBoltEntity, double d, double e, double f, float g, float h) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.disableTexture();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        double[] ds = new double[8];
        double[] es = new double[8];
        double i = 0.0;
        double j = 0.0;
        Random random = new Random(lightningBoltEntity.seed);

        for (int k = 7; k >= 0; k--) {
            ds[k] = i;
            es[k] = j;
            i += random.nextInt(11) - 5;
            j += random.nextInt(11) - 5;
        }

        for (int l = 0; l < 4; l++) {
            Random random2 = new Random(lightningBoltEntity.seed);

            for (int m = 0; m < 3; m++) {
                int n = 7;
                int o = 0;
                if (m > 0) {
                    n = 7 - m;
                }

                if (m > 0) {
                    o = n - 2;
                }

                double p = ds[n] - i;
                double q = es[n] - j;

                for (int r = n; r >= o; r--) {
                    double s = p;
                    double t = q;
                    if (m == 0) {
                        p += random2.nextInt(11) - 5;
                        q += random2.nextInt(11) - 5;
                    } else {
                        p += random2.nextInt(31) - 15;
                        q += random2.nextInt(31) - 15;
                    }

                    bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
                    float u = 0.5F;
                    float v = 0.45F;
                    float w = 0.45F;
                    float x = 0.5F;
                    double y = 0.1 + l * 0.2;
                    if (m == 0) {
                        y *= r * 0.1 + 1.0;
                    }

                    double z = 0.1 + l * 0.2;
                    if (m == 0) {
                        z *= (r - 1) * 0.1 + 1.0;
                    }

                    for (int ab = 0; ab < 5; ab++) {
                        double bb = d + 0.5 - y;
                        double cb = f + 0.5 - y;
                        if (ab == 1 || ab == 2) {
                            bb += y * 2.0;
                        }

                        if (ab == 2 || ab == 3) {
                            cb += y * 2.0;
                        }

                        double db = d + 0.5 - z;
                        double eb = f + 0.5 - z;
                        if (ab == 1 || ab == 2) {
                            db += z * 2.0;
                        }

                        if (ab == 2 || ab == 3) {
                            eb += z * 2.0;
                        }

                        bufferBuilder.vertex(db + p, e + r * 16, eb + q).color(0.45F, 0.45F, 0.5F, 0.3F).nextVertex();
                        bufferBuilder.vertex(bb + s, e + (r + 1) * 16, cb + t).color(0.45F, 0.45F, 0.5F, 0.3F).nextVertex();
                    }

                    tesselator.end();
                }
            }
        }

        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture();
    }

    @Nullable
    protected Identifier getTextureLocation(LightningBoltEntity lightningBoltEntity) {
        return null;
    }
}

