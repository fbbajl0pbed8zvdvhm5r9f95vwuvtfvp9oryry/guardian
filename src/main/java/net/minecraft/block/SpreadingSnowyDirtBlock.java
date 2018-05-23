package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class SpreadingSnowyDirtBlock extends PodzolBlock {
    protected SpreadingSnowyDirtBlock(Block.Properties properties) {
        super(properties);
    }

    private static boolean canBeGrass(WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return worldView.getRawBrightness(blockPos2) >= 4 || worldView.getBlockState(blockPos2).getOpacity(worldView, blockPos2) < worldView.getMaxLight();
    }

    private static boolean canSpread(WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return worldView.getRawBrightness(blockPos2) >= 4
            && worldView.getBlockState(blockPos2).getOpacity(worldView, blockPos2) < worldView.getMaxLight()
            && !worldView.getFluidState(blockPos2).is(FluidTags.WATER);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            if (!canBeGrass(world, blockPos)) {
                world.setBlockState(blockPos, Blocks.DIRT.defaultState());
            } else {
                if (world.getRawBrightness(blockPos.up()) >= 9) {
                    for (int i = 0; i < 4; i++) {
                        BlockPos blockPos2 = blockPos.add(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                        if (!world.isLoaded(blockPos2)) {
                            return;
                        }

                        if (world.getBlockState(blockPos2).getBlock() == Blocks.DIRT && canSpread(world, blockPos2)) {
                            world.setBlockState(blockPos2, this.defaultState());
                        }
                    }
                }
            }
        }
    }
}

