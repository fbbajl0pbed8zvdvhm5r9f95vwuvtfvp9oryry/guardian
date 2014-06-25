package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum MushroomBlock__Variant implements StringSerializable {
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

    private static final MushroomBlock__Variant[] BY_ID = new MushroomBlock__Variant[16];
    private final int id;
    private final String key;

    MushroomBlock__Variant(int var3, String var4) {
        this.id = var3;
        this.key = var4;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static MushroomBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        MushroomBlock__Variant var1 = BY_ID[var0];
        return var1 == null ? BY_ID[0] : var1;
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    static {
        for (MushroomBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

