import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bxe {
    private static bxh a;

    static void a(bxh var0) {
        a = var0;
    }

    public static String a(String var0, Object... var1) {
        return a.a(var0, var1);
    }
}

