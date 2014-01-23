import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum zk {
    a(0, "options.chat.visibility.full"),
    b(1, "options.chat.visibility.system"),
    c(2, "options.chat.visibility.hidden");

    private static final zk[] d = new zk[values().length];
    private final int e;
    private final String f;

    zk(int var3, String var4) {
        this.e = var3;
        this.f = var4;
    }

    public int a() {
        return this.e;
    }

    public static zk a(int var0) {
        return d[var0 % d.length];
    }

    @Environment(EnvType.CLIENT)
    public String b() {
        return this.f;
    }

    static {
        for (zk var3 : values()) {
            d[var3.e] = var3;
        }
    }
}

