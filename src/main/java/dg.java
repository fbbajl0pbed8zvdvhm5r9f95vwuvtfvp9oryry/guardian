import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum dg {
    a("X", di.a),
    b("Y", di.b),
    c("Z", di.a);

    private final String d;
    private final di e;

    dg(String var3, di var4) {
        this.d = var3;
        this.e = var4;
    }

    @Environment(EnvType.CLIENT)
    public boolean b() {
        return this.e == di.b;
    }

    public boolean c() {
        return this.e == di.a;
    }

    @Override
    public String toString() {
        return this.d;
    }

    public static dg[] d() {
        return new dg[]{a, c};
    }
}

