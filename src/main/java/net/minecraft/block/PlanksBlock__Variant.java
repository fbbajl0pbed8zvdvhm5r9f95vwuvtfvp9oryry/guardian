package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum PlanksBlock__Variant {
    OAK(0, "oak", "oak", "oak"),
    SPRUCE(1, "spruce", "spruce", "spruce"),
    BIRCH(2, "birch", "birch", "birch"),
    JUNGLE(3, "jungle", "jungle", "jungle"),
    ACACIA(4, "acacia", "acacia", "acacia"),
    DARK_OAK(5, "big_oak", "roofed_oak", "big_oak");

    private static final PlanksBlock__Variant[] BY_ID = new PlanksBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String treeType;
    private final String name;

    PlanksBlock__Variant(int var3, String var4, String var5, String var6) {
        this.id = var3;
        this.key = var4;
        this.treeType = var5;
        this.name = var6;
    }

    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public String getTreeType() {
        return this.treeType;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static PlanksBlock__Variant byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    static {
        for (PlanksBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

