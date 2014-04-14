package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum StoneBlock__Variant {
    STONE(0, "stone", "stone"),
    GRANITE(1, "stone_granite", "granite"),
    GRANITE_SMOOTH(2, "stone_granite_smooth", "graniteSmooth"),
    DIORITE(3, "stone_diorite", "diorite"),
    DIORITE_SMOOTH(4, "stone_diorite_smooth", "dioriteSmooth"),
    ANDESITE(5, "stone_andesite", "andesite"),
    ANDESITE_SMOOTH(6, "stone_andesite_smooth", "andesiteSmooth");

    private static final StoneBlock__Variant[] BY_ID = new StoneBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    StoneBlock__Variant(int var3, String var4, String var5) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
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

    static {
        for (StoneBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

