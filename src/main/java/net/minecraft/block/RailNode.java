package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;

public class RailNode {
    private final WorldAccess world;
    private final BlockPos pos;
    private final AbstractRailBlock block;
    private BlockState state;
    private final List<BlockPos> connections = Lists.newArrayList();

    public RailNode(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        this.world = worldAccess;
        this.pos = blockPos;
        this.state = blockState;
        this.block = (AbstractRailBlock)blockState.getBlock();
        this.updateConnections();
    }

    public List<BlockPos> getConnections() {
        return this.connections;
    }

    private void updateConnections() {
        AbstractRailBlock.Shape shape = this.state.get(this.block.getShapeProperty());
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
        return this.world.getBlockState(blockPos).is(BlockTags.RAILS)
            || this.world.getBlockState(blockPos.up()).is(BlockTags.RAILS)
            || this.world.getBlockState(blockPos.down()).is(BlockTags.RAILS);
    }

    @Nullable
    public RailNode getNeighborRail(BlockPos blockPos) {
        BlockPos blockPos2 = blockPos;
        BlockState blockState = this.world.getBlockState(blockPos2);
        if (blockState.is(BlockTags.RAILS)) {
            return new RailNode(this.world, blockPos2, blockState);
        }

        blockPos2 = blockPos.up();
        blockState = this.world.getBlockState(blockPos2);
        if (blockState.is(BlockTags.RAILS)) {
            return new RailNode(this.world, blockPos2, blockState);
        }

        blockPos2 = blockPos.down();
        blockState = this.world.getBlockState(blockPos2);
        return blockState.is(BlockTags.RAILS) ? new RailNode(this.world, blockPos2, blockState) : null;
    }

    private boolean isConnected(RailNode railNode) {
        return this.isConnected(railNode.pos);
    }

    public boolean isConnected(BlockPos blockPos) {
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

    @Nullable
    private AbstractRailBlock.Shape m_39702178(boolean bl, boolean bl2, boolean bl3, boolean bl4, @Nullable AbstractRailBlock.Shape shape) {
        if (this.block.alwaysStraight) {
            if (bl2 && bl4 && !bl && !bl3) {
                return AbstractRailBlock.Shape.SOUTH_EAST;
            }

            if (bl2 && bl3 && !bl && !bl4) {
                return AbstractRailBlock.Shape.SOUTH_WEST;
            }

            if (bl && bl3 && !bl2 && !bl4) {
                return AbstractRailBlock.Shape.NORTH_WEST;
            }

            if (bl && bl4 && !bl2 && !bl3) {
                return AbstractRailBlock.Shape.NORTH_EAST;
            }
        }

        return shape;
    }

    @Nullable
    private AbstractRailBlock.Shape m_50475339(
        BlockPos blockPos, BlockPos blockPos2, BlockPos blockPos3, BlockPos blockPos4, @Nullable AbstractRailBlock.Shape shape
    ) {
        if (shape == AbstractRailBlock.Shape.NORTH_SOUTH) {
            if (this.world.getBlockState(blockPos2.up()).is(BlockTags.RAILS)) {
                return AbstractRailBlock.Shape.ASCENDING_SOUTH;
            }

            if (this.world.getBlockState(blockPos.up()).is(BlockTags.RAILS)) {
                return AbstractRailBlock.Shape.ASCENDING_NORTH;
            }
        } else if (shape == AbstractRailBlock.Shape.EAST_WEST) {
            if (this.world.getBlockState(blockPos3.up()).is(BlockTags.RAILS)) {
                return AbstractRailBlock.Shape.ASCENDING_WEST;
            }

            if (this.world.getBlockState(blockPos4.up()).is(BlockTags.RAILS)) {
                return AbstractRailBlock.Shape.ASCENDING_EAST;
            }
        }

        return shape;
    }

    @Nullable
    public RailNode hasNeighborRail(BlockPos blockPos) {
        RailNode railNode = this.getNeighborRail(blockPos);
        if (railNode == null) {
            return null;
        }

        railNode.cleanUpConnections();
        return railNode.canConnect(this) ? railNode : null;
    }

    public RailNode addConnection(RailNode railNode) {
        this.connections.add(railNode.pos);
        BlockPos blockPos = this.pos.north();
        BlockPos blockPos2 = this.pos.south();
        BlockPos blockPos3 = this.pos.west();
        BlockPos blockPos4 = this.pos.east();
        boolean bl = this.isConnected(blockPos);
        boolean bl2 = this.isConnected(blockPos2);
        boolean bl3 = this.isConnected(blockPos3);
        boolean bl4 = this.isConnected(blockPos4);
        AbstractRailBlock.Shape shape = null;
        if (bl || bl2) {
            shape = AbstractRailBlock.Shape.NORTH_SOUTH;
        }

        if (bl3 || bl4) {
            shape = AbstractRailBlock.Shape.EAST_WEST;
        }

        shape = this.m_39702178(bl, bl2, bl3, bl4, shape);
        shape = this.m_50475339(blockPos, blockPos2, blockPos3, blockPos4, shape);
        if (shape == null) {
            shape = AbstractRailBlock.Shape.NORTH_SOUTH;
        }

        this.state = this.state.set(this.block.getShapeProperty(), shape);
        return this;
    }

    public RailNode updateState(boolean bl, boolean bl2) {
        BlockPos blockPos = this.pos.north();
        BlockPos blockPos2 = this.pos.south();
        BlockPos blockPos3 = this.pos.west();
        BlockPos blockPos4 = this.pos.east();
        boolean bl3 = this.hasNeighborRail(blockPos) != null;
        boolean bl4 = this.hasNeighborRail(blockPos2) != null;
        boolean bl5 = this.hasNeighborRail(blockPos3) != null;
        boolean bl6 = this.hasNeighborRail(blockPos4) != null;
        AbstractRailBlock.Shape shape = null;
        AbstractRailBlock.Shape shape2 = null;
        if ((bl3 || bl4) && !bl5 && !bl6) {
            shape2 = AbstractRailBlock.Shape.NORTH_SOUTH;
        }

        if ((bl5 || bl6) && !bl3 && !bl4) {
            shape2 = AbstractRailBlock.Shape.EAST_WEST;
        }

        shape2 = this.m_39702178(bl3, bl4, bl5, bl6, shape2);
        if (shape2 == null) {
            if (bl3 || bl4) {
                shape2 = AbstractRailBlock.Shape.NORTH_SOUTH;
            }

            if (bl5 || bl6) {
                shape2 = AbstractRailBlock.Shape.EAST_WEST;
            }

            if (this.block.alwaysStraight) {
                if (bl) {
                    shape = this.m_95372544(bl3, bl4, bl5, bl6, null);
                    shape2 = this.m_86005485(bl3, bl4, bl5, bl6, shape2);
                } else {
                    shape = this.m_86005485(bl3, bl4, bl5, bl6, null);
                    shape2 = this.m_95372544(bl3, bl4, bl5, bl6, shape2);
                }
            }
        }

        shape2 = this.m_50475339(blockPos, blockPos2, blockPos3, blockPos4, shape2);
        if (shape2 == null) {
            shape2 = AbstractRailBlock.Shape.NORTH_SOUTH;
        }

        if (bl2 || shape == null || shape == this.state.get(this.block.getShapeProperty())) {
            this.state = this.state.set(this.block.getShapeProperty(), shape2);
        }

        return this;
    }

    @Nullable
    private AbstractRailBlock.Shape m_95372544(boolean bl, boolean bl2, boolean bl3, boolean bl4, @Nullable AbstractRailBlock.Shape shape) {
        if (bl2 && bl4) {
            return AbstractRailBlock.Shape.SOUTH_EAST;
        } else if (bl3 && bl2) {
            return AbstractRailBlock.Shape.SOUTH_WEST;
        } else if (bl4 && bl) {
            return AbstractRailBlock.Shape.NORTH_EAST;
        } else {
            return bl && bl3 ? AbstractRailBlock.Shape.NORTH_WEST : shape;
        }
    }

    @Nullable
    private AbstractRailBlock.Shape m_86005485(boolean bl, boolean bl2, boolean bl3, boolean bl4, @Nullable AbstractRailBlock.Shape shape) {
        if (bl && bl3) {
            return AbstractRailBlock.Shape.NORTH_WEST;
        } else if (bl4 && bl) {
            return AbstractRailBlock.Shape.NORTH_EAST;
        } else if (bl3 && bl2) {
            return AbstractRailBlock.Shape.SOUTH_WEST;
        } else {
            return bl2 && bl4 ? AbstractRailBlock.Shape.SOUTH_EAST : shape;
        }
    }

    public BlockState getState() {
        return this.state;
    }

    public BlockPos m_68258191() {
        return this.pos;
    }
}

