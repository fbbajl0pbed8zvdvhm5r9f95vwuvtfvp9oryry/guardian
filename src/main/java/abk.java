import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class abk {
    private final int a;
    public final qq d;
    public int e;
    public int f;
    public int g;

    public abk(qq var1, int var2, int var3, int var4) {
        this.d = var1;
        this.a = var2;
        this.f = var3;
        this.g = var4;
    }

    public void a(ado var1, ado var2) {
        if (var1 != null && var2 != null) {
            if (var1.b() == var2.b()) {
                int var3 = var2.b - var1.b;
                if (var3 > 0) {
                    this.a(var1, var3);
                }
            }
        }
    }

    protected void a(ado var1, int var2) {
    }

    protected void b(ado var1) {
    }

    public void a(zh var1, ado var2) {
        this.f();
    }

    public boolean a(ado var1) {
        return true;
    }

    public ado d() {
        return this.d.a(this.a);
    }

    public boolean e() {
        return this.d() != null;
    }

    public void c(ado var1) {
        this.d.a(this.a, var1);
        this.f();
    }

    public void f() {
        this.d.f();
    }

    public int a() {
        return this.d.e();
    }

    @Environment(EnvType.CLIENT)
    public qu c() {
        return null;
    }

    public ado a(int var1) {
        return this.d.a(this.a, var1);
    }

    public boolean a(qq var1, int var2) {
        return var1 == this.d && var2 == this.a;
    }

    public boolean a(zh var1) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean b() {
        return true;
    }
}

