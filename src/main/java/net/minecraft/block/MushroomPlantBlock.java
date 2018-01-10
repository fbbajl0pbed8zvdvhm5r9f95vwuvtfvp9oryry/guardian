package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.HugeBrownMushroomFeature;
import net.minecraft.world.gen.feature.HugeRedMushroomFeature;

public class MushroomPlantBlock extends PlantBlock implements Fertilizable {
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.3F, 0.0, 0.3F, 0.7F, 0.4F, 0.7F);

    public MushroomPlantBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (random.nextInt(25) == 0) {
            int i = 5;
            int j = 4;

            for (BlockPos blockPos2 : BlockPos.iterateRegionMutable(blockPos.add(-4, -1, -4), blockPos.add(4, 1, 4))) {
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
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.isSolidRender(worldView, blockPos);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState2 = world.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        return block != Blocks.MYCELIUM && block != Blocks.PODZOL
            ? world.getActualLight(blockPos) < 13 && this.canBePlacedOn(blockState2, world, blockPos2)
            : true;
    }

    public boolean grow(World world, BlockPos blockPos, BlockState blockState, Random random) {
        world.removeBlock(blockPos);
        Feature feature = null;
        if (this == Blocks.BROWN_MUSHROOM) {
            feature = new HugeBrownMushroomFeature(true);
        } else if (this == Blocks.RED_MUSHROOM) {
            feature = new HugeRedMushroomFeature(true);
        }

        if (feature != null && feature.place(world, random, blockPos)) {
            return true;
        }

        world.setBlockState(blockPos, blockState, 3);
        return false;
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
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
}

