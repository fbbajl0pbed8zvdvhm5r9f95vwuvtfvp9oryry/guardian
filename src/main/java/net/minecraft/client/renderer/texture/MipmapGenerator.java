package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ARGB;

@Environment(EnvType.CLIENT)
public class MipmapGenerator {
    private static final float LINEAR_ALPHA_CUTOFF = 0.3F;
    private static final int ALPHA_CUTOUT_CUTOFF = 96;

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
                            s = ARGB.meanLinear(o, p, q, r);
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
        if (ARGB.alpha(i) != 0) {
            f += ARGB.srgbToLinearChannel(ARGB.alpha(i));
            g += ARGB.srgbToLinearChannel(ARGB.red(i));
            h += ARGB.srgbToLinearChannel(ARGB.green(i));
            m += ARGB.srgbToLinearChannel(ARGB.blue(i));
        }

        if (ARGB.alpha(j) != 0) {
            f += ARGB.srgbToLinearChannel(ARGB.alpha(j));
            g += ARGB.srgbToLinearChannel(ARGB.red(j));
            h += ARGB.srgbToLinearChannel(ARGB.green(j));
            m += ARGB.srgbToLinearChannel(ARGB.blue(j));
        }

        if (ARGB.alpha(k) != 0) {
            f += ARGB.srgbToLinearChannel(ARGB.alpha(k));
            g += ARGB.srgbToLinearChannel(ARGB.red(k));
            h += ARGB.srgbToLinearChannel(ARGB.green(k));
            m += ARGB.srgbToLinearChannel(ARGB.blue(k));
        }

        if (ARGB.alpha(l) != 0) {
            f += ARGB.srgbToLinearChannel(ARGB.alpha(l));
            g += ARGB.srgbToLinearChannel(ARGB.red(l));
            h += ARGB.srgbToLinearChannel(ARGB.green(l));
            m += ARGB.srgbToLinearChannel(ARGB.blue(l));
        }

        f /= 4.0F;
        g /= 4.0F;
        h /= 4.0F;
        m /= 4.0F;
        int n = ARGB.linearToSrgbChannel(f);
        if (n < 96) {
            n = 0;
        }

        return ARGB.color(n, ARGB.linearToSrgbChannel(g), ARGB.linearToSrgbChannel(h), ARGB.linearToSrgbChannel(m));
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

        return ARGB.color(n, ARGB.color(ARGB.linearToSrgbChannel(g), ARGB.linearToSrgbChannel(h), ARGB.linearToSrgbChannel(m)));
    }

    private static void accumulate(int i, float[] fs) {
        float f = ARGB.alphaFloat(i);
        fs[0] += f;
        float g = ARGB.srgbToLinearChannel(ARGB.red(i));
        fs[1] += g * f;
        fs[4] += g;
        float h = ARGB.srgbToLinearChannel(ARGB.green(i));
        fs[2] += h * f;
        fs[5] += h;
        float j = ARGB.srgbToLinearChannel(ARGB.blue(i));
        fs[3] += j * f;
        fs[6] += j;
    }
}

