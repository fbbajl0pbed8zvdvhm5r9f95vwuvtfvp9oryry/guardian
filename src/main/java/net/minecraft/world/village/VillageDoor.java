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

    public VillageDoor(BlockPos blockPos, int i, int j, int k) {
        this(blockPos, getFacing(i, j), k);
    }

    private static Direction getFacing(int i, int j) {
        if (i < 0) {
            return Direction.WEST;
        } else if (i > 0) {
            return Direction.EAST;
        } else {
            return j < 0 ? Direction.NORTH : Direction.SOUTH;
        }
    }

    public VillageDoor(BlockPos blockPos, Direction direction, int i) {
        this.pos = blockPos.immutable();
        this.facing = direction;
        this.indoorsPos = blockPos.offset(direction, 2);
        this.lastUpdateTick = i;
    }

    public int squaredDistanceTo(int i, int j, int k) {
        return (int)this.pos.squaredDistanceTo(i, j, k);
    }

    public int squaredDistanceTo(BlockPos blockPos) {
        return (int)blockPos.squaredDistanceTo(this.getPos());
    }

    public int squaredDistanceToIndoors(BlockPos blockPos) {
        return (int)this.indoorsPos.squaredDistanceTo(blockPos);
    }

    public boolean isIndoors(BlockPos blockPos) {
        int i = blockPos.getX() - this.pos.getX();
        int j = blockPos.getZ() - this.pos.getY();
        return i * this.facing.getOffsetX() + j * this.facing.getOffsetZ() >= 0;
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

    public void setLastUpdateTick(int i) {
        this.lastUpdateTick = i;
    }

    public boolean isOutsideVillage() {
        return this.isOutsideVillage;
    }

    public void setOutSideVillage(boolean bl) {
        this.isOutsideVillage = bl;
    }

    public Direction getFacing() {
        return this.facing;
    }
}

