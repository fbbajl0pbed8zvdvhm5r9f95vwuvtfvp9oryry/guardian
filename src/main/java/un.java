public class un extends ue {
    ahn a;
    sz b;
    int c;
    double d;
    boolean e;
    azo f;
    Class g;
    private int h;
    private double i;
    private double j;
    private double k;

    public un(sz var1, Class var2, double var3, boolean var5) {
        this(var1, var3, var5);
        this.g = var2;
    }

    public un(sz var1, double var2, boolean var4) {
        this.b = var1;
        this.a = var1.o;
        this.d = var2;
        this.e = var4;
        this.a(3);
    }

    @Override
    public boolean a() {
        sr var1 = this.b.q();
        if (var1 == null) {
            return false;
        }

        if (!var1.aa()) {
            return false;
        }

        if (this.g != null && !this.g.isAssignableFrom(var1.getClass())) {
            return false;
        }

        this.f = this.b.o().a(var1);
        return this.f != null;
    }

    @Override
    public boolean b() {
        sr var1 = this.b.q();
        if (var1 == null) {
            return false;
        } else if (!var1.aa()) {
            return false;
        } else {
            return !this.e ? !this.b.o().g() : this.b.d(new cw(var1));
        }
    }

    @Override
    public void c() {
        this.b.o().a(this.f, this.d);
        this.h = 0;
    }

    @Override
    public void d() {
        this.b.o().h();
    }

    @Override
    public void e() {
        sr var1 = this.b.q();
        this.b.l().a(var1, 30.0F, 30.0F);
        double var2 = this.b.e(var1.s, var1.C.b, var1.u);
        double var4 = this.b.M * 2.0F * (this.b.M * 2.0F) + var1.M;
        this.h--;
        if ((this.e || this.b.p().a(var1))
            && this.h <= 0
            && (this.i == 0.0 && this.j == 0.0 && this.k == 0.0 || var1.e(this.i, this.j, this.k) >= 1.0 || this.b.aK().nextFloat() < 0.05F)) {
            this.i = var1.s;
            this.j = var1.C.b;
            this.k = var1.u;
            this.h = 4 + this.b.aK().nextInt(7);
            if (var2 > 1024.0) {
                this.h += 10;
            } else if (var2 > 256.0) {
                this.h += 5;
            }

            if (!this.b.o().a(var1, this.d)) {
                this.h += 15;
            }
        }

        this.c = Math.max(this.c - 1, 0);
        if (var2 <= var4 && this.c <= 20) {
            this.c = 20;
            if (this.b.bh() != null) {
                this.b.bd();
            }

            this.b.o(var1);
        }
    }
}

