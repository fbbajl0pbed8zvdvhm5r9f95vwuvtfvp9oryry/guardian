package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

public enum RailShape implements StringIdentifiable {
    NORTH_SOUTH(0, "north_south"),
    EAST_WEST(1, "east_west"),
    ASCENDING_EAST(2, "ascending_east"),
    ASCENDING_WEST(3, "ascending_west"),
    ASCENDING_NORTH(4, "ascending_north"),
    ASCENDING_SOUTH(5, "ascending_south"),
    SOUTH_EAST(6, "south_east"),
    SOUTH_WEST(7, "south_west"),
    NORTH_WEST(8, "north_west"),
    NORTH_EAST(9, "north_east");

    private static final RailShape[] field_9265 = new RailShape[values().length];
    private final int id;
    private final String name;

    RailShape(int var3, String var4) {
        this.id = var3;
        this.name = var4;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public boolean isAscending() {
        return this == ASCENDING_NORTH || this == ASCENDING_EAST || this == ASCENDING_SOUTH || this == ASCENDING_WEST;
    }

    public static RailShape method_8626(int var0) {
        if (var0 < 0 || var0 >= field_9265.length) {
            var0 = 0;
        }

        return field_9265[var0];
    }

    @Override
    public String asString() {
        return this.name;
    }

    static {
        for (RailShape var3 : values()) {
            field_9265[var3.getId()] = var3;
        }
    }
}

