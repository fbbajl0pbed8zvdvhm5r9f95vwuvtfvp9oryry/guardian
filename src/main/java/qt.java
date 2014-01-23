import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class qt implements qu {
    private final qu a;
    private final boolean b;
    private final boolean c;

    public qt(qu var1, boolean var2, boolean var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public int a() {
        return this.a.a();
    }

    @Override
    public int b() {
        return this.a.b();
    }

    @Override
    public float c() {
        return this.b ? this.a.d() : this.a.c();
    }

    @Override
    public float d() {
        return this.b ? this.a.c() : this.a.d();
    }

    @Override
    public float a(double var1) {
        float var3 = this.d() - this.c();
        return this.c() + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public float e() {
        return this.c ? this.a.e() : this.a.e();
    }

    @Override
    public float f() {
        return this.c ? this.a.e() : this.a.f();
    }

    @Override
    public float b(double var1) {
        float var3 = this.f() - this.e();
        return this.e() + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public String g() {
        return this.a.g();
    }
}

