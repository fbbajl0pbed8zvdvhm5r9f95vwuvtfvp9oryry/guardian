import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class bpc {
    public static float a;
    public static int b;
    public static String c;
    public static boolean d;

    public static void a(wv var0, boolean var1) {
        a = var0.aU() / var0.bb();
        b = 100;
        c = var0.c_().d();
        d = var1;
    }
}

