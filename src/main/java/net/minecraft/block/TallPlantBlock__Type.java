package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum TallPlantBlock__Type {
    DEAD_BUSH(0, "deadbush"),
    GRASS(1, "tallgrass"),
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

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.key;
    }

    @Override
    public String toString() {
        return this.key;
    }

    static {
        for (TallPlantBlock__Type var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }

    @Environment(EnvType.CLIENT)
    public static TallPlantBlock__Type byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }
}

