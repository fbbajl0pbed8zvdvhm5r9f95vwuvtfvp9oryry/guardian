import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum byh {
    a("file"),
    b("event");

    private final String c;

    byh(String var3) {
        this.c = var3;
    }

    public static byh a(String var0) {
        for (byh var4 : values()) {
            if (var4.c.equals(var0)) {
                return var4;
            }
        }

        return null;
    }
}

