package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PoweredRailBlock extends AbstractRailBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "flat_ns",
        "flat_ew",
        "raised_e",
        "raised_w",
        "raised_n",
        "raised_s",
        "active_flat_ns",
        "active_flat_ew",
        "active_raised_e",
        "active_raised_w",
        "active_raised_n",
        "active_raised_s"
    );
    protected static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class, new PoweredRailBlock__17890923());
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    protected PoweredRailBlock() {
        super(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    protected boolean isPoweredByConnectedRails(World var1, BlockPos var2, BlockState var3, boolean var4, int var5) {
        if (var5 >= 8) {
            return false;
        }

        int var6 = var2.getX();
        int var7 = var2.getY();
        int var8 = var2.getZ();
        boolean var9 = true;
        AbstractRailBlock__Shape var10 = (AbstractRailBlock__Shape)var3.get(SHAPE);
        switch (var10) {
            case NORTH_SOUTH:
                if (var4) {
                    var8++;
                } else {
                    var8--;
                }
                break;
            case EAST_WEST:
                if (var4) {
                    var6--;
                } else {
                    var6++;
                }
                break;
            case ASCENDING_EAST:
                if (var4) {
                    var6--;
                } else {
                    var6++;
                    var7++;
                    var9 = false;
                }

                var10 = AbstractRailBlock__Shape.EAST_WEST;
                break;
            case ASCENDING_WEST:
                if (var4) {
                    var6--;
                    var7++;
                    var9 = false;
                } else {
                    var6++;
                }

                var10 = AbstractRailBlock__Shape.EAST_WEST;
                break;
            case ASCENDING_NORTH:
                if (var4) {
                    var8++;
                } else {
                    var8--;
                    var7++;
                    var9 = false;
                }

                var10 = AbstractRailBlock__Shape.NORTH_SOUTH;
                break;
            case ASCENDING_SOUTH:
                if (var4) {
                    var8++;
                    var7++;
                    var9 = false;
                } else {
                    var8--;
                }

                var10 = AbstractRailBlock__Shape.NORTH_SOUTH;
        }

        return this.isPoweredByRail(var1, new BlockPos(var6, var7, var8), var4, var5, var10)
            ? true
            : var9 && this.isPoweredByRail(var1, new BlockPos(var6, var7 - 1, var8), var4, var5, var10);
    }

    protected boolean isPoweredByRail(World var1, BlockPos var2, boolean var3, int var4, AbstractRailBlock__Shape var5) {
        BlockState var6 = var1.getBlockState(var2);
        if (var6.getBlock() == this) {
            AbstractRailBlock__Shape var7 = (AbstractRailBlock__Shape)var6.get(SHAPE);
            if (var5 == AbstractRailBlock__Shape.EAST_WEST
                && (
                    var7 == AbstractRailBlock__Shape.NORTH_SOUTH
                        || var7 == AbstractRailBlock__Shape.ASCENDING_NORTH
                        || var7 == AbstractRailBlock__Shape.ASCENDING_SOUTH
                )) {
                return false;
            }

            if (var5 == AbstractRailBlock__Shape.NORTH_SOUTH
                && (
                    var7 == AbstractRailBlock__Shape.EAST_WEST
                        || var7 == AbstractRailBlock__Shape.ASCENDING_EAST
                        || var7 == AbstractRailBlock__Shape.ASCENDING_WEST
                )) {
                return false;
            }

            if ((Boolean)var6.get(POWERED)) {
                if (var1.hasNeighborSignal(var2)) {
                    return true;
                }

                return this.isPoweredByConnectedRails(var1, var2, var6, var3, var4 + 1);
            }
        }

        return false;
    }

    @Override
    protected void updateState(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = (Boolean)var3.get(POWERED);
        boolean var6 = var1.hasNeighborSignal(var2)
            || this.isPoweredByConnectedRails(var1, var2, var3, true, 0)
            || this.isPoweredByConnectedRails(var1, var2, var3, false, 0);
        if (var6 != var5) {
            var1.setBlockState(var2, var3.set(POWERED, var6), 3);
            var1.updateNeighbors(var2.down(), this);
            if (((AbstractRailBlock__Shape)var3.get(SHAPE)).isAscending()) {
                var1.updateNeighbors(var2.up(), this);
            }
        }
    }

    @Override
    public Property getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(SHAPE, AbstractRailBlock__Shape.byId(var3 & 7)).set(POWERED, (var3 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((AbstractRailBlock__Shape)var1.get(SHAPE)).getId();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE, POWERED);
    }
}

