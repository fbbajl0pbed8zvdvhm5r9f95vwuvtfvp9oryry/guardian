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
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BaseCoralWallFanBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(
        ImmutableMap.of(
            Direction.NORTH,
            VoxelShapes.block(0.0, 0.25, 0.3F, 1.0, 0.75, 1.0),
            Direction.SOUTH,
            VoxelShapes.block(0.0, 0.25, 0.0, 1.0, 0.75, 0.7F),
            Direction.WEST,
            VoxelShapes.block(0.3F, 0.25, 0.0, 1.0, 0.75, 1.0),
            Direction.EAST,
            VoxelShapes.block(0.0, 0.25, 0.0, 0.7F, 0.75, 1.0)
        )
    );

    protected BaseCoralWallFanBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES.get(blockState.get(FACING));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.createState(8, false, true);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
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

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction.getOpposite() == blockState.get(FACING) && !blockState.canSurvive(worldAccess, blockPos)) {
            return Blocks.AIR.defaultState();
        }

        worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.EMPTY, Fluids.EMPTY.getTickRate(worldAccess));
        return blockState;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        return blockState2.getFaceShape(worldView, blockPos2, direction) == FaceShape.SOLID && !isExceptionForAttachment(blockState2.getBlock());
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState();
        WorldView worldView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        BlockState blockState2 = worldView.getBlockState(blockPos);
        FluidState fluidState = blockState2.getFluidState();
        if (fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling()) {
            Direction[] directions = blockPlaceContext.getNearestLookingDirections();

            for (Direction direction : directions) {
                if (direction.getAxis().isHorizontal()) {
                    Direction direction2 = direction.getOpposite();
                    blockState = blockState.set(FACING, direction2);
                    if (blockState.canSurvive(worldView, blockPos)) {
                        return blockState;
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }
}

