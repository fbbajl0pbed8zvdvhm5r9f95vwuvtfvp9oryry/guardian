package net.minecraft.world.gen.feature;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandBlock__Variant;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SlabBlock__Half;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.StoneSlabBlock__Variant;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class DesertWellFeature extends Feature {
    private static final BlockStatePredicate REPLACEABLE = BlockStatePredicate.of(Blocks.SAND)
        .with(SandBlock.VARIANT, Predicates.equalTo(SandBlock__Variant.SAND));
    private final BlockState base = Blocks.STONE_SLAB
        .defaultState()
        .set(StoneSlabBlock.VARIANT, StoneSlabBlock__Variant.SAND)
        .set(SlabBlock.HALF, SlabBlock__Half.BOTTOM);
    private final BlockState slab = Blocks.SANDSTONE.defaultState();
    private final BlockState liquid = Blocks.FLOWING_WATER.defaultState();

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        while (var1.isAir(var3) && var3.getY() > 2) {
            var3 = var3.down();
        }

        if (!REPLACEABLE.apply(var1.getBlockState(var3))) {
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
                    var1.setBlockState(var3.add(var12, var7, var6), this.slab, 2);
                }
            }
        }

        var1.setBlockState(var3, this.liquid, 2);

        for (Direction var13 : Direction__Plane.HORIZONTAL) {
            var1.setBlockState(var3.offset(var13), this.liquid, 2);
        }

        for (int var9 = -2; var9 <= 2; var9++) {
            for (int var14 = -2; var14 <= 2; var14++) {
                if (var9 == -2 || var9 == 2 || var14 == -2 || var14 == 2) {
                    var1.setBlockState(var3.add(var9, 1, var14), this.slab, 2);
                }
            }
        }

        var1.setBlockState(var3.add(2, 1, 0), this.base, 2);
        var1.setBlockState(var3.add(-2, 1, 0), this.base, 2);
        var1.setBlockState(var3.add(0, 1, 2), this.base, 2);
        var1.setBlockState(var3.add(0, 1, -2), this.base, 2);

        for (int var10 = -1; var10 <= 1; var10++) {
            for (int var15 = -1; var15 <= 1; var15++) {
                if (var10 == 0 && var15 == 0) {
                    var1.setBlockState(var3.add(var10, 4, var15), this.slab, 2);
                } else {
                    var1.setBlockState(var3.add(var10, 4, var15), this.base, 2);
                }
            }
        }

        for (int var11 = 1; var11 <= 3; var11++) {
            var1.setBlockState(var3.add(-1, var11, -1), this.slab, 2);
            var1.setBlockState(var3.add(-1, var11, 1), this.slab, 2);
            var1.setBlockState(var3.add(1, var11, -1), this.slab, 2);
            var1.setBlockState(var3.add(1, var11, 1), this.slab, 2);
        }

        return true;
    }
}

