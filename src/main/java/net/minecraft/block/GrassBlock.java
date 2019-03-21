package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.FlowerFeature;

public class GrassBlock extends SpreadingSnowyDirtBlock implements Fertilizable {
    public GrassBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockView.getBlockState(blockPos.up()).isAir();
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState2 = Blocks.GRASS.defaultState();

        label48:
        for (int i = 0; i < 128; i++) {
            BlockPos blockPos3 = blockPos2;

            for (int j = 0; j < i / 16; j++) {
                blockPos3 = blockPos3.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                if (world.getBlockState(blockPos3.down()).getBlock() != this
                    || isShapeFullBlock(world.getBlockState(blockPos3).getCollisionShape(world, blockPos3))) {
                    continue label48;
                }
            }

            BlockState blockState3 = world.getBlockState(blockPos3);
            if (blockState3.getBlock() == blockState2.getBlock() && random.nextInt(10) == 0) {
                ((Fertilizable)blockState2.getBlock()).grow(world, random, blockPos3, blockState3);
            }

            if (blockState3.isAir()) {
                BlockState blockState4;
                if (random.nextInt(8) == 0) {
                    List<C_62232938<?>> list = world.getBiome(blockPos3).getFlowers();
                    if (list.isEmpty()) {
                        continue;
                    }

                    blockState4 = ((FlowerFeature)((ConfiguredFeature)list.get(0).f_27609132).feature.f_72759072).pickFlower(random, blockPos3);
                } else {
                    blockState4 = blockState2;
                }

                if (blockState4.canSurvive(world, blockPos3)) {
                    world.setBlockState(blockPos3, blockState4, 3);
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

