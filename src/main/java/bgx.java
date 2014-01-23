import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bgx extends abk {
    private final abk b;

    public bgx(bgv var1, abk var2, int var3) {
        super(var2.d, var3, 0, 0);
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(zh var1, ado var2) {
        this.b.a(var1, var2);
    }

    @Override
    public boolean a(ado var1) {
        return this.b.a(var1);
    }

    @Override
    public ado d() {
        return this.b.d();
    }

    @Override
    public boolean e() {
        return this.b.e();
    }

    @Override
    public void c(ado var1) {
        this.b.c(var1);
    }

    @Override
    public void f() {
        this.b.f();
    }

    @Override
    public int a() {
        return this.b.a();
    }

    @Override
    public qu c() {
        return this.b.c();
    }

    @Override
    public ado a(int var1) {
        return this.b.a(var1);
    }

    @Override
    public boolean a(qq var1, int var2) {
        return this.b.a(var1, var2);
    }
}

