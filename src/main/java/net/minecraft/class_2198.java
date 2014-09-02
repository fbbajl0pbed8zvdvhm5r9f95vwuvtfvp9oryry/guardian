package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.util.StringIdentifiable;

public enum class_2198 implements StringIdentifiable {
    STONE(0, "stone"),
    COBBLESTONE(1, "cobblestone", "cobble"),
    STONEBRICK(2, "stone_brick", "brick"),
    MOSSY_STONEBRICK(3, "mossy_brick", "mossybrick"),
    CRACKED_STONEBRICK(4, "cracked_brick", "crackedbrick"),
    CHISELED_STONEBRICK(5, "chiseled_brick", "chiseledbrick");

    private static final class_2198[] field_9540 = new class_2198[values().length];
    private final int field_9541;
    private final String field_9542;
    private final String field_9543;

    class_2198(int var3, String var4) {
        this(var3, var4, var4);
    }

    class_2198(int var3, String var4, String var5) {
        this.field_9541 = var3;
        this.field_9542 = var4;
        this.field_9543 = var5;
    }

    public int method_8826() {
        return this.field_9541;
    }

    @Override
    public String toString() {
        return this.field_9542;
    }

    public static class_2198 method_8827(int var0) {
        if (var0 < 0 || var0 >= field_9540.length) {
            var0 = 0;
        }

        return field_9540[var0];
    }

    @Override
    public String asString() {
        return this.field_9542;
    }

    public String method_8829() {
        return this.field_9543;
    }

    public abstract BlockState method_8830();

    public static class_2198 method_8828(BlockState var0) {
        for (class_2198 var4 : values()) {
            if (var0 == var4.method_8830()) {
                return var4;
            }
        }

        return STONE;
    }

    static {
        for (class_2198 var3 : values()) {
            field_9540[var3.method_8826()] = var3;
        }
    }
}

