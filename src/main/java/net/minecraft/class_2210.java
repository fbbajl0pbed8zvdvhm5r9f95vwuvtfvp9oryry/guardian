package net.minecraft;

import net.minecraft.block.material.MaterialColor;
import net.minecraft.util.StringIdentifiable;

public enum class_2210 implements StringIdentifiable {
    SAND(0, "sand", "default", MaterialColor.SAND),
    RED_SAND(1, "red_sand", "red", MaterialColor.ORANGE);

    private static final class_2210[] field_9645 = new class_2210[values().length];
    private final int field_9646;
    private final String field_9647;
    private final MaterialColor field_9648;
    private final String field_9649;

    class_2210(int var3, String var4, String var5, MaterialColor var6) {
        this.field_9646 = var3;
        this.field_9647 = var4;
        this.field_9648 = var6;
        this.field_9649 = var5;
    }

    public int method_8888() {
        return this.field_9646;
    }

    @Override
    public String toString() {
        return this.field_9647;
    }

    public MaterialColor method_8890() {
        return this.field_9648;
    }

    public static class_2210 method_8889(int var0) {
        if (var0 < 0 || var0 >= field_9645.length) {
            var0 = 0;
        }

        return field_9645[var0];
    }

    @Override
    public String asString() {
        return this.field_9647;
    }

    public String method_8891() {
        return this.field_9649;
    }

    static {
        for (class_2210 var3 : values()) {
            field_9645[var3.method_8888()] = var3;
        }
    }
}

