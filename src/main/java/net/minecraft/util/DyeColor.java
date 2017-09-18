package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum DyeColor implements StringIdentifiable {
    WHITE(0, 15, "white", "white", 16383998, Formatting.WHITE),
    ORANGE(1, 14, "orange", "orange", 16351261, Formatting.GOLD),
    MAGENTA(2, 13, "magenta", "magenta", 13061821, Formatting.AQUA),
    LIGHT_BLUE(3, 12, "light_blue", "lightBlue", 3847130, Formatting.BLUE),
    YELLOW(4, 11, "yellow", "yellow", 16701501, Formatting.YELLOW),
    LIME(5, 10, "lime", "lime", 8439583, Formatting.GREEN),
    PINK(6, 9, "pink", "pink", 15961002, Formatting.LIGHT_PURPLE),
    GRAY(7, 8, "gray", "gray", 4673362, Formatting.DARK_GRAY),
    SILVER(8, 7, "silver", "silver", 10329495, Formatting.GRAY),
    CYAN(9, 6, "cyan", "cyan", 1481884, Formatting.DARK_AQUA),
    PURPLE(10, 5, "purple", "purple", 8991416, Formatting.DARK_PURPLE),
    BLUE(11, 4, "blue", "blue", 3949738, Formatting.DARK_BLUE),
    BROWN(12, 3, "brown", "brown", 8606770, Formatting.GOLD),
    GREEN(13, 2, "green", "green", 6192150, Formatting.DARK_GREEN),
    RED(14, 1, "red", "red", 11546150, Formatting.DARK_RED),
    BLACK(15, 0, "black", "black", 1908001, Formatting.BLACK);

    private static final DyeColor[] COLORS2 = new DyeColor[values().length];
    private static final DyeColor[] COLORS = new DyeColor[values().length];
    private final int id;
    private final int idSwapped;
    private final String name;
    private final String translationKey;
    private final int rawColor;
    private final float[] colorComponents;
    private final Formatting formatting;

    DyeColor(int i, int j, String string, String string2, int k, Formatting formatting) {
        this.id = i;
        this.idSwapped = j;
        this.name = string;
        this.translationKey = string2;
        this.rawColor = k;
        this.formatting = formatting;
        int l = (k & 0xFF0000) >> 16;
        int m = (k & 0xFF00) >> 8;
        int n = (k & 0xFF) >> 0;
        this.colorComponents = new float[]{l / 255.0F, m / 255.0F, n / 255.0F};
    }

    public int getId() {
        return this.id;
    }

    public int getSwappedId() {
        return this.idSwapped;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public float[] getColorComponents() {
        return this.colorComponents;
    }

    @Environment(EnvType.CLIENT)
    public int method_14222() {
        return this.rawColor;
    }

    public static DyeColor getById(int id) {
        if (id < 0 || id >= COLORS.length) {
            id = 0;
        }

        return COLORS[id];
    }

    public static DyeColor byId(int id) {
        if (id < 0 || id >= COLORS2.length) {
            id = 0;
        }

        return COLORS2[id];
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
        for (DyeColor dyeColor : values()) {
            COLORS2[dyeColor.getId()] = dyeColor;
            COLORS[dyeColor.getSwappedId()] = dyeColor;
        }
    }
}

