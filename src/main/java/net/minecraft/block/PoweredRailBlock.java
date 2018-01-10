package net.minecraft.block;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PoweredRailBlock extends AbstractRailBlock {
    public static final EnumProperty<AbstractRailBlock.Shape> SHAPE = EnumProperty.of(
        "shape",
        AbstractRailBlock.Shape.class,
        new Predicate<AbstractRailBlock.Shape>() {
            public boolean test(@Nullable AbstractRailBlock.Shape shape) {
                return shape != AbstractRailBlock.Shape.NORTH_EAST
                    && shape != AbstractRailBlock.Shape.NORTH_WEST
                    && shape != AbstractRailBlock.Shape.SOUTH_EAST
                    && shape != AbstractRailBlock.Shape.SOUTH_WEST;
            }
        }
    );
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    protected PoweredRailBlock(Block.Properties properties) {
        super(false, properties);
        this.setDefaultState(this.stateDefinition.any().set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH).set(POWERED, false));
    }

    protected boolean isPoweredByConnectedRails(World world, BlockPos blockPos, BlockState blockState, boolean bl, int i) {
        if (i >= 8) {
            return false;
        }

        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        boolean bl2 = true;
        AbstractRailBlock.Shape shape = blockState.get(SHAPE);
        switch (shape) {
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

                shape = AbstractRailBlock.Shape.EAST_WEST;
                break;
            case ASCENDING_WEST:
                if (bl) {
                    j--;
                    k++;
                    bl2 = false;
                } else {
                    j++;
                }

                shape = AbstractRailBlock.Shape.EAST_WEST;
                break;
            case ASCENDING_NORTH:
                if (bl) {
                    l++;
                } else {
                    l--;
                    k++;
                    bl2 = false;
                }

                shape = AbstractRailBlock.Shape.NORTH_SOUTH;
                break;
            case ASCENDING_SOUTH:
                if (bl) {
                    l++;
                    k++;
                    bl2 = false;
                } else {
                    l--;
                }

                shape = AbstractRailBlock.Shape.NORTH_SOUTH;
        }

        return this.isPoweredByRail(world, new BlockPos(j, k, l), bl, i, shape)
            ? true
            : bl2 && this.isPoweredByRail(world, new BlockPos(j, k - 1, l), bl, i, shape);
    }

    protected boolean isPoweredByRail(World world, BlockPos blockPos, boolean bl, int i, AbstractRailBlock.Shape shape) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() != this) {
            return false;
        }

        AbstractRailBlock.Shape shape2 = blockState.get(SHAPE);
        if (shape != AbstractRailBlock.Shape.EAST_WEST
            || shape2 != AbstractRailBlock.Shape.NORTH_SOUTH
                && shape2 != AbstractRailBlock.Shape.ASCENDING_NORTH
                && shape2 != AbstractRailBlock.Shape.ASCENDING_SOUTH) {
            if (shape != AbstractRailBlock.Shape.NORTH_SOUTH
                || shape2 != AbstractRailBlock.Shape.EAST_WEST
                    && shape2 != AbstractRailBlock.Shape.ASCENDING_EAST
                    && shape2 != AbstractRailBlock.Shape.ASCENDING_WEST) {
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
    public Property<AbstractRailBlock.Shape> getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                switch ((AbstractRailBlock.Shape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                }
            case COUNTERCLOCKWISE_90:
                switch ((AbstractRailBlock.Shape)blockState.get(SHAPE)) {
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                }
            case CLOCKWISE_90:
                switch ((AbstractRailBlock.Shape)blockState.get(SHAPE)) {
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        AbstractRailBlock.Shape shape = blockState.get(SHAPE);
        switch (blockMirror) {
            case LEFT_RIGHT:
                switch (shape) {
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    default:
                        return super.mirror(blockState, blockMirror);
                }
            case FRONT_BACK:
                switch (shape) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                    case ASCENDING_SOUTH:
                    default:
                        break;
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                }
        }

        return super.mirror(blockState, blockMirror);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE, POWERED);
    }
}

