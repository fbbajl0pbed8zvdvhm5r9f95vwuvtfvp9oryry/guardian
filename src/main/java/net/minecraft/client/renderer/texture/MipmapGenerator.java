package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;

@Environment(EnvType.CLIENT)
public class MipmapGenerator {
    private static final int ALPHA_CUTOUT_CUTOFF = 96;
    private static final float[] POW22 = Util.make(new float[256], fs -> {
        for (int i = 0; i < fs.length; i++) {
            fs[i] = (float)Math.pow(i / 255.0F, 2.2);
        }
    });

    private MipmapGenerator() {
    }

    public static NativeImage[] generateMipLevels(NativeImage image, int mipmapLevels) {
        NativeImage[] nativeImages = new NativeImage[mipmapLevels + 1];
        nativeImages[0] = image;
        if (mipmapLevels > 0) {
            boolean bl = false;

            label51:
            for (int i = 0; i < image.getWidth(); i++) {
                for (int j = 0; j < image.getHeight(); j++) {
                    if (image.getPixelRGBA(i, j) >> 24 == 0) {
                        bl = true;
                        break label51;
                    }
                }
            }

            for (int k = 1; k <= mipmapLevels; k++) {
                NativeImage nativeImage = nativeImages[k - 1];
                NativeImage nativeImage2 = new NativeImage(nativeImage.getWidth() >> 1, nativeImage.getHeight() >> 1, false);
                int l = nativeImage2.getWidth();
                int m = nativeImage2.getHeight();

                for (int n = 0; n < l; n++) {
                    for (int o = 0; o < m; o++) {
                        nativeImage2.setPixelRGBA(
                            n,
                            o,
                            alphaBlend(
                                nativeImage.getPixelRGBA(n * 2 + 0, o * 2 + 0),
                                nativeImage.getPixelRGBA(n * 2 + 1, o * 2 + 0),
                                nativeImage.getPixelRGBA(n * 2 + 0, o * 2 + 1),
                                nativeImage.getPixelRGBA(n * 2 + 1, o * 2 + 1),
                                bl
                            )
                        );
                    }
                }

                nativeImages[k] = nativeImage2;
            }
        }

        return nativeImages;
    }

    private static int alphaBlend(int col1, int col2, int col3, int col4, boolean transparent) {
        if (transparent) {
            float f = 0.0F;
            float g = 0.0F;
            float h = 0.0F;
            float i = 0.0F;
            if (col1 >> 24 != 0) {
                f += getPow22(col1 >> 24);
                g += getPow22(col1 >> 16);
                h += getPow22(col1 >> 8);
                i += getPow22(col1 >> 0);
            }

            if (col2 >> 24 != 0) {
                f += getPow22(col2 >> 24);
                g += getPow22(col2 >> 16);
                h += getPow22(col2 >> 8);
                i += getPow22(col2 >> 0);
            }

            if (col3 >> 24 != 0) {
                f += getPow22(col3 >> 24);
                g += getPow22(col3 >> 16);
                h += getPow22(col3 >> 8);
                i += getPow22(col3 >> 0);
            }

            if (col4 >> 24 != 0) {
                f += getPow22(col4 >> 24);
                g += getPow22(col4 >> 16);
                h += getPow22(col4 >> 8);
                i += getPow22(col4 >> 0);
            }

            f /= 4.0F;
            g /= 4.0F;
            h /= 4.0F;
            i /= 4.0F;
            int j = (int)(Math.pow(f, 0.45454545454545453) * 255.0);
            int k = (int)(Math.pow(g, 0.45454545454545453) * 255.0);
            int l = (int)(Math.pow(h, 0.45454545454545453) * 255.0);
            int m = (int)(Math.pow(i, 0.45454545454545453) * 255.0);
            if (j < 96) {
                j = 0;
            }

            return j << 24 | k << 16 | l << 8 | m;
        } else {
            int n = gammaBlend(col1, col2, col3, col4, 24);
            int o = gammaBlend(col1, col2, col3, col4, 16);
            int p = gammaBlend(col1, col2, col3, col4, 8);
            int q = gammaBlend(col1, col2, col3, col4, 0);
            return n << 24 | o << 16 | p << 8 | q;
        }
    }

    private static int gammaBlend(int col1, int col2, int col3, int col4, int bitOffset) {
        float f = getPow22(col1 >> bitOffset);
        float g = getPow22(col2 >> bitOffset);
        float h = getPow22(col3 >> bitOffset);
        float i = getPow22(col4 >> bitOffset);
        float j = (float)((float)Math.pow((f + g + h + i) * 0.25, 0.45454545454545453));
        return (int)(j * 255.0);
    }

    private static float getPow22(int val) {
        return POW22[val & 0xFF];
    }
}

