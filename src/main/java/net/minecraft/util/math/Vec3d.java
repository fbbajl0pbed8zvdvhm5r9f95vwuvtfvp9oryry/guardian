package net.minecraft.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Vec3d {
    private static final ThreadLocal threads = new Vec3dPoolThread();
    public double x;
    public double y;
    public double z;

    public static Vec3d fromXYZ(double var0, double var2, double var4) {
        return new Vec3d(var0, var2, var4);
    }

    public static Vec3dPool getVec3dPool() {
        return (Vec3dPool)threads.get();
    }

    protected Vec3d(double var1, double var3, double var5) {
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

    protected Vec3d set(double var1, double var3, double var5) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d copyOther(Vec3d var1) {
        return getVec3dPool().getOrCreate(var1.x - this.x, var1.y - this.y, var1.z - this.z);
    }

    public Vec3d normalize() {
        double var1 = MathHelper.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
        return var1 < 1.0E-4 ? getVec3dPool().getOrCreate(0.0, 0.0, 0.0) : getVec3dPool().getOrCreate(this.x / var1, this.y / var1, this.z / var1);
    }

    public double dotProduct(Vec3d var1) {
        return this.x * var1.x + this.y * var1.y + this.z * var1.z;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d multiply(Vec3d var1) {
        return getVec3dPool().getOrCreate(this.y * var1.z - this.z * var1.y, this.z * var1.x - this.x * var1.z, this.x * var1.y - this.y * var1.x);
    }

    public Vec3d offset(double var1, double var3, double var5) {
        return getVec3dPool().getOrCreate(this.x + var1, this.y + var3, this.z + var5);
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

    public Vec3d lerpForX(Vec3d var1, double var2) {
        double var4 = var1.x - this.x;
        double var6 = var1.y - this.y;
        double var8 = var1.z - this.z;
        if (var4 * var4 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.x) / var4;
        return !(var10 < 0.0) && !(var10 > 1.0) ? getVec3dPool().getOrCreate(this.x + var4 * var10, this.y + var6 * var10, this.z + var8 * var10) : null;
    }

    public Vec3d lerpForY(Vec3d var1, double var2) {
        double var4 = var1.x - this.x;
        double var6 = var1.y - this.y;
        double var8 = var1.z - this.z;
        if (var6 * var6 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.y) / var6;
        return !(var10 < 0.0) && !(var10 > 1.0) ? getVec3dPool().getOrCreate(this.x + var4 * var10, this.y + var6 * var10, this.z + var8 * var10) : null;
    }

    public Vec3d lerpForZ(Vec3d var1, double var2) {
        double var4 = var1.x - this.x;
        double var6 = var1.y - this.y;
        double var8 = var1.z - this.z;
        if (var8 * var8 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.z) / var8;
        return !(var10 < 0.0) && !(var10 > 1.0) ? getVec3dPool().getOrCreate(this.x + var4 * var10, this.y + var6 * var10, this.z + var8 * var10) : null;
    }

    @Override
    public String toString() {
        return "(" + this.x + ", " + this.y + ", " + this.z + ")";
    }

    public void rotateX(float var1) {
        float var2 = MathHelper.cos(var1);
        float var3 = MathHelper.sin(var1);
        double var4 = this.x;
        double var6 = this.y * var2 + this.z * var3;
        double var8 = this.z * var2 - this.y * var3;
        this.x = var4;
        this.y = var6;
        this.z = var8;
    }

    public void rotateY(float var1) {
        float var2 = MathHelper.cos(var1);
        float var3 = MathHelper.sin(var1);
        double var4 = this.x * var2 + this.z * var3;
        double var6 = this.y;
        double var8 = this.z * var2 - this.x * var3;
        this.x = var4;
        this.y = var6;
        this.z = var8;
    }

    @Environment(EnvType.CLIENT)
    public void rotateZ(float var1) {
        float var2 = MathHelper.cos(var1);
        float var3 = MathHelper.sin(var1);
        double var4 = this.x * var2 + this.y * var3;
        double var6 = this.y * var2 - this.x * var3;
        double var8 = this.z;
        this.x = var4;
        this.y = var6;
        this.z = var8;
    }
}

