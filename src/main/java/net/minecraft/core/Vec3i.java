package net.minecraft.core;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import java.util.stream.IntStream;
import javax.annotation.concurrent.Immutable;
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

    private static Function<Vec3i, DataResult<Vec3i>> checkOffsetAxes(int i) {
        return vec3i -> Math.abs(vec3i.getX()) < i && Math.abs(vec3i.getY()) < i && Math.abs(vec3i.getZ()) < i
            ? DataResult.success(vec3i)
            : DataResult.error("Position out of range, expected at most " + i + ": " + vec3i);
    }

    public static Codec<Vec3i> offsetCodec(int i) {
        return CODEC.flatXmap(checkOffsetAxes(i), checkOffsetAxes(i));
    }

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
        } else if (!(other instanceof Vec3i vec3i)) {
            return false;
        } else if (this.getX() != vec3i.getX()) {
            return false;
        } else {
            return this.getY() != vec3i.getY() ? false : this.getZ() == vec3i.getZ();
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

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    protected Vec3i setX(int x) {
        this.x = x;
        return this;
    }

    protected Vec3i setY(int y) {
        this.y = y;
        return this;
    }

    protected Vec3i setZ(int z) {
        this.z = z;
        return this;
    }

    public Vec3i offset(double dx, double dy, double dz) {
        return dx == 0.0 && dy == 0.0 && dz == 0.0 ? this : new Vec3i(this.getX() + dx, this.getY() + dy, this.getZ() + dz);
    }

    public Vec3i offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? this : new Vec3i(this.getX() + dx, this.getY() + dy, this.getZ() + dz);
    }

    public Vec3i offset(Vec3i vector) {
        return this.offset(vector.getX(), vector.getY(), vector.getZ());
    }

    public Vec3i subtract(Vec3i vec) {
        return this.offset(-vec.getX(), -vec.getY(), -vec.getZ());
    }

    public Vec3i multiply(int scalar) {
        if (scalar == 1) {
            return this;
        } else {
            return scalar == 0 ? ZERO : new Vec3i(this.getX() * scalar, this.getY() * scalar, this.getZ() * scalar);
        }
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

    public Vec3i north() {
        return this.north(1);
    }

    public Vec3i north(int distance) {
        return this.relative(Direction.NORTH, distance);
    }

    public Vec3i south() {
        return this.south(1);
    }

    public Vec3i south(int distance) {
        return this.relative(Direction.SOUTH, distance);
    }

    public Vec3i west() {
        return this.west(1);
    }

    public Vec3i west(int distance) {
        return this.relative(Direction.WEST, distance);
    }

    public Vec3i east() {
        return this.east(1);
    }

    public Vec3i east(int distance) {
        return this.relative(Direction.EAST, distance);
    }

    public Vec3i relative(Direction direction) {
        return this.relative(direction, 1);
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

    public Vec3i relative(Direction.Axis axis, int distance) {
        if (distance == 0) {
            return this;
        }

        int i = axis == Direction.Axis.X ? distance : 0;
        int j = axis == Direction.Axis.Y ? distance : 0;
        int k = axis == Direction.Axis.Z ? distance : 0;
        return new Vec3i(this.getX() + i, this.getY() + j, this.getZ() + k);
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

    public double distSqr(Vec3i vector, boolean useCenter) {
        return this.distSqr(vector.x, vector.y, vector.z, useCenter);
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

    public String toShortString() {
        return this.getX() + ", " + this.getY() + ", " + this.getZ();
    }
}

