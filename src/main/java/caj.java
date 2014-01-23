import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class caj {
    private static Proxy a;

    public static Proxy a() {
        return a;
    }

    public static void a(Proxy var0) {
        if (a == null) {
            a = var0;
        }
    }
}

