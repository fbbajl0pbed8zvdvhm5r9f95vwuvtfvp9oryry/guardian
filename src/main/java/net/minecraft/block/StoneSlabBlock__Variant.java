package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum StoneSlabBlock__Variant implements StringSerializable {
    STONE(0, "stone"),
    SAND(1, "sandstone", "sand"),
    WOOD(2, "wood_old", "wood"),
    COBBLESTONE(3, "cobblestone", "cobble"),
    BRICK(4, "brick"),
    SMOOTHBRICK(5, "stone_brick", "smoothStoneBrick"),
    NETHERBRICK(6, "nether_brick", "netherBrick"),
    QUARTZ(7, "quartz");

    private static final StoneSlabBlock__Variant[] BY_ID = new StoneSlabBlock__Variant[values().length];
    private final int id;
    private final String key;
    private final String name;

    StoneSlabBlock__Variant(int var3, String var4) {
        this(var3, var4, var4);
    }

    StoneSlabBlock__Variant(int var3, String var4, String var5) {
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

    public static StoneSlabBlock__Variant byId(int var0) {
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
        for (StoneSlabBlock__Variant var3 : values()) {
            BY_ID[var3.getId()] = var3;
        }
    }
}

