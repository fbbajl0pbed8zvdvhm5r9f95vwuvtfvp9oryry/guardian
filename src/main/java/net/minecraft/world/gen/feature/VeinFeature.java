package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class VeinFeature extends Feature {
    private final Block block;
    private final int metadata;
    private final int size;
    private final Block replaceable;

    public VeinFeature(Block var1, int var2) {
        this(var1, 0, var2, Blocks.STONE);
    }

    public VeinFeature(Block var1, int var2, int var3) {
        this(var1, var2, var3, Blocks.STONE);
    }

    public VeinFeature(Block var1, int var2, Block var3) {
        this(var1, 0, var2, var3);
    }

    public VeinFeature(Block var1, int var2, int var3, Block var4) {
        this.block = var1;
        this.metadata = var2;
        this.size = var3;
        this.replaceable = var4;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        float var4 = var2.nextFloat() * (float) Math.PI;
        double var5 = var3.getX() + 8 + MathHelper.sin(var4) * this.size / 8.0F;
        double var7 = var3.getX() + 8 - MathHelper.sin(var4) * this.size / 8.0F;
        double var9 = var3.getZ() + 8 + MathHelper.cos(var4) * this.size / 8.0F;
        double var11 = var3.getZ() + 8 - MathHelper.cos(var4) * this.size / 8.0F;
        double var13 = var3.getY() + var2.nextInt(3) - 2;
        double var15 = var3.getY() + var2.nextInt(3) - 2;

        for (int var17 = 0; var17 <= this.size; var17++) {
            double var18 = var5 + (var7 - var5) * var17 / this.size;
            double var20 = var13 + (var15 - var13) * var17 / this.size;
            double var22 = var9 + (var11 - var9) * var17 / this.size;
            double var24 = var2.nextDouble() * this.size / 16.0;
            double var26 = (MathHelper.sin(var17 * (float) Math.PI / this.size) + 1.0F) * var24 + 1.0;
            double var28 = (MathHelper.sin(var17 * (float) Math.PI / this.size) + 1.0F) * var24 + 1.0;
            int var30 = MathHelper.floor(var18 - var26 / 2.0);
            int var31 = MathHelper.floor(var20 - var28 / 2.0);
            int var32 = MathHelper.floor(var22 - var26 / 2.0);
            int var33 = MathHelper.floor(var18 + var26 / 2.0);
            int var34 = MathHelper.floor(var20 + var28 / 2.0);
            int var35 = MathHelper.floor(var22 + var26 / 2.0);

            for (int var36 = var30; var36 <= var33; var36++) {
                double var37 = (var36 + 0.5 - var18) / (var26 / 2.0);
                if (var37 * var37 < 1.0) {
                    for (int var39 = var31; var39 <= var34; var39++) {
                        double var40 = (var39 + 0.5 - var20) / (var28 / 2.0);
                        if (var37 * var37 + var40 * var40 < 1.0) {
                            for (int var42 = var32; var42 <= var35; var42++) {
                                double var43 = (var42 + 0.5 - var22) / (var26 / 2.0);
                                if (var37 * var37 + var40 * var40 + var43 * var43 < 1.0) {
                                    BlockPos var45 = new BlockPos(var36, var39, var42);
                                    if (var1.getBlock(var45) == this.replaceable) {
                                        var1.setBlockWithMetadata(var45, this.block, this.metadata, 2);
                                    }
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

