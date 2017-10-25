package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Formatting;
import net.minecraft.util.StringSerializable;

public enum DyeColor implements StringSerializable {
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

    private static final DyeColor[] BY_ID = new DyeColor[values().length];
    private static final DyeColor[] BY_METADATA = new DyeColor[values().length];
    private final int id;
    private final int metadata;
    private final String key;
    private final String name;
    private final int textureDiffuseColorRGB;
    private final int textureDiffuseColor;
    private final float[] textureDiffuseColors;
    private final Formatting formatting;

    DyeColor(int i, int j, String string, String string2, int k, Formatting formatting) {
        this.id = i;
        this.metadata = j;
        this.key = string;
        this.name = string2;
        this.textureDiffuseColorRGB = k;
        this.formatting = formatting;
        int l = (k & 0xFF0000) >> 16;
        int m = (k & 0xFF00) >> 8;
        int n = (k & 0xFF) >> 0;
        this.textureDiffuseColor = n << 16 | m << 8 | l << 0;
        this.textureDiffuseColors = new float[]{l / 255.0F, m / 255.0F, n / 255.0F};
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

    public float[] getTextureDiffuseColors() {
        return this.textureDiffuseColors;
    }

    @Environment(EnvType.CLIENT)
    public int getTextureDiffuseColor() {
        return this.textureDiffuseColor;
    }

    public static DyeColor byMetadata(int i) {
        if (i < 0 || i >= BY_METADATA.length) {
            i = 0;
        }

        return BY_METADATA[i];
    }

    public static DyeColor byId(int i) {
        if (i < 0 || i >= BY_ID.length) {
            i = 0;
        }

        return BY_ID[i];
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    static {
        for (DyeColor dyeColor : values()) {
            BY_ID[dyeColor.getId()] = dyeColor;
            BY_METADATA[dyeColor.getMetadata()] = dyeColor;
        }
    }
}

