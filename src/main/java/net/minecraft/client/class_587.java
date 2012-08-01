package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class class_587 extends Sprite {
    protected float[] field_2165 = new float[256];
    protected float[] field_2166 = new float[256];
    protected float[] field_2167 = new float[256];
    protected float[] field_2168 = new float[256];

    public class_587() {
        super(Block.field_336.field_439);
    }

    @Override
    public void method_1613() {
        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 16; var2++) {
                float var3 = 0.0F;
                int var4 = (int)(MathHelper.sin(var2 * (float) Math.PI * 2.0F / 16.0F) * 1.2F);
                int var5 = (int)(MathHelper.sin(var1 * (float) Math.PI * 2.0F / 16.0F) * 1.2F);

                for (int var6 = var1 - 1; var6 <= var1 + 1; var6++) {
                    for (int var7 = var2 - 1; var7 <= var2 + 1; var7++) {
                        int var8 = var6 + var4 & 15;
                        int var9 = var7 + var5 & 15;
                        var3 += this.field_2165[var8 + var9 * 16];
                    }
                }

                this.field_2166[var1 + var2 * 16] = var3 / 10.0F
                    + (
                            this.field_2167[(var1 + 0 & 15) + (var2 + 0 & 15) * 16]
                                + this.field_2167[(var1 + 1 & 15) + (var2 + 0 & 15) * 16]
                                + this.field_2167[(var1 + 1 & 15) + (var2 + 1 & 15) * 16]
                                + this.field_2167[(var1 + 0 & 15) + (var2 + 1 & 15) * 16]
                        )
                        / 4.0F
                        * 0.8F;
                this.field_2167[var1 + var2 * 16] = this.field_2167[var1 + var2 * 16] + this.field_2168[var1 + var2 * 16] * 0.01F;
                if (this.field_2167[var1 + var2 * 16] < 0.0F) {
                    this.field_2167[var1 + var2 * 16] = 0.0F;
                }

                this.field_2168[var1 + var2 * 16] = this.field_2168[var1 + var2 * 16] - 0.06F;
                if (Math.random() < 0.005) {
                    this.field_2168[var1 + var2 * 16] = 1.5F;
                }
            }
        }

        float[] var11 = this.field_2166;
        this.field_2166 = this.field_2165;
        this.field_2165 = var11;

        for (int var12 = 0; var12 < 256; var12++) {
            float var13 = this.field_2165[var12] * 2.0F;
            if (var13 > 1.0F) {
                var13 = 1.0F;
            }

            if (var13 < 0.0F) {
                var13 = 0.0F;
            }

            float var14 = var13;
            int var15 = (int)(var14 * 100.0F + 155.0F);
            int var16 = (int)(var14 * var14 * 255.0F);
            int var17 = (int)(var14 * var14 * var14 * var14 * 128.0F);
            if (this.field_2154) {
                int var18 = (var15 * 30 + var16 * 59 + var17 * 11) / 100;
                int var19 = (var15 * 30 + var16 * 70) / 100;
                int var10 = (var15 * 30 + var17 * 70) / 100;
                var15 = var18;
                var16 = var19;
                var17 = var10;
            }

            this.field_2152[var12 * 4 + 0] = (byte)var15;
            this.field_2152[var12 * 4 + 1] = (byte)var16;
            this.field_2152[var12 * 4 + 2] = (byte)var17;
            this.field_2152[var12 * 4 + 3] = -1;
        }
    }
}

