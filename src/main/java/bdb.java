import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum bdb {
    a("legacy"),
    b("mojang");

    private static final Map c = Maps.newHashMap();
    private final String d;

    bdb(String var3) {
        this.d = var3;
    }

    public static bdb a(String var0) {
        return (bdb)c.get(var0.toLowerCase());
    }

    static {
        for (bdb var3 : values()) {
            c.put(var3.d, var3);
        }
    }
}

