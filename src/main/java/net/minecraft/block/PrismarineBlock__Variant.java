package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum PrismarineBlock__Variant implements StringSerializable {
    ROUGH(0, "rough"),
    BRICKS(1, "bricks"),
    DARK(2, "dark");

    private static final PrismarineBlock__Variant[] BY_ID = new PrismarineBlock__Variant[values().length];
    private final int id;
    private final String name;

    PrismarineBlock__Variant(int var3, String var4) {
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

    public static PrismarineBlock__Variant byId(int var0) {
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
        for (PrismarineBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

