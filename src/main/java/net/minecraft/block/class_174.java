package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.class_2560;
import net.minecraft.block.enums.RailShape;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_174 {
    private final World field_306;
    private final BlockPos field_9252;
    private final AbstractRailBlock field_9253;
    private BlockState field_9254;
    private final boolean field_310;
    private final List field_311;

    public class_174(AbstractRailBlock var1, World var2, BlockPos var3, BlockState var4) {
        this.field_5517 = var1;
        this.field_311 = Lists.newArrayList();
        this.field_306 = var2;
        this.field_9252 = var3;
        this.field_9254 = var4;
        this.field_9253 = (AbstractRailBlock)var4.getBlock();
        RailShape var5 = (RailShape)var4.get(var1.getShapeProperty());
        this.field_310 = this.field_9253.forbidCurves;
        this.method_8618(var5);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    private void method_8618(RailShape var1) {
        this.field_311.clear();
        switch (var1) {
            case NORTH_SOUTH:
                this.field_311.add(this.field_9252.north());
                this.field_311.add(this.field_9252.south());
                break;
            case EAST_WEST:
                this.field_311.add(this.field_9252.west());
                this.field_311.add(this.field_9252.east());
                break;
            case ASCENDING_EAST:
                this.field_311.add(this.field_9252.west());
                this.field_311.add(this.field_9252.east().up());
                break;
            case ASCENDING_WEST:
                this.field_311.add(this.field_9252.west().up());
                this.field_311.add(this.field_9252.east());
                break;
            case ASCENDING_NORTH:
                this.field_311.add(this.field_9252.north().up());
                this.field_311.add(this.field_9252.south());
                break;
            case ASCENDING_SOUTH:
                this.field_311.add(this.field_9252.north());
                this.field_311.add(this.field_9252.south().up());
                break;
            case SOUTH_EAST:
                this.field_311.add(this.field_9252.east());
                this.field_311.add(this.field_9252.south());
                break;
            case SOUTH_WEST:
                this.field_311.add(this.field_9252.west());
                this.field_311.add(this.field_9252.south());
                break;
            case NORTH_WEST:
                this.field_311.add(this.field_9252.west());
                this.field_311.add(this.field_9252.north());
                break;
            case NORTH_EAST:
                this.field_311.add(this.field_9252.east());
                this.field_311.add(this.field_9252.north());
        }
    }

    private void method_357() {
        for (int var1 = 0; var1 < this.field_311.size(); var1++) {
            class_174 var2 = this.method_361((BlockPos)this.field_311.get(var1));
            if (var2 != null && var2.method_8617(this)) {
                this.field_311.set(var1, var2.field_9252);
            } else {
                this.field_311.remove(var1--);
            }
        }
    }

    private boolean method_8619(BlockPos var1) {
        return AbstractRailBlock.isRail(this.field_306, var1)
            || AbstractRailBlock.isRail(this.field_306, var1.up())
            || AbstractRailBlock.isRail(this.field_306, var1.down());
    }

    private class_174 method_361(BlockPos var1) {
        BlockPos var2 = var1;
        BlockState var3 = this.field_306.getBlockState(var2);
        if (AbstractRailBlock.isRail(var3)) {
            return new class_174(this.field_5517, this.field_306, var2, var3);
        }

        var2 = var1.up();
        var3 = this.field_306.getBlockState(var2);
        if (AbstractRailBlock.isRail(var3)) {
            return new class_174(this.field_5517, this.field_306, var2, var3);
        }

        var2 = var1.down();
        var3 = this.field_306.getBlockState(var2);
        return AbstractRailBlock.isRail(var3) ? new class_174(this.field_5517, this.field_306, var2, var3) : null;
    }

    private boolean method_8617(class_174 var1) {
        return this.method_8623(var1.field_9252);
    }

    private boolean method_8623(BlockPos var1) {
        for (int var2 = 0; var2 < this.field_311.size(); var2++) {
            BlockPos var3 = (BlockPos)this.field_311.get(var2);
            if (var3.getX() == var1.getX() && var3.getZ() == var1.getZ()) {
                return true;
            }
        }

        return false;
    }

    protected int method_363() {
        int var1 = 0;

        for (Direction var3 : class_2560.HORIZONTAL) {
            if (this.method_8619(this.field_9252.offset(var3))) {
                var1++;
            }
        }

        return var1;
    }

    private boolean method_367(class_174 var1) {
        return this.method_8617(var1) || this.field_311.size() != 2;
    }

    private void method_8622(class_174 var1) {
        this.field_311.add(var1.field_9252);
        BlockPos var2 = this.field_9252.north();
        BlockPos var3 = this.field_9252.south();
        BlockPos var4 = this.field_9252.west();
        BlockPos var5 = this.field_9252.east();
        boolean var6 = this.method_8623(var2);
        boolean var7 = this.method_8623(var3);
        boolean var8 = this.method_8623(var4);
        boolean var9 = this.method_8623(var5);
        RailShape var10 = null;
        if (var6 || var7) {
            var10 = RailShape.NORTH_SOUTH;
        }

        if (var8 || var9) {
            var10 = RailShape.EAST_WEST;
        }

        if (!this.field_310) {
            if (var7 && var9 && !var6 && !var8) {
                var10 = RailShape.SOUTH_EAST;
            }

            if (var7 && var8 && !var6 && !var9) {
                var10 = RailShape.SOUTH_WEST;
            }

            if (var6 && var8 && !var7 && !var9) {
                var10 = RailShape.NORTH_WEST;
            }

            if (var6 && var9 && !var7 && !var8) {
                var10 = RailShape.NORTH_EAST;
            }
        }

        if (var10 == RailShape.NORTH_SOUTH) {
            if (AbstractRailBlock.isRail(this.field_306, var2.up())) {
                var10 = RailShape.ASCENDING_NORTH;
            }

            if (AbstractRailBlock.isRail(this.field_306, var3.up())) {
                var10 = RailShape.ASCENDING_SOUTH;
            }
        }

        if (var10 == RailShape.EAST_WEST) {
            if (AbstractRailBlock.isRail(this.field_306, var5.up())) {
                var10 = RailShape.ASCENDING_EAST;
            }

            if (AbstractRailBlock.isRail(this.field_306, var4.up())) {
                var10 = RailShape.ASCENDING_WEST;
            }
        }

        if (var10 == null) {
            var10 = RailShape.NORTH_SOUTH;
        }

        this.field_9254 = this.field_9254.with(this.field_9253.getShapeProperty(), var10);
        this.field_306.setBlockState(this.field_9252, this.field_9254, 3);
    }

    private boolean method_8624(BlockPos var1) {
        class_174 var2 = this.method_361(var1);
        if (var2 == null) {
            return false;
        }

        var2.method_357();
        return var2.method_367(this);
    }

    public class_174 method_8620(boolean var1, boolean var2) {
        BlockPos var3 = this.field_9252.north();
        BlockPos var4 = this.field_9252.south();
        BlockPos var5 = this.field_9252.west();
        BlockPos var6 = this.field_9252.east();
        boolean var7 = this.method_8624(var3);
        boolean var8 = this.method_8624(var4);
        boolean var9 = this.method_8624(var5);
        boolean var10 = this.method_8624(var6);
        RailShape var11 = null;
        if ((var7 || var8) && !var9 && !var10) {
            var11 = RailShape.NORTH_SOUTH;
        }

        if ((var9 || var10) && !var7 && !var8) {
            var11 = RailShape.EAST_WEST;
        }

        if (!this.field_310) {
            if (var8 && var10 && !var7 && !var9) {
                var11 = RailShape.SOUTH_EAST;
            }

            if (var8 && var9 && !var7 && !var10) {
                var11 = RailShape.SOUTH_WEST;
            }

            if (var7 && var9 && !var8 && !var10) {
                var11 = RailShape.NORTH_WEST;
            }

            if (var7 && var10 && !var8 && !var9) {
                var11 = RailShape.NORTH_EAST;
            }
        }

        if (var11 == null) {
            if (var7 || var8) {
                var11 = RailShape.NORTH_SOUTH;
            }

            if (var9 || var10) {
                var11 = RailShape.EAST_WEST;
            }

            if (!this.field_310) {
                if (var1) {
                    if (var8 && var10) {
                        var11 = RailShape.SOUTH_EAST;
                    }

                    if (var9 && var8) {
                        var11 = RailShape.SOUTH_WEST;
                    }

                    if (var10 && var7) {
                        var11 = RailShape.NORTH_EAST;
                    }

                    if (var7 && var9) {
                        var11 = RailShape.NORTH_WEST;
                    }
                } else {
                    if (var7 && var9) {
                        var11 = RailShape.NORTH_WEST;
                    }

                    if (var10 && var7) {
                        var11 = RailShape.NORTH_EAST;
                    }

                    if (var9 && var8) {
                        var11 = RailShape.SOUTH_WEST;
                    }

                    if (var8 && var10) {
                        var11 = RailShape.SOUTH_EAST;
                    }
                }
            }
        }

        if (var11 == RailShape.NORTH_SOUTH) {
            if (AbstractRailBlock.isRail(this.field_306, var3.up())) {
                var11 = RailShape.ASCENDING_NORTH;
            }

            if (AbstractRailBlock.isRail(this.field_306, var4.up())) {
                var11 = RailShape.ASCENDING_SOUTH;
            }
        }

        if (var11 == RailShape.EAST_WEST) {
            if (AbstractRailBlock.isRail(this.field_306, var6.up())) {
                var11 = RailShape.ASCENDING_EAST;
            }

            if (AbstractRailBlock.isRail(this.field_306, var5.up())) {
                var11 = RailShape.ASCENDING_WEST;
            }
        }

        if (var11 == null) {
            var11 = RailShape.NORTH_SOUTH;
        }

        this.method_8618(var11);
        this.field_9254 = this.field_9254.with(this.field_9253.getShapeProperty(), var11);
        if (var2 || this.field_306.getBlockState(this.field_9252) != this.field_9254) {
            this.field_306.setBlockState(this.field_9252, this.field_9254, 3);

            for (int var12 = 0; var12 < this.field_311.size(); var12++) {
                class_174 var13 = this.method_361((BlockPos)this.field_311.get(var12));
                if (var13 != null) {
                    var13.method_357();
                    if (var13.method_367(this)) {
                        var13.method_8622(this);
                    }
                }
            }
        }

        return this;
    }

    public BlockState method_8621() {
        return this.field_9254;
    }
}

