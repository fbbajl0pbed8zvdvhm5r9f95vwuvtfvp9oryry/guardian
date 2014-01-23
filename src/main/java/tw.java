import java.util.List;
import java.util.Random;

public class tw extends ue {
    private we d;
    ahn a;
    private we e;
    int b;
    double c;

    public tw(we var1, double var2) {
        this.d = var1;
        this.a = var1.o;
        this.c = var2;
        this.a(3);
    }

    @Override
    public boolean a() {
        if (!this.d.cf()) {
            return false;
        }

        this.e = this.f();
        return this.e != null;
    }

    @Override
    public boolean b() {
        return this.e.aa() && this.e.cf() && this.b < 60;
    }

    @Override
    public void d() {
        this.e = null;
        this.b = 0;
    }

    @Override
    public void e() {
        this.d.l().a(this.e, 10.0F, this.d.z());
        this.d.o().a(this.e, this.c);
        this.b++;
        if (this.b >= 60 && this.d.f(this.e) < 9.0) {
            this.g();
        }
    }

    private we f() {
        float var1 = 8.0F;
        List var2 = this.a.a(this.d.getClass(), this.d.C.b(var1, var1, var1));
        double var3 = Double.MAX_VALUE;
        we var5 = null;

        for (we var7 : var2) {
            if (this.d.a(var7) && this.d.f(var7) < var3) {
                var5 = var7;
                var3 = this.d.f(var7);
            }
        }

        return var5;
    }

    private void g() {
        rr var1 = this.d.a(this.e);
        if (var1 != null) {
            zh var2 = this.d.ce();
            if (var2 == null && this.e.ce() != null) {
                var2 = this.e.ce();
            }

            if (var2 != null) {
                var2.a(pg.x);
                if (this.d instanceof wg) {
                    var2.a(ot.H);
                }
            }

            this.d.b(6000);
            this.e.b(6000);
            this.d.cg();
            this.e.cg();
            var1.b(-24000);
            var1.b(this.d.s, this.d.t, this.d.u, 0.0F, 0.0F);
            this.a.d(var1);
            Random var3 = this.d.aK();

            for (int var4 = 0; var4 < 7; var4++) {
                double var5 = var3.nextGaussian() * 0.02;
                double var7 = var3.nextGaussian() * 0.02;
                double var9 = var3.nextGaussian() * 0.02;
                this.a
                    .a(
                        "heart",
                        this.d.s + var3.nextFloat() * this.d.M * 2.0F - this.d.M,
                        this.d.t + 0.5 + var3.nextFloat() * this.d.N,
                        this.d.u + var3.nextFloat() * this.d.M * 2.0F - this.d.M,
                        var5,
                        var7,
                        var9
                    );
            }

            if (this.a.P().b("doMobLoot")) {
                this.a.d(new sm(this.a, this.d.s, this.d.t, this.d.u, var3.nextInt(7) + 1));
            }
        }
    }
}

