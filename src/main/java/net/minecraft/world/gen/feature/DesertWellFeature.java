package net.minecraft.world.gen.feature;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.class_2192;
import net.minecraft.class_2210;
import net.minecraft.class_2219;
import net.minecraft.class_2560;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.predicate.block.BlockStatePredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class DesertWellFeature extends Feature {
    private static final BlockStatePredicate sandType = BlockStatePredicate.create(Blocks.SAND)
        .setProperty(SandBlock.sandType, Predicates.equalTo(class_2210.SAND));
    private final BlockState sandstoneSlab = Blocks.STONE_SLAB
        .getDefaultState()
        .with(StoneSlabBlock.VARIANT, class_2219.SAND)
        .with(SlabBlock.HALF, class_2192.BOTTOM);
    private final BlockState sandstone = Blocks.SANDSTONE.getDefaultState();
    private final BlockState flowingWater = Blocks.FLOWING_WATER.getDefaultState();

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        while (var1.isAir(var3) && var3.getY() > 2) {
            var3 = var3.down();
        }

        if (!sandType.apply(var1.getBlockState(var3))) {
            return false;
        }

        for (int var4 = -2; var4 <= 2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
                if (var1.isAir(var3.add(var4, -1, var5)) && var1.isAir(var3.add(var4, -2, var5))) {
                    return false;
                }
            }
        }

        for (int var7 = -1; var7 <= 0; var7++) {
            for (int var12 = -2; var12 <= 2; var12++) {
                for (int var6 = -2; var6 <= 2; var6++) {
                    var1.setBlockState(var3.add(var12, var7, var6), this.sandstone, 2);
                }
            }
        }

        var1.setBlockState(var3, this.flowingWater, 2);

        for (Direction var13 : class_2560.HORIZONTAL) {
            var1.setBlockState(var3.offset(var13), this.flowingWater, 2);
        }

        for (int var9 = -2; var9 <= 2; var9++) {
            for (int var14 = -2; var14 <= 2; var14++) {
                if (var9 == -2 || var9 == 2 || var14 == -2 || var14 == 2) {
                    var1.setBlockState(var3.add(var9, 1, var14), this.sandstone, 2);
                }
            }
        }

        var1.setBlockState(var3.add(2, 1, 0), this.sandstoneSlab, 2);
        var1.setBlockState(var3.add(-2, 1, 0), this.sandstoneSlab, 2);
        var1.setBlockState(var3.add(0, 1, 2), this.sandstoneSlab, 2);
        var1.setBlockState(var3.add(0, 1, -2), this.sandstoneSlab, 2);

        for (int var10 = -1; var10 <= 1; var10++) {
            for (int var15 = -1; var15 <= 1; var15++) {
                if (var10 == 0 && var15 == 0) {
                    var1.setBlockState(var3.add(var10, 4, var15), this.sandstone, 2);
                } else {
                    var1.setBlockState(var3.add(var10, 4, var15), this.sandstoneSlab, 2);
                }
            }
        }

        for (int var11 = 1; var11 <= 3; var11++) {
            var1.setBlockState(var3.add(-1, var11, -1), this.sandstone, 2);
            var1.setBlockState(var3.add(-1, var11, 1), this.sandstone, 2);
            var1.setBlockState(var3.add(1, var11, -1), this.sandstone, 2);
            var1.setBlockState(var3.add(1, var11, 1), this.sandstone, 2);
        }

        return true;
    }
}

