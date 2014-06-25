package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.util.StringSerializable;

public enum DyeColor implements StringSerializable {
    WHITE(0, 15, "white", "white", MapColor.WHITE),
    ORANGE(1, 14, "orange", "orange", MapColor.ORANGE),
    MAGENTA(2, 13, "magenta", "magenta", MapColor.MAGENTA),
    LIGHT_BLUE(3, 12, "light_blue", "lightBlue", MapColor.LIGHT_BLUE),
    YELLOW(4, 11, "yellow", "yellow", MapColor.YELLOW),
    LIME(5, 10, "lime", "lime", MapColor.LIME),
    PINK(6, 9, "pink", "pink", MapColor.PINK),
    GRAY(7, 8, "gray", "gray", MapColor.GRAY),
    SILVER(8, 7, "silver", "silver", MapColor.LIGHT_GRAY),
    CYAN(9, 6, "cyan", "cyan", MapColor.CYAN),
    PURPLE(10, 5, "purple", "purple", MapColor.PURPLE),
    BLUE(11, 4, "blue", "blue", MapColor.BLUE),
    BROWN(12, 3, "brown", "brown", MapColor.BROWN),
    GREEN(13, 2, "green", "green", MapColor.GREEN),
    RED(14, 1, "red", "red", MapColor.RED),
    BLACK(15, 0, "black", "black", MapColor.BLACK);

    private static final DyeColor[] BY_ID = new DyeColor[values().length];
    private static final DyeColor[] BY_METADATA = new DyeColor[values().length];
    private final int id;
    private final int metadata;
    private final String key;
    private final String name;
    private final MapColor mapColor;

    DyeColor(int var3, int var4, String var5, String var6, MapColor var7) {
        this.id = var3;
        this.metadata = var4;
        this.key = var5;
        this.name = var6;
        this.mapColor = var7;
    }

    public int getId() {
        return this.id;
    }

    public int getMetadata() {
        return this.metadata;
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    public MapColor getMapColor() {
        return this.mapColor;
    }

    public static DyeColor byMetadata(int var0) {
        if (var0 < 0 || var0 >= BY_METADATA.length) {
            var0 = 0;
        }

        return BY_METADATA[var0];
    }

    public static DyeColor byId(int var0) {
        if (var0 < 0 || var0 >= BY_ID.length) {
            var0 = 0;
        }

        return BY_ID[var0];
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }

    static {
        for (DyeColor var3 : values()) {
            BY_ID[var3.getId()] = var3;
            BY_METADATA[var3.getMetadata()] = var3;
        }
    }
}

