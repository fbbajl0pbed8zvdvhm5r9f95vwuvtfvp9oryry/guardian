package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2208 implements StringIdentifiable {
    DEFAULT(0, "red_sandstone", "default"),
    CHISELED(1, "chiseled_red_sandstone", "chiseled"),
    SMOOTH(2, "smooth_red_sandstone", "smooth");

    private static final class_2208[] field_9622 = new class_2208[values().length];
    private final int field_9623;
    private final String field_9624;
    private final String field_9625;

    class_2208(int var3, String var4, String var5) {
        this.field_9623 = var3;
        this.field_9624 = var4;
        this.field_9625 = var5;
    }

    public int method_8869() {
        return this.field_9623;
    }

    @Override
    public String toString() {
        return this.field_9624;
    }

    public static class_2208 method_8870(int var0) {
        if (var0 < 0 || var0 >= field_9622.length) {
            var0 = 0;
        }

        return field_9622[var0];
    }

    @Override
    public String asString() {
        return this.field_9624;
    }

    public String method_8871() {
        return this.field_9625;
    }

    static {
        for (class_2208 var3 : values()) {
            field_9622[var3.method_8869()] = var3;
        }
    }
}

