package net.minecraft.block;

import net.minecraft.class_4652;
import net.minecraft.block.enums.RailShape;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PoweredRailBlock extends AbstractRailBlock {
    public static final EnumProperty SHAPE = EnumProperty.of("shape", RailShape.class, new class_4652());
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    protected PoweredRailBlock() {
        super(true);
        this.setDefaultState(this.stateManager.getDefaultState().with(SHAPE, RailShape.NORTH_SOUTH).with(POWERED, false));
    }

    protected boolean isPoweredByOtherRails(World var1, BlockPos var2, BlockState var3, boolean var4, int var5) {
        if (var5 >= 8) {
            return false;
        }

        int var6 = var2.getX();
        int var7 = var2.getY();
        int var8 = var2.getZ();
        boolean var9 = true;
        RailShape var10 = (RailShape)var3.get(SHAPE);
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

                var10 = RailShape.EAST_WEST;
                break;
            case ASCENDING_WEST:
                if (var4) {
                    var6--;
                    var7++;
                    var9 = false;
                } else {
                    var6++;
                }

                var10 = RailShape.EAST_WEST;
                break;
            case ASCENDING_NORTH:
                if (var4) {
                    var8++;
                } else {
                    var8--;
                    var7++;
                    var9 = false;
                }

                var10 = RailShape.NORTH_SOUTH;
                break;
            case ASCENDING_SOUTH:
                if (var4) {
                    var8++;
                    var7++;
                    var9 = false;
                } else {
                    var8--;
                }

                var10 = RailShape.NORTH_SOUTH;
        }

        return this.method_8855(var1, new BlockPos(var6, var7, var8), var4, var5, var10)
            ? true
            : var9 && this.method_8855(var1, new BlockPos(var6, var7 - 1, var8), var4, var5, var10);
    }

    protected boolean method_8855(World var1, BlockPos var2, boolean var3, int var4, RailShape var5) {
        BlockState var6 = var1.getBlockState(var2);
        if (var6.getBlock() != this) {
            return false;
        }

        RailShape var7 = (RailShape)var6.get(SHAPE);
        if (var5 != RailShape.EAST_WEST || var7 != RailShape.NORTH_SOUTH && var7 != RailShape.ASCENDING_NORTH && var7 != RailShape.ASCENDING_SOUTH) {
            if (var5 != RailShape.NORTH_SOUTH || var7 != RailShape.EAST_WEST && var7 != RailShape.ASCENDING_EAST && var7 != RailShape.ASCENDING_WEST) {
                if (!(Boolean)var6.get(POWERED)) {
                    return false;
                } else {
                    return var1.isReceivingRedstonePower(var2) ? true : this.isPoweredByOtherRails(var1, var2, var6, var3, var4 + 1);
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    protected void updateBlockState(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = (Boolean)var3.get(POWERED);
        boolean var6 = var1.isReceivingRedstonePower(var2)
            || this.isPoweredByOtherRails(var1, var2, var3, true, 0)
            || this.isPoweredByOtherRails(var1, var2, var3, false, 0);
        if (var6 != var5) {
            var1.setBlockState(var2, var3.with(POWERED, var6), 3);
            var1.updateNeighborsAlways(var2.down(), this);
            if (((RailShape)var3.get(SHAPE)).isAscending()) {
                var1.updateNeighborsAlways(var2.up(), this);
            }
        }
    }

    @Override
    public Property getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(SHAPE, RailShape.method_8626(var1 & 7)).with(POWERED, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((RailShape)var1.get(SHAPE)).getId();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, SHAPE, POWERED);
    }
}

