package net.minecraft;

import net.minecraft.block.material.MaterialColor;
import net.minecraft.util.StringIdentifiable;

public enum class_2217 implements StringIdentifiable {
    STONE(0, MaterialColor.STONE, "stone"),
    GRANITE(1, MaterialColor.DIRT, "granite"),
    GRANITE_SMOOTH(2, MaterialColor.DIRT, "smooth_granite", "graniteSmooth"),
    DIORITE(3, MaterialColor.QUARTZ, "diorite"),
    DIORITE_SMOOTH(4, MaterialColor.QUARTZ, "smooth_diorite", "dioriteSmooth"),
    ANDESITE(5, MaterialColor.STONE, "andesite"),
    ANDESITE_SMOOTH(6, MaterialColor.STONE, "smooth_andesite", "andesiteSmooth");

    private static final class_2217[] field_9699 = new class_2217[values().length];
    private final int field_9700;
    private final String field_9701;
    private final String field_9702;
    private final MaterialColor field_9703;

    class_2217(int var3, MaterialColor var4, String var5) {
        this(var3, var4, var5, var5);
    }

    class_2217(int var3, MaterialColor var4, String var5, String var6) {
        this.field_9700 = var3;
        this.field_9701 = var5;
        this.field_9702 = var6;
        this.field_9703 = var4;
    }

    public int method_8919() {
        return this.field_9700;
    }

    public MaterialColor method_8921() {
        return this.field_9703;
    }

    @Override
    public String toString() {
        return this.field_9701;
    }

    public static class_2217 method_8920(int var0) {
        if (var0 < 0 || var0 >= field_9699.length) {
            var0 = 0;
        }

        return field_9699[var0];
    }

    @Override
    public String asString() {
        return this.field_9701;
    }

    public String method_8922() {
        return this.field_9702;
    }

    static {
        for (class_2217 var3 : values()) {
            field_9699[var3.method_8919()] = var3;
        }
    }
}

