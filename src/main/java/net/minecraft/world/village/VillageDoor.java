package net.minecraft.world.village;

import net.minecraft.util.math.BlockPos;

public class VillageDoor {
    public final BlockPos pos;
    public final int indoorsOffsetX;
    public final int indoorsOffsetZ;
    public int lastUpdateTick;
    public boolean isOutsideVillage;
    private int restrictedTicks;

    public VillageDoor(BlockPos var1, int var2, int var3, int var4) {
        this.pos = var1;
        this.indoorsOffsetX = var2;
        this.indoorsOffsetZ = var3;
        this.lastUpdateTick = var4;
    }

    public int squaredDistanceTo(int var1, int var2, int var3) {
        return (int)this.pos.squaredDistanceTo(var1, var2, var3);
    }

    public int squaredDistanceTo(BlockPos var1) {
        return (int)this.pos.squaredDistanceTo(var1);
    }

    public int squaredDistanceToIndoors(BlockPos var1) {
        return this.squaredDistanceToIndoors(var1.getX(), var1.getY(), var1.getZ());
    }

    public int squaredDistanceToIndoors(int var1, int var2, int var3) {
        int var4 = var1 - this.pos.getX() - this.indoorsOffsetX;
        int var5 = var2 - this.pos.getY();
        int var6 = var3 - this.pos.getZ() - this.indoorsOffsetZ;
        return var4 * var4 + var5 * var5 + var6 * var6;
    }

    public int getIndoorsX() {
        return this.pos.getX() + this.indoorsOffsetX;
    }

    public int getIndoorsY() {
        return this.pos.getY();
    }

    public int getIndoorsZ() {
        return this.pos.getZ() + this.indoorsOffsetZ;
    }

    public boolean isIndoors(BlockPos var1) {
        int var2 = var1.getX() - this.pos.getX();
        int var3 = var1.getZ() - this.pos.getY();
        return var2 * this.indoorsOffsetX + var3 * this.indoorsOffsetZ >= 0;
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
}

