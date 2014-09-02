package net.minecraft.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class VillageDoor {
    private final BlockPos pos1;
    private final BlockPos pos2;
    private final Direction facing;
    private int field_3666;
    private boolean field_3667;
    private int field_3668;

    public VillageDoor(BlockPos var1, int var2, int var3, int var4) {
        this(var1, method_11042(var2, var3), var4);
    }

    private static Direction method_11042(int var0, int var1) {
        if (var0 < 0) {
            return Direction.WEST;
        } else if (var0 > 0) {
            return Direction.EAST;
        } else {
            return var1 < 0 ? Direction.NORTH : Direction.SOUTH;
        }
    }

    public VillageDoor(BlockPos var1, Direction var2, int var3) {
        this.pos1 = var1;
        this.facing = var2;
        this.pos2 = var1.offset(var2, 2);
        this.field_3666 = var3;
    }

    public int method_2806(int var1, int var2, int var3) {
        return (int)this.pos1.squaredDistanceTo(var1, var2, var3);
    }

    public int method_11043(BlockPos var1) {
        return (int)var1.getSquaredDistance(this.getPos1());
    }

    public int method_11045(BlockPos var1) {
        return (int)this.pos2.getSquaredDistance(var1);
    }

    public boolean method_11046(BlockPos var1) {
        int var2 = var1.getX() - this.pos1.getX();
        int var3 = var1.getZ() - this.pos1.getY();
        return var2 * this.facing.getOffsetX() + var3 * this.facing.getOffsetZ() >= 0;
    }

    public void method_2809() {
        this.field_3668 = 0;
    }

    public void method_2810() {
        this.field_3668++;
    }

    public int method_2811() {
        return this.field_3668;
    }

    public BlockPos getPos1() {
        return this.pos1;
    }

    public BlockPos getPos2() {
        return this.pos2;
    }

    public int getOffsetX2() {
        return this.facing.getOffsetX() * 2;
    }

    public int getOffsetZ2() {
        return this.facing.getOffsetZ() * 2;
    }

    public int method_2805() {
        return this.field_3666;
    }

    public void method_11041(int var1) {
        this.field_3666 = var1;
    }

    public boolean method_11051() {
        return this.field_3667;
    }

    public void method_11044(boolean var1) {
        this.field_3667 = var1;
    }
}

