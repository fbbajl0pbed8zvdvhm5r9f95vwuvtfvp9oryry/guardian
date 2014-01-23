import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aab {
    private int a = 20;
    private float b;
    private float c;
    private int d;
    private int e = 20;

    public aab() {
        this.b = 5.0F;
    }

    public void a(int var1, float var2) {
        this.a = Math.min(var1 + this.a, 20);
        this.b = Math.min(this.b + var1 * var2 * 2.0F, this.a);
    }

    public void a(adi var1, ado var2) {
        this.a(var1.g(var2), var1.h(var2));
    }

    public void a(zh var1) {
        qs var2 = var1.o.aa();
        this.e = this.a;
        if (this.c > 4.0F) {
            this.c -= 4.0F;
            if (this.b > 0.0F) {
                this.b = Math.max(this.b - 1.0F, 0.0F);
            } else if (var2 != qs.a) {
                this.a = Math.max(this.a - 1, 0);
            }
        }

        if (var1.o.P().b("naturalRegeneration") && this.a >= 18 && var1.bT()) {
            this.d++;
            if (this.d >= 80) {
                var1.e(1.0F);
                this.a(3.0F);
                this.d = 0;
            }
        } else if (this.a <= 0) {
            this.d++;
            if (this.d >= 80) {
                if (var1.aU() > 10.0F || var2 == qs.d || var1.aU() > 1.0F && var2 == qs.c) {
                    var1.a(ri.f, 1.0F);
                }

                this.d = 0;
            }
        } else {
            this.d = 0;
        }
    }

    public void a(ea var1) {
        if (var1.b("foodLevel", 99)) {
            this.a = var1.f("foodLevel");
            this.d = var1.f("foodTickTimer");
            this.b = var1.h("foodSaturationLevel");
            this.c = var1.h("foodExhaustionLevel");
        }
    }

    public void b(ea var1) {
        var1.a("foodLevel", this.a);
        var1.a("foodTickTimer", this.d);
        var1.a("foodSaturationLevel", this.b);
        var1.a("foodExhaustionLevel", this.c);
    }

    public int a() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int b() {
        return this.e;
    }

    public boolean c() {
        return this.a < 20;
    }

    public void a(float var1) {
        this.c = Math.min(this.c + var1, 40.0F);
    }

    public float e() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public void a(int var1) {
        this.a = var1;
    }

    @Environment(EnvType.CLIENT)
    public void b(float var1) {
        this.b = var1;
    }
}

