import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class os extends oy {
    public final int a;
    public final int b;
    public final os c;
    private final String k;
    @Environment(EnvType.CLIENT)
    private ou l;
    public final ado d;
    private boolean m;

    public os(String var1, String var2, int var3, int var4, adm var5, os var6) {
        this(var1, var2, var3, var4, new ado(var5), var6);
    }

    public os(String var1, String var2, int var3, int var4, aju var5, os var6) {
        this(var1, var2, var3, var4, new ado(var5), var6);
    }

    public os(String var1, String var2, int var3, int var4, ado var5, os var6) {
        super(var1, new gd("achievement." + var2));
        this.d = var5;
        this.k = "achievement." + var2 + ".desc";
        this.a = var3;
        this.b = var4;
        if (var3 < ot.a) {
            a = var3;
        }

        if (var4 < ot.b) {
            b = var4;
        }

        if (var3 > ot.c) {
            ot.c = var3;
        }

        if (var4 > ot.d) {
            ot.d = var4;
        }

        this.c = var6;
    }

    public os a() {
        this.f = true;
        return this;
    }

    public os b() {
        this.m = true;
        return this;
    }

    public os c() {
        super.h();
        ot.e.add(this);
        return this;
    }

    @Override
    public boolean d() {
        return true;
    }

    @Override
    public fv e() {
        fv var1 = super.e();
        var1.b().a(this.g() ? a.f : a.k);
        return var1;
    }

    public os a(Class var1) {
        return (os)super.b(var1);
    }

    @Environment(EnvType.CLIENT)
    public String f() {
        return this.l != null ? this.l.a(dw.a(this.k)) : dw.a(this.k);
    }

    @Environment(EnvType.CLIENT)
    public os a(ou var1) {
        this.l = var1;
        return this;
    }

    public boolean g() {
        return this.m;
    }
}

