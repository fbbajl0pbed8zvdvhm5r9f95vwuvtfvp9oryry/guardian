package net.minecraft;

import net.minecraft.block.material.MaterialColor;
import net.minecraft.util.StringIdentifiable;

public enum class_2202 implements StringIdentifiable {
    OAK(0, "oak", MaterialColor.WOOD),
    SPRUCE(1, "spruce", MaterialColor.SPRUCE),
    BIRCH(2, "birch", MaterialColor.SAND),
    JUNGLE(3, "jungle", MaterialColor.DIRT),
    ACACIA(4, "acacia", MaterialColor.ORANGE),
    DARK_OAK(5, "dark_oak", "big_oak", MaterialColor.BROWN);

    private static final class_2202[] field_9571 = new class_2202[values().length];
    private final int field_9572;
    private final String field_9573;
    private final String field_9574;
    private final MaterialColor field_9575;

    class_2202(int var3, String var4, MaterialColor var5) {
        this(var3, var4, var4, var5);
    }

    class_2202(int var3, String var4, String var5, MaterialColor var6) {
        this.field_9572 = var3;
        this.field_9573 = var4;
        this.field_9574 = var5;
        this.field_9575 = var6;
    }

    public int method_8842() {
        return this.field_9572;
    }

    public MaterialColor method_8844() {
        return this.field_9575;
    }

    @Override
    public String toString() {
        return this.field_9573;
    }

    public static class_2202 method_8843(int var0) {
        if (var0 < 0 || var0 >= field_9571.length) {
            var0 = 0;
        }

        return field_9571[var0];
    }

    @Override
    public String asString() {
        return this.field_9573;
    }

    public String method_8845() {
        return this.field_9574;
    }

    static {
        for (class_2202 var3 : values()) {
            field_9571[var3.method_8842()] = var3;
        }
    }
}

