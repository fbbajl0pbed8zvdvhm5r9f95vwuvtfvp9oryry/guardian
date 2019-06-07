package net.minecraft.util.math;

import com.google.common.collect.Iterators;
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
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.StringSerializable;

public enum Direction implements StringSerializable {
    DOWN(0, 1, -1, "down", Direction.AxisDirection.NEGATIVE, Direction.Axis.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "up", Direction.AxisDirection.POSITIVE, Direction.Axis.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "north", Direction.AxisDirection.NEGATIVE, Direction.Axis.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "south", Direction.AxisDirection.POSITIVE, Direction.Axis.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "west", Direction.AxisDirection.NEGATIVE, Direction.Axis.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "east", Direction.AxisDirection.POSITIVE, Direction.Axis.X, new Vec3i(1, 0, 0));

    private final int id;
    private final int opposite;
    private final int idHorizontal;
    private final String key;
    private final Direction.Axis axis;
    private final Direction.AxisDirection axisDir;
    private final Vec3i normal;
    private static final Direction[] ALL = values();
    private static final Map<String, Direction> BY_KEY = Arrays.stream(ALL).collect(Collectors.toMap(Direction::getKey, direction -> (Direction)direction));
    private static final Direction[] BY_ID = Arrays.stream(ALL).sorted(Comparator.comparingInt(direction -> direction.id)).toArray(Direction[]::new);
    private static final Direction[] BY_ID_HORIZONTAL = Arrays.stream(ALL)
        .filter(direction -> direction.getAxis().isHorizontal())
        .sorted(Comparator.comparingInt(direction -> direction.idHorizontal))
        .toArray(Direction[]::new);
    private static final Long2ObjectMap<Direction> f_65559930 = Arrays.stream(ALL)
        .collect(Collectors.toMap(direction -> new BlockPos(direction.getNormal()).toLong(), direction -> (Direction)direction, (direction, direction2) -> {
            throw new IllegalArgumentException("Duplicate keys");
        }, Long2ObjectOpenHashMap::new));

    Direction(int i, int j, int k, String string, Direction.AxisDirection axisDirection, Direction.Axis axis, Vec3i vec3i) {
        this.id = i;
        this.idHorizontal = k;
        this.opposite = j;
        this.key = string;
        this.axis = axis;
        this.axisDir = axisDirection;
        this.normal = vec3i;
    }

    public static Direction[] getFacingOrder(Entity entity) {
        float f = entity.getPitch(1.0F) * (float) (Math.PI / 180.0);
        float g = -entity.getYaw(1.0F) * (float) (Math.PI / 180.0);
        float h = MathHelper.sin(f);
        float i = MathHelper.cos(f);
        float j = MathHelper.sin(g);
        float k = MathHelper.cos(g);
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
                return buildArray(direction2, direction, direction3);
            } else {
                return p > m ? buildArray(direction, direction3, direction2) : buildArray(direction, direction2, direction3);
            }
        } else if (m > p) {
            return buildArray(direction2, direction3, direction);
        } else {
            return o > m ? buildArray(direction3, direction, direction2) : buildArray(direction3, direction2, direction);
        }
    }

    private static Direction[] buildArray(Direction direction, Direction direction2, Direction direction3) {
        return new Direction[]{direction, direction2, direction3, direction3.getOpposite(), direction2.getOpposite(), direction.getOpposite()};
    }

    public int getId() {
        return this.id;
    }

    public int getIdHorizontal() {
        return this.idHorizontal;
    }

    public Direction.AxisDirection getAxisDirection() {
        return this.axisDir;
    }

    public Direction getOpposite() {
        return byId(this.opposite);
    }

    @Environment(EnvType.CLIENT)
    public Direction clockwise(Direction.Axis axis) {
        switch (axis) {
            case X:
                if (this != WEST && this != EAST) {
                    return this.clockwiseX();
                }

                return this;
            case Y:
                if (this != UP && this != DOWN) {
                    return this.clockwiseY();
                }

                return this;
            case Z:
                if (this != NORTH && this != SOUTH) {
                    return this.clockwiseZ();
                }

                return this;
            default:
                throw new IllegalStateException("Unable to get CW facing for axis " + axis);
        }
    }

    public Direction clockwiseY() {
        switch (this) {
            case NORTH:
                return EAST;
            case EAST:
                return SOUTH;
            case SOUTH:
                return WEST;
            case WEST:
                return NORTH;
            default:
                throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
        }
    }

    public Direction counterClockwiseY() {
        switch (this) {
            case NORTH:
                return WEST;
            case EAST:
                return NORTH;
            case SOUTH:
                return EAST;
            case WEST:
                return SOUTH;
            default:
                throw new IllegalStateException("Unable to get CCW facing of " + this);
        }
    }

    @Environment(EnvType.CLIENT)
    private Direction clockwiseX() {
        switch (this) {
            case NORTH:
                return DOWN;
            case EAST:
            case WEST:
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + this);
            case SOUTH:
                return UP;
            case UP:
                return NORTH;
            case DOWN:
                return SOUTH;
        }
    }

    @Environment(EnvType.CLIENT)
    private Direction clockwiseZ() {
        switch (this) {
            case EAST:
                return DOWN;
            case SOUTH:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
            case WEST:
                return UP;
            case UP:
                return EAST;
            case DOWN:
                return WEST;
        }
    }

    public int getOffsetX() {
        return this.axis == Direction.Axis.X ? this.axisDir.getOffset() : 0;
    }

    public int getOffsetY() {
        return this.axis == Direction.Axis.Y ? this.axisDir.getOffset() : 0;
    }

    public int getOffsetZ() {
        return this.axis == Direction.Axis.Z ? this.axisDir.getOffset() : 0;
    }

    public String getKey() {
        return this.key;
    }

    public Direction.Axis getAxis() {
        return this.axis;
    }

    public static Direction byId(int i) {
        return BY_ID[MathHelper.abs(i % BY_ID.length)];
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Direction byKey(@Nullable String string) {
        return string == null ? null : BY_KEY.get(string.toLowerCase(Locale.ROOT));
    }

    public static Direction byIdHorizontal(int i) {
        return BY_ID_HORIZONTAL[MathHelper.abs(i % BY_ID_HORIZONTAL.length)];
    }

    @Nullable
    public static Direction m_03449521(int i, int j, int k) {
        return f_65559930.get(BlockPos.toLong(i, j, k));
    }

    public static Direction byRotation(double d) {
        return byIdHorizontal(MathHelper.floor(d / 90.0 + 0.5) & 3);
    }

    public static Direction of(Direction.Axis axis, Direction.AxisDirection axisDirection) {
        switch (axis) {
            case X:
                return axisDirection == Direction.AxisDirection.POSITIVE ? EAST : WEST;
            case Y:
                return axisDirection == Direction.AxisDirection.POSITIVE ? UP : DOWN;
            case Z:
            default:
                return axisDirection == Direction.AxisDirection.POSITIVE ? SOUTH : NORTH;
        }
    }

    public float getRotation() {
        return (this.idHorizontal & 3) * 90;
    }

    public static Direction pick(Random random) {
        return values()[random.nextInt(values().length)];
    }

    public static Direction getNearest(double d, double e, double f) {
        return getNearest((float)d, (float)e, (float)f);
    }

    public static Direction getNearest(float f, float g, float h) {
        Direction direction = NORTH;
        float i = Float.MIN_VALUE;

        for (Direction direction2 : ALL) {
            float j = f * direction2.normal.getX() + g * direction2.normal.getY() + h * direction2.normal.getZ();
            if (j > i) {
                i = j;
                direction = direction2;
            }
        }

        return direction;
    }

    @Override
    public String toString() {
        return this.key;
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    public static Direction of(Direction.AxisDirection axisDirection, Direction.Axis axis) {
        for (Direction direction : values()) {
            if (direction.getAxisDirection() == axisDirection && direction.getAxis() == axis) {
                return direction;
            }
        }

        throw new IllegalArgumentException("No such direction: " + axisDirection + " " + axis);
    }

    public Vec3i getNormal() {
        return this.normal;
    }

    public enum Axis implements StringSerializable, Predicate<Direction> {
        X("x") {
            @Override
            public int choose(int i, int j, int k) {
                return i;
            }

            @Override
            public double choose(double d, double e, double f) {
                return d;
            }
        },
        Y("y") {
            @Override
            public int choose(int i, int j, int k) {
                return j;
            }

            @Override
            public double choose(double d, double e, double f) {
                return e;
            }
        },
        Z("z") {
            @Override
            public int choose(int i, int j, int k) {
                return k;
            }

            @Override
            public double choose(double d, double e, double f) {
                return f;
            }
        };

        private static final Map<String, Direction.Axis> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(Direction.Axis::getName, axis -> (Direction.Axis)axis));
        private final String name;

        Axis(String string) {
            this.name = string;
        }

        @Nullable
        @Environment(EnvType.CLIENT)
        public static Direction.Axis byName(String string) {
            return BY_NAME.get(string.toLowerCase(Locale.ROOT));
        }

        public String getName() {
            return this.name;
        }

        public boolean isVertical() {
            return this == Y;
        }

        public boolean isHorizontal() {
            return this == X || this == Z;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public static Direction.Axis m_52709828(Random random) {
            return values()[random.nextInt(values().length)];
        }

        public boolean test(@Nullable Direction direction) {
            return direction != null && direction.getAxis() == this;
        }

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
        public String serializeToString() {
            return this.name;
        }

        public abstract int choose(int i, int j, int k);

        public abstract double choose(double d, double e, double f);
    }

    public enum AxisDirection {
        POSITIVE(1, "Towards positive"),
        NEGATIVE(-1, "Towards negative");

        private final int offset;
        private final String description;

        AxisDirection(int i, String string) {
            this.offset = i;
            this.description = string;
        }

        public int getOffset() {
            return this.offset;
        }

        @Override
        public String toString() {
            return this.description;
        }
    }

    public enum Plane implements Iterable<Direction>, Predicate<Direction> {
        HORIZONTAL(new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}, new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}),
        VERTICAL(new Direction[]{Direction.UP, Direction.DOWN}, new Direction.Axis[]{Direction.Axis.Y});

        private final Direction[] directions;
        private final Direction.Axis[] axes;

        Plane(Direction[] directions, Direction.Axis[] axiss) {
            this.directions = directions;
            this.axes = axiss;
        }

        public Direction pick(Random random) {
            return this.directions[random.nextInt(this.directions.length)];
        }

        public boolean test(@Nullable Direction direction) {
            return direction != null && direction.getAxis().getPlane() == this;
        }

        @Override
        public Iterator<Direction> iterator() {
            return Iterators.forArray(this.directions);
        }
    }
}

