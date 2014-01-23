import com.google.common.collect.Maps;
import java.util.Map;

public enum xm {
    a(0, "MinecartRideable"),
    b(1, "MinecartChest"),
    c(2, "MinecartFurnace"),
    d(3, "MinecartTNT"),
    e(4, "MinecartSpawner"),
    f(5, "MinecartHopper"),
    g(6, "MinecartCommandBlock");

    private static final Map h = Maps.newHashMap();
    private final int i;
    private final String j;

    xm(int var3, String var4) {
        this.i = var3;
        this.j = var4;
    }

    public int a() {
        return this.i;
    }

    public String b() {
        return this.j;
    }

    public static xm a(int var0) {
        xm var1 = (xm)h.get(var0);
        return var1 == null ? a : var1;
    }

    static {
        for (xm var3 : values()) {
            h.put(var3.a(), var3);
        }
    }
}

