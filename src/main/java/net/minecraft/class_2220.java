package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2220 implements StringIdentifiable {
    DEAD_BUSH(0, "dead_bush"),
    GRASS(1, "tall_grass"),
    FERN(2, "fern");

    private static final class_2220[] field_9739 = new class_2220[values().length];
    private final int field_9740;
    private final String field_9741;

    class_2220(int var3, String var4) {
        this.field_9740 = var3;
        this.field_9741 = var4;
    }

    public int method_8930() {
        return this.field_9740;
    }

    @Override
    public String toString() {
        return this.field_9741;
    }

    public static class_2220 method_8931(int var0) {
        if (var0 < 0 || var0 >= field_9739.length) {
            var0 = 0;
        }

        return field_9739[var0];
    }

    @Override
    public String asString() {
        return this.field_9741;
    }

    static {
        for (class_2220 var3 : values()) {
            field_9739[var3.method_8930()] = var3;
        }
    }
}

