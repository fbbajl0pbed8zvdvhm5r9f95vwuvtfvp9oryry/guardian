package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum StonebrickBlock__Variant implements StringSerializable {
    DEFAULT(0, "stonebrick", "default"),
    MOSSY(1, "mossy_stonebrick", "mossy"),
    CRACKED(2, "cracked_stonebrick", "cracked"),
    CHISELED(3, "chiseled_stonebrick", "chiseled");

    private static final StonebrickBlock__Variant[] BY_ID = new StonebrickBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    StonebrickBlock__Variant(int var3, String var4, String var5) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static StonebrickBlock__Variant byId(int var0) {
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
        for (StonebrickBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

