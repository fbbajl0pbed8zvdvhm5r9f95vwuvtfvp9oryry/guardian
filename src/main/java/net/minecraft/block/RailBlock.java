package net.minecraft.block;

import net.minecraft.block.enums.RailShape;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RailBlock extends AbstractRailBlock {
    public static final EnumProperty SHAPE = EnumProperty.of("shape", RailShape.class);

    protected RailBlock() {
        super(false);
        this.setDefaultState(this.stateManager.getDefaultState().with(SHAPE, RailShape.NORTH_SOUTH));
    }

    @Override
    protected void updateBlockState(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var4.emitsRedstonePower() && new class_174(this, var1, var2, var3).method_363() == 3) {
            this.updateBlockState(var1, var2, var3, false);
        }
    }

    @Override
    public Property getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(SHAPE, RailShape.method_8626(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((RailShape)var1.get(SHAPE)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, SHAPE);
    }
}

