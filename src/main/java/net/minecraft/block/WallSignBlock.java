package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallSignBlock extends SignBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.28125, 0.0, 0.125, 0.78125, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.875, 0.28125, 0.0, 1.0, 0.78125, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0, 0.28125, 0.0, 1.0, 0.78125, 0.125);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0, 0.28125, 0.875, 1.0, 0.78125, 1.0);
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(Direction.class);

    public WallSignBlock() {
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES.get(blockState.get(FACING));
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.offset(blockState.get(FACING).getOpposite())).getMaterial().isSolid();
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState();
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        Direction[] directions = blockPlaceContext.getNearestLookingDirections();

        for (Direction direction : directions) {
            if (direction.getAxis().isHorizontal()) {
                Direction direction2 = direction.getOpposite();
                blockState = blockState.set(FACING, direction2);
                if (blockState.getOutlineShape(world, blockPos)) {
                    return blockState;
                }
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction.getOpposite() == blockState.get(FACING) && !blockState.getOutlineShape(world, blockPos) ? Blocks.AIR.defaultState() : blockState;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    static {
        SHAPES.put(Direction.NORTH, NORTH_SHAPE);
        SHAPES.put(Direction.SOUTH, SOUTH_SHAPE);
        SHAPES.put(Direction.EAST, EAST_SHAPE);
        SHAPES.put(Direction.WEST, WEST_SHAPE);
    }
}

