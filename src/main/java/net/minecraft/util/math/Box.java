package net.minecraft.util.math;

import net.minecraft.class_5091;
import net.minecraft.class_5092;
import net.minecraft.util.hit.BlockHitResult;

public class Box {
    private static final ThreadLocal field_22935 = new class_5091();
    public double minX;
    public double minY;
    public double minZ;
    public double maxX;
    public double maxY;
    public double maxZ;

    public static Box of(double var0, double var2, double var4, double var6, double var8, double var10) {
        return new Box(var0, var2, var4, var6, var8, var10);
    }

    public static class_5092 method_22400() {
        return (class_5092)field_22935.get();
    }

    protected Box(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.minX = var1;
        this.minY = var3;
        this.minZ = var5;
        this.maxX = var7;
        this.maxY = var9;
        this.maxZ = var11;
    }

    public Box set(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.minX = var1;
        this.minY = var3;
        this.minZ = var5;
        this.maxX = var7;
        this.maxY = var9;
        this.maxZ = var11;
        return this;
    }

    public Box stretch(double var1, double var3, double var5) {
        double var7 = this.minX;
        double var9 = this.minY;
        double var11 = this.minZ;
        double var13 = this.maxX;
        double var15 = this.maxY;
        double var17 = this.maxZ;
        if (var1 < 0.0) {
            var7 += var1;
        }

        if (var1 > 0.0) {
            var13 += var1;
        }

        if (var3 < 0.0) {
            var9 += var3;
        }

        if (var3 > 0.0) {
            var15 += var3;
        }

        if (var5 < 0.0) {
            var11 += var5;
        }

        if (var5 > 0.0) {
            var17 += var5;
        }

        return method_22400().method_22403(var7, var9, var11, var13, var15, var17);
    }

    public Box expand(double var1, double var3, double var5) {
        double var7 = this.minX - var1;
        double var9 = this.minY - var3;
        double var11 = this.minZ - var5;
        double var13 = this.maxX + var1;
        double var15 = this.maxY + var3;
        double var17 = this.maxZ + var5;
        return method_22400().method_22403(var7, var9, var11, var13, var15, var17);
    }

    public Box union(Box var1) {
        double var2 = Math.min(this.minX, var1.minX);
        double var4 = Math.min(this.minY, var1.minY);
        double var6 = Math.min(this.minZ, var1.minZ);
        double var8 = Math.max(this.maxX, var1.maxX);
        double var10 = Math.max(this.maxY, var1.maxY);
        double var12 = Math.max(this.maxZ, var1.maxZ);
        return method_22400().method_22403(var2, var4, var6, var8, var10, var12);
    }

    public Box method_592(double var1, double var3, double var5) {
        return method_22400().method_22403(this.minX + var1, this.minY + var3, this.minZ + var5, this.maxX + var1, this.maxY + var3, this.maxZ + var5);
    }

    public double method_583(Box var1, double var2) {
        if (var1.maxY <= this.minY || var1.minY >= this.maxY) {
            return var2;
        }

        if (!(var1.maxZ <= this.minZ) && !(var1.minZ >= this.maxZ)) {
            if (var2 > 0.0 && var1.maxX <= this.minX) {
                double var4 = this.minX - var1.maxX;
                if (var4 < var2) {
                    var2 = var4;
                }
            }

            if (var2 < 0.0 && var1.minX >= this.maxX) {
                double var6 = this.maxX - var1.minX;
                if (var6 > var2) {
                    var2 = var6;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public double method_589(Box var1, double var2) {
        if (var1.maxX <= this.minX || var1.minX >= this.maxX) {
            return var2;
        }

        if (!(var1.maxZ <= this.minZ) && !(var1.minZ >= this.maxZ)) {
            if (var2 > 0.0 && var1.maxY <= this.minY) {
                double var4 = this.minY - var1.maxY;
                if (var4 < var2) {
                    var2 = var4;
                }
            }

            if (var2 < 0.0 && var1.minY >= this.maxY) {
                double var6 = this.maxY - var1.minY;
                if (var6 > var2) {
                    var2 = var6;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public double method_594(Box var1, double var2) {
        if (var1.maxX <= this.minX || var1.minX >= this.maxX) {
            return var2;
        }

        if (!(var1.maxY <= this.minY) && !(var1.minY >= this.maxY)) {
            if (var2 > 0.0 && var1.maxZ <= this.minZ) {
                double var4 = this.minZ - var1.maxZ;
                if (var4 < var2) {
                    var2 = var4;
                }
            }

            if (var2 < 0.0 && var1.minZ >= this.maxZ) {
                double var6 = this.maxZ - var1.minZ;
                if (var6 > var2) {
                    var2 = var6;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public boolean intersects(Box var1) {
        if (var1.maxX <= this.minX || var1.minX >= this.maxX) {
            return false;
        } else {
            return var1.maxY <= this.minY || var1.minY >= this.maxY ? false : !(var1.maxZ <= this.minZ) && !(var1.minZ >= this.maxZ);
        }
    }

    public Box offset(double var1, double var3, double var5) {
        this.minX += var1;
        this.minY += var3;
        this.minZ += var5;
        this.maxX += var1;
        this.maxY += var3;
        this.maxZ += var5;
        return this;
    }

    public boolean contains(Vec3d var1) {
        if (var1.x <= this.minX || var1.x >= this.maxX) {
            return false;
        } else {
            return var1.y <= this.minY || var1.y >= this.maxY ? false : !(var1.z <= this.minZ) && !(var1.z >= this.maxZ);
        }
    }

    public double getAverage() {
        double var1 = this.maxX - this.minX;
        double var3 = this.maxY - this.minY;
        double var5 = this.maxZ - this.minZ;
        return (var1 + var3 + var5) / 3.0;
    }

    public Box increment(double var1, double var3, double var5) {
        double var7 = this.minX + var1;
        double var9 = this.minY + var3;
        double var11 = this.minZ + var5;
        double var13 = this.maxX - var1;
        double var15 = this.maxY - var3;
        double var17 = this.maxZ - var5;
        return method_22400().method_22403(var7, var9, var11, var13, var15, var17);
    }

    public Box method_591() {
        return method_22400().method_22403(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }

    public BlockHitResult method_585(Vec3d var1, Vec3d var2) {
        Vec3d var3 = var1.lerpForX(var2, this.minX);
        Vec3d var4 = var1.lerpForX(var2, this.maxX);
        Vec3d var5 = var1.lerpForY(var2, this.minY);
        Vec3d var6 = var1.lerpForY(var2, this.maxY);
        Vec3d var7 = var1.lerpForZ(var2, this.minZ);
        Vec3d var8 = var1.lerpForZ(var2, this.maxZ);
        if (!this.method_590(var3)) {
            var3 = null;
        }

        if (!this.method_590(var4)) {
            var4 = null;
        }

        if (!this.method_595(var5)) {
            var5 = null;
        }

        if (!this.method_595(var6)) {
            var6 = null;
        }

        if (!this.method_597(var7)) {
            var7 = null;
        }

        if (!this.method_597(var8)) {
            var8 = null;
        }

        Vec3d var9 = null;
        if (var3 != null && (var9 == null || var1.squaredDistanceTo(var3) < var1.squaredDistanceTo(var9))) {
            var9 = var3;
        }

        if (var4 != null && (var9 == null || var1.squaredDistanceTo(var4) < var1.squaredDistanceTo(var9))) {
            var9 = var4;
        }

        if (var5 != null && (var9 == null || var1.squaredDistanceTo(var5) < var1.squaredDistanceTo(var9))) {
            var9 = var5;
        }

        if (var6 != null && (var9 == null || var1.squaredDistanceTo(var6) < var1.squaredDistanceTo(var9))) {
            var9 = var6;
        }

        if (var7 != null && (var9 == null || var1.squaredDistanceTo(var7) < var1.squaredDistanceTo(var9))) {
            var9 = var7;
        }

        if (var8 != null && (var9 == null || var1.squaredDistanceTo(var8) < var1.squaredDistanceTo(var9))) {
            var9 = var8;
        }

        if (var9 == null) {
            return null;
        }

        byte var10 = -1;
        if (var9 == var3) {
            var10 = 4;
        }

        if (var9 == var4) {
            var10 = 5;
        }

        if (var9 == var5) {
            var10 = 0;
        }

        if (var9 == var6) {
            var10 = 1;
        }

        if (var9 == var7) {
            var10 = 2;
        }

        if (var9 == var8) {
            var10 = 3;
        }

        return new BlockHitResult(0, 0, 0, var10, var9);
    }

    private boolean method_590(Vec3d var1) {
        return var1 == null ? false : var1.y >= this.minY && var1.y <= this.maxY && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean method_595(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean method_597(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.y >= this.minY && var1.y <= this.maxY;
    }

    public void copyFrom(Box var1) {
        this.minX = var1.minX;
        this.minY = var1.minY;
        this.minZ = var1.minZ;
        this.maxX = var1.maxX;
        this.maxY = var1.maxY;
        this.maxZ = var1.maxZ;
    }

    @Override
    public String toString() {
        return "box[" + this.minX + ", " + this.minY + ", " + this.minZ + " -> " + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
    }
}

