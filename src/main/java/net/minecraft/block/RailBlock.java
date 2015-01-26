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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE);
    }
}

