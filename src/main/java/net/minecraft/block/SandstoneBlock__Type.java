package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum SandstoneBlock__Type {
    DEFAULT(0, "normal", "default"),
    CHISELED(1, "carved", "chiseled"),
    SMOOTH(2, "smooth", "smooth");

    private static final SandstoneBlock__Type[] BY_ID = new SandstoneBlock__Type[values().length];
    private final int id;
    private final String key;
    private final String name;

    SandstoneBlock__Type(int var3, String var4, String var5) {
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

    public static SandstoneBlock__Type byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    static {
        for (SandstoneBlock__Type var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

