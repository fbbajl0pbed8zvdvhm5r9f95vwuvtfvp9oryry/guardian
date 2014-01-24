package net.minecraft.world.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class VillageDoor {
    private final BlockPos pos;
    private final BlockPos indoorsPos;
    private final Direction facing;
    private int lastUpdateTick;
    private boolean isOutsideVillage;
    private int restrictedTicks;

    public VillageDoor(BlockPos var1, int var2, int var3, int var4) {
        this(var1, getFacing(var2, var3), var4);
    }

    private static Direction getFacing(int var0, int var1) {
        if (var0 < 0) {
            return Direction.WEST;
        } else if (var0 > 0) {
            return Direction.EAST;
        } else {
            return var1 < 0 ? Direction.NORTH : Direction.SOUTH;
        }
    }

    public VillageDoor(BlockPos var1, Direction var2, int var3) {
        this.pos = var1;
        this.facing = var2;
        this.indoorsPos = var1.offset(var2, 2);
        this.lastUpdateTick = var3;
    }

    public int squaredDistanceTo(int var1, int var2, int var3) {
        return (int)this.pos.squaredDistanceTo(var1, var2, var3);
    }

    public int squaredDistanceTo(BlockPos var1) {
        return (int)var1.squaredDistanceTo(this.getPos());
    }

    public int squaredDistanceToIndoors(BlockPos var1) {
        return (int)this.indoorsPos.squaredDistanceTo(var1);
    }

    public boolean isIndoors(BlockPos var1) {
        int var2 = var1.getX() - this.pos.getX();
        int var3 = var1.getZ() - this.pos.getY();
        return var2 * this.facing.getOffsetX() + var3 * this.facing.getOffsetZ() >= 0;
    }

    public void resetRestrictedTicks() {
        this.restrictedTicks = 0;
    }

    public void restrictOpening() {
        this.restrictedTicks++;
    }

    public int getRestrictedTicks() {
        return this.restrictedTicks;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public BlockPos getIndoorsPos() {
        return this.indoorsPos;
    }

    public int getIndoorsOffsetX() {
        return this.facing.getOffsetX() * 2;
    }

    public int getIndoorsOffsetZ() {
        return this.facing.getOffsetZ() * 2;
    }

    public int getLastUpdateTick() {
        return this.lastUpdateTick;
    }

    public void setLastUpdateTick(int var1) {
        this.lastUpdateTick = var1;
    }

    public boolean isOutsideVillage() {
        return this.isOutsideVillage;
    }

    public void setOutSideVillage(boolean var1) {
        this.isOutsideVillage = var1;
    }
}

