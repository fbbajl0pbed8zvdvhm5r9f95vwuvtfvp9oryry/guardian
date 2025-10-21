package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.TextureUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ColorHelper;

@Environment(EnvType.CLIENT)
public class MipmapHelper {
    private static final float DEFAULT_ALPHA_THRESHOLD = 0.2F;
    private static final float STRICT_CUTOUT_ALPHA_THRESHOLD = 0.6F;
    private static final int MIN_ALPHA = 96;

    private MipmapHelper() {
    }

    public static NativeImage[] getMipmapLevelsImages(NativeImage[] originals, int mipmap, MipmapStrategy strategy) {
        if (mipmap + 1 <= originals.length) {
            return originals;
        }

        NativeImage[] nativeImages = new NativeImage[mipmap + 1];
        if (strategy == MipmapStrategy.AUTO) {
            strategy = hasAlpha(originals[0]) ? MipmapStrategy.CUTOUT : MipmapStrategy.MEAN;
        }

        if (originals.length == 1 && (strategy == MipmapStrategy.CUTOUT || strategy == MipmapStrategy.STRICT_CUTOUT)) {
            TextureUtil.solidify(originals[0]);
        }

        nativeImages[0] = originals[0];

        for (int i = 1; i <= mipmap; i++) {
            if (i < originals.length) {
                nativeImages[i] = originals[i];
            } else {
                NativeImage nativeImage = nativeImages[i - 1];
                NativeImage nativeImage2 = new NativeImage(nativeImage.getWidth() >> 1, nativeImage.getHeight() >> 1, false);
                int j = nativeImage2.getWidth();
                int k = nativeImage2.getHeight();

                for (int l = 0; l < j; l++) {
                    for (int m = 0; m < k; m++) {
                        int t;
                        if (strategy != MipmapStrategy.MEAN && strategy != MipmapStrategy.DARK_CUTOUT) {
                            t = blend(l, m, nativeImages[0], i, strategy);
                        } else {
                            int n = nativeImage.getColorArgb(l * 2 + 0, m * 2 + 0);
                            int o = nativeImage.getColorArgb(l * 2 + 1, m * 2 + 0);
                            int p = nativeImage.getColorArgb(l * 2 + 0, m * 2 + 1);
                            int q = nativeImage.getColorArgb(l * 2 + 1, m * 2 + 1);
                            if (strategy == MipmapStrategy.DARK_CUTOUT) {
                                t = blendDarkenedCutout(n, o, p, q);
                            } else {
                                t = ColorHelper.interpolate(n, o, p, q);
                            }
                        }

                        nativeImage2.setColorArgb(l, m, t);
                    }
                }

                nativeImages[i] = nativeImage2;
            }
        }

        return nativeImages;
    }

    private static boolean hasAlpha(NativeImage image) {
        for (int i = 0; i < image.getWidth(); i++) {
            for (int j = 0; j < image.getHeight(); j++) {
                if (ColorHelper.getAlpha(image.getColorArgb(i, j)) == 0) {
                    return true;
                }
            }
        }

        return false;
    }

    private static int blendDarkenedCutout(int nw, int ne, int sw, int se) {
        float f = 0.0F;
        float g = 0.0F;
        float h = 0.0F;
        float i = 0.0F;
        if (ColorHelper.getAlpha(nw) != 0) {
            f += ColorHelper.srgbToLinear(ColorHelper.getAlpha(nw));
            g += ColorHelper.srgbToLinear(ColorHelper.getRed(nw));
            h += ColorHelper.srgbToLinear(ColorHelper.getGreen(nw));
            i += ColorHelper.srgbToLinear(ColorHelper.getBlue(nw));
        }

        if (ColorHelper.getAlpha(ne) != 0) {
            f += ColorHelper.srgbToLinear(ColorHelper.getAlpha(ne));
            g += ColorHelper.srgbToLinear(ColorHelper.getRed(ne));
            h += ColorHelper.srgbToLinear(ColorHelper.getGreen(ne));
            i += ColorHelper.srgbToLinear(ColorHelper.getBlue(ne));
        }

        if (ColorHelper.getAlpha(sw) != 0) {
            f += ColorHelper.srgbToLinear(ColorHelper.getAlpha(sw));
            g += ColorHelper.srgbToLinear(ColorHelper.getRed(sw));
            h += ColorHelper.srgbToLinear(ColorHelper.getGreen(sw));
            i += ColorHelper.srgbToLinear(ColorHelper.getBlue(sw));
        }

        if (ColorHelper.getAlpha(se) != 0) {
            f += ColorHelper.srgbToLinear(ColorHelper.getAlpha(se));
            g += ColorHelper.srgbToLinear(ColorHelper.getRed(se));
            h += ColorHelper.srgbToLinear(ColorHelper.getGreen(se));
            i += ColorHelper.srgbToLinear(ColorHelper.getBlue(se));
        }

        f /= 4.0F;
        g /= 4.0F;
        h /= 4.0F;
        i /= 4.0F;
        int j = ColorHelper.linearToSrgb(f);
        if (j < 96) {
            j = 0;
        }

        return ColorHelper.getArgb(j, ColorHelper.linearToSrgb(g), ColorHelper.linearToSrgb(h), ColorHelper.linearToSrgb(i));
    }

    private static int blend(int x, int y, NativeImage image, int level, MipmapStrategy strategy) {
        float[] fs = new float[7];
        int i = 1 << level;

        for (int j = x * i; j < x * i + i; j++) {
            for (int k = y * i; k < y * i + i; k++) {
                tallyChannels(image.getColorArgb(j, k), fs);
            }
        }

        float f = fs[0];
        float g = fs[1] / f;
        float h = fs[2] / f;
        float l = fs[3] / f;
        f /= i * i;
        float m;
        if (f < (strategy == MipmapStrategy.STRICT_CUTOUT ? 0.6F : 0.2F)) {
            m = 0.0F;
            g = fs[4] / (i * i);
            h = fs[5] / (i * i);
            l = fs[6] / (i * i);
        } else {
            m = 1.0F;
        }

        return ColorHelper.withAlpha(m, ColorHelper.getArgb(ColorHelper.linearToSrgb(g), ColorHelper.linearToSrgb(h), ColorHelper.linearToSrgb(l)));
    }

    private static void tallyChannels(int color, float[] values) {
        float f = ColorHelper.getAlphaFloat(color);
        values[0] += f;
        float g = ColorHelper.srgbToLinear(ColorHelper.getRed(color));
        values[1] += g * f;
        values[4] += g;
        float h = ColorHelper.srgbToLinear(ColorHelper.getGreen(color));
        values[2] += h * f;
        values[5] += h;
        float i = ColorHelper.srgbToLinear(ColorHelper.getBlue(color));
        values[3] += i * f;
        values[6] += i;
    }
}

