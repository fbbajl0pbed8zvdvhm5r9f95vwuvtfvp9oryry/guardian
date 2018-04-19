package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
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

        for (int i = 0; i < 128; i++) {
            BlockPos blockPos3 = blockPos2;
            int j = 0;

            while (true) {
                if (j < i / 16) {
                    blockPos3 = blockPos3.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                    if (world.getBlockState(blockPos3.down()).getBlock() == Blocks.GRASS_BLOCK && !world.getBlockState(blockPos3).isSolid()) {
                        j++;
                        continue;
                    }
                } else if (world.getBlockState(blockPos3).isAir()) {
                    if (random.nextInt(8) == 0) {
                        Biome biome = world.getBiome(blockPos3);
                        List<FlowerConfiguration<?>> list = biome.getFlowers();
                        if (!list.isEmpty()) {
                            FlowerConfiguration<?> flowerConfiguration = list.get(0);
                            BlockState blockState3 = flowerConfiguration.pickFlower(random, blockPos3);
                            if (blockState3.canSurvive(world, blockPos3)) {
                                world.setBlockState(blockPos3, blockState3, 3);
                                return;
                            }
                        }
                    } else if (blockState2.canSurvive(world, blockPos3)) {
                        world.setBlockState(blockPos3, blockState2, 3);
                    }
                }
                break;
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

