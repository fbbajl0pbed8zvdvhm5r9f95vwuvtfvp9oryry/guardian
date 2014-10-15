package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.StringSerializable;

public enum StoneSlabBlock__Variant implements StringSerializable {
    STONE(0, MapColor.STONE, "stone"),
    SAND(1, MapColor.SAND, "sandstone", "sand"),
    WOOD(2, MapColor.WOOD, "wood_old", "wood"),
    COBBLESTONE(3, MapColor.STONE, "cobblestone", "cobble"),
    BRICK(4, MapColor.RED, "brick"),
    SMOOTHBRICK(5, MapColor.STONE, "stone_brick", "smoothStoneBrick"),
    NETHERBRICK(6, MapColor.NETHER, "nether_brick", "netherBrick"),
    QUARTZ(7, MapColor.QUARTZ, "quartz");

    private static final StoneSlabBlock__Variant[] BY_ID = new StoneSlabBlock__Variant[values().length];
    private final int id;
    private final MapColor color;
    private final String key;
    private final String name;

    StoneSlabBlock__Variant(int var3, MapColor var4, String var5) {
        this(var3, var4, var5, var5);
    }

    StoneSlabBlock__Variant(int var3, MapColor var4, String var5, String var6) {
        this.id = var3;
        this.color = var4;
        this.key = var5;
        this.name = var6;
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

