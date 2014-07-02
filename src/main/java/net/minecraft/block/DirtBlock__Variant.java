package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum DirtBlock__Variant implements StringSerializable {
    DIRT(0, "dirt", "default"),
    COARSE_DIRT(1, "coarse_dirt", "coarse"),
    PODZOL(2, "podzol");

    private static final DirtBlock__Variant[] BY_ID = new DirtBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    DirtBlock__Variant(int var3, String var4) {
        this(var3, var4, var4);
    }

    DirtBlock__Variant(int var3, String var4, String var5) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static DirtBlock__Variant byId(int var0) {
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
        for (DirtBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

