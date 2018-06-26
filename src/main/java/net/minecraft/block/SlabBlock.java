package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.SlabType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class SlabBlock extends Block implements Bucketable, LiquidBlockContainer {
    public static final EnumProperty<SlabType> HALF = net.minecraft.state.property.Properties.SLAB_TYPE;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    protected static final VoxelShape BOTTOM_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    protected static final VoxelShape TOP_SHAPE = Block.block(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);

    public SlabBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.defaultState().set(HALF, SlabType.BOTTOM).set(WATERLOGGED, false));
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockView.getMaxLight();
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, WATERLOGGED);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        SlabType slabType = blockState.get(HALF);
        switch (slabType) {
            case DOUBLE:
                return VoxelShapes.block();
            case TOP:
                return TOP_SHAPE;
            default:
                return BOTTOM_SHAPE;
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return blockState.get(HALF) == SlabType.DOUBLE || blockState.get(HALF) == SlabType.TOP;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        SlabType slabType = blockState.get(HALF);
        if (slabType == SlabType.DOUBLE) {
            return FaceShape.SOLID;
        } else if (direction == Direction.UP && slabType == SlabType.TOP) {
            return FaceShape.SOLID;
        } else {
            return direction == Direction.DOWN && slabType == SlabType.BOTTOM ? FaceShape.SOLID : FaceShape.UNDEFINED;
        }
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        if (blockState.getBlock() == this) {
            return blockState.set(HALF, SlabType.DOUBLE).set(WATERLOGGED, false);
        }

        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        BlockState blockState2 = this.defaultState().set(HALF, SlabType.BOTTOM).set(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
        Direction direction = blockPlaceContext.getFace();
        return direction != Direction.DOWN && (direction == Direction.UP || !(blockPlaceContext.getFaceY() > 0.5))
            ? blockState2
            : blockState2.set(HALF, SlabType.TOP);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return blockState.get(HALF) == SlabType.DOUBLE ? 2 : 1;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return blockState.get(HALF) == SlabType.DOUBLE;
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        ItemStack itemStack = blockPlaceContext.getItem();
        SlabType slabType = blockState.get(HALF);
        if (slabType == SlabType.DOUBLE || itemStack.getItem() != this.asItem()) {
            return false;
        } else if (blockPlaceContext.canReplace()) {
            boolean bl = blockPlaceContext.getFaceY() > 0.5;
            Direction direction = blockPlaceContext.getFace();
            return slabType == SlabType.BOTTOM
                ? direction == Direction.UP || bl && direction.getAxis().isHorizontal()
                : direction == Direction.DOWN || !bl && direction.getAxis().isHorizontal();
        } else {
            return true;
        }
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
        return blockState.get(HALF) != SlabType.DOUBLE && !blockState.get(WATERLOGGED) && fluid == Fluids.WATER;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (blockState.get(HALF) != SlabType.DOUBLE && !blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.WATER) {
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

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        switch (entityNavigationType) {
            case LAND:
                return blockState.get(HALF) == SlabType.BOTTOM;
            case WATER:
                return blockView.getFluidState(blockPos).is(FluidTags.WATER);
            case AIR:
                return false;
            default:
                return false;
        }
    }
}

