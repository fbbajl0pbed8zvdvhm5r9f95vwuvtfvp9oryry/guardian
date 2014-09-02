package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2218 implements StringIdentifiable {
    DEFAULT(0, "stonebrick", "default"),
    MOSSY(1, "mossy_stonebrick", "mossy"),
    CRACKED(2, "cracked_stonebrick", "cracked"),
    CHISELED(3, "chiseled_stonebrick", "chiseled");

    private static final class_2218[] field_9714 = new class_2218[values().length];
    private final int field_9715;
    private final String field_9716;
    private final String field_9717;

    class_2218(int var3, String var4, String var5) {
        this.field_9715 = var3;
        this.field_9716 = var4;
        this.field_9717 = var5;
    }

    public int method_8923() {
        return this.field_9715;
    }

    @Override
    public String toString() {
        return this.field_9716;
    }

    public static class_2218 method_8924(int var0) {
        if (var0 < 0 || var0 >= field_9714.length) {
            var0 = 0;
        }

        return field_9714[var0];
    }

    @Override
    public String asString() {
        return this.field_9716;
    }

    public String method_8925() {
        return this.field_9717;
    }

    static {
        for (class_2218 var3 : values()) {
            field_9714[var3.method_8923()] = var3;
        }
    }
}

