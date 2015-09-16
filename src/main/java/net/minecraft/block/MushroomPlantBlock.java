package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.HugeMushroomFeature;

public class MushroomPlantBlock extends PlantBlock implements Fertilizable {
    protected static final Box SHAPE = new Box(0.3F, 0.0, 0.3F, 0.7F, 0.4F, 0.7F);

    protected MushroomPlantBlock() {
        this.setTicksRandomly(true);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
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
                if (world.isAir(blockPos3) && this.canSurvive(world, blockPos3, this.defaultState())) {
                    blockPos = blockPos3;
                }

                blockPos3 = blockPos.add(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
            }

            if (world.isAir(blockPos3) && this.canSurvive(world, blockPos3, this.defaultState())) {
                world.setBlockState(blockPos3, this.defaultState(), 2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) && this.canSurvive(world, blockPos, this.defaultState());
    }

    @Override
    protected boolean canBePlacedOn(Block block) {
        return block.defaultState().isOpaque();
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            BlockState blockState2 = world.getBlockState(blockPos.down());
            if (blockState2.getBlock() == Blocks.MYCELIUM) {
                return true;
            } else {
                return blockState2.getBlock() == Blocks.DIRT && blockState2.get(DirtBlock.VARIANT) == DirtBlock.Variant.PODZOL
                    ? true
                    : world.getActualLight(blockPos) < 13 && this.canBePlacedOn(blockState2.getBlock());
            }
        } else {
            return false;
        }
    }

    public boolean grow(World world, BlockPos blockPos, BlockState blockState, Random random) {
        world.removeBlock(blockPos);
        Feature feature = null;
        if (this == Blocks.BROWN_MUSHROOM) {
            feature = new HugeMushroomFeature(Blocks.BROWN_MUSHROOM_BLOCK);
        } else if (this == Blocks.RED_MUSHROOM) {
            feature = new HugeMushroomFeature(Blocks.RED_MUSHROOM_BLOCK);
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

