package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2205 implements StringIdentifiable {
    DEFAULT(0, "default", "default"),
    CHISELED(1, "chiseled", "chiseled"),
    LINES_Y(2, "lines_y", "lines"),
    LINES_X(3, "lines_x", "lines"),
    LINES_Z(4, "lines_z", "lines");

    private static final class_2205[] field_9612 = new class_2205[values().length];
    private final int field_9613;
    private final String field_9614;
    private final String field_9615;

    class_2205(int var3, String var4, String var5) {
        this.field_9613 = var3;
        this.field_9614 = var4;
        this.field_9615 = var5;
    }

    public int method_8867() {
        return this.field_9613;
    }

    @Override
    public String toString() {
        return this.field_9615;
    }

    public static class_2205 method_8868(int var0) {
        if (var0 < 0 || var0 >= field_9612.length) {
            var0 = 0;
        }

        return field_9612[var0];
    }

    @Override
    public String asString() {
        return this.field_9614;
    }

    static {
        for (class_2205 var3 : values()) {
            field_9612[var3.method_8867()] = var3;
        }
    }
}

