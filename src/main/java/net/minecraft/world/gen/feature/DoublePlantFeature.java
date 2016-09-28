package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DoublePlantFeature extends Feature {
    private DoublePlantBlock.Variant variant;

    public void setVariant(DoublePlantBlock.Variant variant) {
        this.variant = variant;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        boolean bl = false;

        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2) && (!world.dimension.hasCeiling() || blockPos2.getY() < 254) && Blocks.DOUBLE_PLANT.canBePlaced(world, blockPos2)) {
                Blocks.DOUBLE_PLANT.place(world, blockPos2, this.variant, 2);
                bl = true;
            }
        }

        return bl;
    }
}

