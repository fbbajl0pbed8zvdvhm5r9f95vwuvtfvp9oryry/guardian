package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class GrassBlock extends SpreadingSnowyDirtBlock implements Fertilizable {
    public GrassBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState2 = Blocks.GRASS.defaultState();

        label42:
        for (int i = 0; i < 128; i++) {
            BlockPos blockPos3 = blockPos2;

            for (int j = 0; j < i / 16; j++) {
                blockPos3 = blockPos3.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                if (world.getBlockState(blockPos3.down()).getBlock() != Blocks.GRASS_BLOCK || world.getBlockState(blockPos3).isSolid()) {
                    continue label42;
                }
            }

            if (world.getBlockState(blockPos3).isAir()) {
                BlockState blockState3;
                if (random.nextInt(8) == 0) {
                    List<FlowerConfiguration<?>> list = world.getBiome(blockPos3).getFlowers();
                    if (list.isEmpty()) {
                        continue;
                    }

                    blockState3 = list.get(0).pickFlower(random, blockPos3);
                } else {
                    blockState3 = blockState2;
                }

                if (blockState3.canSurvive(world, blockPos3)) {
                    world.setBlockState(blockPos3, blockState3, 3);
                }
            }
        }
    }

    @Override
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return true;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }
}

