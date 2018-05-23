package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class SugarCaneBlock extends Block {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_15;
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.125, 0.0, 0.125, 0.875, 1.0, 0.875);

    protected SugarCaneBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.canSurvive(world, blockPos) && world.isAir(blockPos.up())) {
            int i = 1;

            while (world.getBlockState(blockPos.down(i)).getBlock() == this) {
                i++;
            }

            if (i < 3) {
                int j = blockState.get(AGE);
                if (j == 15) {
                    world.setBlockState(blockPos.up(), this.defaultState());
                    world.setBlockState(blockPos, blockState.set(AGE, 0), 4);
                } else {
                    world.setBlockState(blockPos, blockState.set(AGE, j + 1), 4);
                }
            }
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos.down()).getBlock();
        if (block == this) {
            return true;
        }

        if (block == Blocks.GRASS_BLOCK
            || block == Blocks.DIRT
            || block == Blocks.COARSE_DIRT
            || block == Blocks.PODZOL
            || block == Blocks.SAND
            || block == Blocks.RED_SAND) {
            BlockPos blockPos2 = blockPos.down();

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState blockState2 = worldView.getBlockState(blockPos2.offset(direction));
                FluidState fluidState = worldView.getFluidState(blockPos2.offset(direction));
                if (fluidState.is(FluidTags.WATER) || blockState2.getBlock() == Blocks.FROSTED_ICE) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

