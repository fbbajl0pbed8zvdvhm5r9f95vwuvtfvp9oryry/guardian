package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractRailBlock extends Block {
    protected static final Box FLAT_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    protected static final Box ASCENDING_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected final boolean alwaysStraight;

    public static boolean isRail(World world, BlockPos blockPos) {
        return isRail(world.getBlockState(blockPos));
    }

    public static boolean isRail(BlockState blockState) {
        Block block = blockState.getBlock();
        return block == Blocks.RAIL || block == Blocks.POWERED_RAIL || block == Blocks.DETECTOR_RAIL || block == Blocks.ACTIVATOR_RAIL;
    }

    protected AbstractRailBlock(boolean bl) {
        super(Material.DECORATION);
        this.alwaysStraight = bl;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).isFullBlock();
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            blockState = this.updateShape(world, blockPos, blockState, true);
            if (this.alwaysStraight) {
                blockState.neighborChanged(world, blockPos, this, blockPos);
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            AbstractRailBlock.Shape shape = blockState.get(this.getShapeProperty());
            boolean bl = false;
            if (!world.getBlockState(blockPos.down()).isFullBlock()) {
                bl = true;
            }

            if (shape == AbstractRailBlock.Shape.ASCENDING_EAST && !world.getBlockState(blockPos.east()).isFullBlock()) {
                bl = true;
            } else if (shape == AbstractRailBlock.Shape.ASCENDING_WEST && !world.getBlockState(blockPos.west()).isFullBlock()) {
                bl = true;
            } else if (shape == AbstractRailBlock.Shape.ASCENDING_NORTH && !world.getBlockState(blockPos.north()).isFullBlock()) {
                bl = true;
            } else if (shape == AbstractRailBlock.Shape.ASCENDING_SOUTH && !world.getBlockState(blockPos.south()).isFullBlock()) {
                bl = true;
            }

            if (bl && !world.isAir(blockPos)) {
                this.dropItems(world, blockPos, blockState, 0);
                world.removeBlock(blockPos);
            } else {
                this.updateState(blockState, world, blockPos, block);
            }
        }
    }

    protected void updateState(BlockState blockState, World world, BlockPos blockPos, Block block) {
    }

    protected BlockState updateShape(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return world.isClient
            ? blockState
            : new AbstractRailBlock.RailNode(world, blockPos, blockState).updateState(world.hasNeighborSignal(blockPos), bl).getState();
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
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        if (blockState.get(this.getShapeProperty()).isAscending()) {
            world.updateNeighbors(blockPos.up(), this, false);
        }

        if (this.alwaysStraight) {
            world.updateNeighbors(blockPos, this, false);
            world.updateNeighbors(blockPos.down(), this, false);
        }
    }

    public abstract Property<AbstractRailBlock.Shape> getShapeProperty();

    public class RailNode {
        private final World world;
        private final BlockPos pos;
        private final AbstractRailBlock block;
        private BlockState state;
        private final boolean alwaysStraight;
        private final List<BlockPos> connections = Lists.newArrayList();

        public RailNode(World world, BlockPos blockPos, BlockState blockState) {
            this.world = world;
            this.pos = blockPos;
            this.state = blockState;
            this.block = (AbstractRailBlock)blockState.getBlock();
            AbstractRailBlock.Shape shape = blockState.get(this.block.getShapeProperty());
            this.alwaysStraight = this.block.alwaysStraight;
            this.updateConnections(shape);
        }

        public List<BlockPos> getConnections() {
            return this.connections;
        }

        private void updateConnections(AbstractRailBlock.Shape shape) {
            this.connections.clear();
            switch (shape) {
                case NORTH_SOUTH:
                    this.connections.add(this.pos.north());
                    this.connections.add(this.pos.south());
                    break;
                case EAST_WEST:
                    this.connections.add(this.pos.west());
                    this.connections.add(this.pos.east());
                    break;
                case ASCENDING_EAST:
                    this.connections.add(this.pos.west());
                    this.connections.add(this.pos.east().up());
                    break;
                case ASCENDING_WEST:
                    this.connections.add(this.pos.west().up());
                    this.connections.add(this.pos.east());
                    break;
                case ASCENDING_NORTH:
                    this.connections.add(this.pos.north().up());
                    this.connections.add(this.pos.south());
                    break;
                case ASCENDING_SOUTH:
                    this.connections.add(this.pos.north());
                    this.connections.add(this.pos.south().up());
                    break;
                case SOUTH_EAST:
                    this.connections.add(this.pos.east());
                    this.connections.add(this.pos.south());
                    break;
                case SOUTH_WEST:
                    this.connections.add(this.pos.west());
                    this.connections.add(this.pos.south());
                    break;
                case NORTH_WEST:
                    this.connections.add(this.pos.west());
                    this.connections.add(this.pos.north());
                    break;
                case NORTH_EAST:
                    this.connections.add(this.pos.east());
                    this.connections.add(this.pos.north());
            }
        }

        private void removeSoftConnections() {
            for (int i = 0; i < this.connections.size(); i++) {
                AbstractRailBlock.RailNode railNode = this.getNeighborRail(this.connections.get(i));
                if (railNode != null && railNode.connectsTo(this)) {
                    this.connections.set(i, railNode.pos);
                } else {
                    this.connections.remove(i--);
                }
            }
        }

        private boolean couldConnectTo(BlockPos blockPos) {
            return AbstractRailBlock.isRail(this.world, blockPos)
                || AbstractRailBlock.isRail(this.world, blockPos.up())
                || AbstractRailBlock.isRail(this.world, blockPos.down());
        }

        @Nullable
        private AbstractRailBlock.RailNode getNeighborRail(BlockPos blockPos) {
            BlockPos blockPos2 = blockPos;
            BlockState blockState = this.world.getBlockState(blockPos2);
            if (AbstractRailBlock.isRail(blockState)) {
                return AbstractRailBlock.this.new RailNode(this.world, blockPos2, blockState);
            }

            blockPos2 = blockPos.up();
            blockState = this.world.getBlockState(blockPos2);
            if (AbstractRailBlock.isRail(blockState)) {
                return AbstractRailBlock.this.new RailNode(this.world, blockPos2, blockState);
            }

            blockPos2 = blockPos.down();
            blockState = this.world.getBlockState(blockPos2);
            return AbstractRailBlock.isRail(blockState) ? AbstractRailBlock.this.new RailNode(this.world, blockPos2, blockState) : null;
        }

        private boolean connectsTo(AbstractRailBlock.RailNode railNode) {
            return this.hasConnection(railNode.pos);
        }

        private boolean hasConnection(BlockPos blockPos) {
            for (int i = 0; i < this.connections.size(); i++) {
                BlockPos blockPos2 = this.connections.get(i);
                if (blockPos2.getX() == blockPos.getX() && blockPos2.getZ() == blockPos.getZ()) {
                    return true;
                }
            }

            return false;
        }

        protected int countConnections() {
            int i = 0;

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (this.couldConnectTo(this.pos.offset(direction))) {
                    i++;
                }
            }

            return i;
        }

        private boolean canConnectTo(AbstractRailBlock.RailNode railNode) {
            return this.connectsTo(railNode) || this.connections.size() != 2;
        }

        private void addConnection(AbstractRailBlock.RailNode railNode) {
            this.connections.add(railNode.pos);
            BlockPos blockPos = this.pos.north();
            BlockPos blockPos2 = this.pos.south();
            BlockPos blockPos3 = this.pos.west();
            BlockPos blockPos4 = this.pos.east();
            boolean bl = this.hasConnection(blockPos);
            boolean bl2 = this.hasConnection(blockPos2);
            boolean bl3 = this.hasConnection(blockPos3);
            boolean bl4 = this.hasConnection(blockPos4);
            AbstractRailBlock.Shape shape = null;
            if (bl || bl2) {
                shape = AbstractRailBlock.Shape.NORTH_SOUTH;
            }

            if (bl3 || bl4) {
                shape = AbstractRailBlock.Shape.EAST_WEST;
            }

            if (!this.alwaysStraight) {
                if (bl2 && bl4 && !bl && !bl3) {
                    shape = AbstractRailBlock.Shape.SOUTH_EAST;
                }

                if (bl2 && bl3 && !bl && !bl4) {
                    shape = AbstractRailBlock.Shape.SOUTH_WEST;
                }

                if (bl && bl3 && !bl2 && !bl4) {
                    shape = AbstractRailBlock.Shape.NORTH_WEST;
                }

                if (bl && bl4 && !bl2 && !bl3) {
                    shape = AbstractRailBlock.Shape.NORTH_EAST;
                }
            }

            if (shape == AbstractRailBlock.Shape.NORTH_SOUTH) {
                if (AbstractRailBlock.isRail(this.world, blockPos.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_NORTH;
                }

                if (AbstractRailBlock.isRail(this.world, blockPos2.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_SOUTH;
                }
            }

            if (shape == AbstractRailBlock.Shape.EAST_WEST) {
                if (AbstractRailBlock.isRail(this.world, blockPos4.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_EAST;
                }

                if (AbstractRailBlock.isRail(this.world, blockPos3.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_WEST;
                }
            }

            if (shape == null) {
                shape = AbstractRailBlock.Shape.NORTH_SOUTH;
            }

            this.state = this.state.set(this.block.getShapeProperty(), shape);
            this.world.setBlockState(this.pos, this.state, 3);
        }

        private boolean hasNeighborRail(BlockPos blockPos) {
            AbstractRailBlock.RailNode railNode = this.getNeighborRail(blockPos);
            if (railNode == null) {
                return false;
            }

            railNode.removeSoftConnections();
            return railNode.canConnectTo(this);
        }

        public AbstractRailBlock.RailNode updateState(boolean bl, boolean bl2) {
            BlockPos blockPos = this.pos.north();
            BlockPos blockPos2 = this.pos.south();
            BlockPos blockPos3 = this.pos.west();
            BlockPos blockPos4 = this.pos.east();
            boolean bl3 = this.hasNeighborRail(blockPos);
            boolean bl4 = this.hasNeighborRail(blockPos2);
            boolean bl5 = this.hasNeighborRail(blockPos3);
            boolean bl6 = this.hasNeighborRail(blockPos4);
            AbstractRailBlock.Shape shape = null;
            if ((bl3 || bl4) && !bl5 && !bl6) {
                shape = AbstractRailBlock.Shape.NORTH_SOUTH;
            }

            if ((bl5 || bl6) && !bl3 && !bl4) {
                shape = AbstractRailBlock.Shape.EAST_WEST;
            }

            if (!this.alwaysStraight) {
                if (bl4 && bl6 && !bl3 && !bl5) {
                    shape = AbstractRailBlock.Shape.SOUTH_EAST;
                }

                if (bl4 && bl5 && !bl3 && !bl6) {
                    shape = AbstractRailBlock.Shape.SOUTH_WEST;
                }

                if (bl3 && bl5 && !bl4 && !bl6) {
                    shape = AbstractRailBlock.Shape.NORTH_WEST;
                }

                if (bl3 && bl6 && !bl4 && !bl5) {
                    shape = AbstractRailBlock.Shape.NORTH_EAST;
                }
            }

            if (shape == null) {
                if (bl3 || bl4) {
                    shape = AbstractRailBlock.Shape.NORTH_SOUTH;
                }

                if (bl5 || bl6) {
                    shape = AbstractRailBlock.Shape.EAST_WEST;
                }

                if (!this.alwaysStraight) {
                    if (bl) {
                        if (bl4 && bl6) {
                            shape = AbstractRailBlock.Shape.SOUTH_EAST;
                        }

                        if (bl5 && bl4) {
                            shape = AbstractRailBlock.Shape.SOUTH_WEST;
                        }

                        if (bl6 && bl3) {
                            shape = AbstractRailBlock.Shape.NORTH_EAST;
                        }

                        if (bl3 && bl5) {
                            shape = AbstractRailBlock.Shape.NORTH_WEST;
                        }
                    } else {
                        if (bl3 && bl5) {
                            shape = AbstractRailBlock.Shape.NORTH_WEST;
                        }

                        if (bl6 && bl3) {
                            shape = AbstractRailBlock.Shape.NORTH_EAST;
                        }

                        if (bl5 && bl4) {
                            shape = AbstractRailBlock.Shape.SOUTH_WEST;
                        }

                        if (bl4 && bl6) {
                            shape = AbstractRailBlock.Shape.SOUTH_EAST;
                        }
                    }
                }
            }

            if (shape == AbstractRailBlock.Shape.NORTH_SOUTH) {
                if (AbstractRailBlock.isRail(this.world, blockPos.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_NORTH;
                }

                if (AbstractRailBlock.isRail(this.world, blockPos2.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_SOUTH;
                }
            }

            if (shape == AbstractRailBlock.Shape.EAST_WEST) {
                if (AbstractRailBlock.isRail(this.world, blockPos4.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_EAST;
                }

                if (AbstractRailBlock.isRail(this.world, blockPos3.up())) {
                    shape = AbstractRailBlock.Shape.ASCENDING_WEST;
                }
            }

            if (shape == null) {
                shape = AbstractRailBlock.Shape.NORTH_SOUTH;
            }

            this.updateConnections(shape);
            this.state = this.state.set(this.block.getShapeProperty(), shape);
            if (bl2 || this.world.getBlockState(this.pos) != this.state) {
                this.world.setBlockState(this.pos, this.state, 3);

                for (int i = 0; i < this.connections.size(); i++) {
                    AbstractRailBlock.RailNode railNode = this.getNeighborRail(this.connections.get(i));
                    if (railNode != null) {
                        railNode.removeSoftConnections();
                        if (railNode.canConnectTo(this)) {
                            railNode.addConnection(this);
                        }
                    }
                }
            }

            return this;
        }

        public BlockState getState() {
            return this.state;
        }
    }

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

        private static final AbstractRailBlock.Shape[] BY_ID = new AbstractRailBlock.Shape[values().length];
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

        public static AbstractRailBlock.Shape byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        static {
            for (AbstractRailBlock.Shape shape : values()) {
                BY_ID[shape.getId()] = shape;
            }
        }
    }
}

