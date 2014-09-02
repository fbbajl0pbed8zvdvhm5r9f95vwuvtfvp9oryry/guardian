package net.minecraft.world.gen.feature;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.predicate.block.BlockPredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OreFeature extends Feature {
    private final BlockState blockState;
    private final int amount;
    private final Predicate baseBlockState;

    public OreFeature(BlockState var1, int var2) {
        this(var1, var2, BlockPredicate.create(Blocks.STONE));
    }

    public OreFeature(BlockState var1, int var2, Predicate var3) {
        this.blockState = var1;
        this.amount = var2;
        this.baseBlockState = var3;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        float var4 = var2.nextFloat() * (float) Math.PI;
        double var5 = var3.getX() + 8 + MathHelper.sin(var4) * this.amount / 8.0F;
        double var7 = var3.getX() + 8 - MathHelper.sin(var4) * this.amount / 8.0F;
        double var9 = var3.getZ() + 8 + MathHelper.cos(var4) * this.amount / 8.0F;
        double var11 = var3.getZ() + 8 - MathHelper.cos(var4) * this.amount / 8.0F;
        double var13 = var3.getY() + var2.nextInt(3) - 2;
        double var15 = var3.getY() + var2.nextInt(3) - 2;

        for (int var17 = 0; var17 < this.amount; var17++) {
            float var18 = (float)var17 / this.amount;
            double var19 = var5 + (var7 - var5) * var18;
            double var21 = var13 + (var15 - var13) * var18;
            double var23 = var9 + (var11 - var9) * var18;
            double var25 = var2.nextDouble() * this.amount / 16.0;
            double var27 = (MathHelper.sin((float) Math.PI * var18) + 1.0F) * var25 + 1.0;
            double var29 = (MathHelper.sin((float) Math.PI * var18) + 1.0F) * var25 + 1.0;
            int var31 = MathHelper.floor(var19 - var27 / 2.0);
            int var32 = MathHelper.floor(var21 - var29 / 2.0);
            int var33 = MathHelper.floor(var23 - var27 / 2.0);
            int var34 = MathHelper.floor(var19 + var27 / 2.0);
            int var35 = MathHelper.floor(var21 + var29 / 2.0);
            int var36 = MathHelper.floor(var23 + var27 / 2.0);

            for (int var37 = var31; var37 <= var34; var37++) {
                double var38 = (var37 + 0.5 - var19) / (var27 / 2.0);
                if (var38 * var38 < 1.0) {
                    for (int var40 = var32; var40 <= var35; var40++) {
                        double var41 = (var40 + 0.5 - var21) / (var29 / 2.0);
                        if (var38 * var38 + var41 * var41 < 1.0) {
                            for (int var43 = var33; var43 <= var36; var43++) {
                                double var44 = (var43 + 0.5 - var23) / (var27 / 2.0);
                                if (var38 * var38 + var41 * var41 + var44 * var44 < 1.0) {
                                    BlockPos var46 = new BlockPos(var37, var40, var43);
                                    if (this.baseBlockState.apply(var1.getBlockState(var46))) {
                                        var1.setBlockState(var46, this.blockState, 2);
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

