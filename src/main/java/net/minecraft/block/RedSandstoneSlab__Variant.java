package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum RedSandstoneSlab__Variant implements StringSerializable {
    RED_SANDSTONE(0, "red_sandstone");

    private static final RedSandstoneSlab__Variant[] BY_ID = new RedSandstoneSlab__Variant[values().length];
    private final int id;
    private final String name;

    RedSandstoneSlab__Variant(int var3, String var4) {
        this.id = var3;
        this.name = var4;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static RedSandstoneSlab__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String serializeToString() {
        return this.name;
    }

    public String getKey() {
        return this.name;
    }

    static {
        for (RedSandstoneSlab__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

