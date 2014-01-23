import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public final class ahu {
    private final long a;
    private final ahv b;
    private final boolean c;
    private final boolean d;
    private final ahx e;
    private boolean f;
    private boolean g;
    private String h = "";

    public ahu(long var1, ahv var3, boolean var4, boolean var5, ahx var6) {
        this.a = var1;
        this.b = var3;
        this.c = var4;
        this.d = var5;
        this.e = var6;
    }

    public ahu(bab var1) {
        this(var1.b(), var1.r(), var1.s(), var1.t(), var1.u());
    }

    public ahu a() {
        this.g = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public ahu b() {
        this.f = true;
        return this;
    }

    public ahu a(String var1) {
        this.h = var1;
        return this;
    }

    public boolean c() {
        return this.g;
    }

    public long d() {
        return this.a;
    }

    public ahv e() {
        return this.b;
    }

    public boolean f() {
        return this.d;
    }

    public boolean g() {
        return this.c;
    }

    public ahx h() {
        return this.e;
    }

    public boolean i() {
        return this.f;
    }

    public static ahv a(int var0) {
        return ahv.a(var0);
    }

    public String j() {
        return this.h;
    }
}

