package net.minecraft.block.material;

public class MapColor {
    public static final MapColor[] BY_ID = new MapColor[16];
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
    public final int color;
    public final int id;

    private MapColor(int var1, int var2) {
        this.id = var1;
        this.color = var2;
        BY_ID[var1] = this;
    }
}

