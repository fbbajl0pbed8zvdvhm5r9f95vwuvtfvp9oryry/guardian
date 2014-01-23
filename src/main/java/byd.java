import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class byd extends bxz {
    public static byd a(bwp var0, float var1) {
        return new byd(var0, 0.25F, var1, false, 0, byk.a, 0.0F, 0.0F, 0.0F);
    }

    public static byd a(bwp var0) {
        return new byd(var0, 1.0F, 1.0F, false, 0, byk.a, 0.0F, 0.0F, 0.0F);
    }

    public static byd a(bwp var0, float var1, float var2, float var3) {
        return new byd(var0, 4.0F, 1.0F, false, 0, byk.b, var1, var2, var3);
    }

    public byd(bwp var1, float var2, float var3, float var4, float var5, float var6) {
        this(var1, var2, var3, false, 0, byk.b, var4, var5, var6);
    }

    private byd(bwp var1, float var2, float var3, boolean var4, int var5, byk var6, float var7, float var8, float var9) {
        super(var1);
        this.b = var2;
        this.c = var3;
        this.d = var7;
        this.e = var8;
        this.f = var9;
        this.g = var4;
        this.h = var5;
        this.i = var6;
    }
}

