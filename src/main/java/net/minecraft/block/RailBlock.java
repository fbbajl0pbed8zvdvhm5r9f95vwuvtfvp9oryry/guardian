package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RailBlock extends AbstractRailBlock {
    public static final EnumProperty<RailShape> SHAPE = net.minecraft.state.property.Properties.RAIL_SHAPE;

    protected RailBlock(Block.Properties properties) {
        super(true, properties);
        this.setDefaultState(this.stateDefinition.any().set(SHAPE, RailShape.NORTH_SOUTH));
    }

    @Override
    protected void updateState(BlockState blockState, World world, BlockPos blockPos, Block block) {
        if (new RailNode(world, blockPos, blockState).countConnections() == 3) {
            BlockState blockState2 = new RailNode(world, blockPos, blockState).updateState(world.hasNeighborSignal(blockPos), false).getState();
            if (blockState2 != blockState) {
                world.setBlockState(blockPos, blockState2, 3);
            }
        }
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
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_SOUTH);
                }
            case CLOCKWISE_90:
                switch ((RailShape)blockState.get(SHAPE)) {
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
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_SOUTH);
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
        builder.add(SHAPE);
    }
}

