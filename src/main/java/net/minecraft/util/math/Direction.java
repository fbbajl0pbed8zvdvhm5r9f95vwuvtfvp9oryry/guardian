package net.minecraft.util.math;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum Direction {
    DOWN(0, 1, -1, "Down", Direction__AxisDirection.NEGATIVE, Direction__Axis.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "Up", Direction__AxisDirection.POSITIVE, Direction__Axis.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "North", Direction__AxisDirection.NEGATIVE, Direction__Axis.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "South", Direction__AxisDirection.POSITIVE, Direction__Axis.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "West", Direction__AxisDirection.NEGATIVE, Direction__Axis.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "East", Direction__AxisDirection.POSITIVE, Direction__Axis.X, new Vec3i(1, 0, 0));

    private final int id;
    private final int opposite;
    private final int idHorizontal;
    private final String key;
    private final Direction__Axis axis;
    private final Direction__AxisDirection axisDir;
    private final Vec3i normal;
    private static final Direction[] ALL = new Direction[6];
    private static final Direction[] BY_ID_HORIZONTAL = new Direction[4];
    private static final Map BY_KEY = Maps.newHashMap();

    Direction(int var3, int var4, int var5, String var6, Direction__AxisDirection var7, Direction__Axis var8, Vec3i var9) {
        this.id = var3;
        this.idHorizontal = var5;
        this.opposite = var4;
        this.key = var6;
        this.axis = var8;
        this.axisDir = var7;
        this.normal = var9;
    }

    public int getId() {
        return this.id;
    }

    public int getIdHorizontal() {
        return this.idHorizontal;
    }

    public Direction__AxisDirection getAxisDirection() {
        return this.axisDir;
    }

    public Direction getOpposite() {
        return byId(this.opposite);
    }

    @Environment(EnvType.CLIENT)
    public Direction clockwise(Direction__Axis var1) {
        switch (var1) {
            case X:
                if (this != WEST && this != EAST) {
                    return this.counterClockwiseX();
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
                throw new IllegalStateException("Unable to get CW facing for axis " + var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public Direction counterClockwise(Direction__Axis var1) {
        switch (var1) {
            case X:
                if (this != WEST && this != EAST) {
                    return this.clockwiseX();
                }

                return this;
            case Y:
                if (this != UP && this != DOWN) {
                    return this.counterClockwiseY();
                }

                return this;
            case Z:
                if (this != NORTH && this != SOUTH) {
                    return this.counterClockwiseZ();
                }

                return this;
            default:
                throw new IllegalStateException("Unable to get CW facing for axis " + var1);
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
    private Direction counterClockwiseX() {
        switch (this) {
            case NORTH:
                return UP;
            case EAST:
            case WEST:
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + this);
            case SOUTH:
                return DOWN;
            case UP:
                return SOUTH;
            case DOWN:
                return NORTH;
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

    @Environment(EnvType.CLIENT)
    private Direction counterClockwiseZ() {
        switch (this) {
            case EAST:
                return UP;
            case SOUTH:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
            case WEST:
                return DOWN;
            case UP:
                return WEST;
            case DOWN:
                return EAST;
        }
    }

    public int getOffsetX() {
        return this.axis == Direction__Axis.X ? this.axisDir.getOffset() : 0;
    }

    public int getOffsetY() {
        return this.axis == Direction__Axis.Y ? this.axisDir.getOffset() : 0;
    }

    public int getOffsetZ() {
        return this.axis == Direction__Axis.Z ? this.axisDir.getOffset() : 0;
    }

    public String getKey() {
        return this.key;
    }

    public Direction__Axis getAxis() {
        return this.axis;
    }

    public static Direction byId(int var0) {
        return ALL[MathHelper.abs(var0 % ALL.length)];
    }

    @Environment(EnvType.CLIENT)
    public static Direction byKey(String var0) {
        return var0 == null ? null : (Direction)BY_KEY.get(var0.toLowerCase());
    }

    public static Direction byIdHorizontal(int var0) {
        return BY_ID_HORIZONTAL[MathHelper.abs(var0 % BY_ID_HORIZONTAL.length)];
    }

    public static Direction byRotation(double var0) {
        return byIdHorizontal(MathHelper.floor(var0 / 90.0 + 0.5) & 3);
    }

    public static Direction pick(Random var0) {
        return values()[var0.nextInt(values().length)];
    }

    @Override
    public String toString() {
        return this.key + " (" + this.axisDir + " " + this.axis + ")";
    }

    @Environment(EnvType.CLIENT)
    public Vec3i getNormal() {
        return this.normal;
    }

    static {
        for (Direction var3 : values()) {
            ALL[var3.id] = var3;
            if (var3.getAxis().isHorizontal()) {
                BY_ID_HORIZONTAL[var3.idHorizontal] = var3;
            }

            BY_KEY.put(var3.getKey().toLowerCase(), var3);
        }
    }
}

