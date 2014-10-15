package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.StringSerializable;

public enum StoneBlock__Variant implements StringSerializable {
    STONE(0, MapColor.STONE, "stone"),
    GRANITE(1, MapColor.DIRT, "granite"),
    GRANITE_SMOOTH(2, MapColor.DIRT, "smooth_granite", "graniteSmooth"),
    DIORITE(3, MapColor.QUARTZ, "diorite"),
    DIORITE_SMOOTH(4, MapColor.QUARTZ, "smooth_diorite", "dioriteSmooth"),
    ANDESITE(5, MapColor.STONE, "andesite"),
    ANDESITE_SMOOTH(6, MapColor.STONE, "smooth_andesite", "andesiteSmooth");

    private static final StoneBlock__Variant[] BY_ID = new StoneBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;
    private final MapColor color;

    StoneBlock__Variant(int var3, MapColor var4, String var5) {
        this(var3, var4, var5, var5);
    }

    StoneBlock__Variant(int var3, MapColor var4, String var5, String var6) {
        this.id = var3;
        this.key = var5;
        this.name = var6;
        this.color = var4;
    }

    public int getId() {
        return this.id;
    }

    public MapColor getColor() {
        return this.color;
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

