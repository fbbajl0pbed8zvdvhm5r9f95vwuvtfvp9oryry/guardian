package net.minecraft.util.math;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.class_2559;
import net.minecraft.util.StringIdentifiable;

public enum Direction implements StringIdentifiable {
    DOWN(0, 1, -1, "down", class_2559.NEGATIVE, class_2558.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "up", class_2559.POSITIVE, class_2558.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "north", class_2559.NEGATIVE, class_2558.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "south", class_2559.POSITIVE, class_2558.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "west", class_2559.NEGATIVE, class_2558.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "east", class_2559.POSITIVE, class_2558.X, new Vec3i(1, 0, 0));

    private final int id;
    private final int idOpposite;
    private final int idHorizontal;
    private final String name;
    private final class_2558 field_11457;
    private final class_2559 field_11458;
    private final Vec3i vec;
    private static final Direction[] ALL = new Direction[6];
    private static final Direction[] HORIZONTAL = new Direction[4];
    private static final Map DIRECTION_MAP = Maps.newHashMap();

    Direction(int var3, int var4, int var5, String var6, class_2559 var7, class_2558 var8, Vec3i var9) {
        this.id = var3;
        this.idHorizontal = var5;
        this.idOpposite = var4;
        this.name = var6;
        this.field_11457 = var8;
        this.field_11458 = var7;
        this.vec = var9;
    }

    public int getId() {
        return this.id;
    }

    public int getHorizontal() {
        return this.idHorizontal;
    }

    public class_2559 method_10533() {
        return this.field_11458;
    }

    public Direction getOpposite() {
        return getById(this.idOpposite);
    }

    @Environment(EnvType.CLIENT)
    public Direction method_10527(class_2558 var1) {
        switch (var1) {
            case X:
                if (this != WEST && this != EAST) {
                    return this.rotateYClockWise();
                }

                return this;
            case Y:
                if (this != UP && this != DOWN) {
                    return this.rotateYClockwise();
                }

                return this;
            case Z:
                if (this != NORTH && this != SOUTH) {
                    return this.rotateZClockWise();
                }

                return this;
            default:
                throw new IllegalStateException("Unable to get CW facing for axis " + var1);
        }
    }

    public Direction rotateYClockwise() {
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

    public Direction rotateYCounterclockwise() {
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
    private Direction rotateYClockWise() {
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
    private Direction rotateZClockWise() {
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
        return this.field_11457 == class_2558.X ? this.field_11458.method_10548() : 0;
    }

    public int getOffsetY() {
        return this.field_11457 == class_2558.Y ? this.field_11458.method_10548() : 0;
    }

    public int getOffsetZ() {
        return this.field_11457 == class_2558.Z ? this.field_11458.method_10548() : 0;
    }

    public String getName() {
        return this.name;
    }

    public class_2558 method_10538() {
        return this.field_11457;
    }

    public static Direction getById(int var0) {
        return ALL[MathHelper.abs(var0 % ALL.length)];
    }

    @Environment(EnvType.CLIENT)
    public static Direction byName(String var0) {
        return var0 == null ? null : (Direction)DIRECTION_MAP.get(var0.toLowerCase());
    }

    public static Direction fromHorizontal(int var0) {
        return HORIZONTAL[MathHelper.abs(var0 % HORIZONTAL.length)];
    }

    public static Direction fromRotation(double var0) {
        return fromHorizontal(MathHelper.floor(var0 / 90.0 + 0.5) & 3);
    }

    public static Direction random(Random var0) {
        return values()[var0.nextInt(values().length)];
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public static Direction getFacing(float var0, float var1, float var2) {
        Direction var3 = NORTH;
        float var4 = Float.MIN_VALUE;

        for (Direction var8 : values()) {
            float var9 = var0 * var8.vec.getX() + var1 * var8.vec.getY() + var2 * var8.vec.getZ();
            if (var9 > var4) {
                var4 = var9;
                var3 = var8;
            }
        }

        return var3;
    }

    @Override
    public String asString() {
        return this.name;
    }

    public static Direction method_10528(class_2559 var0, class_2558 var1) {
        for (Direction var5 : values()) {
            if (var5.method_10533() == var0 && var5.method_10538() == var1) {
                return var5;
            }
        }

        throw new IllegalArgumentException("No such direction: " + var0 + " " + var1);
    }

    @Environment(EnvType.CLIENT)
    public Vec3i getVector() {
        return this.vec;
    }

    static {
        for (Direction var3 : values()) {
            ALL[var3.id] = var3;
            if (var3.method_10538().method_10546()) {
                HORIZONTAL[var3.idHorizontal] = var3;
            }

            DIRECTION_MAP.put(var3.getName().toLowerCase(), var3);
        }
    }
}

