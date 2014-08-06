package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum RedSandstoneBlock__Type implements StringSerializable {
    DEFAULT(0, "red_sandstone", "default"),
    CHISELED(1, "chiseled_red_sandstone", "chiseled"),
    SMOOTH(2, "smooth_red_sandstone", "smooth");

    private static final RedSandstoneBlock__Type[] BY_ID = new RedSandstoneBlock__Type[values().length];
    private final int id;
    private final String name;
    private final String key;

    RedSandstoneBlock__Type(int var3, String var4, String var5) {
        this.id = var3;
        this.name = var4;
        this.key = var5;
    }

    public int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static RedSandstoneBlock__Type byId(int var0) {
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
        return this.key;
    }

    static {
        for (RedSandstoneBlock__Type var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

