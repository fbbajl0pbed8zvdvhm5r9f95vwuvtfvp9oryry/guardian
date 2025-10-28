package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.TextureUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

@Environment(EnvType.CLIENT)
public class MipmapHelper {
    private static final String field_64234 = "item/";
    private static final float DEFAULT_ALPHA_THRESHOLD = 0.2F;
    private static final float STRICT_CUTOUT_ALPHA_THRESHOLD = 0.6F;
    private static final int MIN_ALPHA = 96;

    private MipmapHelper() {
    }

    public static NativeImage[] getMipmapLevelsImages(Identifier identifier, NativeImage[] nativeImages, int i, MipmapStrategy mipmapStrategy) {
        if (i + 1 <= nativeImages.length) {
            return nativeImages;
        }

        NativeImage[] nativeImages2 = new NativeImage[i + 1];
        if (mipmapStrategy == MipmapStrategy.AUTO) {
            if (identifier.getPath().startsWith("item/")) {
                mipmapStrategy = MipmapStrategy.STRICT_CUTOUT;
            } else {
                mipmapStrategy = hasAlpha(nativeImages[0]) ? MipmapStrategy.CUTOUT : MipmapStrategy.MEAN;
            }
        }

        if (nativeImages.length == 1 && (mipmapStrategy == MipmapStrategy.CUTOUT || mipmapStrategy == MipmapStrategy.STRICT_CUTOUT)) {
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
                        int u;
                        if (mipmapStrategy != MipmapStrategy.MEAN && mipmapStrategy != MipmapStrategy.DARK_CUTOUT) {
                            u = blend(m, n, nativeImages2[0], j, mipmapStrategy);
                        } else {
                            int o = nativeImage.getColorArgb(m * 2 + 0, n * 2 + 0);
                            int p = nativeImage.getColorArgb(m * 2 + 1, n * 2 + 0);
                            int q = nativeImage.getColorArgb(m * 2 + 0, n * 2 + 1);
                            int r = nativeImage.getColorArgb(m * 2 + 1, n * 2 + 1);
                            if (mipmapStrategy == MipmapStrategy.DARK_CUTOUT) {
                                u = blendDarkenedCutout(o, p, q, r);
                            } else {
                                u = ColorHelper.interpolate(o, p, q, r);
                            }
                        }

                        nativeImage2.setColorArgb(m, n, u);
                    }
                }

                nativeImages2[j] = nativeImage2;
            }
        }

        return nativeImages2;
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

