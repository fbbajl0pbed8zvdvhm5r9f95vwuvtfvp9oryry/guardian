package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_95330409;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class ScaffoldingBlock extends Block implements C_95330409 {
    private static final VoxelShape f_05599460;
    private static final VoxelShape f_49917177;
    private static final VoxelShape f_01064122 = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    private static final VoxelShape f_17622498 = VoxelShapes.block().move(0.0, -1.0, 0.0);
    public static final IntegerProperty DISTANCE = net.minecraft.state.property.Properties.DISTANCE_SCAFFOLD;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    public static final BooleanProperty BOTTOM = net.minecraft.state.property.Properties.BOTTOM;

    protected ScaffoldingBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(DISTANCE, 7).set(WATERLOGGED, false).set(BOTTOM, false));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, WATERLOGGED, BOTTOM);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        if (!c_76113457.m_55214857(blockState.getBlock().asItem())) {
            return blockState.get(BOTTOM) ? f_49917177 : f_05599460;
        } else {
            return VoxelShapes.block();
        }
    }

    @Override
    public VoxelShape getInteractionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.block();
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        return blockPlaceContext.getItem().getItem() == this.asItem();
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = this.m_05650157(worldView, blockPos);
        if (direction == null) {
            return false;
        }

        BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
        return blockState2.getBlock() != this || blockState2.get(DISTANCE) + 1 <= 7;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        World world = blockPlaceContext.getWorld();
        int i = this.m_27872001(world, blockPos);
        return this.defaultState()
            .set(WATERLOGGED, world.getFluidState(blockPos).getFluid() == Fluids.WATER)
            .set(DISTANCE, i)
            .set(BOTTOM, this.m_14250012(world, blockPos, i));
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (!world.isClient) {
            world.getBlockTicks().scheduleTick(blockPos, this, 1);
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        if (!worldAccess.isClient()) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        return blockState;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        int i = this.m_27872001(world, blockPos);
        BlockState blockState2 = blockState.set(DISTANCE, i).set(BOTTOM, this.m_14250012(world, blockPos, i));
        if (blockState2.get(DISTANCE) == 7) {
            if (blockState.get(DISTANCE) == 7) {
                FallingBlockEntity fallingBlockEntity = new FallingBlockEntity(
                    world, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, blockState2.set(WATERLOGGED, false)
                );
                world.addEntity(fallingBlockEntity);
            } else {
                world.breakBlock(blockPos, true);
            }
        } else if (blockState != blockState2) {
            world.setBlockState(blockPos, blockState2, 3);
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        if (c_76113457.m_99764769(VoxelShapes.block(), blockPos, true) && !c_76113457.m_88543284()) {
            return VoxelShapes.block();
        } else {
            return blockState.get(DISTANCE) != 0 && blockState.get(BOTTOM) && c_76113457.m_99764769(f_17622498, blockPos, true)
                ? f_01064122
                : VoxelShapes.empty();
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
    }

    private boolean m_14250012(BlockView blockView, BlockPos blockPos, int i) {
        return i > 0 && blockView.getBlockState(blockPos.down()).getBlock() != this;
    }

    @Nullable
    private Direction m_05650157(BlockView blockView, BlockPos blockPos) {
        BlockState blockState = blockView.getBlockState(blockPos.down());
        if (blockState.getBlock() == this) {
            return Direction.DOWN;
        }

        if (Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), Direction.UP)) {
            return Direction.DOWN;
        }

        Direction direction = null;
        int i = 7;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            BlockState blockState2 = blockView.getBlockState(blockPos.offset(direction2));
            if (blockState2.getBlock() == this) {
                int j = blockState2.get(DISTANCE);
                if (j < i) {
                    i = j;
                    direction = direction2;
                }
            }
        }

        return direction;
    }

    private int m_27872001(BlockView blockView, BlockPos blockPos) {
        Direction direction = this.m_05650157(blockView, blockPos);
        if (direction == null) {
            return 7;
        }

        BlockState blockState = blockView.getBlockState(blockPos.offset(direction));
        return blockState.getBlock() == this ? Math.min(7, blockState.get(DISTANCE) + (direction.getAxis() == Direction.Axis.Y ? 0 : 1)) : 0;
    }

    static {
        VoxelShape voxelShape = Block.block(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
        VoxelShape voxelShape2 = Block.block(0.0, 0.0, 0.0, 2.0, 16.0, 2.0);
        VoxelShape voxelShape3 = Block.block(14.0, 0.0, 0.0, 16.0, 16.0, 2.0);
        VoxelShape voxelShape4 = Block.block(0.0, 0.0, 14.0, 2.0, 16.0, 16.0);
        VoxelShape voxelShape5 = Block.block(14.0, 0.0, 14.0, 16.0, 16.0, 16.0);
        f_05599460 = VoxelShapes.m_19519917(voxelShape, voxelShape2, voxelShape3, voxelShape4, voxelShape5);
        VoxelShape voxelShape6 = Block.block(0.0, 0.0, 0.0, 2.0, 2.0, 16.0);
        VoxelShape voxelShape7 = Block.block(14.0, 0.0, 0.0, 16.0, 2.0, 16.0);
        VoxelShape voxelShape8 = Block.block(0.0, 0.0, 14.0, 16.0, 2.0, 16.0);
        VoxelShape voxelShape9 = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 2.0);
        f_49917177 = VoxelShapes.m_19519917(ScaffoldingBlock.f_01064122, f_05599460, voxelShape7, voxelShape6, voxelShape9, voxelShape8);
    }
}

