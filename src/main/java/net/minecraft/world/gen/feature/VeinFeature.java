package net.minecraft.world.gen.feature;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockPredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class VeinFeature extends Feature {
    private final BlockState state;
    private final int size;
    private final Predicate replaceable;

    public VeinFeature(BlockState var1, int var2) {
        this(var1, var2, BlockPredicate.of(Blocks.STONE));
    }

    public VeinFeature(BlockState var1, int var2, Predicate var3) {
        this.state = var1;
        this.size = var2;
        this.replaceable = var3;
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

        for (int var17 = 0; var17 < this.size; var17++) {
            float var18 = (float)var17 / this.size;
            double var19 = var5 + (var7 - var5) * var18;
            double var21 = var13 + (var15 - var13) * var18;
            double var23 = var9 + (var11 - var9) * var18;
            double var25 = var2.nextDouble() * this.size / 16.0;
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
                                    if (this.replaceable.apply(var1.getBlockState(var46))) {
                                        var1.setBlockState(var46, this.state, 2);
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

