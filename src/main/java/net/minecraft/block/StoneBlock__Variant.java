package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum StoneBlock__Variant implements StringSerializable {
    STONE(0, "stone"),
    GRANITE(1, "granite"),
    GRANITE_SMOOTH(2, "smooth_granite", "graniteSmooth"),
    DIORITE(3, "diorite"),
    DIORITE_SMOOTH(4, "smooth_diorite", "dioriteSmooth"),
    ANDESITE(5, "andesite"),
    ANDESITE_SMOOTH(6, "smooth_andesite", "andesiteSmooth");

    private static final StoneBlock__Variant[] BY_ID = new StoneBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    StoneBlock__Variant(int var3, String var4) {
        this(var3, var4, var4);
    }

    StoneBlock__Variant(int var3, String var4, String var5) {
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

    public static StoneBlock__Variant byId(int var0) {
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
        for (StoneBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

