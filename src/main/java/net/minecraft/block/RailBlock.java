package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RailBlock extends AbstractRailBlock {
    public static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class);

    protected RailBlock() {
        super(false);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(SHAPE, AbstractRailBlock__Shape.NORTH_SOUTH);
    }

    @Override
    protected void updateState(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var4.isSignalSource() && new AbstractRailBlock__RailNode(this, var1, var2, var3).countConnections() == 3) {
            this.updateShape(var1, var2, var3, false);
        }
    }

    @Override
    public Property getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(SHAPE, AbstractRailBlock__Shape.byId(var1));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((AbstractRailBlock__Shape)var1.get(SHAPE)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE);
    }
}

