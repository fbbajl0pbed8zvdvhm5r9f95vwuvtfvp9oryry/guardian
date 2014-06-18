package net.minecraft.util.math;

import com.google.common.base.Objects;

public class Vec3i implements Comparable {
    public static final Vec3i ZERO = new Vec3i(0, 0, 0);
    protected final int x;
    protected final int y;
    protected final int z;

    public Vec3i(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    public Vec3i(double var1, double var3, double var5) {
        this(MathHelper.floor(var1), MathHelper.floor(var3), MathHelper.floor(var5));
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            Vec3i var2 = (Vec3i)var1;
            if (this.x != var2.x) {
                return false;
            } else {
                return this.y != var2.y ? false : this.z == var2.z;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return (this.y + this.z * 31) * 31 + this.x;
    }

    public int compareTo(Vec3i var1) {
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

    public Vec3i cross(Vec3i var1) {
        return new Vec3i(
            this.getY() * var1.getZ() - this.getZ() * var1.getY(),
            this.getZ() * var1.getX() - this.getX() * var1.getZ(),
            this.getX() * var1.getY() - this.getY() * var1.getX()
        );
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

    public double squaredDistanceTo(Vec3i var1) {
        return this.squaredDistanceTo(var1.x, var1.y, var1.z);
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("x", this.x).add("y", this.y).add("z", this.z).toString();
    }
}

