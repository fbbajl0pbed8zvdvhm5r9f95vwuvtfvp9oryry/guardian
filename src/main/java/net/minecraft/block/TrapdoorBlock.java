package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.StairHalf;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class TrapdoorBlock extends HorizontalFacingBlock implements Bucketable, LiquidBlockContainer {
    public static final BooleanProperty OPEN = net.minecraft.state.property.Properties.OPEN;
    public static final EnumProperty<StairHalf> HALF = net.minecraft.state.property.Properties.STAIR_HALF;
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    protected static final VoxelShape EAST_SHAPE = Block.block(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
    protected static final VoxelShape NORTH_SHAPE = Block.block(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape BOTTOM_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
    protected static final VoxelShape TOP_SHAPE = Block.block(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);

    protected TrapdoorBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(
            this.stateDefinition.any().set(FACING, Direction.NORTH).set(OPEN, false).set(HALF, StairHalf.BOTTOM).set(POWERED, false).set(WATERLOGGED, false)
        );
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (!blockState.get(OPEN)) {
            return blockState.get(HALF) == StairHalf.TOP ? TOP_SHAPE : BOTTOM_SHAPE;
        }

        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
            default:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
                return EAST_SHAPE;
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        switch (entityNavigationType) {
            case LAND:
                return blockState.get(OPEN);
            case WATER:
                return blockState.get(WATERLOGGED);
            case AIR:
                return blockState.get(OPEN);
            default:
                return false;
        }
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (this.material == Material.IRON) {
            return false;
        }

        blockState = blockState.m_70434050(OPEN);
        world.setBlockState(blockPos, blockState, 2);
        if (blockState.get(WATERLOGGED)) {
            world.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }

        this.doWorldEvent(playerEntity, world, blockPos, blockState.get(OPEN));
        return true;
    }

    protected void doWorldEvent(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos, boolean bl) {
        if (bl) {
            int i = this.material == Material.IRON ? 1037 : 1007;
            world.doEvent(playerEntity, i, blockPos, 0);
        } else {
            int j = this.material == Material.IRON ? 1036 : 1013;
            world.doEvent(playerEntity, j, blockPos, 0);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            boolean bl = world.hasNeighborSignal(blockPos);
            if (bl != blockState.get(POWERED)) {
                if (blockState.get(OPEN) != bl) {
                    blockState = blockState.set(OPEN, bl);
                    this.doWorldEvent(null, world, blockPos, bl);
                }

                world.setBlockState(blockPos, blockState.set(POWERED, bl), 2);
                if (blockState.get(WATERLOGGED)) {
                    world.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(world));
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        Direction direction = blockPlaceContext.getFace();
        if (!blockPlaceContext.canReplace() && direction.getAxis().isHorizontal()) {
            blockState = blockState.set(FACING, direction).set(HALF, blockPlaceContext.getFaceY() > 0.5F ? StairHalf.TOP : StairHalf.BOTTOM);
        } else {
            blockState = blockState.set(FACING, blockPlaceContext.getFacing().getOpposite())
                .set(HALF, direction == Direction.UP ? StairHalf.BOTTOM : StairHalf.TOP);
        }

        if (blockPlaceContext.getWorld().hasNeighborSignal(blockPlaceContext.getPos())) {
            blockState = blockState.set(OPEN, true).set(POWERED, true);
        }

        return blockState.set(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, HALF, POWERED, WATERLOGGED);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return (direction == Direction.UP && blockState.get(HALF) == StairHalf.TOP || direction == Direction.DOWN && blockState.get(HALF) == StairHalf.BOTTOM)
                && !blockState.get(OPEN)
            ? FaceShape.SOLID
            : FaceShape.UNDEFINED;
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.WATER;
        } else {
            return Fluids.EMPTY;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.WATER;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.WATER) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.getFluidTicks().scheduleTick(blockPos, fluidState.getFluid(), fluidState.getFluid().getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }
}

