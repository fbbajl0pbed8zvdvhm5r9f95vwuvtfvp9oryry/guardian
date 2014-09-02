package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2195 implements StringIdentifiable {
    NORTH_WEST(1, "north_west"),
    NORTH(2, "north"),
    NORTH_EAST(3, "north_east"),
    WEST(4, "west"),
    CENTER(5, "center"),
    EAST(6, "east"),
    SOUTH_WEST(7, "south_west"),
    SOUTH(8, "south"),
    SOUTH_EAST(9, "south_east"),
    STEM(10, "stem"),
    ALL_INSIDE(0, "all_inside"),
    ALL_OUTSIDE(14, "all_outside"),
    ALL_STEM(15, "all_stem");

    private static final class_2195[] field_9495 = new class_2195[16];
    private final int field_9496;
    private final String field_9497;

    class_2195(int var3, String var4) {
        this.field_9496 = var3;
        this.field_9497 = var4;
    }

    public int method_8799() {
        return this.field_9496;
    }

    @Override
    public String toString() {
        return this.field_9497;
    }

    public static class_2195 method_8800(int var0) {
        if (var0 < 0 || var0 >= field_9495.length) {
            var0 = 0;
        }

        class_2195 var1 = field_9495[var0];
        return var1 == null ? field_9495[0] : var1;
    }

    @Override
    public String asString() {
        return this.field_9497;
    }

    static {
        for (class_2195 var3 : values()) {
            field_9495[var3.method_8799()] = var3;
        }
    }
}

