import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum bve {
    a("vertex", ".vsh", cbj.q),
    b("fragment", ".fsh", cbj.r);

    private final String c;
    private final String d;
    private final int e;
    private final Map f = Maps.newHashMap();

    bve(String var3, String var4, int var5) {
        this.c = var3;
        this.d = var4;
        this.e = var5;
    }

    public String a() {
        return this.c;
    }

    protected String b() {
        return this.d;
    }

    protected int c() {
        return this.e;
    }

    protected Map d() {
        return this.f;
    }
}

