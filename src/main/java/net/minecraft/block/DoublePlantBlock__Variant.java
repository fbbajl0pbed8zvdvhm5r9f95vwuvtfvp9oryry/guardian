package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum DoublePlantBlock__Variant implements StringSerializable {
    SUNFLOWER(0, "sunflower"),
    SYRINGA(1, "syringa"),
    GRASS(2, "double_grass", "grass"),
    FERN(3, "double_fern", "fern"),
    ROSE(4, "double_rose", "rose"),
    PAEONIA(5, "paeonia");

    private static final DoublePlantBlock__Variant[] BY_ID = new DoublePlantBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    DoublePlantBlock__Variant(int var3, String var4) {
        this(var3, var4, var4);
    }

    DoublePlantBlock__Variant(int var3, String var4, String var5) {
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

    public static DoublePlantBlock__Variant byId(int var0) {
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
        for (DoublePlantBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

