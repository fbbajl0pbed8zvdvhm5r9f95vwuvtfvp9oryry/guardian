package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
enum class_2435 {
    DOWN(0, 1, 2, 3),
    UP(2, 3, 0, 1),
    NORTH(3, 0, 1, 2),
    SOUTH(0, 1, 2, 3),
    WEST(3, 0, 1, 2),
    EAST(1, 2, 3, 0);

    private final int field_10887;
    private final int field_10888;
    private final int field_10889;
    private final int field_10890;
    private static final class_2435[] field_10891 = new class_2435[6];

    class_2435(int var3, int var4, int var5, int var6) {
        this.field_10887 = var3;
        this.field_10888 = var4;
        this.field_10889 = var5;
        this.field_10890 = var6;
    }

    public static class_2435 method_9975(Direction var0) {
        return field_10891[var0.getId()];
    }

    static {
        field_10891[Direction.DOWN.getId()] = DOWN;
        field_10891[Direction.UP.getId()] = UP;
        field_10891[Direction.NORTH.getId()] = NORTH;
        field_10891[Direction.SOUTH.getId()] = SOUTH;
        field_10891[Direction.WEST.getId()] = WEST;
        field_10891[Direction.EAST.getId()] = EAST;
    }
}

