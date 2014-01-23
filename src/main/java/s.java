import java.util.UUID;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class s {
    private static final Pattern a = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}");

    @Environment(EnvType.CLIENT)
    public static t a() {
        String var0 = System.getProperty("os.name").toLowerCase();
        if (var0.contains("win")) {
            return t.c;
        } else if (var0.contains("mac")) {
            return t.d;
        } else if (var0.contains("solaris")) {
            return t.b;
        } else if (var0.contains("sunos")) {
            return t.b;
        } else if (var0.contains("linux")) {
            return t.a;
        } else {
            return var0.contains("unix") ? t.a : t.e;
        }
    }

    public static boolean a(String var0) {
        return a.matcher(var0).matches();
    }

    public static UUID b(String var0) {
        if (var0 == null) {
            return null;
        }

        if (a(var0)) {
            return UUID.fromString(var0);
        }

        if (var0.length() == 32) {
            String var1 = var0.substring(0, 8)
                + "-"
                + var0.substring(8, 12)
                + "-"
                + var0.substring(12, 16)
                + "-"
                + var0.substring(16, 20)
                + "-"
                + var0.substring(20, 32);
            if (a(var1)) {
                return UUID.fromString(var1);
            }
        }

        return null;
    }
}

