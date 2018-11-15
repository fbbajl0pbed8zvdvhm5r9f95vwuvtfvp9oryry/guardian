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
    WHITE(0, "white", 16383998, MapColor.WHITE, 15790320, 16777215),
    ORANGE(1, "orange", 16351261, MapColor.ORANGE, 15435844, 16738335),
    MAGENTA(2, "magenta", 13061821, MapColor.MAGENTA, 12801229, 16711935),
    LIGHT_BLUE(3, "light_blue", 3847130, MapColor.LIGHT_BLUE, 6719955, 10141901),
    YELLOW(4, "yellow", 16701501, MapColor.YELLOW, 14602026, 16776960),
    LIME(5, "lime", 8439583, MapColor.LIME, 4312372, 12582656),
    PINK(6, "pink", 15961002, MapColor.PINK, 14188952, 16738740),
    GRAY(7, "gray", 4673362, MapColor.GRAY, 4408131, 8421504),
    SILVER(8, "light_gray", 10329495, MapColor.LIGHT_GRAY, 11250603, 13882323),
    CYAN(9, "cyan", 1481884, MapColor.CYAN, 2651799, 65535),
    PURPLE(10, "purple", 8991416, MapColor.PURPLE, 8073150, 10494192),
    BLUE(11, "blue", 3949738, MapColor.BLUE, 2437522, 255),
    BROWN(12, "brown", 8606770, MapColor.BROWN, 5320730, 9127187),
    GREEN(13, "green", 6192150, MapColor.GREEN, 3887386, 65280),
    RED(14, "red", 11546150, MapColor.RED, 11743532, 16711680),
    BLACK(15, "black", 1908001, MapColor.BLACK, 1973019, 0);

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
    private final int f_08377841;

    DyeColor(int i, String string, int j, MapColor mapColor, int k, int l) {
        this.id = i;
        this.key = string;
        this.textureDiffuseColorRGB = j;
        this.mapColor = mapColor;
        this.f_08377841 = l;
        int m = (j & 0xFF0000) >> 16;
        int n = (j & 0xFF00) >> 8;
        int o = (j & 0xFF) >> 0;
        this.textureDiffuseColorBGR = o << 16 | n << 8 | m << 0;
        this.textureDiffuseColors = new float[]{m / 255.0F, n / 255.0F, o / 255.0F};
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

    @Environment(EnvType.CLIENT)
    public int m_40506843() {
        return this.f_08377841;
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

