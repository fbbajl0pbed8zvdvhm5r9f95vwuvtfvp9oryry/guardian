package net.minecraft.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.HitResult;

public class Box {
    public final double minX;
    public final double minY;
    public final double minZ;
    public final double maxX;
    public final double maxY;
    public final double maxZ;

    public Box(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.minX = Math.min(var1, var7);
        this.minY = Math.min(var3, var9);
        this.minZ = Math.min(var5, var11);
        this.maxX = Math.max(var1, var7);
        this.maxY = Math.max(var3, var9);
        this.maxZ = Math.max(var5, var11);
    }

    public Box(BlockPos var1, BlockPos var2) {
        this.minX = var1.getX();
        this.minY = var1.getY();
        this.minZ = var1.getZ();
        this.maxX = var2.getX();
        this.maxY = var2.getY();
        this.maxZ = var2.getZ();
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
        } else if (var1 > 0.0) {
            var13 += var1;
        }

        if (var3 < 0.0) {
            var9 += var3;
        } else if (var3 > 0.0) {
            var15 += var3;
        }

        if (var5 < 0.0) {
            var11 += var5;
        } else if (var5 > 0.0) {
            var17 += var5;
        }

        return new Box(var7, var9, var11, var13, var15, var17);
    }

    public Box grown(double var1, double var3, double var5) {
        double var7 = this.minX - var1;
        double var9 = this.minY - var3;
        double var11 = this.minZ - var5;
        double var13 = this.maxX + var1;
        double var15 = this.maxY + var3;
        double var17 = this.maxZ + var5;
        return new Box(var7, var9, var11, var13, var15, var17);
    }

    public Box union(Box var1) {
        double var2 = Math.min(this.minX, var1.minX);
        double var4 = Math.min(this.minY, var1.minY);
        double var6 = Math.min(this.minZ, var1.minZ);
        double var8 = Math.max(this.maxX, var1.maxX);
        double var10 = Math.max(this.maxY, var1.maxY);
        double var12 = Math.max(this.maxZ, var1.maxZ);
        return new Box(var2, var4, var6, var8, var10, var12);
    }

    public static Box of(double var0, double var2, double var4, double var6, double var8, double var10) {
        double var12 = Math.min(var0, var6);
        double var14 = Math.min(var2, var8);
        double var16 = Math.min(var4, var10);
        double var18 = Math.max(var0, var6);
        double var20 = Math.max(var2, var8);
        double var22 = Math.max(var4, var10);
        return new Box(var12, var14, var16, var18, var20, var22);
    }

    public Box moved(double var1, double var3, double var5) {
        return new Box(this.minX + var1, this.minY + var3, this.minZ + var5, this.maxX + var1, this.maxY + var3, this.maxZ + var5);
    }

    public double intersectX(Box var1, double var2) {
        if (!(var1.maxY <= this.minY) && !(var1.minY >= this.maxY) && !(var1.maxZ <= this.minZ) && !(var1.minZ >= this.maxZ)) {
            if (var2 > 0.0 && var1.maxX <= this.minX) {
                double var6 = this.minX - var1.maxX;
                if (var6 < var2) {
                    var2 = var6;
                }
            } else if (var2 < 0.0 && var1.minX >= this.maxX) {
                double var4 = this.maxX - var1.minX;
                if (var4 > var2) {
                    var2 = var4;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public double intersectY(Box var1, double var2) {
        if (!(var1.maxX <= this.minX) && !(var1.minX >= this.maxX) && !(var1.maxZ <= this.minZ) && !(var1.minZ >= this.maxZ)) {
            if (var2 > 0.0 && var1.maxY <= this.minY) {
                double var6 = this.minY - var1.maxY;
                if (var6 < var2) {
                    var2 = var6;
                }
            } else if (var2 < 0.0 && var1.minY >= this.maxY) {
                double var4 = this.maxY - var1.minY;
                if (var4 > var2) {
                    var2 = var4;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public double intersectZ(Box var1, double var2) {
        if (!(var1.maxX <= this.minX) && !(var1.minX >= this.maxX) && !(var1.maxY <= this.minY) && !(var1.minY >= this.maxY)) {
            if (var2 > 0.0 && var1.maxZ <= this.minZ) {
                double var6 = this.minZ - var1.maxZ;
                if (var6 < var2) {
                    var2 = var6;
                }
            } else if (var2 < 0.0 && var1.minZ >= this.maxZ) {
                double var4 = this.maxZ - var1.minZ;
                if (var4 > var2) {
                    var2 = var4;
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
        return new Box(var7, var9, var11, var13, var15, var17);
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
        if (var3 != null) {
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

        Direction var10 = null;
        if (var9 == var3) {
            var10 = Direction.WEST;
        } else if (var9 == var4) {
            var10 = Direction.EAST;
        } else if (var9 == var5) {
            var10 = Direction.DOWN;
        } else if (var9 == var6) {
            var10 = Direction.UP;
        } else if (var9 == var7) {
            var10 = Direction.NORTH;
        } else {
            var10 = Direction.SOUTH;
        }

        return new HitResult(var9, var10);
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

    @Override
    public String toString() {
        return "box[" + this.minX + ", " + this.minY + ", " + this.minZ + " -> " + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
    }

    @Environment(EnvType.CLIENT)
    public boolean isInvalid() {
        return Double.isNaN(this.minX)
            || Double.isNaN(this.minY)
            || Double.isNaN(this.minZ)
            || Double.isNaN(this.maxX)
            || Double.isNaN(this.maxY)
            || Double.isNaN(this.maxZ);
    }
}

