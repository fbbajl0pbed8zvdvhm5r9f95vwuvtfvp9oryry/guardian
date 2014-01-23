import com.google.common.collect.Maps;
import java.util.Map;

public enum fy {
    a("show_text", true),
    b("show_achievement", true),
    c("show_item", true),
    d("show_entity", true);

    private static final Map e = Maps.newHashMap();
    private final boolean f;
    private final String g;

    fy(String var3, boolean var4) {
        this.g = var3;
        this.f = var4;
    }

    public boolean a() {
        return this.f;
    }

    public String b() {
        return this.g;
    }

    public static fy a(String var0) {
        return (fy)e.get(var0);
    }

    static {
        for (fy var3 : values()) {
            e.put(var3.b(), var3);
        }
    }
}

