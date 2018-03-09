package net.minecraft.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class WallSignBlock extends SignBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(
        ImmutableMap.of(
            Direction.NORTH,
            VoxelShapes.block(0.0, 0.28125, 0.875, 1.0, 0.78125, 1.0),
            Direction.SOUTH,
            VoxelShapes.block(0.0, 0.28125, 0.0, 1.0, 0.78125, 0.125),
            Direction.EAST,
            VoxelShapes.block(0.0, 0.28125, 0.0, 0.125, 0.78125, 1.0),
            Direction.WEST,
            VoxelShapes.block(0.875, 0.28125, 0.0, 1.0, 0.78125, 1.0)
        )
    );

    public WallSignBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(WATERLOGGED, false));
    }

    @Override
    public String getTranslationKey() {
        return this.asItem().getTranslationKey();
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES.get(blockState.get(FACING));
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos.offset(blockState.get(FACING).getOpposite())).getMaterial().isSolid();
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        Direction[] directions = blockPlaceContext.getNearestLookingDirections();

        for (Direction direction : directions) {
            if (direction.getAxis().isHorizontal()) {
                Direction direction2 = direction.getOpposite();
                blockState = blockState.set(FACING, direction2);
                if (blockState.canSurvive(world, blockPos)) {
                    return blockState.set(WATERLOGGED, fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling());
                }
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return direction.getOpposite() == blockState.get(FACING) && !blockState.canSurvive(worldAccess, blockPos) ? Blocks.AIR.defaultState() : blockState;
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
        return new StateDefinition(this, FACING, WATERLOGGED);
    }
}

