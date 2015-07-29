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

    public Box(double d, double e, double f, double g, double h, double i) {
        this.minX = Math.min(d, g);
        this.minY = Math.min(e, h);
        this.minZ = Math.min(f, i);
        this.maxX = Math.max(d, g);
        this.maxY = Math.max(e, h);
        this.maxZ = Math.max(f, i);
    }

    public Box(BlockPos blockPos) {
        this.minX = blockPos.getX();
        this.minY = blockPos.getY();
        this.minZ = blockPos.getZ();
        this.maxX = blockPos.getX() + 1;
        this.maxY = blockPos.getY() + 1;
        this.maxZ = blockPos.getZ() + 1;
    }

    public Box(BlockPos blockPos, BlockPos blockPos2) {
        this.minX = blockPos.getX();
        this.minY = blockPos.getY();
        this.minZ = blockPos.getZ();
        this.maxX = blockPos2.getX();
        this.maxY = blockPos2.getY();
        this.maxZ = blockPos2.getZ();
    }

    public Box expanded(double d, double e, double f) {
        double g = this.minX;
        double h = this.minY;
        double i = this.minZ;
        double j = this.maxX;
        double k = this.maxY;
        double l = this.maxZ;
        if (d < 0.0) {
            g += d;
        } else if (d > 0.0) {
            j += d;
        }

        if (e < 0.0) {
            h += e;
        } else if (e > 0.0) {
            k += e;
        }

        if (f < 0.0) {
            i += f;
        } else if (f > 0.0) {
            l += f;
        }

        return new Box(g, h, i, j, k, l);
    }

    public Box grown(double d, double e, double f) {
        double g = this.minX - d;
        double h = this.minY - e;
        double i = this.minZ - f;
        double j = this.maxX + d;
        double k = this.maxY + e;
        double l = this.maxZ + f;
        return new Box(g, h, i, j, k, l);
    }

    public Box union(Box box) {
        double d = Math.min(this.minX, box.minX);
        double e = Math.min(this.minY, box.minY);
        double f = Math.min(this.minZ, box.minZ);
        double g = Math.max(this.maxX, box.maxX);
        double h = Math.max(this.maxY, box.maxY);
        double i = Math.max(this.maxZ, box.maxZ);
        return new Box(d, e, f, g, h, i);
    }

    public static Box of(double d, double e, double f, double g, double h, double i) {
        double j = Math.min(d, g);
        double k = Math.min(e, h);
        double l = Math.min(f, i);
        double m = Math.max(d, g);
        double n = Math.max(e, h);
        double o = Math.max(f, i);
        return new Box(j, k, l, m, n, o);
    }

    public Box moved(double d, double e, double f) {
        return new Box(this.minX + d, this.minY + e, this.minZ + f, this.maxX + d, this.maxY + e, this.maxZ + f);
    }

    public double intersectX(Box box, double d) {
        if (!(box.maxY <= this.minY) && !(box.minY >= this.maxY) && !(box.maxZ <= this.minZ) && !(box.minZ >= this.maxZ)) {
            if (d > 0.0 && box.maxX <= this.minX) {
                double e = this.minX - box.maxX;
                if (e < d) {
                    d = e;
                }
            } else if (d < 0.0 && box.minX >= this.maxX) {
                double f = this.maxX - box.minX;
                if (f > d) {
                    d = f;
                }
            }

            return d;
        } else {
            return d;
        }
    }

    public double intersectY(Box box, double d) {
        if (!(box.maxX <= this.minX) && !(box.minX >= this.maxX) && !(box.maxZ <= this.minZ) && !(box.minZ >= this.maxZ)) {
            if (d > 0.0 && box.maxY <= this.minY) {
                double e = this.minY - box.maxY;
                if (e < d) {
                    d = e;
                }
            } else if (d < 0.0 && box.minY >= this.maxY) {
                double f = this.maxY - box.minY;
                if (f > d) {
                    d = f;
                }
            }

            return d;
        } else {
            return d;
        }
    }

    public double intersectZ(Box box, double d) {
        if (!(box.maxX <= this.minX) && !(box.minX >= this.maxX) && !(box.maxY <= this.minY) && !(box.minY >= this.maxY)) {
            if (d > 0.0 && box.maxZ <= this.minZ) {
                double e = this.minZ - box.maxZ;
                if (e < d) {
                    d = e;
                }
            } else if (d < 0.0 && box.minZ >= this.maxZ) {
                double f = this.maxZ - box.minZ;
                if (f > d) {
                    d = f;
                }
            }

            return d;
        } else {
            return d;
        }
    }

    public boolean intersects(Box box) {
        if (box.maxX <= this.minX || box.minX >= this.maxX) {
            return false;
        } else {
            return box.maxY <= this.minY || box.minY >= this.maxY ? false : !(box.maxZ <= this.minZ) && !(box.minZ >= this.maxZ);
        }
    }

    public boolean contains(Vec3d vec3d) {
        if (vec3d.x <= this.minX || vec3d.x >= this.maxX) {
            return false;
        } else {
            return vec3d.y <= this.minY || vec3d.y >= this.maxY ? false : !(vec3d.z <= this.minZ) && !(vec3d.z >= this.maxZ);
        }
    }

    public double getAverageSideLength() {
        double d = this.maxX - this.minX;
        double e = this.maxY - this.minY;
        double f = this.maxZ - this.minZ;
        return (d + e + f) / 3.0;
    }

    public Box contract(double d, double e, double f) {
        double g = this.minX + d;
        double h = this.minY + e;
        double i = this.minZ + f;
        double j = this.maxX - d;
        double k = this.maxY - e;
        double l = this.maxZ - f;
        return new Box(g, h, i, j, k, l);
    }

    public HitResult clip(Vec3d vec3d, Vec3d vec3d2) {
        Vec3d vec3d3 = vec3d.intermediateWithX(vec3d2, this.minX);
        Vec3d vec3d4 = vec3d.intermediateWithX(vec3d2, this.maxX);
        Vec3d vec3d5 = vec3d.intermediateWithY(vec3d2, this.minY);
        Vec3d vec3d6 = vec3d.intermediateWithY(vec3d2, this.maxY);
        Vec3d vec3d7 = vec3d.intermediateWithZ(vec3d2, this.minZ);
        Vec3d vec3d8 = vec3d.intermediateWithZ(vec3d2, this.maxZ);
        if (!this.containsYZ(vec3d3)) {
            vec3d3 = null;
        }

        if (!this.containsYZ(vec3d4)) {
            vec3d4 = null;
        }

        if (!this.containsXZ(vec3d5)) {
            vec3d5 = null;
        }

        if (!this.containsXZ(vec3d6)) {
            vec3d6 = null;
        }

        if (!this.containsXY(vec3d7)) {
            vec3d7 = null;
        }

        if (!this.containsXY(vec3d8)) {
            vec3d8 = null;
        }

        Vec3d vec3d9 = null;
        if (vec3d3 != null) {
            vec3d9 = vec3d3;
        }

        if (vec3d4 != null && (vec3d9 == null || vec3d.squaredDistanceTo(vec3d4) < vec3d.squaredDistanceTo(vec3d9))) {
            vec3d9 = vec3d4;
        }

        if (vec3d5 != null && (vec3d9 == null || vec3d.squaredDistanceTo(vec3d5) < vec3d.squaredDistanceTo(vec3d9))) {
            vec3d9 = vec3d5;
        }

        if (vec3d6 != null && (vec3d9 == null || vec3d.squaredDistanceTo(vec3d6) < vec3d.squaredDistanceTo(vec3d9))) {
            vec3d9 = vec3d6;
        }

        if (vec3d7 != null && (vec3d9 == null || vec3d.squaredDistanceTo(vec3d7) < vec3d.squaredDistanceTo(vec3d9))) {
            vec3d9 = vec3d7;
        }

        if (vec3d8 != null && (vec3d9 == null || vec3d.squaredDistanceTo(vec3d8) < vec3d.squaredDistanceTo(vec3d9))) {
            vec3d9 = vec3d8;
        }

        if (vec3d9 == null) {
            return null;
        }

        Direction direction = null;
        if (vec3d9 == vec3d3) {
            direction = Direction.WEST;
        } else if (vec3d9 == vec3d4) {
            direction = Direction.EAST;
        } else if (vec3d9 == vec3d5) {
            direction = Direction.DOWN;
        } else if (vec3d9 == vec3d6) {
            direction = Direction.UP;
        } else if (vec3d9 == vec3d7) {
            direction = Direction.NORTH;
        } else {
            direction = Direction.SOUTH;
        }

        return new HitResult(vec3d9, direction);
    }

    private boolean containsYZ(Vec3d vec3d) {
        return vec3d == null ? false : vec3d.y >= this.minY && vec3d.y <= this.maxY && vec3d.z >= this.minZ && vec3d.z <= this.maxZ;
    }

    private boolean containsXZ(Vec3d vec3d) {
        return vec3d == null ? false : vec3d.x >= this.minX && vec3d.x <= this.maxX && vec3d.z >= this.minZ && vec3d.z <= this.maxZ;
    }

    private boolean containsXY(Vec3d vec3d) {
        return vec3d == null ? false : vec3d.x >= this.minX && vec3d.x <= this.maxX && vec3d.y >= this.minY && vec3d.y <= this.maxY;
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

