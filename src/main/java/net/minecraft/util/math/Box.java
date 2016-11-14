package net.minecraft.util.math;

import com.google.common.annotations.VisibleForTesting;
import javax.annotation.Nullable;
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
        this(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1);
    }

    public Box(BlockPos blockPos, BlockPos blockPos2) {
        this(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
    }

    @Environment(EnvType.CLIENT)
    public Box(Vec3d vec3d, Vec3d vec3d2) {
        this(vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z);
    }

    public Box withMaxY(double d) {
        return new Box(this.minX, this.minY, this.minZ, this.maxX, d, this.maxZ);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof Box)) {
            return false;
        } else {
            Box box = (Box)object;
            if (Double.compare(box.minX, this.minX) != 0) {
                return false;
            } else if (Double.compare(box.minY, this.minY) != 0) {
                return false;
            } else if (Double.compare(box.minZ, this.minZ) != 0) {
                return false;
            } else if (Double.compare(box.maxX, this.maxX) != 0) {
                return false;
            } else {
                return Double.compare(box.maxY, this.maxY) != 0 ? false : Double.compare(box.maxZ, this.maxZ) == 0;
            }
        }
    }

    @Override
    public int hashCode() {
        long l = Double.doubleToLongBits(this.minX);
        int i = (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.minY);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.minZ);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.maxX);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.maxY);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.maxZ);
        return 31 * i + (int)(l ^ l >>> 32);
    }

    public Box shrink(double d, double e, double f) {
        double g = this.minX;
        double h = this.minY;
        double i = this.minZ;
        double j = this.maxX;
        double k = this.maxY;
        double l = this.maxZ;
        if (d < 0.0) {
            g -= d;
        } else if (d > 0.0) {
            j -= d;
        }

        if (e < 0.0) {
            h -= e;
        } else if (e > 0.0) {
            k -= e;
        }

        if (f < 0.0) {
            i -= f;
        } else if (f > 0.0) {
            l -= f;
        }

        return new Box(g, h, i, j, k, l);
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

    public Box expand(double d) {
        return this.grown(d, d, d);
    }

    public Box intersection(Box box) {
        double d = Math.max(this.minX, box.minX);
        double e = Math.max(this.minY, box.minY);
        double f = Math.max(this.minZ, box.minZ);
        double g = Math.min(this.maxX, box.maxX);
        double h = Math.min(this.maxY, box.maxY);
        double i = Math.min(this.maxZ, box.maxZ);
        return new Box(d, e, f, g, h, i);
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

    public Box moved(double d, double e, double f) {
        return new Box(this.minX + d, this.minY + e, this.minZ + f, this.maxX + d, this.maxY + e, this.maxZ + f);
    }

    public Box move(BlockPos blockPos) {
        return new Box(
            this.minX + blockPos.getX(),
            this.minY + blockPos.getY(),
            this.minZ + blockPos.getZ(),
            this.maxX + blockPos.getX(),
            this.maxY + blockPos.getY(),
            this.maxZ + blockPos.getZ()
        );
    }

    public Box move(Vec3d vec3d) {
        return this.moved(vec3d.x, vec3d.y, vec3d.z);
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
        return this.intersects(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    public boolean intersects(double d, double e, double f, double g, double h, double i) {
        return this.minX < g && this.maxX > d && this.minY < h && this.maxY > e && this.minZ < i && this.maxZ > f;
    }

    public boolean contains(Vec3d vec3d) {
        if (vec3d.x <= this.minX || vec3d.x >= this.maxX) {
            return false;
        } else {
            return vec3d.y <= this.minY || vec3d.y >= this.maxY ? false : !(vec3d.z <= this.minZ) && !(vec3d.z >= this.maxZ);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean insersects(Vec3d vec3d, Vec3d vec3d2) {
        return this.intersects(
            Math.min(vec3d.x, vec3d2.x),
            Math.min(vec3d.y, vec3d2.y),
            Math.min(vec3d.z, vec3d2.z),
            Math.max(vec3d.x, vec3d2.x),
            Math.max(vec3d.y, vec3d2.y),
            Math.max(vec3d.z, vec3d2.z)
        );
    }

    public double getAverageSideLength() {
        double d = this.maxX - this.minX;
        double e = this.maxY - this.minY;
        double f = this.maxZ - this.minZ;
        return (d + e + f) / 3.0;
    }

    public Box contract(double d) {
        return this.expand(-d);
    }

    @Nullable
    public HitResult clip(Vec3d vec3d, Vec3d vec3d2) {
        Vec3d vec3d3 = this.clipX(this.minX, vec3d, vec3d2);
        Direction direction = Direction.WEST;
        Vec3d vec3d4 = this.clipX(this.maxX, vec3d, vec3d2);
        if (vec3d4 != null && this.isNearer(vec3d, vec3d3, vec3d4)) {
            vec3d3 = vec3d4;
            direction = Direction.EAST;
        }

        vec3d4 = this.clipY(this.minY, vec3d, vec3d2);
        if (vec3d4 != null && this.isNearer(vec3d, vec3d3, vec3d4)) {
            vec3d3 = vec3d4;
            direction = Direction.DOWN;
        }

        vec3d4 = this.clipY(this.maxY, vec3d, vec3d2);
        if (vec3d4 != null && this.isNearer(vec3d, vec3d3, vec3d4)) {
            vec3d3 = vec3d4;
            direction = Direction.UP;
        }

        vec3d4 = this.clipZ(this.minZ, vec3d, vec3d2);
        if (vec3d4 != null && this.isNearer(vec3d, vec3d3, vec3d4)) {
            vec3d3 = vec3d4;
            direction = Direction.NORTH;
        }

        vec3d4 = this.clipZ(this.maxZ, vec3d, vec3d2);
        if (vec3d4 != null && this.isNearer(vec3d, vec3d3, vec3d4)) {
            vec3d3 = vec3d4;
            direction = Direction.SOUTH;
        }

        return vec3d3 == null ? null : new HitResult(vec3d3, direction);
    }

    @VisibleForTesting
    boolean isNearer(Vec3d vec3d, @Nullable Vec3d vec3d2, Vec3d vec3d3) {
        return vec3d2 == null || vec3d.squaredDistanceTo(vec3d3) < vec3d.squaredDistanceTo(vec3d2);
    }

    @Nullable
    @VisibleForTesting
    Vec3d clipX(double d, Vec3d vec3d, Vec3d vec3d2) {
        Vec3d vec3d3 = vec3d.intermediateWithX(vec3d2, d);
        return vec3d3 != null && this.containsYZ(vec3d3) ? vec3d3 : null;
    }

    @Nullable
    @VisibleForTesting
    Vec3d clipY(double d, Vec3d vec3d, Vec3d vec3d2) {
        Vec3d vec3d3 = vec3d.intermediateWithY(vec3d2, d);
        return vec3d3 != null && this.containsXZ(vec3d3) ? vec3d3 : null;
    }

    @Nullable
    @VisibleForTesting
    Vec3d clipZ(double d, Vec3d vec3d, Vec3d vec3d2) {
        Vec3d vec3d3 = vec3d.intermediateWithZ(vec3d2, d);
        return vec3d3 != null && this.containsXY(vec3d3) ? vec3d3 : null;
    }

    @VisibleForTesting
    public boolean containsYZ(Vec3d vec3d) {
        return vec3d.y >= this.minY && vec3d.y <= this.maxY && vec3d.z >= this.minZ && vec3d.z <= this.maxZ;
    }

    @VisibleForTesting
    public boolean containsXZ(Vec3d vec3d) {
        return vec3d.x >= this.minX && vec3d.x <= this.maxX && vec3d.z >= this.minZ && vec3d.z <= this.maxZ;
    }

    @VisibleForTesting
    public boolean containsXY(Vec3d vec3d) {
        return vec3d.x >= this.minX && vec3d.x <= this.maxX && vec3d.y >= this.minY && vec3d.y <= this.maxY;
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

    @Environment(EnvType.CLIENT)
    public Vec3d center() {
        return new Vec3d(this.minX + (this.maxX - this.minX) * 0.5, this.minY + (this.maxY - this.minY) * 0.5, this.minZ + (this.maxZ - this.minZ) * 0.5);
    }
}

