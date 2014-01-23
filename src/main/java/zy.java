import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zy extends zu {
    private ado c;

    public zy(ahn var1) {
        super(var1);
    }

    public zy(ahn var1, sr var2, int var3) {
        this(var1, var2, new ado(adp.bn, 1, var3));
    }

    public zy(ahn var1, sr var2, ado var3) {
        super(var1, var2);
        this.c = var3;
    }

    @Environment(EnvType.CLIENT)
    public zy(ahn var1, double var2, double var4, double var6, int var8) {
        this(var1, var2, var4, var6, new ado(adp.bn, 1, var8));
    }

    public zy(ahn var1, double var2, double var4, double var6, ado var8) {
        super(var1, var2, var4, var6);
        this.c = var8;
    }

    @Override
    protected float g() {
        return 0.05F;
    }

    @Override
    protected float e() {
        return 0.5F;
    }

    @Override
    protected float f() {
        return -20.0F;
    }

    public void a(int var1) {
        if (this.c == null) {
            this.c = new ado(adp.bn, 1, 0);
        }

        this.c.b(var1);
    }

    public int j() {
        if (this.c == null) {
            this.c = new ado(adp.bn, 1, 0);
        }

        return this.c.k();
    }

    @Override
    protected void a(bbe var1) {
        if (!this.o.C) {
            List var2 = adp.bn.g(this.c);
            if (var2 != null && !var2.isEmpty()) {
                bbd var3 = this.C.b(4.0, 2.0, 4.0);
                List var4 = this.o.a(sr.class, var3);
                if (var4 != null && !var4.isEmpty()) {
                    for (sr var6 : var4) {
                        double var7 = this.f(var6);
                        if (var7 < 16.0) {
                            double var9 = 1.0 - Math.sqrt(var7) / 4.0;
                            if (var6 == var1.d) {
                                var9 = 1.0;
                            }

                            for (rq var12 : var2) {
                                int var13 = var12.a();
                                if (rp.a[var13].b()) {
                                    rp.a[var13].a(this.i(), var6, var12.c(), var9);
                                } else {
                                    int var14 = (int)(var9 * var12.b() + 0.5);
                                    if (var14 > 20) {
                                        var6.c(new rq(var13, var14, var12.c()));
                                    }
                                }
                            }
                        }
                    }
                }
            }

            this.o.b(2002, new cw(this), this.j());
            this.E();
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("Potion", 10)) {
            this.c = ado.a(var1.m("Potion"));
        } else {
            this.a(var1.f("potionValue"));
        }

        if (this.c == null) {
            this.E();
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        if (this.c != null) {
            var1.a("Potion", this.c.b(new ea()));
        }
    }
}

