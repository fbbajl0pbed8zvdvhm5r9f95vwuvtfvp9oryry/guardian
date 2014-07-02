package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum PlanksBlock__Variant implements StringSerializable {
    OAK(0, "oak"),
    SPRUCE(1, "spruce"),
    BIRCH(2, "birch"),
    JUNGLE(3, "jungle"),
    ACACIA(4, "acacia"),
    DARK_OAK(5, "dark_oak", "big_oak");

    private static final PlanksBlock__Variant[] BY_ID = new PlanksBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    PlanksBlock__Variant(int var3, String var4) {
        this(var3, var4, var4);
    }

    PlanksBlock__Variant(int var3, String var4, String var5) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    @Override
    public String toString() {
        return this.key;
    }

    public static PlanksBlock__Variant byId(int var0) {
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
        for (PlanksBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

