package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class MushroomPlantBlock extends PlantBlock implements Fertilizable {
    protected static final VoxelShape SHAPE = Block.block(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

    public MushroomPlantBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (random.nextInt(25) == 0) {
            int i = 5;
            int j = 4;

            for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-4, -1, -4), blockPos.add(4, 1, 4))) {
                if (world.getBlockState(blockPos2).getBlock() == this && --i <= 0) {
                    return;
                }
            }

            BlockPos blockPos3 = blockPos.add(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);

            for (int k = 0; k < 4; k++) {
                if (world.isAir(blockPos3) && blockState.canSurvive(world, blockPos3)) {
                    blockPos = blockPos3;
                }

                blockPos3 = blockPos.add(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
            }

            if (world.isAir(blockPos3) && blockState.canSurvive(world, blockPos3)) {
                world.setBlockState(blockPos3, blockState, 2);
            }
        }
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.isSolidRender(blockView, blockPos);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        return block != Blocks.MYCELIUM && block != Blocks.PODZOL
            ? worldView.getLight(blockPos, 0) < 13 && this.canBePlacedOn(blockState2, worldView, blockPos2)
            : true;
    }

    public boolean grow(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Random random) {
        worldAccess.removeBlock(blockPos, false);
        Feature<FlowerConfiguration> feature = null;
        if (this == Blocks.BROWN_MUSHROOM) {
            feature = Feature.HUGE_BROWN_MUSHROOM;
        } else if (this == Blocks.RED_MUSHROOM) {
            feature = Feature.HUGE_RED_MUSHROOM;
        }

        if (feature != null
            && feature.place(
                worldAccess,
                (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)worldAccess.getChunkSource().getGenerator(),
                random,
                blockPos,
                Configuration.NONE
            )) {
            return true;
        }

        worldAccess.setBlockState(blockPos, blockState, 3);
        return false;
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return random.nextFloat() < 0.4;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        this.grow(world, blockPos, blockState, random);
    }

    @Override
    public boolean needsPostProcessing(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }
}

