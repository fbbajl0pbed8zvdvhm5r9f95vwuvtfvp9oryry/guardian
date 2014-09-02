package net.minecraft;

import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.Direction;

public enum class_2196 implements StringIdentifiable {
    DOWN_X(0, "down_x", Direction.DOWN),
    EAST(1, "east", Direction.EAST),
    WEST(2, "west", Direction.WEST),
    SOUTH(3, "south", Direction.SOUTH),
    NORTH(4, "north", Direction.NORTH),
    UP_Z(5, "up_z", Direction.UP),
    UP_X(6, "up_x", Direction.UP),
    DOWN_Z(7, "down_z", Direction.DOWN);

    private static final class_2196[] field_9518 = new class_2196[values().length];
    private final int field_9519;
    private final String field_9520;
    private final Direction field_9521;

    class_2196(int var3, String var4, Direction var5) {
        this.field_9519 = var3;
        this.field_9520 = var4;
        this.field_9521 = var5;
    }

    public int method_8811() {
        return this.field_9519;
    }

    public Direction method_8814() {
        return this.field_9521;
    }

    @Override
    public String toString() {
        return this.field_9520;
    }

    public static class_2196 method_8812(int var0) {
        if (var0 < 0 || var0 >= field_9518.length) {
            var0 = 0;
        }

        return field_9518[var0];
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static class_2196 method_8813(Direction var0, Direction var1) {
        switch (var0) {
            case DOWN:
                switch (var1.method_10538()) {
                    case X:
                        return DOWN_X;
                    case Z:
                        return DOWN_Z;
                    default:
                        throw new IllegalArgumentException("Invalid entityFacing " + var1 + " for facing " + var0);
                }
            case UP:
                switch (var1.method_10538()) {
                    case X:
                        return UP_X;
                    case Z:
                        return UP_Z;
                    default:
                        throw new IllegalArgumentException("Invalid entityFacing " + var1 + " for facing " + var0);
                }
            case NORTH:
                return NORTH;
            case SOUTH:
                return SOUTH;
            case WEST:
                return WEST;
            case EAST:
                return EAST;
            default:
                throw new IllegalArgumentException("Invalid facing: " + var0);
        }
    }

    @Override
    public String asString() {
        return this.field_9520;
    }

    static {
        for (class_2196 var3 : values()) {
            field_9518[var3.method_8811()] = var3;
        }
    }
}

