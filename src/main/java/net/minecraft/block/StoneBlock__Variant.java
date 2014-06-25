package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum StoneBlock__Variant implements StringSerializable {
    STONE(0, "stone"),
    GRANITE(1, "granite"),
    GRANITE_SMOOTH(2, "graniteSmooth"),
    DIORITE(3, "diorite"),
    DIORITE_SMOOTH(4, "dioriteSmooth"),
    ANDESITE(5, "andesite"),
    ANDESITE_SMOOTH(6, "andesiteSmooth");

    private static final StoneBlock__Variant[] BY_ID = new StoneBlock__Variant[values().length];
    private final int id;
    private final String name;

    StoneBlock__Variant(int var3, String var4) {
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

    public static StoneBlock__Variant byId(int var0) {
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
        for (StoneBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

