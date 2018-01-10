package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class StandingSignBlock extends SignBlock {
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);

    public StandingSignBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(ROTATION, 0));
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).getMaterial().isSolid();
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(ROTATION, MathHelper.floor((180.0F + blockPlaceContext.getRotation()) * 16.0F / 360.0F + 0.5) & 15);
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == Direction.DOWN && !this.canBePlaced(blockState, world, blockPos) ? Blocks.AIR.defaultState() : blockState;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(ROTATION, blockRotation.apply(blockState.get(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.set(ROTATION, blockMirror.apply(blockState.get(ROTATION), 16));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, ROTATION);
    }
}

