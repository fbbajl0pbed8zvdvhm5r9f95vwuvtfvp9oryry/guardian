package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum WallBlock__Variant implements StringSerializable {
    NORMAL(0, "cobblestone", "normal"),
    MOSSY(1, "mossy_cobblestone", "mossy");

    private static final WallBlock__Variant[] BY_ID = new WallBlock__Variant[values().length];
    private final int id;
    private final String key;
    private String name;

    WallBlock__Variant(int var3, String var4, String var5) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static WallBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    static {
        for (WallBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

