package net.minecraft.util.math;

public class Vec3i implements Comparable {
    public int x;
    public int y;
    public int z;

    public Vec3i() {
    }

    public Vec3i(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    public Vec3i(Vec3i var1) {
        this.x = var1.x;
        this.y = var1.y;
        this.z = var1.z;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof Vec3i)) {
            return false;
        }

        Vec3i var2 = (Vec3i)var1;
        return this.x == var2.x && this.y == var2.y && this.z == var2.z;
    }

    @Override
    public int hashCode() {
        return this.x + this.z << 8 + this.y << 16;
    }

    public int compareTo(Vec3i var1) {
        if (this.y == var1.y) {
            return this.z == var1.z ? this.x - var1.x : this.z - var1.z;
        } else {
            return this.y - var1.y;
        }
    }

    public void setPosition(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    public float squaredDistanceTo(int var1, int var2, int var3) {
        float var4 = this.x - var1;
        float var5 = this.y - var2;
        float var6 = this.z - var3;
        return var4 * var4 + var5 * var5 + var6 * var6;
    }

    public float squaredDistanceTo(Vec3i var1) {
        return this.squaredDistanceTo(var1.x, var1.y, var1.z);
    }

    @Override
    public String toString() {
        return "Pos{x=" + this.x + ", y=" + this.y + ", z=" + this.z + '}';
    }
}

