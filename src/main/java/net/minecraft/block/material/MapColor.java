package net.minecraft.block.material;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.ColoredBlock;

public class MapColor {
    public static final MapColor[] BY_ID = new MapColor[64];
    public static final MapColor AIR = new MapColor(0, 0);
    public static final MapColor GRASS = new MapColor(1, 8368696);
    public static final MapColor SAND = new MapColor(2, 16247203);
    public static final MapColor WEB = new MapColor(3, 10987431);
    public static final MapColor LAVA = new MapColor(4, 16711680);
    public static final MapColor ICE = new MapColor(5, 10526975);
    public static final MapColor IRON = new MapColor(6, 10987431);
    public static final MapColor FOLIAGE = new MapColor(7, 31744);
    public static final MapColor WHITE = new MapColor(8, 16777215);
    public static final MapColor CLAY = new MapColor(9, 10791096);
    public static final MapColor DIRT = new MapColor(10, 12020271);
    public static final MapColor STONE = new MapColor(11, 7368816);
    public static final MapColor WATER = new MapColor(12, 4210943);
    public static final MapColor WOOD = new MapColor(13, 6837042);
    public static final MapColor QUARTZ = new MapColor(14, 16776437);
    public static final MapColor ORANGE = new MapColor(15, 14188339);
    public static final MapColor MAGENTA = new MapColor(16, 11685080);
    public static final MapColor LIGHT_BLUE = new MapColor(17, 6724056);
    public static final MapColor YELLOW = new MapColor(18, 15066419);
    public static final MapColor LIME = new MapColor(19, 8375321);
    public static final MapColor PINK = new MapColor(20, 15892389);
    public static final MapColor GRAY = new MapColor(21, 5000268);
    public static final MapColor LIGHT_GRAY = new MapColor(22, 10066329);
    public static final MapColor CYAN = new MapColor(23, 5013401);
    public static final MapColor PURPLE = new MapColor(24, 8339378);
    public static final MapColor BLUE = new MapColor(25, 3361970);
    public static final MapColor BROWN = new MapColor(26, 6704179);
    public static final MapColor GREEN = new MapColor(27, 6717235);
    public static final MapColor RED = new MapColor(28, 10040115);
    public static final MapColor BLACK = new MapColor(29, 1644825);
    public static final MapColor GOLD = new MapColor(30, 16445005);
    public static final MapColor DIAMOND = new MapColor(31, 6085589);
    public static final MapColor LAPIS = new MapColor(32, 4882687);
    public static final MapColor EMERALD = new MapColor(33, 55610);
    public static final MapColor SPRUCE = new MapColor(34, 1381407);
    public static final MapColor NETHER = new MapColor(35, 7340544);
    public final int color;
    public final int id;

    private MapColor(int var1, int var2) {
        if (var1 >= 0 && var1 <= 63) {
            this.id = var1;
            this.color = var2;
            BY_ID[var1] = this;
        } else {
            throw new IndexOutOfBoundsException("Map colour ID must be between 0 and 63 (inclusive)");
        }
    }

    public static MapColor forDyeColor(int var0) {
        switch (ColoredBlock.getItemMetadataForBlockMetadata(var0)) {
            case 0:
                return BLACK;
            case 1:
                return RED;
            case 2:
                return GREEN;
            case 3:
                return BROWN;
            case 4:
                return BLUE;
            case 5:
                return PURPLE;
            case 6:
                return CYAN;
            case 7:
                return LIGHT_GRAY;
            case 8:
                return GRAY;
            case 9:
                return PINK;
            case 10:
                return LIME;
            case 11:
                return YELLOW;
            case 12:
                return LIGHT_BLUE;
            case 13:
                return MAGENTA;
            case 14:
                return ORANGE;
            case 15:
                return WHITE;
            default:
                return AIR;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getColor(int var1) {
        short var2 = 220;
        if (var1 == 3) {
            var2 = 135;
        }

        if (var1 == 2) {
            var2 = 255;
        }

        if (var1 == 1) {
            var2 = 220;
        }

        if (var1 == 0) {
            var2 = 180;
        }

        int var3 = (this.color >> 16 & 0xFF) * var2 / 255;
        int var4 = (this.color >> 8 & 0xFF) * var2 / 255;
        int var5 = (this.color & 0xFF) * var2 / 255;
        return 0xFF000000 | var3 << 16 | var4 << 8 | var5;
    }
}

