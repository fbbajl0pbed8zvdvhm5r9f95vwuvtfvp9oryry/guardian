package net.minecraft.core;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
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
    public static final Codec<Direction> VERTICAL_CODEC = CODEC.flatXmap(Direction::verifyVertical, Direction::verifyVertical);
    private final int data3d;
    private final int oppositeIndex;
    private final int data2d;
    private final String name;
    private final Axis axis;
    private final AxisDirection axisDirection;
    private final Vec3i normal;
    private static final Direction[] VALUES = values();
    private static final Map<String, Direction> BY_NAME = (Map)Arrays.stream(VALUES).collect(Collectors.toMap(Direction::getName, (direction) -> {
        return direction;
    }));
    private static final Direction[] BY_3D_DATA = (Direction[])Arrays.stream(VALUES).sorted(Comparator.comparingInt((direction) -> {
        return direction.data3d;
    })).toArray((i) -> {
        return new Direction[i];
    });
    private static final Direction[] BY_2D_DATA = (Direction[])Arrays.stream(VALUES).filter((direction) -> {
        return direction.getAxis().isHorizontal();
    }).sorted(Comparator.comparingInt((direction) -> {
        return direction.data2d;
    })).toArray((i) -> {
        return new Direction[i];
    });
    private static final Long2ObjectMap<Direction> BY_NORMAL = (Long2ObjectMap)Arrays.stream(VALUES).collect(Collectors.toMap((direction) -> {
        return (new BlockPos(direction.getNormal())).asLong();
    }, (direction) -> {
        return direction;
    }, (direction, direction2) -> {
        throw new IllegalArgumentException("Duplicate keys");
    }, Long2ObjectOpenHashMap::new));

    private Direction(int i, int j, int k, String string, AxisDirection axisDirection, Axis axis, Vec3i vec3i) {
        this.data3d = i;
        this.data2d = k;
        this.oppositeIndex = j;
        this.name = string;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.normal = vec3i;
    }

    public static Direction[] orderedByNearest(Entity entity) {
        float f = entity.getViewXRot(1.0F) * 0.017453292F;
        float g = -entity.getViewYRot(1.0F) * 0.017453292F;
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

    private static Direction[] makeDirectionArray(Direction direction, Direction direction2, Direction direction3) {
        return new Direction[]{direction, direction2, direction3, direction3.getOpposite(), direction2.getOpposite(), direction.getOpposite()};
    }

    public static Direction rotate(Matrix4f matrix4f, Direction direction) {
        Vec3i vec3i = direction.getNormal();
        Vector4f vector4f = new Vector4f((float)vec3i.getX(), (float)vec3i.getY(), (float)vec3i.getZ(), 0.0F);
        vector4f.transform(matrix4f);
        return getNearest(vector4f.x(), vector4f.y(), vector4f.z());
    }

    public static Collection<Direction> allShuffled(Random random) {
        List<Direction> list = Lists.newArrayList((Object[])values());
        Collections.shuffle(list, random);
        return list;
    }

    public static Stream<Direction> stream() {
        return Stream.of(VALUES);
    }

    public Quaternion getRotation() {
        Quaternion quaternion = Vector3f.XP.rotationDegrees(90.0F);
        Quaternion var10000;
        switch (this) {
            case DOWN:
                var10000 = Vector3f.XP.rotationDegrees(180.0F);
                break;
            case UP:
                var10000 = Quaternion.ONE.copy();
                break;
            case NORTH:
                quaternion.mul(Vector3f.ZP.rotationDegrees(180.0F));
                var10000 = quaternion;
                break;
            case SOUTH:
                var10000 = quaternion;
                break;
            case WEST:
                quaternion.mul(Vector3f.ZP.rotationDegrees(90.0F));
                var10000 = quaternion;
                break;
            case EAST:
                quaternion.mul(Vector3f.ZP.rotationDegrees(-90.0F));
                var10000 = quaternion;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public int get3DDataValue() {
        return this.data3d;
    }

    public int get2DDataValue() {
        return this.data2d;
    }

    public AxisDirection getAxisDirection() {
        return this.axisDirection;
    }

    public static Direction getFacingAxis(Entity entity, Axis axis) {
        Direction var10000;
        switch (axis) {
            case X:
                var10000 = EAST.isFacingAngle(entity.getViewYRot(1.0F)) ? EAST : WEST;
                break;
            case Z:
                var10000 = SOUTH.isFacingAngle(entity.getViewYRot(1.0F)) ? SOUTH : NORTH;
                break;
            case Y:
                var10000 = entity.getViewXRot(1.0F) < 0.0F ? UP : DOWN;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public Direction getOpposite() {
        return from3DDataValue(this.oppositeIndex);
    }

    public Direction getClockWise(Axis axis) {
        Direction var10000;
        switch (axis) {
            case X:
                var10000 = this != WEST && this != EAST ? this.getClockWiseX() : this;
                break;
            case Z:
                var10000 = this != NORTH && this != SOUTH ? this.getClockWiseZ() : this;
                break;
            case Y:
                var10000 = this != UP && this != DOWN ? this.getClockWise() : this;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public Direction getCounterClockWise(Axis axis) {
        Direction var10000;
        switch (axis) {
            case X:
                var10000 = this != WEST && this != EAST ? this.getCounterClockWiseX() : this;
                break;
            case Z:
                var10000 = this != NORTH && this != SOUTH ? this.getCounterClockWiseZ() : this;
                break;
            case Y:
                var10000 = this != UP && this != DOWN ? this.getCounterClockWise() : this;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public Direction getClockWise() {
        Direction var10000;
        switch (this) {
            case NORTH:
                var10000 = EAST;
                break;
            case SOUTH:
                var10000 = WEST;
                break;
            case WEST:
                var10000 = NORTH;
                break;
            case EAST:
                var10000 = SOUTH;
                break;
            default:
                throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
        }

        return var10000;
    }

    private Direction getClockWiseX() {
        Direction var10000;
        switch (this) {
            case DOWN:
                var10000 = SOUTH;
                break;
            case UP:
                var10000 = NORTH;
                break;
            case NORTH:
                var10000 = DOWN;
                break;
            case SOUTH:
                var10000 = UP;
                break;
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + this);
        }

        return var10000;
    }

    private Direction getCounterClockWiseX() {
        Direction var10000;
        switch (this) {
            case DOWN:
                var10000 = NORTH;
                break;
            case UP:
                var10000 = SOUTH;
                break;
            case NORTH:
                var10000 = UP;
                break;
            case SOUTH:
                var10000 = DOWN;
                break;
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + this);
        }

        return var10000;
    }

    private Direction getClockWiseZ() {
        Direction var10000;
        switch (this) {
            case DOWN:
                var10000 = WEST;
                break;
            case UP:
                var10000 = EAST;
                break;
            case NORTH:
            case SOUTH:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
            case WEST:
                var10000 = UP;
                break;
            case EAST:
                var10000 = DOWN;
        }

        return var10000;
    }

    private Direction getCounterClockWiseZ() {
        Direction var10000;
        switch (this) {
            case DOWN:
                var10000 = EAST;
                break;
            case UP:
                var10000 = WEST;
                break;
            case NORTH:
            case SOUTH:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
            case WEST:
                var10000 = DOWN;
                break;
            case EAST:
                var10000 = UP;
        }

        return var10000;
    }

    public Direction getCounterClockWise() {
        Direction var10000;
        switch (this) {
            case NORTH:
                var10000 = WEST;
                break;
            case SOUTH:
                var10000 = EAST;
                break;
            case WEST:
                var10000 = SOUTH;
                break;
            case EAST:
                var10000 = NORTH;
                break;
            default:
                throw new IllegalStateException("Unable to get CCW facing of " + this);
        }

        return var10000;
    }

    public int getStepX() {
        return this.normal.getX();
    }

    public int getStepY() {
        return this.normal.getY();
    }

    public int getStepZ() {
        return this.normal.getZ();
    }

    public Vector3f step() {
        return new Vector3f((float)this.getStepX(), (float)this.getStepY(), (float)this.getStepZ());
    }

    public String getName() {
        return this.name;
    }

    public Axis getAxis() {
        return this.axis;
    }

    @Nullable
    public static Direction byName(@Nullable String string) {
        return string == null ? null : (Direction)BY_NAME.get(string.toLowerCase(Locale.ROOT));
    }

    public static Direction from3DDataValue(int i) {
        return BY_3D_DATA[Mth.abs(i % BY_3D_DATA.length)];
    }

    public static Direction from2DDataValue(int i) {
        return BY_2D_DATA[Mth.abs(i % BY_2D_DATA.length)];
    }

    @Nullable
    public static Direction fromNormal(BlockPos blockPos) {
        return (Direction)BY_NORMAL.get(blockPos.asLong());
    }

    @Nullable
    public static Direction fromNormal(int i, int j, int k) {
        return (Direction)BY_NORMAL.get(BlockPos.asLong(i, j, k));
    }

    public static Direction fromYRot(double d) {
        return from2DDataValue(Mth.floor(d / 90.0 + 0.5) & 3);
    }

    public static Direction fromAxisAndDirection(Axis axis, AxisDirection axisDirection) {
        Direction var10000;
        switch (axis) {
            case X:
                var10000 = axisDirection == Direction.AxisDirection.POSITIVE ? EAST : WEST;
                break;
            case Z:
                var10000 = axisDirection == Direction.AxisDirection.POSITIVE ? SOUTH : NORTH;
                break;
            case Y:
                var10000 = axisDirection == Direction.AxisDirection.POSITIVE ? UP : DOWN;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public float toYRot() {
        return (float)((this.data2d & 3) * 90);
    }

    public static Direction getRandom(Random random) {
        return (Direction)Util.getRandom((Object[])VALUES, random);
    }

    public static Direction getNearest(double d, double e, double f) {
        return getNearest((float)d, (float)e, (float)f);
    }

    public static Direction getNearest(float f, float g, float h) {
        Direction direction = NORTH;
        float i = Float.MIN_VALUE;
        Direction[] var5 = VALUES;
        int var6 = var5.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            Direction direction2 = var5[var7];
            float j = f * (float)direction2.normal.getX() + g * (float)direction2.normal.getY() + h * (float)direction2.normal.getZ();
            if (j > i) {
                i = j;
                direction = direction2;
            }
        }

        return direction;
    }

    public String toString() {
        return this.name;
    }

    public String getSerializedName() {
        return this.name;
    }

    private static DataResult<Direction> verifyVertical(Direction direction) {
        return direction.getAxis().isVertical() ? DataResult.success(direction) : DataResult.error("Expected a vertical direction");
    }

    public static Direction get(AxisDirection axisDirection, Axis axis) {
        Direction[] var2 = VALUES;
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Direction direction = var2[var4];
            if (direction.getAxisDirection() == axisDirection && direction.getAxis() == axis) {
                return direction;
            }
        }

        throw new IllegalArgumentException("No such direction: " + axisDirection + " " + axis);
    }

    public Vec3i getNormal() {
        return this.normal;
    }

    public boolean isFacingAngle(float f) {
        float g = f * 0.017453292F;
        float h = -Mth.sin(g);
        float i = Mth.cos(g);
        return (float)this.normal.getX() * h + (float)this.normal.getZ() * i > 0.0F;
    }

    public static enum Axis implements StringRepresentable, Predicate<Direction> {
        X("x") {
            public int choose(int i, int j, int k) {
                return i;
            }

            public double choose(double d, double e, double f) {
                return d;
            }
        },
        Y("y") {
            public int choose(int i, int j, int k) {
                return j;
            }

            public double choose(double d, double e, double f) {
                return e;
            }
        },
        Z("z") {
            public int choose(int i, int j, int k) {
                return k;
            }

            public double choose(double d, double e, double f) {
                return f;
            }
        };

        public static final Axis[] VALUES = values();
        public static final Codec<Axis> CODEC = StringRepresentable.fromEnum(Axis::values, Axis::byName);
        private static final Map<String, Axis> BY_NAME = (Map)Arrays.stream(VALUES).collect(Collectors.toMap(Axis::getName, (axis) -> {
            return axis;
        }));
        private final String name;

        Axis(String string) {
            this.name = string;
        }

        @Nullable
        public static Axis byName(String string) {
            return (Axis)BY_NAME.get(string.toLowerCase(Locale.ROOT));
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

        public String toString() {
            return this.name;
        }

        public static Axis getRandom(Random random) {
            return (Axis)Util.getRandom((Object[])VALUES, random);
        }

        public boolean test(@Nullable Direction direction) {
            return direction != null && direction.getAxis() == this;
        }

        public Plane getPlane() {
            Plane var10000;
            switch (this) {
                case X:
                case Z:
                    var10000 = Direction.Plane.HORIZONTAL;
                    break;
                case Y:
                    var10000 = Direction.Plane.VERTICAL;
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        public String getSerializedName() {
            return this.name;
        }

        public abstract int choose(int var1, int var2, int var3);

        public abstract double choose(double var1, double var3, double var5);
    }

    public static enum AxisDirection {
        POSITIVE(1, "Towards positive"),
        NEGATIVE(-1, "Towards negative");

        private final int step;
        private final String name;

        private AxisDirection(int i, String string) {
            this.step = i;
            this.name = string;
        }

        public int getStep() {
            return this.step;
        }

        public String getName() {
            return this.name;
        }

        public String toString() {
            return this.name;
        }

        public AxisDirection opposite() {
            return this == POSITIVE ? NEGATIVE : POSITIVE;
        }
    }

    public static enum Plane implements Iterable<Direction>, Predicate<Direction> {
        HORIZONTAL(new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}, new Axis[]{Direction.Axis.X, Direction.Axis.Z}),
        VERTICAL(new Direction[]{Direction.UP, Direction.DOWN}, new Axis[]{Direction.Axis.Y});

        private final Direction[] faces;
        private final Axis[] axis;

        private Plane(Direction[] directions, Axis[] axiss) {
            this.faces = directions;
            this.axis = axiss;
        }

        public Direction getRandomDirection(Random random) {
            return (Direction)Util.getRandom((Object[])this.faces, random);
        }

        public Axis getRandomAxis(Random random) {
            return (Axis)Util.getRandom((Object[])this.axis, random);
        }

        public boolean test(@Nullable Direction direction) {
            return direction != null && direction.getAxis().getPlane() == this;
        }

        public Iterator<Direction> iterator() {
            return Iterators.forArray(this.faces);
        }

        public Stream<Direction> stream() {
            return Arrays.stream(this.faces);
        }
    }
}

