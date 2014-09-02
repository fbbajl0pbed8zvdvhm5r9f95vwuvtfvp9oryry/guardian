package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2180 implements StringIdentifiable {
    DIRT(0, "dirt", "default"),
    COARSE_DIRT(1, "coarse_dirt", "coarse"),
    PODZOL(2, "podzol");

    private static final class_2180[] field_9360 = new class_2180[values().length];
    private final int field_9361;
    private final String field_9362;
    private final String field_9363;

    class_2180(int var3, String var4) {
        this(var3, var4, var4);
    }

    class_2180(int var3, String var4, String var5) {
        this.field_9361 = var3;
        this.field_9362 = var4;
        this.field_9363 = var5;
    }

    public int method_8736() {
        return this.field_9361;
    }

    public String method_8738() {
        return this.field_9363;
    }

    @Override
    public String toString() {
        return this.field_9362;
    }

    public static class_2180 method_8737(int var0) {
        if (var0 < 0 || var0 >= field_9360.length) {
            var0 = 0;
        }

        return field_9360[var0];
    }

    @Override
    public String asString() {
        return this.field_9362;
    }

    static {
        for (class_2180 var3 : values()) {
            field_9360[var3.method_8736()] = var3;
        }
    }
}

