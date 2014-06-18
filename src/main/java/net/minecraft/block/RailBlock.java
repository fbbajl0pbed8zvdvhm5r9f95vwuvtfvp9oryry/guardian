package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RailBlock extends AbstractRailBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "flat_ns", "flat_ew", "raised_e", "raised_w", "raised_n", "raised_s", "corner_se", "corner_sw", "corner_nw", "corner_ne"
    );
    protected static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class);

    protected RailBlock() {
        super(false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(SHAPE, AbstractRailBlock__Shape.byId(var3));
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

