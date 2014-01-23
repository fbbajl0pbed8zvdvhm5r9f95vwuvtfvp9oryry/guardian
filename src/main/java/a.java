import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum a {
    a("BLACK", '0'),
    b("DARK_BLUE", '1'),
    c("DARK_GREEN", '2'),
    d("DARK_AQUA", '3'),
    e("DARK_RED", '4'),
    f("DARK_PURPLE", '5'),
    g("GOLD", '6'),
    h("GRAY", '7'),
    i("DARK_GRAY", '8'),
    j("BLUE", '9'),
    k("GREEN", 'a'),
    l("AQUA", 'b'),
    m("RED", 'c'),
    n("LIGHT_PURPLE", 'd'),
    o("YELLOW", 'e'),
    p("WHITE", 'f'),
    q("OBFUSCATED", 'k', true),
    r("BOLD", 'l', true),
    s("STRIKETHROUGH", 'm', true),
    t("UNDERLINE", 'n', true),
    u("ITALIC", 'o', true),
    v("RESET", 'r');

    private static final Map w = Maps.newHashMap();
    private static final Pattern x = Pattern.compile("(?i)" + String.valueOf('§') + "[0-9A-FK-OR]");
    private final String y;
    private final char z;
    private final boolean A;
    private final String B;

    private static String c(String var0) {
        return var0.toLowerCase().replaceAll("[^a-z]", "");
    }

    a(String var3, char var4) {
        this(var3, var4, false);
    }

    a(String var3, char var4, boolean var5) {
        this.y = var3;
        this.z = var4;
        this.A = var5;
        this.B = "§" + var4;
    }

    public boolean b() {
        return this.A;
    }

    public boolean c() {
        return !this.A && this != v;
    }

    public String d() {
        return this.name().toLowerCase();
    }

    @Override
    public String toString() {
        return this.B;
    }

    @Environment(EnvType.CLIENT)
    public static String a(String var0) {
        return var0 == null ? null : x.matcher(var0).replaceAll("");
    }

    public static a b(String var0) {
        return var0 == null ? null : (a)w.get(c(var0));
    }

    public static Collection a(boolean var0, boolean var1) {
        ArrayList var2 = Lists.newArrayList();

        for (a var6 : values()) {
            if ((!var6.c() || var0) && (!var6.b() || var1)) {
                var2.add(var6.d());
            }
        }

        return var2;
    }

    static {
        for (a var3 : values()) {
            w.put(c(var3.y), var3);
        }
    }
}

