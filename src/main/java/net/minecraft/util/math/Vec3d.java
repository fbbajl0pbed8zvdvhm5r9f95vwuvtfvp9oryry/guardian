package net.minecraft.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Vec3d {
    public final double x;
    public final double y;
    public final double z;

    public Vec3d(double var1, double var3, double var5) {
        if (var1 == -0.0) {
            var1 = 0.0;
        }

        if (var3 == -0.0) {
            var3 = 0.0;
        }

        if (var5 == -0.0) {
            var5 = 0.0;
        }

        this.x = var1;
        this.y = var3;
        this.z = var5;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d subtractFrom(Vec3d var1) {
        return new Vec3d(var1.x - this.x, var1.y - this.y, var1.z - this.z);
    }

    public Vec3d normalize() {
        double var1 = MathHelper.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
        return var1 < 1.0E-4 ? new Vec3d(0.0, 0.0, 0.0) : new Vec3d(this.x / var1, this.y / var1, this.z / var1);
    }

    public double dot(Vec3d var1) {
        return this.x * var1.x + this.y * var1.y + this.z * var1.z;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d cross(Vec3d var1) {
        return new Vec3d(this.y * var1.z - this.z * var1.y, this.z * var1.x - this.x * var1.z, this.x * var1.y - this.y * var1.x);
    }

    public Vec3d subtract(Vec3d var1) {
        return this.subtract(var1.x, var1.y, var1.z);
    }

    public Vec3d subtract(double var1, double var3, double var5) {
        return this.add(-var1, -var3, -var5);
    }

    public Vec3d add(Vec3d var1) {
        return this.add(var1.x, var1.y, var1.z);
    }

    public Vec3d add(double var1, double var3, double var5) {
        return new Vec3d(this.x + var1, this.y + var3, this.z + var5);
    }

    public double distanceTo(Vec3d var1) {
        double var2 = var1.x - this.x;
        double var4 = var1.y - this.y;
        double var6 = var1.z - this.z;
        return MathHelper.sqrt(var2 * var2 + var4 * var4 + var6 * var6);
    }

    public double squaredDistanceTo(Vec3d var1) {
        double var2 = var1.x - this.x;
        double var4 = var1.y - this.y;
        double var6 = var1.z - this.z;
        return var2 * var2 + var4 * var4 + var6 * var6;
    }

    public double squaredDistanceTo(double var1, double var3, double var5) {
        double var7 = var1 - this.x;
        double var9 = var3 - this.y;
        double var11 = var5 - this.z;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double length() {
        return MathHelper.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
    }

    public Vec3d intermediateWithX(Vec3d var1, double var2) {
        double var4 = var1.x - this.x;
        double var6 = var1.y - this.y;
        double var8 = var1.z - this.z;
        if (var4 * var4 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.x) / var4;
        return !(var10 < 0.0) && !(var10 > 1.0) ? new Vec3d(this.x + var4 * var10, this.y + var6 * var10, this.z + var8 * var10) : null;
    }

    public Vec3d intermediateWithY(Vec3d var1, double var2) {
        double var4 = var1.x - this.x;
        double var6 = var1.y - this.y;
        double var8 = var1.z - this.z;
        if (var6 * var6 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.y) / var6;
        return !(var10 < 0.0) && !(var10 > 1.0) ? new Vec3d(this.x + var4 * var10, this.y + var6 * var10, this.z + var8 * var10) : null;
    }

    public Vec3d intermediateWithZ(Vec3d var1, double var2) {
        double var4 = var1.x - this.x;
        double var6 = var1.y - this.y;
        double var8 = var1.z - this.z;
        if (var8 * var8 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.z) / var8;
        return !(var10 < 0.0) && !(var10 > 1.0) ? new Vec3d(this.x + var4 * var10, this.y + var6 * var10, this.z + var8 * var10) : null;
    }

    @Override
    public String toString() {
        return "(" + this.x + ", " + this.y + ", " + this.z + ")";
    }

    public Vec3d rotateX(float var1) {
        float var2 = MathHelper.cos(var1);
        float var3 = MathHelper.sin(var1);
        double var4 = this.x;
        double var6 = this.y * var2 + this.z * var3;
        double var8 = this.z * var2 - this.y * var3;
        return new Vec3d(var4, var6, var8);
    }

    public Vec3d rotateY(float var1) {
        float var2 = MathHelper.cos(var1);
        float var3 = MathHelper.sin(var1);
        double var4 = this.x * var2 + this.z * var3;
        double var6 = this.y;
        double var8 = this.z * var2 - this.x * var3;
        return new Vec3d(var4, var6, var8);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d rotateZ(float var1) {
        float var2 = MathHelper.cos(var1);
        float var3 = MathHelper.sin(var1);
        double var4 = this.x * var2 + this.y * var3;
        double var6 = this.y * var2 - this.x * var3;
        double var8 = this.z;
        return new Vec3d(var4, var6, var8);
    }
}

