package net.minecraft.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.HitResult;

public class Box {
    private static final ThreadLocal POOL = new Box__86248960();
    public double minX;
    public double minY;
    public double minZ;
    public double maxX;
    public double maxY;
    public double maxZ;

    public static Box of(double var0, double var2, double var4, double var6, double var8, double var10) {
        return new Box(var0, var2, var4, var6, var8, var10);
    }

    public static BoxPool getPool() {
        return (BoxPool)POOL.get();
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

    public Box expanded(double var1, double var3, double var5) {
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

        return getPool().create(var7, var9, var11, var13, var15, var17);
    }

    public Box grown(double var1, double var3, double var5) {
        double var7 = this.minX - var1;
        double var9 = this.minY - var3;
        double var11 = this.minZ - var5;
        double var13 = this.maxX + var1;
        double var15 = this.maxY + var3;
        double var17 = this.maxZ + var5;
        return getPool().create(var7, var9, var11, var13, var15, var17);
    }

    public Box union(Box var1) {
        double var2 = Math.min(this.minX, var1.minX);
        double var4 = Math.min(this.minY, var1.minY);
        double var6 = Math.min(this.minZ, var1.minZ);
        double var8 = Math.max(this.maxX, var1.maxX);
        double var10 = Math.max(this.maxY, var1.maxY);
        double var12 = Math.max(this.maxZ, var1.maxZ);
        return getPool().create(var2, var4, var6, var8, var10, var12);
    }

    public Box moved(double var1, double var3, double var5) {
        return getPool().create(this.minX + var1, this.minY + var3, this.minZ + var5, this.maxX + var1, this.maxY + var3, this.maxZ + var5);
    }

    public double intersectX(Box var1, double var2) {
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

    public double intersectY(Box var1, double var2) {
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

    public double intersectZ(Box var1, double var2) {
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

    public Box move(double var1, double var3, double var5) {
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

    public double getAverageSideLength() {
        double var1 = this.maxX - this.minX;
        double var3 = this.maxY - this.minY;
        double var5 = this.maxZ - this.minZ;
        return (var1 + var3 + var5) / 3.0;
    }

    public Box contract(double var1, double var3, double var5) {
        double var7 = this.minX + var1;
        double var9 = this.minY + var3;
        double var11 = this.minZ + var5;
        double var13 = this.maxX - var1;
        double var15 = this.maxY - var3;
        double var17 = this.maxZ - var5;
        return getPool().create(var7, var9, var11, var13, var15, var17);
    }

    public Box copy() {
        return getPool().create(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }

    public HitResult clip(Vec3d var1, Vec3d var2) {
        Vec3d var3 = var1.intermediateWithX(var2, this.minX);
        Vec3d var4 = var1.intermediateWithX(var2, this.maxX);
        Vec3d var5 = var1.intermediateWithY(var2, this.minY);
        Vec3d var6 = var1.intermediateWithY(var2, this.maxY);
        Vec3d var7 = var1.intermediateWithZ(var2, this.minZ);
        Vec3d var8 = var1.intermediateWithZ(var2, this.maxZ);
        if (!this.containsYZ(var3)) {
            var3 = null;
        }

        if (!this.containsYZ(var4)) {
            var4 = null;
        }

        if (!this.containsXZ(var5)) {
            var5 = null;
        }

        if (!this.containsXZ(var6)) {
            var6 = null;
        }

        if (!this.containsXY(var7)) {
            var7 = null;
        }

        if (!this.containsXY(var8)) {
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

        return new HitResult(0, 0, 0, var10, var9);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d m_30243849(Vec3d var1, Vec3d var2) {
        if ((!(var1.x < this.minX) || !(var2.x < this.minX))
            && (!(var1.x > this.maxX) || !(var2.x > this.maxX))
            && (!(var1.y < this.minY) || !(var2.y < this.minY))
            && (!(var1.y > this.maxY) || !(var2.y > this.maxY))
            && (!(var1.z < this.minZ) || !(var2.z < this.minZ))
            && (!(var1.z > this.maxZ) || !(var2.z > this.maxZ))) {
            Vec3d var3 = null;
            Vec3d var4 = null;
            Vec3d var5 = null;
            Vec3d var6 = null;
            Vec3d var7 = null;
            Vec3d var8 = null;
            if (var1.y != var2.y) {
                double var9 = var2.y - var1.y;
                double var11 = this.minY - var1.y;
                double var13 = var1.x + var11 * (var2.x - var1.x) / var9;
                double var15 = var1.z + var11 * (var2.z - var1.z) / var9;
                if (var13 <= this.maxX && var13 >= this.minX && var15 <= this.maxZ && var15 >= this.minZ) {
                    var5 = var1.pool.create(var13, this.minY, var15);
                }

                var11 = this.maxY - var1.y;
                var13 = var1.x + var11 * (var2.x - var1.x) / var9;
                var15 = var1.z + var11 * (var2.z - var1.z) / var9;
                if (var13 <= this.maxX && var13 >= this.minX && var15 <= this.maxZ && var15 >= this.minZ) {
                    var6 = var1.pool.create(var13, this.maxY, var15);
                }
            }

            if (var1.x != var2.x) {
                double var17 = var2.x - var1.x;
                double var21 = this.minX - var1.x;
                double var30 = var1.y + var21 * (var2.y - var1.y) / var17;
                double var35 = var1.z + var21 * (var2.z - var1.z) / var17;
                if (var30 <= this.maxY && var30 >= this.minY && var35 <= this.maxZ && var35 >= this.minZ) {
                    var3 = var1.pool.create(this.minX, var30, var35);
                }

                var21 = this.maxX - var1.x;
                var30 = var1.y + var21 * (var2.y - var1.y) / var17;
                var35 = var1.z + var21 * (var2.z - var1.z) / var17;
                if (var30 <= this.maxY && var30 >= this.minY && var35 <= this.maxZ && var35 >= this.minZ) {
                    var4 = var1.pool.create(this.maxX, var30, var35);
                }
            }

            if (var1.z != var2.z) {
                double var18 = var2.z - var1.z;
                double var23 = this.minZ - var1.z;
                double var32 = var1.y + var23 * (var2.y - var1.y) / var18;
                double var37 = var1.x + var23 * (var2.x - var1.x) / var18;
                if (var32 <= this.maxY && var32 >= this.minY && var37 <= this.maxX && var37 >= this.minX) {
                    var7 = var1.pool.create(var37, var32, this.minZ);
                }

                var23 = this.maxZ - var1.z;
                var32 = var1.y + var23 * (var2.y - var1.y) / var18;
                var37 = var1.x + var23 * (var2.x - var1.x) / var18;
                if (var32 <= this.maxY && var32 >= this.minY && var37 <= this.maxX && var37 >= this.minX) {
                    var8 = var1.pool.create(var37, var32, this.maxZ);
                }
            }

            Vec3d var19 = var5;
            double var10 = var5 != null ? var1.squaredDistanceTo(var5) : Double.MAX_VALUE;
            double var12;
            if (var6 != null && (var12 = var1.squaredDistanceTo(var6)) < var10) {
                var10 = var12;
                var19 = var6;
            }

            if (var3 != null && (var12 = var1.squaredDistanceTo(var3)) < var10) {
                var10 = var12;
                var19 = var3;
            }

            if (var4 != null && (var12 = var1.squaredDistanceTo(var4)) < var10) {
                var10 = var12;
                var19 = var4;
            }

            if (var7 != null && (var12 = var1.squaredDistanceTo(var7)) < var10) {
                var10 = var12;
                var19 = var7;
            }

            if (var8 != null && (var12 = var1.squaredDistanceTo(var8)) < var10) {
                var19 = var8;
            }

            return var19;
        } else {
            return null;
        }
    }

    private boolean containsYZ(Vec3d var1) {
        return var1 == null ? false : var1.y >= this.minY && var1.y <= this.maxY && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean containsXZ(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean containsXY(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.y >= this.minY && var1.y <= this.maxY;
    }

    public void set(Box var1) {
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

