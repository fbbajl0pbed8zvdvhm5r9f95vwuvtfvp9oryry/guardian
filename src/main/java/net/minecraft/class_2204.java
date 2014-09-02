package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2204 implements StringIdentifiable {
    ROUGH(0, "prismarine", "rough"),
    BRICKS(1, "prismarine_bricks", "bricks"),
    DARK(2, "dark_prismarine", "dark");

    private static final class_2204[] field_9595 = new class_2204[values().length];
    private final int field_9596;
    private final String field_9597;
    private final String field_9598;

    class_2204(int var3, String var4, String var5) {
        this.field_9596 = var3;
        this.field_9597 = var4;
        this.field_9598 = var5;
    }

    public int method_8857() {
        return this.field_9596;
    }

    @Override
    public String toString() {
        return this.field_9597;
    }

    public static class_2204 method_8858(int var0) {
        if (var0 < 0 || var0 >= field_9595.length) {
            var0 = 0;
        }

        return field_9595[var0];
    }

    @Override
    public String asString() {
        return this.field_9597;
    }

    public String method_8859() {
        return this.field_9598;
    }

    static {
        for (class_2204 var3 : values()) {
            field_9595[var3.method_8857()] = var3;
        }
    }
}

