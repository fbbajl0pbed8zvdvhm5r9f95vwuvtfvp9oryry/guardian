package net.minecraft.block.material;

public class MaterialColor {
    public static final MaterialColor[] COLORS = new MaterialColor[16];
    public static final MaterialColor AIR = new MaterialColor(0, 0);
    public static final MaterialColor GRASS = new MaterialColor(1, 8368696);
    public static final MaterialColor SAND = new MaterialColor(2, 16247203);
    public static final MaterialColor WEB = new MaterialColor(3, 10987431);
    public static final MaterialColor LAVA = new MaterialColor(4, 16711680);
    public static final MaterialColor ICE = new MaterialColor(5, 10526975);
    public static final MaterialColor IRON = new MaterialColor(6, 10987431);
    public static final MaterialColor FOLIAGE = new MaterialColor(7, 31744);
    public static final MaterialColor WHITE = new MaterialColor(8, 16777215);
    public static final MaterialColor CLAY = new MaterialColor(9, 10791096);
    public static final MaterialColor DIRT = new MaterialColor(10, 12020271);
    public static final MaterialColor STONE = new MaterialColor(11, 7368816);
    public static final MaterialColor WATER = new MaterialColor(12, 4210943);
    public static final MaterialColor WOOD = new MaterialColor(13, 6837042);
    public final int color;
    public final int id;

    private MaterialColor(int var1, int var2) {
        this.id = var1;
        this.color = var2;
        COLORS[var1] = this;
    }
}

