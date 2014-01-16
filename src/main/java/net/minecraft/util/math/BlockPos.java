package net.minecraft.util.math;

import net.minecraft.entity.Entity;

public class BlockPos implements Comparable {
    public static final BlockPos ORIGIN = new BlockPos(0, 0, 0);
    private final int x;
    private final int y;
    private final int z;

    public BlockPos(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    public BlockPos(double var1, double var3, double var5) {
        this(MathHelper.floor(var1), MathHelper.floor(var3), MathHelper.floor(var5));
    }

    public BlockPos(Entity var1) {
        this(var1.x, var1.y, var1.z);
    }

    public BlockPos(Vec3d var1) {
        this(var1.x, var1.y, var1.z);
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof BlockPos)) {
            return false;
        }

        BlockPos var2 = (BlockPos)var1;
        return this.x == var2.x && this.y == var2.y && this.z == var2.z;
    }

    @Override
    public int hashCode() {
        return (this.y + this.z * 31) * 31 + this.x;
    }

    public int compareTo(BlockPos var1) {
        if (this.y == var1.y) {
            return this.z == var1.z ? this.x - var1.x : this.z - var1.z;
        } else {
            return this.y - var1.y;
        }
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public BlockPos add(double var1, double var3, double var5) {
        return new BlockPos(this.x + var1, this.y + var3, this.z + var5);
    }

    public BlockPos add(int var1, int var2, int var3) {
        return new BlockPos(this.x + var1, this.y + var2, this.z + var3);
    }

    public BlockPos add(BlockPos var1) {
        return new BlockPos(this.x + var1.x, this.y + var1.y, this.z + var1.z);
    }

    public BlockPos scale(int var1) {
        return new BlockPos(this.x * var1, this.y * var1, this.z * var1);
    }

    public BlockPos up() {
        return this.up(1);
    }

    public BlockPos up(int var1) {
        return this.offset(Direction.UP, var1);
    }

    public BlockPos down() {
        return this.down(1);
    }

    public BlockPos down(int var1) {
        return this.offset(Direction.DOWN, var1);
    }

    public BlockPos north() {
        return this.north(1);
    }

    public BlockPos north(int var1) {
        return this.offset(Direction.NORTH, var1);
    }

    public BlockPos south() {
        return this.south(1);
    }

    public BlockPos south(int var1) {
        return this.offset(Direction.SOUTH, var1);
    }

    public BlockPos west() {
        return this.west(1);
    }

    public BlockPos west(int var1) {
        return this.offset(Direction.WEST, var1);
    }

    public BlockPos east() {
        return this.east(1);
    }

    public BlockPos east(int var1) {
        return this.offset(Direction.EAST, var1);
    }

    public BlockPos offset(Direction var1) {
        return this.offset(var1, 1);
    }

    public BlockPos offset(Direction var1, int var2) {
        return new BlockPos(this.x + var1.getOffsetX() * var2, this.y + var1.getOffsetY() * var2, this.z + var1.getOffsetZ() * var2);
    }

    public double squaredDistanceTo(double var1, double var3, double var5) {
        double var7 = this.x - var1;
        double var9 = this.y - var3;
        double var11 = this.z - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double squaredDistanceToCenter(double var1, double var3, double var5) {
        double var7 = this.x + 0.5 - var1;
        double var9 = this.y + 0.5 - var3;
        double var11 = this.z + 0.5 - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double squaredDistanceTo(BlockPos var1) {
        return this.squaredDistanceTo(var1.x, var1.y, var1.z);
    }

    @Override
    public String toString() {
        return "Pos{x=" + this.x + ", y=" + this.y + ", z=" + this.z + '}';
    }
}

