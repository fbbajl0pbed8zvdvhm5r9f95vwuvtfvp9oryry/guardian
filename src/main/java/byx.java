import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum byx {
    a(new bwp("minecraft:music.menu"), 20, 600),
    b(new bwp("minecraft:music.game"), 12000, 24000),
    c(new bwp("minecraft:music.game.creative"), 1200, 3600),
    d(new bwp("minecraft:music.game.end.credits"), Integer.MAX_VALUE, Integer.MAX_VALUE),
    e(new bwp("minecraft:music.game.nether"), 1200, 3600),
    f(new bwp("minecraft:music.game.end.dragon"), 0, 0),
    g(new bwp("minecraft:music.game.end"), 6000, 24000);

    private final bwp h;
    private final int i;
    private final int j;

    byx(bwp var3, int var4, int var5) {
        this.h = var3;
        this.i = var4;
        this.j = var5;
    }

    public bwp a() {
        return this.h;
    }

    public int b() {
        return this.i;
    }

    public int c() {
        return this.j;
    }
}

