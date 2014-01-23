import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum ahv {
    a(-1, ""),
    b(0, "survival"),
    c(1, "creative"),
    d(2, "adventure");

    int e;
    String f;

    ahv(int var3, String var4) {
        this.e = var3;
        this.f = var4;
    }

    public int a() {
        return this.e;
    }

    public String b() {
        return this.f;
    }

    public void a(ze var1) {
        if (this == c) {
            var1.c = true;
            var1.d = true;
            var1.a = true;
        } else {
            var1.c = false;
            var1.d = false;
            var1.a = false;
            var1.b = false;
        }

        var1.e = !this.c();
    }

    public boolean c() {
        return this == d;
    }

    public boolean d() {
        return this == c;
    }

    @Environment(EnvType.CLIENT)
    public boolean e() {
        return this == b || this == d;
    }

    public static ahv a(int var0) {
        for (ahv var4 : values()) {
            if (var4.e == var0) {
                return var4;
            }
        }

        return b;
    }

    @Environment(EnvType.CLIENT)
    public static ahv a(String var0) {
        for (ahv var4 : values()) {
            if (var4.f.equals(var0)) {
                return var4;
            }
        }

        return b;
    }
}

