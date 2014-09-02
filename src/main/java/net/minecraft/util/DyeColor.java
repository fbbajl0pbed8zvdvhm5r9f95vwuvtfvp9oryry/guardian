package net.minecraft.util;

import net.minecraft.block.material.MaterialColor;

public enum DyeColor implements StringIdentifiable {
    WHITE(0, 15, "white", "white", MaterialColor.WHITE, Formatting.WHITE),
    ORANGE(1, 14, "orange", "orange", MaterialColor.ORANGE, Formatting.GOLD),
    MAGENTA(2, 13, "magenta", "magenta", MaterialColor.MAGENTA, Formatting.AQUA),
    LIGHT_BLUE(3, 12, "light_blue", "lightBlue", MaterialColor.LIGHT_BLUE, Formatting.BLUE),
    YELLOW(4, 11, "yellow", "yellow", MaterialColor.YELLOW, Formatting.YELLOW),
    LIME(5, 10, "lime", "lime", MaterialColor.LIME, Formatting.GREEN),
    PINK(6, 9, "pink", "pink", MaterialColor.PINK, Formatting.LIGHT_PURPLE),
    GRAY(7, 8, "gray", "gray", MaterialColor.GRAY, Formatting.DARK_GRAY),
    SILVER(8, 7, "silver", "silver", MaterialColor.LIGHT_GRAY, Formatting.GRAY),
    CYAN(9, 6, "cyan", "cyan", MaterialColor.CYAN, Formatting.DARK_AQUA),
    PURPLE(10, 5, "purple", "purple", MaterialColor.PURPLE, Formatting.DARK_PURPLE),
    BLUE(11, 4, "blue", "blue", MaterialColor.BLUE, Formatting.DARK_BLUE),
    BROWN(12, 3, "brown", "brown", MaterialColor.BROWN, Formatting.GOLD),
    GREEN(13, 2, "green", "green", MaterialColor.GREEN, Formatting.DARK_GREEN),
    RED(14, 1, "red", "red", MaterialColor.RED, Formatting.DARK_RED),
    BLACK(15, 0, "black", "black", MaterialColor.BLACK, Formatting.BLACK);

    private static final DyeColor[] COLORS2 = new DyeColor[values().length];
    private static final DyeColor[] COLORS = new DyeColor[values().length];
    private final int id;
    private final int idSwapped;
    private final String name;
    private final String translationKey;
    private final MaterialColor color;
    private final Formatting formatting;

    DyeColor(int var3, int var4, String var5, String var6, MaterialColor var7, Formatting var8) {
        this.id = var3;
        this.idSwapped = var4;
        this.name = var5;
        this.translationKey = var6;
        this.color = var7;
        this.formatting = var8;
    }

    public int getId() {
        return this.id;
    }

    public int getSwappedId() {
        return this.idSwapped;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public MaterialColor getMaterialColor() {
        return this.color;
    }

    public static DyeColor getById(int var0) {
        if (var0 < 0 || var0 >= COLORS.length) {
            var0 = 0;
        }

        return COLORS[var0];
    }

    public static DyeColor byId(int var0) {
        if (var0 < 0 || var0 >= COLORS2.length) {
            var0 = 0;
        }

        return COLORS2[var0];
    }

    @Override
    public String toString() {
        return this.translationKey;
    }

    @Override
    public String asString() {
        return this.name;
    }

    static {
        for (DyeColor var3 : values()) {
            COLORS2[var3.getId()] = var3;
            COLORS[var3.getSwappedId()] = var3;
        }
    }
}

