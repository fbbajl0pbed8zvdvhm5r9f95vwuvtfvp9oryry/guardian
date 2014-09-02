package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2222 implements StringIdentifiable {
    NORMAL(0, "cobblestone", "normal"),
    MOSSY(1, "mossy_cobblestone", "mossy");

    private static final class_2222[] field_9786 = new class_2222[values().length];
    private final int field_9787;
    private final String field_9788;
    private String field_9789;

    class_2222(int var3, String var4, String var5) {
        this.field_9787 = var3;
        this.field_9788 = var4;
        this.field_9789 = var5;
    }

    public int method_8952() {
        return this.field_9787;
    }

    @Override
    public String toString() {
        return this.field_9788;
    }

    public static class_2222 method_8953(int var0) {
        if (var0 < 0 || var0 >= field_9786.length) {
            var0 = 0;
        }

        return field_9786[var0];
    }

    @Override
    public String asString() {
        return this.field_9788;
    }

    public String method_8954() {
        return this.field_9789;
    }

    static {
        for (class_2222 var3 : values()) {
            field_9786[var3.method_8952()] = var3;
        }
    }
}

