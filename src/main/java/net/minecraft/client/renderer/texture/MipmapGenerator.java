package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.util.ARGB;

@Environment(EnvType.CLIENT)
public class MipmapGenerator {
    private static final float LINEAR_ALPHA_CUTOFF = 0.3F;
    private static final int ALPHA_CUTOUT_CUTOFF = 96;
    private static final float[] POW22 = Util.make(new float[256], fs -> {
        for (int i = 0; i < fs.length; i++) {
            fs[i] = (float)Math.pow(i / 255.0F, 2.2);
        }
    });

    private MipmapGenerator() {
    }

    public static NativeImage[] generateMipLevels(NativeImage[] nativeImages, int i, boolean bl) {
        if (i + 1 <= nativeImages.length) {
            return nativeImages;
        }

        NativeImage[] nativeImages2 = new NativeImage[i + 1];
        boolean bl2 = hasTransparentPixel(nativeImages[0]);
        if (nativeImages.length == 1 && bl2 && !bl) {
            TextureUtil.solidify(nativeImages[0]);
        }

        nativeImages2[0] = nativeImages[0];

        for (int j = 1; j <= i; j++) {
            if (j < nativeImages.length) {
                nativeImages2[j] = nativeImages[j];
            } else {
                NativeImage nativeImage = nativeImages2[j - 1];
                NativeImage nativeImage2 = new NativeImage(nativeImage.getWidth() >> 1, nativeImage.getHeight() >> 1, false);
                int k = nativeImage2.getWidth();
                int l = nativeImage2.getHeight();

                for (int m = 0; m < k; m++) {
                    for (int n = 0; n < l; n++) {
                        int o = nativeImage.getPixel(m * 2 + 0, n * 2 + 0);
                        int p = nativeImage.getPixel(m * 2 + 1, n * 2 + 0);
                        int q = nativeImage.getPixel(m * 2 + 0, n * 2 + 1);
                        int r = nativeImage.getPixel(m * 2 + 1, n * 2 + 1);
                        int s;
                        if (bl2) {
                            if (bl) {
                                s = darkenedAlphaBlend(o, p, q, r);
                            } else {
                                s = alphaBlend(o, p, q, r);
                            }
                        } else {
                            s = gammaBlend(o, p, q, r);
                        }

                        nativeImage2.setPixel(m, n, s);
                    }
                }

                nativeImages2[j] = nativeImage2;
            }
        }

        return nativeImages2;
    }

    private static boolean hasTransparentPixel(NativeImage nativeImage) {
        for (int i = 0; i < nativeImage.getWidth(); i++) {
            for (int j = 0; j < nativeImage.getHeight(); j++) {
                if (ARGB.alpha(nativeImage.getPixel(i, j)) == 0) {
                    return true;
                }
            }
        }

        return false;
    }

    private static int darkenedAlphaBlend(int i, int j, int k, int l) {
        float f = 0.0F;
        float g = 0.0F;
        float h = 0.0F;
        float m = 0.0F;
        if (i >> 24 != 0) {
            f += getPow22(i >> 24);
            g += getPow22(i >> 16);
            h += getPow22(i >> 8);
            m += getPow22(i >> 0);
        }

        if (j >> 24 != 0) {
            f += getPow22(j >> 24);
            g += getPow22(j >> 16);
            h += getPow22(j >> 8);
            m += getPow22(j >> 0);
        }

        if (k >> 24 != 0) {
            f += getPow22(k >> 24);
            g += getPow22(k >> 16);
            h += getPow22(k >> 8);
            m += getPow22(k >> 0);
        }

        if (l >> 24 != 0) {
            f += getPow22(l >> 24);
            g += getPow22(l >> 16);
            h += getPow22(l >> 8);
            m += getPow22(l >> 0);
        }

        f /= 4.0F;
        g /= 4.0F;
        h /= 4.0F;
        m /= 4.0F;
        int n = (int)(Math.pow(f, 0.45454545454545453) * 255.0);
        int o = (int)(Math.pow(g, 0.45454545454545453) * 255.0);
        int p = (int)(Math.pow(h, 0.45454545454545453) * 255.0);
        int q = (int)(Math.pow(m, 0.45454545454545453) * 255.0);
        if (n < 96) {
            n = 0;
        }

        return ARGB.color(n, o, p, q);
    }

    private static int alphaBlend(int i, int j, int k, int l) {
        float[] fs = new float[7];
        accumulate(i, fs);
        accumulate(j, fs);
        accumulate(k, fs);
        accumulate(l, fs);
        float f = fs[0];
        float g = fs[1] / f;
        float h = fs[2] / f;
        float m = fs[3] / f;
        f /= 4.0F;
        float n;
        if (f < 0.3F) {
            n = 0.0F;
            g = fs[4] / 4.0F;
            h = fs[5] / 4.0F;
            m = fs[6] / 4.0F;
        } else {
            n = 1.0F;
        }

        return ARGB.colorFromFloat(n, getInversePow22(g), getInversePow22(h), getInversePow22(m));
    }

    private static void accumulate(int i, float[] fs) {
        float f = ARGB.alphaFloat(i);
        fs[0] += f;
        float g = getPow22(ARGB.red(i));
        fs[1] += g * f;
        fs[4] += g;
        float h = getPow22(ARGB.green(i));
        fs[2] += h * f;
        fs[5] += h;
        float j = getPow22(ARGB.blue(i));
        fs[3] += j * f;
        fs[6] += j;
    }

    private static int gammaBlend(int i, int j, int k, int l) {
        int m = gammaBlend(i, j, k, l, 24);
        int n = gammaBlend(i, j, k, l, 16);
        int o = gammaBlend(i, j, k, l, 8);
        int p = gammaBlend(i, j, k, l, 0);
        return ARGB.color(m, n, o, p);
    }

    private static int gammaBlend(int i, int j, int k, int l, int m) {
        float f = getPow22(i >> m);
        float g = getPow22(j >> m);
        float h = getPow22(k >> m);
        float n = getPow22(l >> m);
        float o = (float)Math.pow((f + g + h + n) * 0.25, 0.45454545454545453);
        return (int)(o * 255.0);
    }

    private static float getPow22(int i) {
        return POW22[i & 0xFF];
    }

    private static float getInversePow22(float f) {
        return (float)Math.pow(f, 0.45454545454545453);
    }
}

