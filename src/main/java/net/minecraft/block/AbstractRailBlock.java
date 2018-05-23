package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class AbstractRailBlock extends Block {
    protected static final VoxelShape FLAT_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    protected static final VoxelShape ASCENDING_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected final boolean alwaysStraight;

    protected AbstractRailBlock(boolean bl, Block.Properties properties) {
        super(properties);
        this.alwaysStraight = bl;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        RailShape railShape = blockState.getBlock() == this ? blockState.get(this.getShapeProperty()) : null;
        return railShape != null && railShape.isAscending() ? ASCENDING_SHAPE : FLAT_SHAPE;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return new RailNode(world, blockPos, this.defaultState()).updateState(world.hasNeighborSignal(blockPos), true).getState();
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState2.getBlock() instanceof AbstractRailBlock) {
            RailNode railNode = new RailNode(worldAccess, blockPos2, blockState2);
            if (railNode.isConnected(blockPos)) {
                RailNode railNode2 = railNode.hasNeighborRail(blockPos);
                if (railNode2 != null) {
                    return railNode2.addConnection(railNode).getState();
                }
            }
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void updateIndirectNeighborShapes(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, int i) {
        RailNode railNode = new RailNode(worldAccess, blockPos, blockState);

        for (BlockPos blockPos2 : railNode.getConnections()) {
            RailNode railNode2 = railNode.getNeighborRail(blockPos2);
            if (railNode2 != null) {
                BlockPos blockPos3 = railNode2.m_68258191();
                Direction direction = this.m_80567940(blockPos, blockPos3);
                BlockState blockState2 = worldAccess.getBlockState(blockPos3);
                if (direction != null) {
                    BlockState blockState3 = blockState2.updateShape(direction.getOpposite(), blockState, worldAccess, blockPos3, blockPos);
                    updateOrBreak(blockState2, blockState3, worldAccess, blockPos3, i);
                } else {
                    LOGGER.error("Unexpected rail connection: from: {}, to: {}", blockPos, blockPos3);
                }
            }
        }
    }

    @Nullable
    private Direction m_80567940(BlockPos blockPos, BlockPos blockPos2) {
        int i = blockPos2.getX() - blockPos.getX();
        int j = blockPos2.getZ() - blockPos.getZ();
        if (i == 0) {
            if (j == 1) {
                return Direction.SOUTH;
            }

            if (j == -1) {
                return Direction.NORTH;
            }
        } else if (j == 0) {
            if (i == 1) {
                return Direction.EAST;
            }

            if (i == -1) {
                return Direction.WEST;
            }
        }

        return null;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        RailShape railShape = blockState.get(this.getShapeProperty());
        if (!worldView.getBlockState(blockPos.down()).isFullBlock()) {
            return false;
        } else if (railShape == RailShape.ASCENDING_EAST && !worldView.getBlockState(blockPos.east()).isFullBlock()) {
            return false;
        } else if (railShape == RailShape.ASCENDING_WEST && !worldView.getBlockState(blockPos.west()).isFullBlock()) {
            return false;
        } else {
            return railShape == RailShape.ASCENDING_NORTH && !worldView.getBlockState(blockPos.north()).isFullBlock()
                ? false
                : railShape != RailShape.ASCENDING_SOUTH || worldView.getBlockState(blockPos.south()).isFullBlock();
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            if (!blockState.canSurvive(world, blockPos)) {
                blockState.dropItems(world, blockPos, 0);
                world.removeBlock(blockPos);
            } else {
                this.updateState(blockState, world, blockPos, block);
            }
        }
    }

    protected void updateState(BlockState blockState, World world, BlockPos blockPos, Block block) {
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.NORMAL;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock() && blockState2.getBlock() != Blocks.MOVING_BLOCK) {
            if (blockState.get(this.getShapeProperty()).isAscending()) {
                world.updateNeighbors(blockPos.up(), this);
            }

            if (!this.alwaysStraight) {
                world.updateNeighbors(blockPos, this);
                world.updateNeighbors(blockPos.down(), this);
            }
        }
    }

    public abstract Property<RailShape> getShapeProperty();
}

