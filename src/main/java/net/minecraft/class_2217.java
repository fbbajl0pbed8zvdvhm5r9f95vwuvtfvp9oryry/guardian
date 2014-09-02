package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2217 implements StringIdentifiable {
    STONE(0, "stone"),
    GRANITE(1, "granite"),
    GRANITE_SMOOTH(2, "smooth_granite", "graniteSmooth"),
    DIORITE(3, "diorite"),
    DIORITE_SMOOTH(4, "smooth_diorite", "dioriteSmooth"),
    ANDESITE(5, "andesite"),
    ANDESITE_SMOOTH(6, "smooth_andesite", "andesiteSmooth");

    private static final class_2217[] field_9699 = new class_2217[values().length];
    private final int field_9700;
    private final String field_9701;
    private final String field_9702;

    class_2217(int var3, String var4) {
        this(var3, var4, var4);
    }

    class_2217(int var3, String var4, String var5) {
        this.field_9700 = var3;
        this.field_9701 = var4;
        this.field_9702 = var5;
    }

    public int method_8919() {
        return this.field_9700;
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

