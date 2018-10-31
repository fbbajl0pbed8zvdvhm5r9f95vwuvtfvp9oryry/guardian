package net.minecraft.item;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.util.StringSerializable;

public enum DyeColor implements StringSerializable {
    WHITE(0, "white", 16383998, MapColor.WHITE, 15790320),
    ORANGE(1, "orange", 16351261, MapColor.ORANGE, 15435844),
    MAGENTA(2, "magenta", 13061821, MapColor.MAGENTA, 12801229),
    LIGHT_BLUE(3, "light_blue", 3847130, MapColor.LIGHT_BLUE, 6719955),
    YELLOW(4, "yellow", 16701501, MapColor.YELLOW, 14602026),
    LIME(5, "lime", 8439583, MapColor.LIME, 4312372),
    PINK(6, "pink", 15961002, MapColor.PINK, 14188952),
    GRAY(7, "gray", 4673362, MapColor.GRAY, 4408131),
    SILVER(8, "light_gray", 10329495, MapColor.LIGHT_GRAY, 11250603),
    CYAN(9, "cyan", 1481884, MapColor.CYAN, 2651799),
    PURPLE(10, "purple", 8991416, MapColor.PURPLE, 8073150),
    BLUE(11, "blue", 3949738, MapColor.BLUE, 2437522),
    BROWN(12, "brown", 8606770, MapColor.BROWN, 5320730),
    GREEN(13, "green", 6192150, MapColor.GREEN, 3887386),
    RED(14, "red", 11546150, MapColor.RED, 11743532),
    BLACK(15, "black", 1908001, MapColor.BLACK, 1973019);

    private static final DyeColor[] BY_ID = Arrays.stream(values()).sorted(Comparator.comparingInt(DyeColor::getId)).toArray(DyeColor[]::new);
    private static final Int2ObjectOpenHashMap<DyeColor> BY_FIREWORK_COLOR = new Int2ObjectOpenHashMap<>(
        Arrays.stream(values()).collect(Collectors.toMap(dyeColor -> dyeColor.fireworkColor, dyeColor -> (DyeColor)dyeColor))
    );
    private final int id;
    private final String key;
    private final MapColor mapColor;
    private final int textureDiffuseColorRGB;
    private final int textureDiffuseColorBGR;
    private final float[] textureDiffuseColors;
    private final int fireworkColor;

    DyeColor(int i, String string, int j, MapColor mapColor, int k) {
        this.id = i;
        this.key = string;
        this.textureDiffuseColorRGB = j;
        this.mapColor = mapColor;
        int l = (j & 0xFF0000) >> 16;
        int m = (j & 0xFF00) >> 8;
        int n = (j & 0xFF) >> 0;
        this.textureDiffuseColorBGR = n << 16 | m << 8 | l << 0;
        this.textureDiffuseColors = new float[]{l / 255.0F, m / 255.0F, n / 255.0F};
        this.fireworkColor = k;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public int getTextureDiffuseColor() {
        return this.textureDiffuseColorBGR;
    }

    public float[] getTextureDiffuseColors() {
        return this.textureDiffuseColors;
    }

    public MapColor getMapColor() {
        return this.mapColor;
    }

    public int getFireworkColor() {
        return this.fireworkColor;
    }

    public static DyeColor byId(int i) {
        if (i < 0 || i >= BY_ID.length) {
            i = 0;
        }

        return BY_ID[i];
    }

    public static DyeColor byKey(String string, DyeColor dyeColor) {
        for (DyeColor dyeColor2 : values()) {
            if (dyeColor2.key.equals(string)) {
                return dyeColor2;
            }
        }

        return dyeColor;
    }

    @Override
    public String toString() {
        return this.key;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static DyeColor byFireworkColor(int i) {
        return BY_FIREWORK_COLOR.get(i);
    }

    @Override
    public String serializeToString() {
        return this.key;
    }
}

