package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.TextureUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;

@Environment(EnvType.CLIENT)
public class MipmapHelper {
    private static final float field_63614 = 0.3F;
    private static final int MIN_ALPHA = 96;
    private static final float[] COLOR_FRACTIONS = Util.make(new float[256], list -> {
        for (int i = 0; i < list.length; i++) {
            list[i] = (float)Math.pow(i / 255.0F, 2.2);
        }
    });

    private MipmapHelper() {
    }

    public static NativeImage[] getMipmapLevelsImages(NativeImage[] originals, int mipmap, boolean bl) {
        if (mipmap + 1 <= originals.length) {
            return originals;
        }

        NativeImage[] nativeImages = new NativeImage[mipmap + 1];
        boolean bl2 = hasAlpha(originals[0]);
        if (originals.length == 1 && bl2 && !bl) {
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
                        int n = nativeImage.getColorArgb(l * 2 + 0, m * 2 + 0);
                        int o = nativeImage.getColorArgb(l * 2 + 1, m * 2 + 0);
                        int p = nativeImage.getColorArgb(l * 2 + 0, m * 2 + 1);
                        int q = nativeImage.getColorArgb(l * 2 + 1, m * 2 + 1);
                        int r;
                        if (bl2) {
                            if (bl) {
                                r = method_75486(n, o, p, q);
                            } else {
                                r = blend(n, o, p, q);
                            }
                        } else {
                            r = method_75488(n, o, p, q);
                        }

                        nativeImage2.setColorArgb(l, m, r);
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

    private static int method_75486(int i, int j, int k, int l) {
        float f = 0.0F;
        float g = 0.0F;
        float h = 0.0F;
        float m = 0.0F;
        if (i >> 24 != 0) {
            f += getColorFraction(i >> 24);
            g += getColorFraction(i >> 16);
            h += getColorFraction(i >> 8);
            m += getColorFraction(i >> 0);
        }

        if (j >> 24 != 0) {
            f += getColorFraction(j >> 24);
            g += getColorFraction(j >> 16);
            h += getColorFraction(j >> 8);
            m += getColorFraction(j >> 0);
        }

        if (k >> 24 != 0) {
            f += getColorFraction(k >> 24);
            g += getColorFraction(k >> 16);
            h += getColorFraction(k >> 8);
            m += getColorFraction(k >> 0);
        }

        if (l >> 24 != 0) {
            f += getColorFraction(l >> 24);
            g += getColorFraction(l >> 16);
            h += getColorFraction(l >> 8);
            m += getColorFraction(l >> 0);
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

        return ColorHelper.getArgb(n, o, p, q);
    }

    private static int blend(int one, int two, int three, int four) {
        float[] fs = new float[7];
        method_75487(one, fs);
        method_75487(two, fs);
        method_75487(three, fs);
        method_75487(four, fs);
        float f = fs[0];
        float g = fs[1] / f;
        float h = fs[2] / f;
        float i = fs[3] / f;
        f /= 4.0F;
        float j;
        if (f < 0.3F) {
            j = 0.0F;
            g = fs[4] / 4.0F;
            h = fs[5] / 4.0F;
            i = fs[6] / 4.0F;
        } else {
            j = 1.0F;
        }

        return ColorHelper.fromFloats(j, method_75485(g), method_75485(h), method_75485(i));
    }

    private static void method_75487(int i, float[] fs) {
        float f = ColorHelper.getAlphaFloat(i);
        fs[0] += f;
        float g = getColorFraction(ColorHelper.getRed(i));
        fs[1] += g * f;
        fs[4] += g;
        float h = getColorFraction(ColorHelper.getGreen(i));
        fs[2] += h * f;
        fs[5] += h;
        float j = getColorFraction(ColorHelper.getBlue(i));
        fs[3] += j * f;
        fs[6] += j;
    }

    private static int method_75488(int i, int j, int k, int l) {
        int m = getColorComponent(i, j, k, l, 24);
        int n = getColorComponent(i, j, k, l, 16);
        int o = getColorComponent(i, j, k, l, 8);
        int p = getColorComponent(i, j, k, l, 0);
        return ColorHelper.getArgb(m, n, o, p);
    }

    private static int getColorComponent(int one, int two, int three, int four, int bits) {
        float f = getColorFraction(one >> bits);
        float g = getColorFraction(two >> bits);
        float h = getColorFraction(three >> bits);
        float i = getColorFraction(four >> bits);
        float j = (float)Math.pow((f + g + h + i) * 0.25, 0.45454545454545453);
        return (int)(j * 255.0);
    }

    private static float getColorFraction(int value) {
        return COLOR_FRACTIONS[value & 0xFF];
    }

    private static float method_75485(float f) {
        return (float)Math.pow(f, 0.45454545454545453);
    }
}

