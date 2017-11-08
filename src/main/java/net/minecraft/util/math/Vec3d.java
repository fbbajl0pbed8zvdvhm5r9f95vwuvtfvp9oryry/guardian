package net.minecraft.util.math;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Vec3d {
    public static final Vec3d ZERO = new Vec3d(0.0, 0.0, 0.0);
    public final double x;
    public final double y;
    public final double z;

    public Vec3d(double d, double e, double f) {
        if (d == -0.0) {
            d = 0.0;
        }

        if (e == -0.0) {
            e = 0.0;
        }

        if (f == -0.0) {
            f = 0.0;
        }

        this.x = d;
        this.y = e;
        this.z = f;
    }

    public Vec3d(Vec3i vec3i) {
        this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    public Vec3d subtractFrom(Vec3d vec3d) {
        return new Vec3d(vec3d.x - this.x, vec3d.y - this.y, vec3d.z - this.z);
    }

    public Vec3d normalize() {
        double d = MathHelper.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
        return d < 1.0E-4 ? ZERO : new Vec3d(this.x / d, this.y / d, this.z / d);
    }

    public double dot(Vec3d vec3d) {
        return this.x * vec3d.x + this.y * vec3d.y + this.z * vec3d.z;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d cross(Vec3d vec3d) {
        return new Vec3d(this.y * vec3d.z - this.z * vec3d.y, this.z * vec3d.x - this.x * vec3d.z, this.x * vec3d.y - this.y * vec3d.x);
    }

    public Vec3d subtract(Vec3d vec3d) {
        return this.subtract(vec3d.x, vec3d.y, vec3d.z);
    }

    public Vec3d subtract(double d, double e, double f) {
        return this.add(-d, -e, -f);
    }

    public Vec3d add(Vec3d vec3d) {
        return this.add(vec3d.x, vec3d.y, vec3d.z);
    }

    public Vec3d add(double d, double e, double f) {
        return new Vec3d(this.x + d, this.y + e, this.z + f);
    }

    public double distanceTo(Vec3d vec3d) {
        double d = vec3d.x - this.x;
        double e = vec3d.y - this.y;
        double f = vec3d.z - this.z;
        return MathHelper.sqrt(d * d + e * e + f * f);
    }

    public double squaredDistanceTo(Vec3d vec3d) {
        double d = vec3d.x - this.x;
        double e = vec3d.y - this.y;
        double f = vec3d.z - this.z;
        return d * d + e * e + f * f;
    }

    public double squaredDistanceTo(double d, double e, double f) {
        double g = d - this.x;
        double h = e - this.y;
        double i = f - this.z;
        return g * g + h * h + i * i;
    }

    public Vec3d scale(double d) {
        return new Vec3d(this.x * d, this.y * d, this.z * d);
    }

    public double length() {
        return MathHelper.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
    }

    @Nullable
    public Vec3d intermediateWithX(Vec3d vec3d, double d) {
        double e = vec3d.x - this.x;
        double f = vec3d.y - this.y;
        double g = vec3d.z - this.z;
        if (e * e < 1.0E-7F) {
            return null;
        }

        double h = (d - this.x) / e;
        return !(h < 0.0) && !(h > 1.0) ? new Vec3d(this.x + e * h, this.y + f * h, this.z + g * h) : null;
    }

    @Environment(EnvType.CLIENT)
    public double squaredDistanceToOrigin() {
        return this.x * this.x + this.y * this.y + this.z * this.z;
    }

    @Nullable
    public Vec3d intermediateWithY(Vec3d vec3d, double d) {
        double e = vec3d.x - this.x;
        double f = vec3d.y - this.y;
        double g = vec3d.z - this.z;
        if (f * f < 1.0E-7F) {
            return null;
        }

        double h = (d - this.y) / f;
        return !(h < 0.0) && !(h > 1.0) ? new Vec3d(this.x + e * h, this.y + f * h, this.z + g * h) : null;
    }

    @Nullable
    public Vec3d intermediateWithZ(Vec3d vec3d, double d) {
        double e = vec3d.x - this.x;
        double f = vec3d.y - this.y;
        double g = vec3d.z - this.z;
        if (g * g < 1.0E-7F) {
            return null;
        }

        double h = (d - this.z) / g;
        return !(h < 0.0) && !(h > 1.0) ? new Vec3d(this.x + e * h, this.y + f * h, this.z + g * h) : null;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof Vec3d)) {
            return false;
        } else {
            Vec3d vec3d = (Vec3d)object;
            if (Double.compare(vec3d.x, this.x) != 0) {
                return false;
            } else {
                return Double.compare(vec3d.y, this.y) != 0 ? false : Double.compare(vec3d.z, this.z) == 0;
            }
        }
    }

    @Override
    public int hashCode() {
        long l = Double.doubleToLongBits(this.x);
        int i = (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.y);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.z);
        return 31 * i + (int)(l ^ l >>> 32);
    }

    @Override
    public String toString() {
        return "(" + this.x + ", " + this.y + ", " + this.z + ")";
    }

    public Vec3d rotateX(float f) {
        float g = MathHelper.cos(f);
        float h = MathHelper.sin(f);
        double d = this.x;
        double e = this.y * g + this.z * h;
        double i = this.z * g - this.y * h;
        return new Vec3d(d, e, i);
    }

    public Vec3d rotateY(float f) {
        float g = MathHelper.cos(f);
        float h = MathHelper.sin(f);
        double d = this.x * g + this.z * h;
        double e = this.y;
        double i = this.z * g - this.x * h;
        return new Vec3d(d, e, i);
    }

    public Vec3d align(EnumSet<Direction.Axis> enumSet) {
        double d = enumSet.contains(Direction.Axis.X) ? MathHelper.floor(this.x) : this.x;
        double e = enumSet.contains(Direction.Axis.Y) ? MathHelper.floor(this.y) : this.y;
        double f = enumSet.contains(Direction.Axis.Z) ? MathHelper.floor(this.z) : this.z;
        return new Vec3d(d, e, f);
    }

    @Environment(EnvType.CLIENT)
    public static Vec3d fromRotation(Vec2f vec2f) {
        return fromRotation(vec2f.x, vec2f.y);
    }

    @Environment(EnvType.CLIENT)
    public static Vec3d fromRotation(float f, float g) {
        float h = MathHelper.cos(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float i = MathHelper.sin(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float j = -MathHelper.cos(-f * (float) (Math.PI / 180.0));
        float k = MathHelper.sin(-f * (float) (Math.PI / 180.0));
        return new Vec3d(i * j, k, h * j);
    }
}

