package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PoweredRailBlock extends AbstractRailBlock {
    public static final EnumProperty<RailShape> SHAPE = net.minecraft.state.property.Properties.RAIL_SHAPE_STRAIGHT;
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;

    protected PoweredRailBlock(Block.Properties properties) {
        super(false, properties);
        this.setDefaultState(this.stateDefinition.any().set(SHAPE, RailShape.NORTH_SOUTH).set(POWERED, false));
    }

    protected boolean isPoweredByConnectedRails(World world, BlockPos blockPos, BlockState blockState, boolean bl, int i) {
        if (i >= 8) {
            return false;
        }

        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        boolean bl2 = true;
        RailShape railShape = blockState.get(SHAPE);
        switch (railShape) {
            case NORTH_SOUTH:
                if (bl) {
                    l++;
                } else {
                    l--;
                }
                break;
            case EAST_WEST:
                if (bl) {
                    j--;
                } else {
                    j++;
                }
                break;
            case ASCENDING_EAST:
                if (bl) {
                    j--;
                } else {
                    j++;
                    k++;
                    bl2 = false;
                }

                railShape = RailShape.EAST_WEST;
                break;
            case ASCENDING_WEST:
                if (bl) {
                    j--;
                    k++;
                    bl2 = false;
                } else {
                    j++;
                }

                railShape = RailShape.EAST_WEST;
                break;
            case ASCENDING_NORTH:
                if (bl) {
                    l++;
                } else {
                    l--;
                    k++;
                    bl2 = false;
                }

                railShape = RailShape.NORTH_SOUTH;
                break;
            case ASCENDING_SOUTH:
                if (bl) {
                    l++;
                    k++;
                    bl2 = false;
                } else {
                    l--;
                }

                railShape = RailShape.NORTH_SOUTH;
        }

        return this.isPoweredByRail(world, new BlockPos(j, k, l), bl, i, railShape)
            ? true
            : bl2 && this.isPoweredByRail(world, new BlockPos(j, k - 1, l), bl, i, railShape);
    }

    protected boolean isPoweredByRail(World world, BlockPos blockPos, boolean bl, int i, RailShape railShape) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() != this) {
            return false;
        }

        RailShape railShape2 = blockState.get(SHAPE);
        if (railShape != RailShape.EAST_WEST
            || railShape2 != RailShape.NORTH_SOUTH && railShape2 != RailShape.ASCENDING_NORTH && railShape2 != RailShape.ASCENDING_SOUTH) {
            if (railShape != RailShape.NORTH_SOUTH
                || railShape2 != RailShape.EAST_WEST && railShape2 != RailShape.ASCENDING_EAST && railShape2 != RailShape.ASCENDING_WEST) {
                if (!blockState.get(POWERED)) {
                    return false;
                } else {
                    return world.hasNeighborSignal(blockPos) ? true : this.isPoweredByConnectedRails(world, blockPos, blockState, bl, i + 1);
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = super.getPlacementState(blockPlaceContext);
        return blockState.set(POWERED, this.shouldBePowered(blockState, blockPlaceContext.getWorld(), blockPlaceContext.getPos()));
    }

    @Override
    protected void updateState(BlockState blockState, World world, BlockPos blockPos, Block block) {
        boolean bl = blockState.get(POWERED);
        boolean bl2 = this.shouldBePowered(blockState, world, blockPos);
        if (bl2 != bl) {
            world.setBlockState(blockPos, blockState.set(POWERED, bl2), 3);
            world.updateNeighbors(blockPos.down(), this);
            if (blockState.get(SHAPE).isAscending()) {
                world.updateNeighbors(blockPos.up(), this);
            }
        }
    }

    private boolean shouldBePowered(BlockState blockState, World world, BlockPos blockPos) {
        return world.hasNeighborSignal(blockPos)
            || this.isPoweredByConnectedRails(world, blockPos, blockState, true, 0)
            || this.isPoweredByConnectedRails(world, blockPos, blockState, false, 0);
    }

    @Override
    public Property<RailShape> getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                switch ((RailShape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                }
            case COUNTERCLOCKWISE_90:
                switch ((RailShape)blockState.get(SHAPE)) {
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_SOUTH);
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                }
            case CLOCKWISE_90:
                switch ((RailShape)blockState.get(SHAPE)) {
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_SOUTH);
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        RailShape railShape = blockState.get(SHAPE);
        switch (blockMirror) {
            case LEFT_RIGHT:
                switch (railShape) {
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    default:
                        return super.mirror(blockState, blockMirror);
                }
            case FRONT_BACK:
                switch (railShape) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                    case ASCENDING_SOUTH:
                    default:
                        break;
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                }
        }

        return super.mirror(blockState, blockMirror);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE, POWERED);
    }
}

