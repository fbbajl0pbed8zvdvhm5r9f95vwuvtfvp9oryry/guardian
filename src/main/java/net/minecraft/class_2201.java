package net.minecraft;

import net.minecraft.block.material.MaterialColor;
import net.minecraft.util.StringIdentifiable;

public enum class_2201 implements StringIdentifiable {
    RED_SANDSTONE(0, "red_sandstone", class_2210.RED_SAND.method_8890());

    private static final class_2201[] field_9554 = new class_2201[values().length];
    private final int field_9555;
    private final String field_9556;
    private final MaterialColor field_9557;

    class_2201(int var3, String var4, MaterialColor var5) {
        this.field_9555 = var3;
        this.field_9556 = var4;
        this.field_9557 = var5;
    }

    public int method_8835() {
        return this.field_9555;
    }

    public MaterialColor method_8837() {
        return this.field_9557;
    }

    @Override
    public String toString() {
        return this.field_9556;
    }

    public static class_2201 method_8836(int var0) {
        if (var0 < 0 || var0 >= field_9554.length) {
            var0 = 0;
        }

        return field_9554[var0];
    }

    @Override
    public String asString() {
        return this.field_9556;
    }

    public String method_8838() {
        return this.field_9556;
    }

    static {
        for (class_2201 var3 : values()) {
            field_9554[var3.method_8835()] = var3;
        }
    }
}

