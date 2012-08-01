package com.jcraft.jorbis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Lpc {
    Drft fft = new Drft();
    int field_2516;
    int field_2517;

    static float lpc_from_data(float[] var0, float[] var1, int var2, int var3) {
        float[] var4 = new float[var3 + 1];
        int var7 = var3 + 1;

        while (var7-- != 0) {
            float var8 = 0.0F;

            for (int var6 = var7; var6 < var2; var6++) {
                var8 += var0[var6] * var0[var6 - var7];
            }

            var4[var7] = var8;
        }

        float var5 = var4[0];

        for (int var10 = 0; var10 < var3; var10++) {
            float var13 = -var4[var10 + 1];
            if (var5 == 0.0F) {
                for (int var15 = 0; var15 < var3; var15++) {
                    var1[var15] = 0.0F;
                }

                return 0.0F;
            }

            for (int var11 = 0; var11 < var10; var11++) {
                var13 -= var1[var11] * var4[var10 - var11];
            }

            var13 /= var5;
            var1[var10] = var13;

            for (var7 = 0; var7 < var10 / 2; var7++) {
                float var9 = var1[var7];
                var1[var7] += var13 * var1[var10 - 1 - var7];
                var1[var10 - 1 - var7] = var1[var10 - 1 - var7] + var13 * var9;
            }

            if (var10 % 2 != 0) {
                var1[var7] += var1[var7] * var13;
            }

            var5 = (float)(var5 * (1.0 - var13 * var13));
        }

        return var5;
    }

    float lpc_from_curve(float[] var1, float[] var2) {
        int var3 = this.field_2516;
        float[] var4 = new float[var3 + var3];
        float var5 = (float)(0.5 / var3);

        for (int var6 = 0; var6 < var3; var6++) {
            var4[var6 * 2] = var1[var6] * var5;
            var4[var6 * 2 + 1] = 0.0F;
        }

        var4[var3 * 2 - 1] = var1[var3 - 1] * var5;
        var3 *= 2;
        this.fft.backward(var4);
        int var10 = 0;
        int var7 = var3 / 2;

        while (var10 < var3 / 2) {
            float var8 = var4[var10];
            var4[var10++] = var4[var7];
            var4[var7++] = var8;
        }

        return lpc_from_data(var4, var2, var3, this.field_2517);
    }

    void init(int var1, int var2) {
        this.field_2516 = var1;
        this.field_2517 = var2;
        this.fft.init(var1 * 2);
    }

    void clear() {
        this.fft.clear();
    }

    static float FAST_HYPOT(float var0, float var1) {
        return (float)Math.sqrt(var0 * var0 + var1 * var1);
    }

    void lpc_to_curve(float[] var1, float[] var2, float var3) {
        for (int var4 = 0; var4 < this.field_2516 * 2; var4++) {
            var1[var4] = 0.0F;
        }

        if (var3 != 0.0F) {
            for (int var10 = 0; var10 < this.field_2517; var10++) {
                var1[var10 * 2 + 1] = var2[var10] / (4.0F * var3);
                var1[var10 * 2 + 2] = -var2[var10] / (4.0F * var3);
            }

            this.fft.backward(var1);
            int var11 = this.field_2516 * 2;
            float var5 = (float)(1.0 / var3);
            var1[0] = (float)(1.0 / (var1[0] * 2.0F + var5));

            for (int var6 = 1; var6 < this.field_2516; var6++) {
                float var7 = var1[var6] + var1[var11 - var6];
                float var8 = var1[var6] - var1[var11 - var6];
                float var9 = var7 + var5;
                var1[var6] = (float)(1.0 / FAST_HYPOT(var9, var8));
            }
        }
    }
}

