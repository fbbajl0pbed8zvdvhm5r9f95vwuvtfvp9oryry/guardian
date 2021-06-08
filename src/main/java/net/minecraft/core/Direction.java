package net.minecraft.core;

import com.google.common.collect.Iterators;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;

public enum Direction implements StringRepresentable {
    DOWN(0, 1, -1, "down", Direction.AxisDirection.NEGATIVE, Direction.Axis.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "up", Direction.AxisDirection.POSITIVE, Direction.Axis.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "north", Direction.AxisDirection.NEGATIVE, Direction.Axis.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "south", Direction.AxisDirection.POSITIVE, Direction.Axis.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "west", Direction.AxisDirection.NEGATIVE, Direction.Axis.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "east", Direction.AxisDirection.POSITIVE, Direction.Axis.X, new Vec3i(1, 0, 0));

    public static final Codec<Direction> CODEC = StringRepresentable.fromEnum(Direction::values, Direction::byName);
    /**
     * Ordering index for D-U-N-S-W-E
     */
    private final int data3d;
    /**
     * Index of the opposite Direction in the VALUES array
     */
    private final int oppositeIndex;
    /**
     * Ordering index for the HORIZONTALS field (S-W-N-E)
     */
    private final int data2d;
    private final String name;
    private final Direction.Axis axis;
    private final Direction.AxisDirection axisDirection;
    /**
     * Normalized vector that points in the direction of this Direction
     */
    private final Vec3i normal;
    private static final Direction[] VALUES = values();
    private static final Map<String, Direction> BY_NAME = Arrays.stream(VALUES)
        .collect(Collectors.toMap(Direction::getName, direction -> (Direction)direction));
    private static final Direction[] BY_3D_DATA = Arrays.stream(VALUES)
        .sorted(Comparator.comparingInt(direction -> direction.data3d))
        .toArray(Direction[]::new);
    /**
     * All Facings with horizontal axis in order S-W-N-E
     */
    private static final Direction[] BY_2D_DATA = Arrays.stream(VALUES)
        .filter(direction -> direction.getAxis().isHorizontal())
        .sorted(Comparator.comparingInt(direction -> direction.data2d))
        .toArray(Direction[]::new);
    private static final Long2ObjectMap<Direction> BY_NORMAL = Arrays.stream(VALUES)
        .collect(Collectors.toMap(direction -> new BlockPos(direction.getNormal()).asLong(), direction -> (Direction)direction, (direction, direction2) -> {
            throw new IllegalArgumentException("Duplicate keys");
        }, Long2ObjectOpenHashMap::new));

    Direction(int data3d, int oppositeIndex, int data2d, String name, Direction.AxisDirection axisDirection, Direction.Axis axis, Vec3i normal) {
        this.data3d = data3d;
        this.data2d = data2d;
        this.oppositeIndex = oppositeIndex;
        this.name = name;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.normal = normal;
    }

    /**
     * Gets the {@code Direction} values for the provided entity's
     * looking direction. Dependent on yaw and pitch of entity looking.
     */
    public static Direction[] orderedByNearest(Entity entity) {
        float f = entity.getViewXRot(1.0F) * (float) (Math.PI / 180.0);
        float g = -entity.getViewYRot(1.0F) * (float) (Math.PI / 180.0);
        float h = Mth.sin(f);
        float i = Mth.cos(f);
        float j = Mth.sin(g);
        float k = Mth.cos(g);
        boolean bl = j > 0.0F;
        boolean bl2 = h < 0.0F;
        boolean bl3 = k > 0.0F;
        float l = bl ? j : -j;
        float m = bl2 ? -h : h;
        float n = bl3 ? k : -k;
        float o = l * i;
        float p = n * i;
        Direction direction = bl ? EAST : WEST;
        Direction direction2 = bl2 ? UP : DOWN;
        Direction direction3 = bl3 ? SOUTH : NORTH;
        if (l > n) {
            if (m > o) {
                return makeDirectionArray(direction2, direction, direction3);
            } else {
                return p > m ? makeDirectionArray(direction, direction3, direction2) : makeDirectionArray(direction, direction2, direction3);
            }
        } else if (m > p) {
            return makeDirectionArray(direction2, direction3, direction);
        } else {
            return o > m ? makeDirectionArray(direction3, direction, direction2) : makeDirectionArray(direction3, direction2, direction);
        }
    }

    private static Direction[] makeDirectionArray(Direction first, Direction second, Direction third) {
        return new Direction[]{first, second, third, third.getOpposite(), second.getOpposite(), first.getOpposite()};
    }

    public static Direction rotate(Matrix4f matrix, Direction direction) {
        Vec3i vec3i = direction.getNormal();
        Vector4f vector4f = new Vector4f(vec3i.getX(), vec3i.getY(), vec3i.getZ(), 0.0F);
        vector4f.transform(matrix);
        return getNearest(vector4f.x(), vector4f.y(), vector4f.z());
    }

    public Quaternion getRotation() {
        Quaternion quaternion = Vector3f.XP.rotationDegrees(90.0F);
        switch (this) {
            case DOWN:
                return Vector3f.XP.rotationDegrees(180.0F);
            case UP:
                return Quaternion.ONE.copy();
            case NORTH:
                quaternion.mul(Vector3f.ZP.rotationDegrees(180.0F));
                return quaternion;
            case SOUTH:
                return quaternion;
            case WEST:
                quaternion.mul(Vector3f.ZP.rotationDegrees(90.0F));
                return quaternion;
            case EAST:
            default:
                quaternion.mul(Vector3f.ZP.rotationDegrees(-90.0F));
                return quaternion;
        }
    }

    /**
     * @return the index of this Direction (0-5). The order is D-U-N-S-W-E
     */
    public int get3DDataValue() {
        return this.data3d;
    }

    /**
     * @return the index of this horizontal facing (0-3). The order is S-W-N-E
     */
    public int get2DDataValue() {
        return this.data2d;
    }

    public Direction.AxisDirection getAxisDirection() {
        return this.axisDirection;
    }

    public static Direction getFacingAxis(Entity entity, Direction.Axis axis) {
        switch (axis) {
            case X:
                return EAST.isFacingAngle(entity.getViewYRot(1.0F)) ? EAST : WEST;
            case Z:
                return SOUTH.isFacingAngle(entity.getViewYRot(1.0F)) ? SOUTH : NORTH;
            case Y:
            default:
                return entity.getViewXRot(1.0F) < 0.0F ? UP : DOWN;
        }
    }

    /**
     * @return the opposite Direction (e.g. DOWN => UP)
     */
    public Direction getOpposite() {
        return from3DDataValue(this.oppositeIndex);
    }

    public Direction getClockWise(Direction.Axis axis) {
        switch (axis) {
            case X:
                if (this != WEST && this != EAST) {
                    return this.getClockWiseX();
                }

                return this;
            case Z:
                if (this != NORTH && this != SOUTH) {
                    return this.getClockWiseZ();
                }

                return this;
            case Y:
                if (this != UP && this != DOWN) {
                    return this.getClockWise();
                }

                return this;
            default:
                throw new IllegalStateException("Unable to get CW facing for axis " + axis);
        }
    }

    public Direction getCounterClockWise(Direction.Axis axis) {
        switch (axis) {
            case X:
                if (this != WEST && this != EAST) {
                    return this.getCounterClockWiseX();
                }

                return this;
            case Z:
                if (this != NORTH && this != SOUTH) {
                    return this.getCounterClockWiseZ();
                }

                return this;
            case Y:
                if (this != UP && this != DOWN) {
                    return this.getCounterClockWise();
                }

                return this;
            default:
                throw new IllegalStateException("Unable to get CW facing for axis " + axis);
        }
    }

    /**
     * Rotate this Direction around the Y axis clockwise (NORTH => EAST => SOUTH => WEST => NORTH)
     */
    public Direction getClockWise() {
        switch (this) {
            case NORTH:
                return EAST;
            case SOUTH:
                return WEST;
            case WEST:
                return NORTH;
            case EAST:
                return SOUTH;
            default:
                throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
        }
    }

    private Direction getClockWiseX() {
        switch (this) {
            case DOWN:
                return SOUTH;
            case UP:
                return NORTH;
            case NORTH:
                return DOWN;
            case SOUTH:
                return UP;
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + this);
        }
    }

    private Direction getCounterClockWiseX() {
        switch (this) {
            case DOWN:
                return NORTH;
            case UP:
                return SOUTH;
            case NORTH:
                return UP;
            case SOUTH:
                return DOWN;
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + this);
        }
    }

    private Direction getClockWiseZ() {
        switch (this) {
            case DOWN:
                return WEST;
            case UP:
                return EAST;
            case NORTH:
            case SOUTH:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
            case WEST:
                return UP;
            case EAST:
                return DOWN;
        }
    }

    private Direction getCounterClockWiseZ() {
        switch (this) {
            case DOWN:
                return EAST;
            case UP:
                return WEST;
            case NORTH:
            case SOUTH:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
            case WEST:
                return DOWN;
            case EAST:
                return UP;
        }
    }

    /**
     * Rotate this Direction around the Y axis counter-clockwise (NORTH => WEST => SOUTH => EAST => NORTH)
     */
    public Direction getCounterClockWise() {
        switch (this) {
            case NORTH:
                return WEST;
            case SOUTH:
                return EAST;
            case WEST:
                return SOUTH;
            case EAST:
                return NORTH;
            default:
                throw new IllegalStateException("Unable to get CCW facing of " + this);
        }
    }

    /**
     * @return the offset in the x direction
     */
    public int getStepX() {
        return this.normal.getX();
    }

    /**
     * @return the offset in the y direction
     */
    public int getStepY() {
        return this.normal.getY();
    }

    /**
     * @return the offset in the z direction
     */
    public int getStepZ() {
        return this.normal.getZ();
    }

    public Vector3f step() {
        return new Vector3f(this.getStepX(), this.getStepY(), this.getStepZ());
    }

    public String getName() {
        return this.name;
    }

    public Direction.Axis getAxis() {
        return this.axis;
    }

    /**
     * @return the Direction specified by the given name or null if no such Direction exists
     */
    @Nullable
    public static Direction byName(@Nullable String name) {
        return name == null ? null : BY_NAME.get(name.toLowerCase(Locale.ROOT));
    }

    /**
     * @return the {@code Direction} corresponding to the given index (0-5). Out of bounds values are wrapped around. The order is D-U-N-S-W-E.
     * @see #get3DDataValue
     */
    public static Direction from3DDataValue(int index) {
        return BY_3D_DATA[Mth.abs(index % BY_3D_DATA.length)];
    }

    /**
     * @return the Direction corresponding to the given horizontal index (0-3). Out of bounds values are wrapped around. The order is S-W-N-E.
     * @see #get2DDataValue
     */
    public static Direction from2DDataValue(int horizontalIndex) {
        return BY_2D_DATA[Mth.abs(horizontalIndex % BY_2D_DATA.length)];
    }

    @Nullable
    public static Direction fromNormal(BlockPos normal) {
        return BY_NORMAL.get(normal.asLong());
    }

    @Nullable
    public static Direction fromNormal(int x, int y, int z) {
        return BY_NORMAL.get(BlockPos.asLong(x, y, z));
    }

    /**
     * @return the Direction corresponding to the given angle in degrees (0-360). Out of bounds values are wrapped around. An angle of 0 is SOUTH, an angle of 90 would be WEST.
     */
    public static Direction fromYRot(double angle) {
        return from2DDataValue(Mth.floor(angle / 90.0 + 0.5) & 3);
    }

    public static Direction fromAxisAndDirection(Direction.Axis axis, Direction.AxisDirection axisDirection) {
        switch (axis) {
            case X:
                return axisDirection == Direction.AxisDirection.POSITIVE ? EAST : WEST;
            case Z:
            default:
                return axisDirection == Direction.AxisDirection.POSITIVE ? SOUTH : NORTH;
            case Y:
                return axisDirection == Direction.AxisDirection.POSITIVE ? UP : DOWN;
        }
    }

    /**
     * @return the angle in degrees corresponding to this Direction.
     * @see #fromYRot
     */
    public float toYRot() {
        return (this.data2d & 3) * 90;
    }

    public static Direction getRandom(Random random) {
        return Util.getRandom(VALUES, random);
    }

    public static Direction getNearest(double x, double y, double z) {
        return getNearest((float)x, (float)y, (float)z);
    }

    public static Direction getNearest(float x, float y, float z) {
        Direction direction = NORTH;
        float f = Float.MIN_VALUE;

        for (Direction direction2 : VALUES) {
            float g = x * direction2.normal.getX() + y * direction2.normal.getY() + z * direction2.normal.getZ();
            if (g > f) {
                f = g;
                direction = direction2;
            }
        }

        return direction;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static Direction get(Direction.AxisDirection axisDirection, Direction.Axis axis) {
        for (Direction direction : VALUES) {
            if (direction.getAxisDirection() == axisDirection && direction.getAxis() == axis) {
                return direction;
            }
        }

        throw new IllegalArgumentException("No such direction: " + axisDirection + " " + axis);
    }

    /**
     * @return the normalized Vector that points in the direction of this Direction.
     */
    public Vec3i getNormal() {
        return this.normal;
    }

    public boolean isFacingAngle(float degrees) {
        float f = degrees * (float) (Math.PI / 180.0);
        float g = -Mth.sin(f);
        float h = Mth.cos(f);
        return this.normal.getX() * g + this.normal.getZ() * h > 0.0F;
    }

    public enum Axis implements StringRepresentable, Predicate<Direction> {
        X("x") {
            @Override
            public int choose(int x, int y, int z) {
                return x;
            }

            @Override
            public double choose(double x, double y, double z) {
                return x;
            }
        },
        Y("y") {
            @Override
            public int choose(int x, int y, int z) {
                return y;
            }

            @Override
            public double choose(double x, double y, double z) {
                return y;
            }
        },
        Z("z") {
            @Override
            public int choose(int x, int y, int z) {
                return z;
            }

            @Override
            public double choose(double x, double y, double z) {
                return z;
            }
        };

        public static final Direction.Axis[] VALUES = values();
        public static final Codec<Direction.Axis> CODEC = StringRepresentable.fromEnum(Direction.Axis::values, Direction.Axis::byName);
        private static final Map<String, Direction.Axis> BY_NAME = Arrays.stream(VALUES)
            .collect(Collectors.toMap(Direction.Axis::getName, axis -> (Direction.Axis)axis));
        private final String name;

        Axis(String name) {
            this.name = name;
        }

        /**
         * @return the Axis specified by the given name or {@code null} if no such Axis exists
         */
        @Nullable
        public static Direction.Axis byName(String name) {
            return BY_NAME.get(name.toLowerCase(Locale.ROOT));
        }

        public String getName() {
            return this.name;
        }

        public boolean isVertical() {
            return this == Y;
        }

        /**
         * @return whether this Axis is on the horizontal plane (true for X and Z)
         */
        public boolean isHorizontal() {
            return this == X || this == Z;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public static Direction.Axis getRandom(Random random) {
            return Util.getRandom(VALUES, random);
        }

        public boolean test(@Nullable Direction direction) {
            return direction != null && direction.getAxis() == this;
        }

        /**
         * @return this Axis' Plane (VERTICAL for Y, HORIZONTAL for X and Z)
         */
        public Direction.Plane getPlane() {
            switch (this) {
                case X:
                case Z:
                    return Direction.Plane.HORIZONTAL;
                case Y:
                    return Direction.Plane.VERTICAL;
                default:
                    throw new Error("Someone's been tampering with the universe!");
            }
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public abstract int choose(int x, int y, int z);

        public abstract double choose(double x, double y, double z);
    }

    public enum AxisDirection {
        POSITIVE(1, "Towards positive"),
        NEGATIVE(-1, "Towards negative");

        private final int step;
        private final String name;

        AxisDirection(int step, String name) {
            this.step = step;
            this.name = name;
        }

        /**
         * @return the offset for this AxisDirection. 1 for POSITIVE, -1 for NEGATIVE
         */
        public int getStep() {
            return this.step;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public Direction.AxisDirection opposite() {
            return this == POSITIVE ? NEGATIVE : POSITIVE;
        }
    }

    public enum Plane implements Iterable<Direction>, Predicate<Direction> {
        HORIZONTAL(new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}, new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}),
        VERTICAL(new Direction[]{Direction.UP, Direction.DOWN}, new Direction.Axis[]{Direction.Axis.Y});

        private final Direction[] faces;
        private final Direction.Axis[] axis;

        Plane(Direction[] faces, Direction.Axis[] axis) {
            this.faces = faces;
            this.axis = axis;
        }

        /**
         * Choose a random Direction from this Plane using the given Random
         */
        public Direction getRandomDirection(Random random) {
            return Util.getRandom(this.faces, random);
        }

        public Direction.Axis getRandomAxis(Random random) {
            return Util.getRandom(this.axis, random);
        }

        public boolean test(@Nullable Direction direction) {
            return direction != null && direction.getAxis().getPlane() == this;
        }

        @Override
        public Iterator<Direction> iterator() {
            return Iterators.forArray(this.faces);
        }

        public Stream<Direction> stream() {
            return Arrays.stream(this.faces);
        }
    }
}

