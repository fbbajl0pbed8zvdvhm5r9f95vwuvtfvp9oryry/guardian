package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum TallPlantBlock__Type implements StringSerializable {
    DEAD_BUSH(0, "dead_bush"),
    GRASS(1, "tall_grass"),
    FERN(2, "fern");

    private static final TallPlantBlock__Type[] BY_ID = new TallPlantBlock__Type[values().length];
    private final int id;
    private final String key;

    TallPlantBlock__Type(int var3, String var4) {
        this.id = var3;
        this.key = var4;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static TallPlantBlock__Type byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    static {
        for (TallPlantBlock__Type var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

