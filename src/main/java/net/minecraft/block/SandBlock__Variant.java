package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.StringSerializable;

public enum SandBlock__Variant implements StringSerializable {
    SAND(0, "default", MapColor.SAND),
    RED_SAND(1, "red", MapColor.DIRT);

    private static final SandBlock__Variant[] BY_ID = new SandBlock__Variant[values().length];
    private final int id;
    private final String name;
    private final MapColor color;

    SandBlock__Variant(int var3, String var4, MapColor var5) {
        this.id = var3;
        this.name = var4;
        this.color = var5;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public MapColor getColor() {
        return this.color;
    }

    public static SandBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String serializeToString() {
        return this.name;
    }

    static {
        for (SandBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

