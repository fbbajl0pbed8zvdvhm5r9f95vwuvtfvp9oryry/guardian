package net.minecraft.world.gen.feature;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BushBlock;
import net.minecraft.block.TallFlowerBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DoublePlantFeature extends Feature {
    @Nullable
    private BushBlock variant;

    public void setVariant(Block block) {
        if (block instanceof TallFlowerBlock) {
            this.variant = (BushBlock)block;
        }
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        if (this.variant == null) {
            return false;
        }

        boolean bl = false;

        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2)
                && (!world.dimension.hasCeiling() || blockPos2.getY() < 254)
                && this.variant.defaultState().getOutlineShape(world, blockPos2)) {
                this.variant.place(world, blockPos2, 2);
                bl = true;
            }
        }

        return bl;
    }
}

