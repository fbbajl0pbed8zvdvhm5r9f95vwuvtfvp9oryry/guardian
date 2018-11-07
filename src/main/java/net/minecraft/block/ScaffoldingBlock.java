package net.minecraft.block;

import java.util.Random;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ScaffoldingBlock extends Block implements C_95330409 {
    private static final VoxelShape f_05599460;
    private static final VoxelShape f_49917177;
    public static final IntegerProperty DISTANCE = net.minecraft.state.property.Properties.DISTANCE_SCAFFOLD;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;

    protected ScaffoldingBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(DISTANCE, 5).set(WATERLOGGED, false));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(DISTANCE) > 0 ? f_49917177 : f_05599460;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    private BlockState m_95581862(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos) {
        int i = 5;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.of(blockPos.getX(), blockPos.getY() - 1, blockPos.getZ())) {
            BlockState blockState2 = worldAccess.getBlockState(pooledMutable);
            if (blockState2.getBlock() == this) {
                i = Math.min(i, blockState2.get(DISTANCE));
            } else if (blockState2.getFaceShape(worldAccess, pooledMutable, Direction.UP) == FaceShape.SOLID) {
                i = Math.min(i, 0);
            }

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                pooledMutable.set(blockPos).move(direction);
                BlockState blockState3 = worldAccess.getBlockState(pooledMutable);
                if (blockState3.getBlock() == this) {
                    i = Math.min(i, MathHelper.clamp(blockState3.get(DISTANCE) + 1, 0, 5));
                }
            }
        }

        return blockState.set(DISTANCE, i);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        boolean bl = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos()).getFluid() == Fluids.WATER;
        return this.m_95581862(this.defaultState(), blockPlaceContext.getWorld(), blockPlaceContext.getPos()).set(WATERLOGGED, bl);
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
        BlockState blockState2 = this.m_95581862(blockState, world, blockPos);
        if (blockState2.get(DISTANCE) == 5) {
            if (blockState.get(DISTANCE) == 5) {
                FallingBlockEntity fallingBlockEntity = new FallingBlockEntity(
                    world, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, blockState2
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
        return c_76113457.m_99764769(VoxelShapes.block(), blockPos) && (!c_76113457.m_88543284() || blockState.get(DISTANCE) != 0)
            ? VoxelShapes.block()
            : VoxelShapes.empty();
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
    }

    static {
        VoxelShape voxelShape = Block.block(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
        VoxelShape voxelShape2 = Block.block(0.0, 0.0, 0.0, 2.0, 16.0, 2.0);
        VoxelShape voxelShape3 = Block.block(14.0, 0.0, 0.0, 16.0, 16.0, 2.0);
        VoxelShape voxelShape4 = Block.block(0.0, 0.0, 14.0, 2.0, 16.0, 16.0);
        VoxelShape voxelShape5 = Block.block(14.0, 0.0, 14.0, 16.0, 16.0, 16.0);
        f_05599460 = VoxelShapes.or(voxelShape, VoxelShapes.or(voxelShape2, VoxelShapes.or(voxelShape3, VoxelShapes.or(voxelShape4, voxelShape5))));
        VoxelShape voxelShape6 = Block.block(0.0, 0.0, 0.0, 2.0, 2.0, 16.0);
        VoxelShape voxelShape7 = Block.block(14.0, 0.0, 0.0, 16.0, 2.0, 16.0);
        VoxelShape voxelShape8 = Block.block(0.0, 0.0, 14.0, 16.0, 2.0, 16.0);
        VoxelShape voxelShape9 = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 2.0);
        f_49917177 = VoxelShapes.or(f_05599460, VoxelShapes.or(voxelShape7, VoxelShapes.or(voxelShape6, VoxelShapes.or(voxelShape9, voxelShape8))));
    }
}

