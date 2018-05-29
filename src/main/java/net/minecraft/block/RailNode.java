package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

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
        RailShape railShape = blockState.get(this.block.getShapeProperty());
        this.alwaysStraight = this.block.isAlwaysStraight();
        this.updateConnections(railShape);
    }

    public List<BlockPos> getConnections() {
        return this.connections;
    }

    private void updateConnections(RailShape railShape) {
        this.connections.clear();
        switch (railShape) {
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

    private void cleanUpConnections() {
        for (int i = 0; i < this.connections.size(); i++) {
            RailNode railNode = this.getNeighborRail(this.connections.get(i));
            if (railNode != null && railNode.isConnected(this)) {
                this.connections.set(i, railNode.pos);
            } else {
                this.connections.remove(i--);
            }
        }
    }

    private boolean shouldConnectTo(BlockPos blockPos) {
        return AbstractRailBlock.isRail(this.world, blockPos)
            || AbstractRailBlock.isRail(this.world, blockPos.up())
            || AbstractRailBlock.isRail(this.world, blockPos.down());
    }

    @Nullable
    private RailNode getNeighborRail(BlockPos blockPos) {
        BlockPos blockPos2 = blockPos;
        BlockState blockState = this.world.getBlockState(blockPos2);
        if (AbstractRailBlock.isRail(blockState)) {
            return new RailNode(this.world, blockPos2, blockState);
        }

        blockPos2 = blockPos.up();
        blockState = this.world.getBlockState(blockPos2);
        if (AbstractRailBlock.isRail(blockState)) {
            return new RailNode(this.world, blockPos2, blockState);
        }

        blockPos2 = blockPos.down();
        blockState = this.world.getBlockState(blockPos2);
        return AbstractRailBlock.isRail(blockState) ? new RailNode(this.world, blockPos2, blockState) : null;
    }

    private boolean isConnected(RailNode railNode) {
        return this.isConnected(railNode.pos);
    }

    private boolean isConnected(BlockPos blockPos) {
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
            if (this.shouldConnectTo(this.pos.offset(direction))) {
                i++;
            }
        }

        return i;
    }

    private boolean canConnect(RailNode railNode) {
        return this.isConnected(railNode) || this.connections.size() != 2;
    }

    private void addConnection(RailNode railNode) {
        this.connections.add(railNode.pos);
        BlockPos blockPos = this.pos.north();
        BlockPos blockPos2 = this.pos.south();
        BlockPos blockPos3 = this.pos.west();
        BlockPos blockPos4 = this.pos.east();
        boolean bl = this.isConnected(blockPos);
        boolean bl2 = this.isConnected(blockPos2);
        boolean bl3 = this.isConnected(blockPos3);
        boolean bl4 = this.isConnected(blockPos4);
        RailShape railShape = null;
        if (bl || bl2) {
            railShape = RailShape.NORTH_SOUTH;
        }

        if (bl3 || bl4) {
            railShape = RailShape.EAST_WEST;
        }

        if (!this.alwaysStraight) {
            if (bl2 && bl4 && !bl && !bl3) {
                railShape = RailShape.SOUTH_EAST;
            }

            if (bl2 && bl3 && !bl && !bl4) {
                railShape = RailShape.SOUTH_WEST;
            }

            if (bl && bl3 && !bl2 && !bl4) {
                railShape = RailShape.NORTH_WEST;
            }

            if (bl && bl4 && !bl2 && !bl3) {
                railShape = RailShape.NORTH_EAST;
            }
        }

        if (railShape == RailShape.NORTH_SOUTH) {
            if (AbstractRailBlock.isRail(this.world, blockPos.up())) {
                railShape = RailShape.ASCENDING_NORTH;
            }

            if (AbstractRailBlock.isRail(this.world, blockPos2.up())) {
                railShape = RailShape.ASCENDING_SOUTH;
            }
        }

        if (railShape == RailShape.EAST_WEST) {
            if (AbstractRailBlock.isRail(this.world, blockPos4.up())) {
                railShape = RailShape.ASCENDING_EAST;
            }

            if (AbstractRailBlock.isRail(this.world, blockPos3.up())) {
                railShape = RailShape.ASCENDING_WEST;
            }
        }

        if (railShape == null) {
            railShape = RailShape.NORTH_SOUTH;
        }

        this.state = this.state.set(this.block.getShapeProperty(), railShape);
        this.world.setBlockState(this.pos, this.state, 3);
    }

    private boolean hasNeighborRail(BlockPos blockPos) {
        RailNode railNode = this.getNeighborRail(blockPos);
        if (railNode == null) {
            return false;
        }

        railNode.cleanUpConnections();
        return railNode.canConnect(this);
    }

    public RailNode updateState(boolean bl, boolean bl2) {
        BlockPos blockPos = this.pos.north();
        BlockPos blockPos2 = this.pos.south();
        BlockPos blockPos3 = this.pos.west();
        BlockPos blockPos4 = this.pos.east();
        boolean bl3 = this.hasNeighborRail(blockPos);
        boolean bl4 = this.hasNeighborRail(blockPos2);
        boolean bl5 = this.hasNeighborRail(blockPos3);
        boolean bl6 = this.hasNeighborRail(blockPos4);
        RailShape railShape = null;
        if ((bl3 || bl4) && !bl5 && !bl6) {
            railShape = RailShape.NORTH_SOUTH;
        }

        if ((bl5 || bl6) && !bl3 && !bl4) {
            railShape = RailShape.EAST_WEST;
        }

        if (!this.alwaysStraight) {
            if (bl4 && bl6 && !bl3 && !bl5) {
                railShape = RailShape.SOUTH_EAST;
            }

            if (bl4 && bl5 && !bl3 && !bl6) {
                railShape = RailShape.SOUTH_WEST;
            }

            if (bl3 && bl5 && !bl4 && !bl6) {
                railShape = RailShape.NORTH_WEST;
            }

            if (bl3 && bl6 && !bl4 && !bl5) {
                railShape = RailShape.NORTH_EAST;
            }
        }

        if (railShape == null) {
            if (bl3 || bl4) {
                railShape = RailShape.NORTH_SOUTH;
            }

            if (bl5 || bl6) {
                railShape = RailShape.EAST_WEST;
            }

            if (!this.alwaysStraight) {
                if (bl) {
                    if (bl4 && bl6) {
                        railShape = RailShape.SOUTH_EAST;
                    }

                    if (bl5 && bl4) {
                        railShape = RailShape.SOUTH_WEST;
                    }

                    if (bl6 && bl3) {
                        railShape = RailShape.NORTH_EAST;
                    }

                    if (bl3 && bl5) {
                        railShape = RailShape.NORTH_WEST;
                    }
                } else {
                    if (bl3 && bl5) {
                        railShape = RailShape.NORTH_WEST;
                    }

                    if (bl6 && bl3) {
                        railShape = RailShape.NORTH_EAST;
                    }

                    if (bl5 && bl4) {
                        railShape = RailShape.SOUTH_WEST;
                    }

                    if (bl4 && bl6) {
                        railShape = RailShape.SOUTH_EAST;
                    }
                }
            }
        }

        if (railShape == RailShape.NORTH_SOUTH) {
            if (AbstractRailBlock.isRail(this.world, blockPos.up())) {
                railShape = RailShape.ASCENDING_NORTH;
            }

            if (AbstractRailBlock.isRail(this.world, blockPos2.up())) {
                railShape = RailShape.ASCENDING_SOUTH;
            }
        }

        if (railShape == RailShape.EAST_WEST) {
            if (AbstractRailBlock.isRail(this.world, blockPos4.up())) {
                railShape = RailShape.ASCENDING_EAST;
            }

            if (AbstractRailBlock.isRail(this.world, blockPos3.up())) {
                railShape = RailShape.ASCENDING_WEST;
            }
        }

        if (railShape == null) {
            railShape = RailShape.NORTH_SOUTH;
        }

        this.updateConnections(railShape);
        this.state = this.state.set(this.block.getShapeProperty(), railShape);
        if (bl2 || this.world.getBlockState(this.pos) != this.state) {
            this.world.setBlockState(this.pos, this.state, 3);

            for (int i = 0; i < this.connections.size(); i++) {
                RailNode railNode = this.getNeighborRail(this.connections.get(i));
                if (railNode != null) {
                    railNode.cleanUpConnections();
                    if (railNode.canConnect(this)) {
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

