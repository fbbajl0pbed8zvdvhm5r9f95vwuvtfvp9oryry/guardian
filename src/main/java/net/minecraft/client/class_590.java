package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

@Environment(EnvType.CLIENT)
public class class_590 extends Sprite {
    protected float[] field_2176 = new float[256];
    protected float[] field_2177 = new float[256];
    protected float[] field_2178 = new float[256];
    protected float[] field_2179 = new float[256];
    private int field_2180 = 0;

    public class_590() {
        super(Block.field_334.field_439);
    }

    @Override
    public void method_1613() {
        this.field_2180++;

        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 16; var2++) {
                float var3 = 0.0F;

                for (int var4 = var1 - 1; var4 <= var1 + 1; var4++) {
                    int var5 = var4 & 15;
                    int var6 = var2 & 15;
                    var3 += this.field_2176[var5 + var6 * 16];
                }

                this.field_2177[var1 + var2 * 16] = var3 / 3.3F + this.field_2178[var1 + var2 * 16] * 0.8F;
            }
        }

        for (int var12 = 0; var12 < 16; var12++) {
            for (int var14 = 0; var14 < 16; var14++) {
                this.field_2178[var12 + var14 * 16] = this.field_2178[var12 + var14 * 16] + this.field_2179[var12 + var14 * 16] * 0.05F;
                if (this.field_2178[var12 + var14 * 16] < 0.0F) {
                    this.field_2178[var12 + var14 * 16] = 0.0F;
                }

                this.field_2179[var12 + var14 * 16] = this.field_2179[var12 + var14 * 16] - 0.1F;
                if (Math.random() < 0.05) {
                    this.field_2179[var12 + var14 * 16] = 0.5F;
                }
            }
        }

        float[] var13 = this.field_2177;
        this.field_2177 = this.field_2176;
        this.field_2176 = var13;

        for (int var15 = 0; var15 < 256; var15++) {
            float var16 = this.field_2176[var15];
            if (var16 > 1.0F) {
                var16 = 1.0F;
            }

            if (var16 < 0.0F) {
                var16 = 0.0F;
            }

            float var17 = var16 * var16;
            int var18 = (int)(32.0F + var17 * 32.0F);
            int var19 = (int)(50.0F + var17 * 64.0F);
            int var7 = 255;
            int var8 = (int)(146.0F + var17 * 50.0F);
            if (this.field_2154) {
                int var9 = (var18 * 30 + var19 * 59 + var7 * 11) / 100;
                int var10 = (var18 * 30 + var19 * 70) / 100;
                int var11 = (var18 * 30 + var7 * 70) / 100;
                var18 = var9;
                var19 = var10;
                var7 = var11;
            }

            this.field_2152[var15 * 4 + 0] = (byte)var18;
            this.field_2152[var15 * 4 + 1] = (byte)var19;
            this.field_2152[var15 * 4 + 2] = (byte)var7;
            this.field_2152[var15 * 4 + 3] = (byte)var8;
        }
    }
}

