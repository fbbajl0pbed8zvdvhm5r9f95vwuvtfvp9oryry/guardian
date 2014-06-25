package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum SandstoneBlock__Type implements StringSerializable {
    DEFAULT(0, "default"),
    CHISELED(1, "chiseled"),
    SMOOTH(2, "smooth");

    private static final SandstoneBlock__Type[] BY_ID = new SandstoneBlock__Type[values().length];
    private final int id;
    private final String name;

    SandstoneBlock__Type(int var3, String var4) {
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

    public static SandstoneBlock__Type byId(int var0) {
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
        for (SandstoneBlock__Type var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

