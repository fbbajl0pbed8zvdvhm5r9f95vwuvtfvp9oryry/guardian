public class uo extends ue {
    private sz a;
    private vx b;
    private int c = -1;
    private int d = -1;

    public uo(sz var1) {
        this.a = var1;
        this.a(1);
    }

    @Override
    public boolean a() {
        cw var1 = new cw(this.a);
        if ((!this.a.o.w() || this.a.o.R() && !this.a.o.a(var1).e()) && !this.a.o.s.p()) {
            if (this.a.aK().nextInt(50) != 0) {
                return false;
            }

            if (this.c != -1 && this.a.e(this.c, this.a.t, this.d) < 4.0) {
                return false;
            }

            vy var2 = this.a.o.ae().a(var1, 14);
            if (var2 == null) {
                return false;
            }

            this.b = var2.c(var1);
            return this.b != null;
        } else {
            return false;
        }
    }

    @Override
    public boolean b() {
        return !this.a.o().g();
    }

    @Override
    public void c() {
        this.c = -1;
        cw var1 = this.b.e();
        int var2 = var1.n();
        int var3 = var1.o();
        int var4 = var1.p();
        if (this.a.b(var1) > 256.0) {
            bbg var5 = vw.a(this.a, 14, 3, new bbg(var2 + 0.5, var3, var4 + 0.5));
            if (var5 != null) {
                this.a.o().a(var5.a, var5.b, var5.c, 1.0);
            }
        } else {
            this.a.o().a(var2 + 0.5, var3, var4 + 0.5, 1.0);
        }
    }

    @Override
    public void d() {
        this.c = this.b.e().n();
        this.d = this.b.e().p();
        this.b = null;
    }
}

