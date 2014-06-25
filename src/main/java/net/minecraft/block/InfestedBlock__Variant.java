package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum InfestedBlock__Variant implements StringSerializable {
    STONE(0, "stone"),
    COBBLESTONE(1, "cobble"),
    STONEBRICK(2, "brick"),
    MOSSY_STONEBRICK(3, "mossybrick"),
    CRACKED_STONEBRICK(4, "crackedbrick"),
    CHISELED_STONEBRICK(5, "chiseledbrick");

    private static final InfestedBlock__Variant[] BY_ID = new InfestedBlock__Variant[values().length];
    private final int id;
    private final String name;

    InfestedBlock__Variant(int var3, String var4) {
        this.id = var3;
        this.name = var4;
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

    public static InfestedBlock__Variant byId(int var0) {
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
        for (InfestedBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

