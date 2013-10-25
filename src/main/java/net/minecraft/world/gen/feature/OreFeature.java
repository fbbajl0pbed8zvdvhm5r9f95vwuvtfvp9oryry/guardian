package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OreFeature extends Feature {
    private Block field_7532;
    private int amount;
    private Block field_7533;

    public OreFeature(Block var1, int var2) {
        this(var1, var2, Blocks.STONE);
    }

    public OreFeature(Block var1, int var2, Block var3) {
        this.field_7532 = var1;
        this.amount = var2;
        this.field_7533 = var3;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        float var6 = var2.nextFloat() * (float) Math.PI;
        double var7 = var3 + 8 + MathHelper.sin(var6) * this.amount / 8.0F;
        double var9 = var3 + 8 - MathHelper.sin(var6) * this.amount / 8.0F;
        double var11 = var5 + 8 + MathHelper.cos(var6) * this.amount / 8.0F;
        double var13 = var5 + 8 - MathHelper.cos(var6) * this.amount / 8.0F;
        double var15 = var4 + var2.nextInt(3) - 2;
        double var17 = var4 + var2.nextInt(3) - 2;

        for (int var19 = 0; var19 <= this.amount; var19++) {
            double var20 = var7 + (var9 - var7) * var19 / this.amount;
            double var22 = var15 + (var17 - var15) * var19 / this.amount;
            double var24 = var11 + (var13 - var11) * var19 / this.amount;
            double var26 = var2.nextDouble() * this.amount / 16.0;
            double var28 = (MathHelper.sin(var19 * (float) Math.PI / this.amount) + 1.0F) * var26 + 1.0;
            double var30 = (MathHelper.sin(var19 * (float) Math.PI / this.amount) + 1.0F) * var26 + 1.0;
            int var32 = MathHelper.floor(var20 - var28 / 2.0);
            int var33 = MathHelper.floor(var22 - var30 / 2.0);
            int var34 = MathHelper.floor(var24 - var28 / 2.0);
            int var35 = MathHelper.floor(var20 + var28 / 2.0);
            int var36 = MathHelper.floor(var22 + var30 / 2.0);
            int var37 = MathHelper.floor(var24 + var28 / 2.0);

            for (int var38 = var32; var38 <= var35; var38++) {
                double var39 = (var38 + 0.5 - var20) / (var28 / 2.0);
                if (var39 * var39 < 1.0) {
                    for (int var41 = var33; var41 <= var36; var41++) {
                        double var42 = (var41 + 0.5 - var22) / (var30 / 2.0);
                        if (var39 * var39 + var42 * var42 < 1.0) {
                            for (int var44 = var34; var44 <= var37; var44++) {
                                double var45 = (var44 + 0.5 - var24) / (var28 / 2.0);
                                if (var39 * var39 + var42 * var42 + var45 * var45 < 1.0 && var1.getBlock(var38, var41, var44) == this.field_7533) {
                                    var1.setBlock(var38, var41, var44, this.field_7532, 0, 2);
                                }
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

