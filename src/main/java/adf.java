import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum adf {
    a(0, "cod", 2, 0.1F, 5, 0.6F),
    b(1, "salmon", 2, 0.1F, 6, 0.8F),
    c(2, "clownfish", 1, 0.1F),
    d(3, "pufferfish", 1, 0.1F);

    private static final Map e = Maps.newHashMap();
    private final int f;
    private final String g;
    @Environment(EnvType.CLIENT)
    private qu h;
    @Environment(EnvType.CLIENT)
    private qu i;
    private final int j;
    private final float k;
    private final int l;
    private final float m;
    private boolean n = false;

    adf(int var3, String var4, int var5, float var6, int var7, float var8) {
        this.f = var3;
        this.g = var4;
        this.j = var5;
        this.k = var6;
        this.l = var7;
        this.m = var8;
        this.n = true;
    }

    adf(int var3, String var4, int var5, float var6) {
        this.f = var3;
        this.g = var4;
        this.j = var5;
        this.k = var6;
        this.l = 0;
        this.m = 0.0F;
        this.n = false;
    }

    public int a() {
        return this.f;
    }

    public String b() {
        return this.g;
    }

    public int c() {
        return this.j;
    }

    public float d() {
        return this.k;
    }

    public int e() {
        return this.l;
    }

    public float f() {
        return this.m;
    }

    @Environment(EnvType.CLIENT)
    public void a(qv var1) {
        this.h = var1.a("fish_" + this.g + "_raw");
        if (this.n) {
            this.i = var1.a("fish_" + this.g + "_cooked");
        }
    }

    @Environment(EnvType.CLIENT)
    public qu g() {
        return this.h;
    }

    @Environment(EnvType.CLIENT)
    public qu h() {
        return this.i;
    }

    public boolean i() {
        return this.n;
    }

    public static adf a(int var0) {
        adf var1 = (adf)e.get(var0);
        return var1 == null ? a : var1;
    }

    public static adf a(ado var0) {
        return var0.b() instanceof ade ? a(var0.k()) : a;
    }

    static {
        for (adf var3 : values()) {
            e.put(var3.a(), var3);
        }
    }
}

