package net.minecraft.util.math;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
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
    private static final Direction[] ALL = new Direction[6];
    private static final Direction[] BY_ID_HORIZONTAL = new Direction[4];
    private static final Map<String, Direction> BY_KEY = Maps.newHashMap();

    Direction(int i, int j, int k, String string, Direction.AxisDirection axisDirection, Direction.Axis axis, Vec3i vec3i) {
        this.id = i;
        this.idHorizontal = k;
        this.opposite = j;
        this.key = string;
        this.axis = axis;
        this.axisDir = axisDirection;
        this.normal = vec3i;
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
        return ALL[MathHelper.abs(i % ALL.length)];
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Direction byKey(String string) {
        return string == null ? null : BY_KEY.get(string.toLowerCase(Locale.ROOT));
    }

    public static Direction byIdHorizontal(int i) {
        return BY_ID_HORIZONTAL[MathHelper.abs(i % BY_ID_HORIZONTAL.length)];
    }

    public static Direction byRotation(double d) {
        return byIdHorizontal(MathHelper.floor(d / 90.0 + 0.5) & 3);
    }

    public float getRotation() {
        return (this.idHorizontal & 3) * 90;
    }

    public static Direction pick(Random random) {
        return values()[random.nextInt(values().length)];
    }

    @Environment(EnvType.CLIENT)
    public static Direction getNearest(float f, float g, float h) {
        Direction direction = NORTH;
        float i = Float.MIN_VALUE;

        for (Direction direction2 : values()) {
            float l = f * direction2.normal.getX() + g * direction2.normal.getY() + h * direction2.normal.getZ();
            if (l > i) {
                i = l;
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

    public static Direction nearest(BlockPos blockPos, LivingEntity livingEntity) {
        if (Math.abs(livingEntity.x - (blockPos.getX() + 0.5F)) < 2.0 && Math.abs(livingEntity.z - (blockPos.getZ() + 0.5F)) < 2.0) {
            double d = livingEntity.y + livingEntity.getEyeHeight();
            if (d - blockPos.getY() > 2.0) {
                return UP;
            }

            if (blockPos.getY() - d > 0.0) {
                return DOWN;
            }
        }

        return livingEntity.getHorizontalFacing().getOpposite();
    }

    @Environment(EnvType.CLIENT)
    public Vec3i getNormal() {
        return this.normal;
    }

    static {
        for (Direction direction : values()) {
            ALL[direction.id] = direction;
            if (direction.getAxis().isHorizontal()) {
                BY_ID_HORIZONTAL[direction.idHorizontal] = direction;
            }

            BY_KEY.put(direction.getKey().toLowerCase(Locale.ROOT), direction);
        }
    }

    public enum Axis implements Predicate<Direction>, StringSerializable {
        X("x", Direction.Plane.HORIZONTAL),
        Y("y", Direction.Plane.VERTICAL),
        Z("z", Direction.Plane.HORIZONTAL);

        private static final Map<String, Direction.Axis> BY_NAME = Maps.newHashMap();
        private final String name;
        private final Direction.Plane plane;

        Axis(String string, Direction.Plane plane) {
            this.name = string;
            this.plane = plane;
        }

        @Nullable
        @Environment(EnvType.CLIENT)
        public static Direction.Axis byName(String string) {
            return string == null ? null : BY_NAME.get(string.toLowerCase(Locale.ROOT));
        }

        public String getName() {
            return this.name;
        }

        public boolean isVertical() {
            return this.plane == Direction.Plane.VERTICAL;
        }

        public boolean isHorizontal() {
            return this.plane == Direction.Plane.HORIZONTAL;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public boolean apply(@Nullable Direction direction) {
            return direction != null && direction.getAxis() == this;
        }

        public Direction.Plane getPlane() {
            return this.plane;
        }

        @Override
        public String serializeToString() {
            return this.name;
        }

        static {
            for (Direction.Axis axis : values()) {
                BY_NAME.put(axis.getName().toLowerCase(Locale.ROOT), axis);
            }
        }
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

    public enum Plane implements Predicate<Direction>, Iterable<Direction> {
        HORIZONTAL,
        VERTICAL;

        public Direction[] get() {
            switch (this) {
                case HORIZONTAL:
                    return new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
                case VERTICAL:
                    return new Direction[]{Direction.UP, Direction.DOWN};
                default:
                    throw new Error("Someone's been tampering with the universe!");
            }
        }

        public Direction pick(Random random) {
            Direction[] directions = this.get();
            return directions[random.nextInt(directions.length)];
        }

        public boolean apply(@Nullable Direction direction) {
            return direction != null && direction.getAxis().getPlane() == this;
        }

        @Override
        public Iterator<Direction> iterator() {
            return Iterators.forArray(this.get());
        }
    }
}

