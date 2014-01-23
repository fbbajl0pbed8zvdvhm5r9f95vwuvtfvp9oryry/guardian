import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import gnu.trove.map.TIntObjectMap;
import gnu.trove.map.hash.TIntObjectHashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;

public enum ff {
    a(-1),
    b(0),
    c(1),
    d(2);

    private static final TIntObjectMap e = new TIntObjectHashMap();
    private static final Map f = Maps.newHashMap();
    private final int g;
    private final BiMap h = HashBiMap.create();
    private final BiMap i = HashBiMap.create();

    ff(int var3) {
        this.g = var3;
    }

    protected ff a(int var1, Class var2) {
        if (this.h.containsKey(var1)) {
            String var4 = "Serverbound packet ID " + var1 + " is already assigned to " + this.h.get(var1) + "; cannot re-assign to " + var2;
            LogManager.getLogger().fatal(var4);
            throw new IllegalArgumentException(var4);
        } else if (this.h.containsValue(var2)) {
            String var3 = "Serverbound packet " + var2 + " is already assigned to ID " + this.h.inverse().get(var2) + "; cannot re-assign to " + var1;
            LogManager.getLogger().fatal(var3);
            throw new IllegalArgumentException(var3);
        } else {
            this.h.put(var1, var2);
            return this;
        }
    }

    protected ff b(int var1, Class var2) {
        if (this.i.containsKey(var1)) {
            String var4 = "Clientbound packet ID " + var1 + " is already assigned to " + this.i.get(var1) + "; cannot re-assign to " + var2;
            LogManager.getLogger().fatal(var4);
            throw new IllegalArgumentException(var4);
        } else if (this.i.containsValue(var2)) {
            String var3 = "Clientbound packet " + var2 + " is already assigned to ID " + this.i.inverse().get(var2) + "; cannot re-assign to " + var1;
            LogManager.getLogger().fatal(var3);
            throw new IllegalArgumentException(var3);
        } else {
            this.i.put(var1, var2);
            return this;
        }
    }

    public BiMap a() {
        return this.h;
    }

    public BiMap b() {
        return this.i;
    }

    public BiMap a(boolean var1) {
        return var1 ? this.b() : this.a();
    }

    public BiMap b(boolean var1) {
        return var1 ? this.a() : this.b();
    }

    public int c() {
        return this.g;
    }

    public static ff a(int var0) {
        return (ff)e.get(var0);
    }

    public static ff a(gf var0) {
        return (ff)f.get(var0.getClass());
    }

    static {
        for (ff var3 : values()) {
            e.put(var3.c(), var3);

            for (Class var5 : Iterables.concat(var3.b().values(), var3.a().values())) {
                if (f.containsKey(var5) && f.get(var5) != var3) {
                    throw new Error("Packet " + var5 + " is already assigned to protocol " + f.get(var5) + " - can't reassign to " + var3);
                }

                f.put(var5, var3);
            }
        }
    }
}

