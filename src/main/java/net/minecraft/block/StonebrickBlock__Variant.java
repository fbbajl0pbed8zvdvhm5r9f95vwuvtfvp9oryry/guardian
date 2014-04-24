package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum StonebrickBlock__Variant {
    DEFAULT(0, null, "default"),
    MOSSY(1, "mossy", "mossy"),
    CRACKED(2, "cracked", "cracked"),
    CHISELED(3, "carved", "chiseled");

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

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static StonebrickBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    static {
        for (StonebrickBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

