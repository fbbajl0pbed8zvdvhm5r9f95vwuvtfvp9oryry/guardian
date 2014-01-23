import com.google.common.collect.Maps;
import java.util.Map;

public enum fu {
    a("open_url", true),
    b("open_file", false),
    c("run_command", true),
    d("twitch_user_info", false),
    e("suggest_command", true);

    private static final Map f = Maps.newHashMap();
    private final boolean g;
    private final String h;

    fu(String var3, boolean var4) {
        this.h = var3;
        this.g = var4;
    }

    public boolean a() {
        return this.g;
    }

    public String b() {
        return this.h;
    }

    public static fu a(String var0) {
        return (fu)f.get(var0);
    }

    static {
        for (fu var3 : values()) {
            f.put(var3.b(), var3);
        }
    }
}

