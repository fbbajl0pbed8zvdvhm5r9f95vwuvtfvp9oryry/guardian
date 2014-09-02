package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2184 implements StringIdentifiable {
    SUNFLOWER(0, "sunflower"),
    SYRINGA(1, "syringa"),
    GRASS(2, "double_grass", "grass"),
    FERN(3, "double_fern", "fern"),
    ROSE(4, "double_rose", "rose"),
    PAEONIA(5, "paeonia");

    private static final class_2184[] field_9392 = new class_2184[values().length];
    private final int field_9393;
    private final String field_9394;
    private final String field_9395;

    class_2184(int var3, String var4) {
        this(var3, var4, var4);
    }

    class_2184(int var3, String var4, String var5) {
        this.field_9393 = var3;
        this.field_9394 = var4;
        this.field_9395 = var5;
    }

    public int method_8755() {
        return this.field_9393;
    }

    @Override
    public String toString() {
        return this.field_9394;
    }

    public static class_2184 method_8756(int var0) {
        if (var0 < 0 || var0 >= field_9392.length) {
            var0 = 0;
        }

        return field_9392[var0];
    }

    @Override
    public String asString() {
        return this.field_9394;
    }

    public String method_8757() {
        return this.field_9395;
    }

    static {
        for (class_2184 var3 : values()) {
            field_9392[var3.method_8755()] = var3;
        }
    }
}

