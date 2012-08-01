package net.minecraft.client;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class NetherPortalSprite extends Sprite {
    private int field_2169 = 0;
    private byte[][] field_2170 = new byte[32][1024];

    public NetherPortalSprite() {
        super(Block.NETHER_PORTAL.field_439);
        Random var1 = new Random(100L);

        for (int var2 = 0; var2 < 32; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                for (int var4 = 0; var4 < 16; var4++) {
                    float var5 = 0.0F;

                    for (int var6 = 0; var6 < 2; var6++) {
                        float var7 = var6 * 16 * 0.5F;
                        float var8 = var6 * 16 * 0.5F;
                        float var9 = (var3 - var7) / 16.0F * 2.0F;
                        float var10 = (var4 - var8) / 16.0F * 2.0F;
                        if (var9 < -1.0F) {
                            var9 += 2.0F;
                        }

                        if (var9 >= 1.0F) {
                            var9 -= 2.0F;
                        }

                        if (var10 < -1.0F) {
                            var10 += 2.0F;
                        }

                        if (var10 >= 1.0F) {
                            var10 -= 2.0F;
                        }

                        float var11 = var9 * var9 + var10 * var10;
                        float var12 = (float)Math.atan2(var10, var9) + (var2 / 32.0F * (float) Math.PI * 2.0F - var11 * 10.0F + var6 * 2) * (var6 * 2 - 1);
                        var12 = (MathHelper.sin(var12) + 1.0F) / 2.0F;
                        var12 /= var11 + 1.0F;
                        var5 += var12 * 0.5F;
                    }

                    var5 += var1.nextFloat() * 0.1F;
                    int var14 = (int)(var5 * 100.0F + 155.0F);
                    int var15 = (int)(var5 * var5 * 200.0F + 55.0F);
                    int var16 = (int)(var5 * var5 * var5 * var5 * 255.0F);
                    int var17 = (int)(var5 * 100.0F + 155.0F);
                    int var18 = var4 * 16 + var3;
                    this.field_2170[var2][var18 * 4 + 0] = (byte)var15;
                    this.field_2170[var2][var18 * 4 + 1] = (byte)var16;
                    this.field_2170[var2][var18 * 4 + 2] = (byte)var14;
                    this.field_2170[var2][var18 * 4 + 3] = (byte)var17;
                }
            }
        }
    }

    @Override
    public void method_1613() {
        this.field_2169++;
        byte[] var1 = this.field_2170[this.field_2169 & 31];

        for (int var2 = 0; var2 < 256; var2++) {
            int var3 = var1[var2 * 4 + 0] & 255;
            int var4 = var1[var2 * 4 + 1] & 255;
            int var5 = var1[var2 * 4 + 2] & 255;
            int var6 = var1[var2 * 4 + 3] & 255;
            if (this.field_2154) {
                int var7 = (var3 * 30 + var4 * 59 + var5 * 11) / 100;
                int var8 = (var3 * 30 + var4 * 70) / 100;
                int var9 = (var3 * 30 + var5 * 70) / 100;
                var3 = var7;
                var4 = var8;
                var5 = var9;
            }

            this.field_2152[var2 * 4 + 0] = (byte)var3;
            this.field_2152[var2 * 4 + 1] = (byte)var4;
            this.field_2152[var2 * 4 + 2] = (byte)var5;
            this.field_2152[var2 * 4 + 3] = (byte)var6;
        }
    }
}

