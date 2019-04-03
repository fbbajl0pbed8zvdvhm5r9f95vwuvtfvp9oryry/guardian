package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_71862855;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class SpreadingSnowyDirtBlock extends PodzolBlock {
    protected SpreadingSnowyDirtBlock(Block.Properties properties) {
        super(properties);
    }

    private static boolean canBeGrass(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        if (blockState2.getBlock() == Blocks.SNOW_LAYER && blockState2.get(SnowLayerBlock.LAYERS) == 1) {
            return true;
        }

        int i = C_71862855.m_15283789(worldView, blockState, blockPos, blockState2, blockPos2, Direction.UP, blockState2.getOpacity(worldView, blockPos2));
        return i < worldView.getMaxLight();
    }

    private static boolean canSpread(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return canBeGrass(blockState, worldView, blockPos) && !worldView.getFluidState(blockPos2).is(FluidTags.WATER);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            if (!canBeGrass(blockState, world, blockPos)) {
                world.setBlockState(blockPos, Blocks.DIRT.defaultState());
            } else if (world.getRawBrightness(blockPos.up()) >= 4) {
                if (world.getRawBrightness(blockPos.up()) >= 9) {
                    BlockState blockState2 = this.defaultState();

                    for (int i = 0; i < 4; i++) {
                        BlockPos blockPos2 = blockPos.add(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                        if (world.getBlockState(blockPos2).getBlock() == Blocks.DIRT && canSpread(blockState2, world, blockPos2)) {
                            world.setBlockState(blockPos2, blockState2.set(SNOWY, world.getBlockState(blockPos2.up()).getBlock() == Blocks.SNOW_LAYER));
                        }
                    }
                }
            }
        }
    }
}

