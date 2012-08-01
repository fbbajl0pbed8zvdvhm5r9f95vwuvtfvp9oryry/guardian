package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

@Environment(EnvType.CLIENT)
public class FireSprite extends Sprite {
    protected float[] field_2158 = new float[320];
    protected float[] field_2159 = new float[320];

    public FireSprite(int var1) {
        super(Block.FIRE.field_439 + var1 * 16);
    }

    @Override
    public void method_1613() {
        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 20; var2++) {
                int var3 = 18;
                float var4 = this.field_2158[var1 + (var2 + 1) % 20 * 16] * var3;

                for (int var5 = var1 - 1; var5 <= var1 + 1; var5++) {
                    for (int var6 = var2; var6 <= var2 + 1; var6++) {
                        int var7 = var5;
                        int var8 = var6;
                        if (var7 >= 0 && var8 >= 0 && var7 < 16 && var8 < 20) {
                            var4 += this.field_2158[var7 + var8 * 16];
                        }

                        var3++;
                    }
                }

                this.field_2159[var1 + var2 * 16] = var4 / (var3 * 1.0600001F);
                if (var2 >= 19) {
                    this.field_2159[var1 + var2 * 16] = (float)(Math.random() * Math.random() * Math.random() * 4.0 + Math.random() * 0.1F + 0.2F);
                }
            }
        }

        float[] var13 = this.field_2159;
        this.field_2159 = this.field_2158;
        this.field_2158 = var13;

        for (int var14 = 0; var14 < 256; var14++) {
            float var15 = this.field_2158[var14] * 1.8F;
            if (var15 > 1.0F) {
                var15 = 1.0F;
            }

            if (var15 < 0.0F) {
                var15 = 0.0F;
            }

            float var16 = var15;
            int var18 = (int)(var16 * 155.0F + 100.0F);
            int var19 = (int)(var16 * var16 * 255.0F);
            int var20 = (int)(var16 * var16 * var16 * var16 * var16 * var16 * var16 * var16 * var16 * var16 * 255.0F);
            short var9 = 255;
            if (var16 < 0.5F) {
                var9 = 0;
            }

            var16 = (var16 - 0.5F) * 2.0F;
            if (this.field_2154) {
                int var10 = (var18 * 30 + var19 * 59 + var20 * 11) / 100;
                int var11 = (var18 * 30 + var19 * 70) / 100;
                int var12 = (var18 * 30 + var20 * 70) / 100;
                var18 = var10;
                var19 = var11;
                var20 = var12;
            }

            this.field_2152[var14 * 4 + 0] = (byte)var18;
            this.field_2152[var14 * 4 + 1] = (byte)var19;
            this.field_2152[var14 * 4 + 2] = (byte)var20;
            this.field_2152[var14 * 4 + 3] = (byte)var9;
        }
    }
}

