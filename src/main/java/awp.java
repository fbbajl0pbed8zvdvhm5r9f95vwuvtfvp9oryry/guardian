import com.google.common.collect.Maps;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class awp {
    private static final Logger a = LogManager.getLogger();
    private static Map b = Maps.newHashMap();
    private static Map c = Maps.newHashMap();
    private static Map d = Maps.newHashMap();
    private static Map e = Maps.newHashMap();

    private static void b(Class var0, String var1) {
        b.put(var1, var0);
        c.put(var0, var1);
    }

    static void a(Class var0, String var1) {
        d.put(var1, var0);
        e.put(var0, var1);
    }

    public static String a(awu var0) {
        return (String)c.get(var0.getClass());
    }

    public static String a(awr var0) {
        return (String)e.get(var0.getClass());
    }

    public static awu a(ea var0, ahn var1) {
        awu var2 = null;

        try {
            Class var3 = (Class)b.get(var0.j("id"));
            if (var3 != null) {
                var2 = (awu)var3.newInstance();
            }
        } catch (Exception var4) {
            a.warn("Failed Start with id " + var0.j("id"));
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.a(var1, var0);
        } else {
            a.warn("Skipping Structure with id " + var0.j("id"));
        }

        return var2;
    }

    public static awr b(ea var0, ahn var1) {
        awr var2 = null;

        try {
            Class var3 = (Class)d.get(var0.j("id"));
            if (var3 != null) {
                var2 = (awr)var3.newInstance();
            }
        } catch (Exception var4) {
            a.warn("Failed Piece with id " + var0.j("id"));
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.a(var1, var0);
        } else {
            a.warn("Skipping Piece with id " + var0.j("id"));
        }

        return var2;
    }

    static {
        b(aui.class, "Mineshaft");
        b(aww.class, "Village");
        b(auk.class, "Fortress");
        b(avp.class, "Stronghold");
        b(avg.class, "Temple");
        auc.a();
        awx.a();
        aul.a();
        avq.a();
        avh.a();
    }
}

