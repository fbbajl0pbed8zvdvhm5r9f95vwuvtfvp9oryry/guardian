package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.StairHalf;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_95330409;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class TrapdoorBlock extends HorizontalFacingBlock implements C_95330409 {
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
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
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
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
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
            world.m_92696259(playerEntity, i, blockPos, 0);
        } else {
            int j = this.material == Material.IRON ? 1036 : 1013;
            world.m_92696259(playerEntity, j, blockPos, 0);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if (!world.isClient) {
            boolean bl2 = world.hasNeighborSignal(blockPos);
            if (bl2 != blockState.get(POWERED)) {
                if (blockState.get(OPEN) != bl2) {
                    blockState = blockState.set(OPEN, bl2);
                    this.doWorldEvent(null, world, blockPos, bl2);
                }

                world.setBlockState(blockPos, blockState.set(POWERED, bl2), 2);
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
            blockState = blockState.set(FACING, direction)
                .set(HALF, blockPlaceContext.m_97766456().y - blockPlaceContext.getPos().getY() > 0.5 ? StairHalf.TOP : StairHalf.BOTTOM);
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
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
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
    public boolean canSpawn(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return false;
    }
}

