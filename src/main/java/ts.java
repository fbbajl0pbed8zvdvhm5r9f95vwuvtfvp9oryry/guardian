import java.util.List;

public class ts extends ue {
    public final sf a = new tt(this);
    private sz b;
    private double c;
    private double d;
    private ru e;
    private float f;
    private azo g;
    private vu h;
    private Class i;

    public ts(sz var1, Class var2, float var3, double var4, double var6) {
        this.b = var1;
        this.i = var2;
        this.f = var3;
        this.c = var4;
        this.d = var6;
        this.h = var1.o();
        this.a(1);
    }

    @Override
    public boolean a() {
        if (this.i == zh.class) {
            if (this.b instanceof tc && ((tc)this.b).ca()) {
                return false;
            }

            this.e = this.b.o.a(this.b, this.f);
            if (this.e == null) {
                return false;
            }
        } else {
            List var1 = this.b.o.a(this.i, this.b.C.b(this.f, 3.0, this.f), this.a);
            if (var1.isEmpty()) {
                return false;
            }

            this.e = (ru)var1.get(0);
        }

        bbg var2 = vw.b(this.b, 16, 7, new bbg(this.e.s, this.e.t, this.e.u));
        if (var2 == null) {
            return false;
        }

        if (this.e.e(var2.a, var2.b, var2.c) < this.e.f(this.b)) {
            return false;
        }

        this.g = this.h.a(var2.a, var2.b, var2.c);
        return this.g == null ? false : this.g.b(var2);
    }

    @Override
    public boolean b() {
        return !this.h.g();
    }

    @Override
    public void c() {
        this.h.a(this.g, this.c);
    }

    @Override
    public void d() {
        this.e = null;
    }

    @Override
    public void e() {
        if (this.b.f(this.e) < 49.0) {
            this.b.o().a(this.d);
        } else {
            this.b.o().a(this.c);
        }
    }
}

