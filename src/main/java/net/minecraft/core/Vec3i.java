package net.minecraft.core;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import java.util.stream.IntStream;
import javax.annotation.concurrent.Immutable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.util.Mth;

@Immutable
public class Vec3i implements Comparable<Vec3i> {
    public static final Codec<Vec3i> CODEC = Codec.INT_STREAM
        .comapFlatMap(
            intStream -> Util.fixedSize(intStream, 3).map(is -> new Vec3i(is[0], is[1], is[2])),
            vec3i -> IntStream.of(vec3i.getX(), vec3i.getY(), vec3i.getZ())
        );
    /**
     * An immutable vector with zero as all coordinates.
     */
    public static final Vec3i ZERO = new Vec3i(0, 0, 0);
    private int x;
    private int y;
    private int z;

    public Vec3i(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3i(double x, double y, double z) {
        this(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (!(other instanceof Vec3i)) {
            return false;
        } else {
            Vec3i vec3i = (Vec3i)other;
            if (this.getX() != vec3i.getX()) {
                return false;
            } else {
                return this.getY() != vec3i.getY() ? false : this.getZ() == vec3i.getZ();
            }
        }
    }

    @Override
    public int hashCode() {
        return (this.getY() + this.getZ() * 31) * 31 + this.getX();
    }

    public int compareTo(Vec3i vec3i) {
        if (this.getY() == vec3i.getY()) {
            return this.getZ() == vec3i.getZ() ? this.getX() - vec3i.getX() : this.getZ() - vec3i.getZ();
        } else {
            return this.getY() - vec3i.getY();
        }
    }

    /**
     * Gets the X coordinate.
     */
    public int getX() {
        return this.x;
    }

    /**
     * Gets the Y coordinate.
     */
    public int getY() {
        return this.y;
    }

    /**
     * Gets the Z coordinate.
     */
    public int getZ() {
        return this.z;
    }

    protected void setX(int i) {
        this.x = i;
    }

    protected void setY(int i) {
        this.y = i;
    }

    protected void setZ(int i) {
        this.z = i;
    }

    /**
     * Offset this vector 1 unit up
     */
    public Vec3i above() {
        return this.above(1);
    }

    /**
     * Offset this vector upwards by the given distance.
     */
    public Vec3i above(int distance) {
        return this.relative(Direction.UP, distance);
    }

    /**
     * Offset this vector 1 unit down
     */
    public Vec3i below() {
        return this.below(1);
    }

    /**
     * Offset this vector downwards by the given distance.
     */
    public Vec3i below(int distance) {
        return this.relative(Direction.DOWN, distance);
    }

    /**
     * Offsets this Vector by the given distance in the specified direction.
     */
    public Vec3i relative(Direction direction, int distance) {
        return distance == 0
            ? this
            : new Vec3i(
                this.getX() + direction.getStepX() * distance, this.getY() + direction.getStepY() * distance, this.getZ() + direction.getStepZ() * distance
            );
    }

    /**
     * Calculate the cross product of this and the given Vector
     */
    public Vec3i cross(Vec3i vector) {
        return new Vec3i(
            this.getY() * vector.getZ() - this.getZ() * vector.getY(),
            this.getZ() * vector.getX() - this.getX() * vector.getZ(),
            this.getX() * vector.getY() - this.getY() * vector.getX()
        );
    }

    public boolean closerThan(Vec3i vector, double distance) {
        return this.distSqr(vector.getX(), vector.getY(), vector.getZ(), false) < distance * distance;
    }

    public boolean closerThan(Position position, double distance) {
        return this.distSqr(position.x(), position.y(), position.z(), true) < distance * distance;
    }

    /**
     * Calculate squared distance to the given Vector
     */
    public double distSqr(Vec3i vector) {
        return this.distSqr(vector.getX(), vector.getY(), vector.getZ(), true);
    }

    public double distSqr(Position position, boolean useCenter) {
        return this.distSqr(position.x(), position.y(), position.z(), useCenter);
    }

    public double distSqr(double x, double y, double z, boolean useCenter) {
        double d = useCenter ? 0.5 : 0.0;
        double e = this.getX() + d - x;
        double f = this.getY() + d - y;
        double g = this.getZ() + d - z;
        return e * e + f * f + g * g;
    }

    public int distManhattan(Vec3i vector) {
        float f = Math.abs(vector.getX() - this.getX());
        float g = Math.abs(vector.getY() - this.getY());
        float h = Math.abs(vector.getZ() - this.getZ());
        return (int)(f + g + h);
    }

    public int get(Direction.Axis axis) {
        return axis.choose(this.x, this.y, this.z);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("x", this.getX()).add("y", this.getY()).add("z", this.getZ()).toString();
    }

    @Environment(EnvType.CLIENT)
    public String toShortString() {
        return "" + this.getX() + ", " + this.getY() + ", " + this.getZ();
    }
}

