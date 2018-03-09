package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class LadderBlock extends Block implements Bucketable, LiquidBlockContainer {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);

    protected LadderBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(WATERLOGGED, false));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
            default:
                return EAST_SHAPE;
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    private boolean canAttach(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        boolean bl = isExceptionForAttachment(blockState.getBlock());
        return !bl && blockState.getFaceShape(worldView, blockPos, direction) == FaceShape.SOLID && !blockState.isSignalSource();
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        return this.canAttach(worldView, blockPos.offset(direction.getOpposite()), direction);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction.getOpposite() == blockState.get(FACING) && !blockState.canSurvive(worldAccess, blockPos)) {
            return Blocks.AIR.defaultState();
        }

        if (blockState.get(WATERLOGGED)) {
            worldAccess.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(worldAccess));
        }

        return blockState;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        if (!blockPlaceContext.canReplace()) {
            BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().offset(blockPlaceContext.getFace().getOpposite()));
            if (blockState.getBlock() == this && blockState.get(FACING) == blockPlaceContext.getFace()) {
                return null;
            }
        }

        BlockState blockState2 = this.defaultState();
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());

        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                blockState2 = blockState2.set(FACING, direction.getOpposite());
                if (blockState2.canSurvive(world, blockPos)) {
                    return blockState2.set(WATERLOGGED, fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling());
                }
            }
        }

        return null;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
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

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.EMPTY;
        } else {
            return Fluids.LAVA;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.EMPTY.createState(8, false, true) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(WorldView worldView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.EMPTY;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.EMPTY) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.scheduleTick(blockPos, this, fluidState.getFluid().getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(WATERLOGGED)) {
            this.getFluidState(blockState).m_75674090(world, blockPos);
        }
    }
}

