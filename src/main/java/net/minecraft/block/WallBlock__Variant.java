package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum WallBlock__Variant implements StringSerializable {
    NORMAL(0, "normal"),
    MOSSY(1, "mossy");

    private static final WallBlock__Variant[] BY_ID = new WallBlock__Variant[values().length];
    private final int id;
    private final String name;

    WallBlock__Variant(int var3, String var4) {
        this.id = var3;
        this.name = var4;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static WallBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String serializeToString() {
        return this.name;
    }

    static {
        for (WallBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

