package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.StringSerializable;

public enum PlanksBlock__Variant implements StringSerializable {
    OAK(0, "oak", MapColor.WOOD),
    SPRUCE(1, "spruce", MapColor.SPRUCE),
    BIRCH(2, "birch", MapColor.SAND),
    JUNGLE(3, "jungle", MapColor.DIRT),
    ACACIA(4, "acacia", MapColor.ORANGE),
    DARK_OAK(5, "dark_oak", "big_oak", MapColor.BROWN);

    private static final PlanksBlock__Variant[] BY_ID = new PlanksBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;
    private final MapColor color;

    PlanksBlock__Variant(int var3, String var4, MapColor var5) {
        this(var3, var4, var4, var5);
    }

    PlanksBlock__Variant(int var3, String var4, String var5, MapColor var6) {
        this.id = var3;
        this.key = var4;
        this.name = var5;
        this.color = var6;
    }

    public int getId() {
        return this.id;
    }

    public MapColor getColor() {
        return this.color;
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

