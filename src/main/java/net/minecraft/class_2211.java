package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2211 implements StringIdentifiable {
    DEFAULT(0, "sandstone", "default"),
    CHISELED(1, "chiseled_sandstone", "chiseled"),
    SMOOTH(2, "smooth_sandstone", "smooth");

    private static final class_2211[] field_9655 = new class_2211[values().length];
    private final int field_9656;
    private final String field_9657;
    private final String field_9658;

    class_2211(int var3, String var4, String var5) {
        this.field_9656 = var3;
        this.field_9657 = var4;
        this.field_9658 = var5;
    }

    public int method_8892() {
        return this.field_9656;
    }

    @Override
    public String toString() {
        return this.field_9657;
    }

    public static class_2211 method_8893(int var0) {
        if (var0 < 0 || var0 >= field_9655.length) {
            var0 = 0;
        }

        return field_9655[var0];
    }

    @Override
    public String asString() {
        return this.field_9657;
    }

    public String method_8894() {
        return this.field_9658;
    }

    static {
        for (class_2211 var3 : values()) {
            field_9655[var3.method_8892()] = var3;
        }
    }
}

