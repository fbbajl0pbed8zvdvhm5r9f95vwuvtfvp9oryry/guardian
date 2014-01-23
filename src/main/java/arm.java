import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;

public class arm {
    private static final Map a = Maps.newHashMap();

    public static synchronized ark a(File var0, int var1, int var2) {
        File var3 = new File(var0, "region");
        File var4 = new File(var3, "r." + (var1 >> 5) + "." + (var2 >> 5) + ".mca");
        ark var5 = (ark)a.get(var4);
        if (var5 != null) {
            return var5;
        }

        if (!var3.exists()) {
            var3.mkdirs();
        }

        if (a.size() >= 256) {
            a();
        }

        ark var6 = new ark(var4);
        a.put(var4, var6);
        return var6;
    }

    public static synchronized void a() {
        for (ark var1 : a.values()) {
            try {
                if (var1 != null) {
                    var1.c();
                }
            } catch (IOException var3) {
                var3.printStackTrace();
            }
        }

        a.clear();
    }

    public static DataInputStream c(File var0, int var1, int var2) {
        ark var3 = a(var0, var1, var2);
        return var3.a(var1 & 31, var2 & 31);
    }

    public static DataOutputStream d(File var0, int var1, int var2) {
        ark var3 = a(var0, var1, var2);
        return var3.b(var1 & 31, var2 & 31);
    }
}

