package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum QuartzBlock__Variant implements StringSerializable {
    DEFAULT(0, "default", "default"),
    CHISELED(1, "chiseled", "chiseled"),
    LINES_Y(2, "lines_y", "lines"),
    LINES_X(3, "lines_x", "lines"),
    LINES_Z(4, "lines_z", "lines");

    private static final QuartzBlock__Variant[] BY_ID = new QuartzBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    QuartzBlock__Variant(int var3, String var4, String var5) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static QuartzBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    static {
        for (QuartzBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

