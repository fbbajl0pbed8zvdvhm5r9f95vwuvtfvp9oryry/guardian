package net.minecraft.world.gen.feature;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class DesertWellFeature extends Feature {
    private static final BlockStatePredicate REPLACEABLE = BlockStatePredicate.of(Blocks.SAND)
        .with(SandBlock.VARIANT, Predicates.equalTo(SandBlock.Variant.SAND));
    private final BlockState base = Blocks.STONE_SLAB
        .defaultState()
        .set(StoneSlabBlock.VARIANT, StoneSlabBlock.Variant.SAND)
        .set(SlabBlock.HALF, SlabBlock.Half.BOTTOM);
    private final BlockState slab = Blocks.SANDSTONE.defaultState();
    private final BlockState liquid = Blocks.FLOWING_WATER.defaultState();

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        while (world.isAir(blockPos) && blockPos.getY() > 2) {
            blockPos = blockPos.down();
        }

        if (!REPLACEABLE.apply(world.getBlockState(blockPos))) {
            return false;
        }

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (world.isAir(blockPos.add(i, -1, j)) && world.isAir(blockPos.add(i, -2, j))) {
                    return false;
                }
            }
        }

        for (int k = -1; k <= 0; k++) {
            for (int l = -2; l <= 2; l++) {
                for (int m = -2; m <= 2; m++) {
                    world.setBlockState(blockPos.add(l, k, m), this.slab, 2);
                }
            }
        }

        world.setBlockState(blockPos, this.liquid, 2);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            world.setBlockState(blockPos.offset(direction), this.liquid, 2);
        }

        for (int n = -2; n <= 2; n++) {
            for (int o = -2; o <= 2; o++) {
                if (n == -2 || n == 2 || o == -2 || o == 2) {
                    world.setBlockState(blockPos.add(n, 1, o), this.slab, 2);
                }
            }
        }

        world.setBlockState(blockPos.add(2, 1, 0), this.base, 2);
        world.setBlockState(blockPos.add(-2, 1, 0), this.base, 2);
        world.setBlockState(blockPos.add(0, 1, 2), this.base, 2);
        world.setBlockState(blockPos.add(0, 1, -2), this.base, 2);

        for (int p = -1; p <= 1; p++) {
            for (int q = -1; q <= 1; q++) {
                if (p == 0 && q == 0) {
                    world.setBlockState(blockPos.add(p, 4, q), this.slab, 2);
                } else {
                    world.setBlockState(blockPos.add(p, 4, q), this.base, 2);
                }
            }
        }

        for (int r = 1; r <= 3; r++) {
            world.setBlockState(blockPos.add(-1, r, -1), this.slab, 2);
            world.setBlockState(blockPos.add(-1, r, 1), this.slab, 2);
            world.setBlockState(blockPos.add(1, r, -1), this.slab, 2);
            world.setBlockState(blockPos.add(1, r, 1), this.slab, 2);
        }

        return true;
    }
}

