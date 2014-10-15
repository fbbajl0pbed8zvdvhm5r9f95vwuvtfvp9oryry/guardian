package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.StringSerializable;

public enum SandBlock__Variant implements StringSerializable {
    SAND(0, "sand", "default", MapColor.SAND),
    RED_SAND(1, "red_sand", "red", MapColor.ORANGE);

    private static final SandBlock__Variant[] BY_ID = new SandBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final MapColor color;
    private final String name;

    SandBlock__Variant(int var3, String var4, String var5, MapColor var6) {
        this.id = var3;
        this.key = var4;
        this.color = var6;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.key;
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
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    static {
        for (SandBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

