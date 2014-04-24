package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum DoublePlantBlock__Variant {
    SUNFLOWER(0, "sunflower", "sunflower"),
    SYRINGA(1, "syringa", "syringa"),
    GRASS(2, "grass", "grass"),
    FERN(3, "fern", "fern"),
    ROSE(4, "rose", "rose"),
    PAEONIA(5, "paeonia", "paeonia");

    private static final DoublePlantBlock__Variant[] BY_ID = new DoublePlantBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    DoublePlantBlock__Variant(int var3, String var4, String var5) {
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

    public static DoublePlantBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    static {
        for (DoublePlantBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

