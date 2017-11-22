package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractRailBlock extends Block {
    protected static final VoxelShape FLAT_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    protected static final VoxelShape ASCENDING_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected final boolean alwaysStraight;

    public static boolean isRail(World world, BlockPos blockPos) {
        return isRail(world.getBlockState(blockPos));
    }

    public static boolean isRail(BlockState blockState) {
        Block block = blockState.getBlock();
        return block == Blocks.RAIL || block == Blocks.POWERED_RAIL || block == Blocks.DETECTOR_RAIL || block == Blocks.ACTIVATOR_RAIL;
    }

    protected AbstractRailBlock(boolean bl) {
        super(Material.DECORATION, false);
        this.alwaysStraight = bl;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        AbstractRailBlock.Shape shape = blockState.getBlock() == this ? blockState.get(this.getShapeProperty()) : null;
        return shape != null && shape.isAscending() ? ASCENDING_SHAPE : FLAT_SHAPE;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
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
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        if (blockState2.getBlock() instanceof AbstractRailBlock) {
            RailNode railNode = new RailNode(world, blockPos2, blockState2);
            if (railNode.isConnected(blockPos)) {
                RailNode railNode2 = railNode.hasNeighborRail(blockPos);
                if (railNode2 != null) {
                    return railNode2.addConnection(railNode).getState();
                }
            }
        }

        return super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public void updateIndirectNeighborShapes(BlockState blockState, World world, BlockPos blockPos, int i) {
        RailNode railNode = new RailNode(world, blockPos, blockState);

        for (BlockPos blockPos2 : railNode.getConnections()) {
            RailNode railNode2 = railNode.getNeighborRail(blockPos2);
            if (railNode2 != null) {
                BlockPos blockPos3 = railNode2.m_68258191();
                Direction direction = this.m_80567940(blockPos, blockPos3);
                BlockState blockState2 = world.getBlockState(blockPos3);
                if (direction != null) {
                    BlockState blockState3 = blockState2.updateShape(direction.getOpposite(), blockState, world, blockPos3, blockPos);
                    updateOrBreak(blockState2, blockState3, world, blockPos3, i);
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
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        AbstractRailBlock.Shape shape = blockState.get(this.getShapeProperty());
        if (!world.getBlockState(blockPos.down()).isFullBlock()) {
            return false;
        } else if (shape == AbstractRailBlock.Shape.ASCENDING_EAST && !world.getBlockState(blockPos.east()).isFullBlock()) {
            return false;
        } else if (shape == AbstractRailBlock.Shape.ASCENDING_WEST && !world.getBlockState(blockPos.west()).isFullBlock()) {
            return false;
        } else {
            return shape == AbstractRailBlock.Shape.ASCENDING_NORTH && !world.getBlockState(blockPos.north()).isFullBlock()
                ? false
                : shape != AbstractRailBlock.Shape.ASCENDING_SOUTH || world.getBlockState(blockPos.south()).isFullBlock();
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            if (!blockState.getOutlineShape(world, blockPos)) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            super.onRemoved(blockState, world, blockPos, blockState2);
            if (blockState.get(this.getShapeProperty()).isAscending()) {
                world.updateNeighbors(blockPos.up(), this);
            }

            if (!this.alwaysStraight) {
                world.updateNeighbors(blockPos, this);
                world.updateNeighbors(blockPos.down(), this);
            }
        }
    }

    public abstract Property<AbstractRailBlock.Shape> getShapeProperty();

    public enum Shape implements StringSerializable {
        NORTH_SOUTH(0, "north_south"),
        EAST_WEST(1, "east_west"),
        ASCENDING_EAST(2, "ascending_east"),
        ASCENDING_WEST(3, "ascending_west"),
        ASCENDING_NORTH(4, "ascending_north"),
        ASCENDING_SOUTH(5, "ascending_south"),
        SOUTH_EAST(6, "south_east"),
        SOUTH_WEST(7, "south_west"),
        NORTH_WEST(8, "north_west"),
        NORTH_EAST(9, "north_east");

        private final int id;
        private final String key;

        Shape(int i, String string) {
            this.id = i;
            this.key = string;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public boolean isAscending() {
            return this == ASCENDING_NORTH || this == ASCENDING_EAST || this == ASCENDING_SOUTH || this == ASCENDING_WEST;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

