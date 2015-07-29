package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RailBlock extends AbstractRailBlock {
    public static final EnumProperty<AbstractRailBlock.Shape> SHAPE = EnumProperty.of("shape", AbstractRailBlock.Shape.class);

    protected RailBlock() {
        super(false);
        this.setDefaultState(this.stateDefinition.any().set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH));
    }

    @Override
    protected void updateState(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (block.isSignalSource() && new AbstractRailBlock.RailNode(world, blockPos, blockState).countConnections() == 3) {
            this.updateShape(world, blockPos, blockState, false);
        }
    }

    @Override
    public Property<AbstractRailBlock.Shape> getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(SHAPE, AbstractRailBlock.Shape.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(SHAPE).getId();
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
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
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);
                }
            case CLOCKWISE_90:
                switch ((AbstractRailBlock.Shape)blockState.get(SHAPE)) {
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
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        AbstractRailBlock.Shape shape = blockState.get(SHAPE);
        switch (mirror) {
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
                        return super.mirror(blockState, mirror);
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

        return super.mirror(blockState, mirror);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE);
    }
}

