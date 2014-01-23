public class ve extends ue {
    private wh a;
    private double b;
    private double c;
    private double d;
    private double e;

    public ve(wh var1, double var2) {
        this.a = var1;
        this.b = var2;
        this.a(1);
    }

    @Override
    public boolean a() {
        if (!this.a.cd() && this.a.l != null) {
            bbg var1 = vw.a(this.a, 5, 4);
            if (var1 == null) {
                return false;
            }

            this.c = var1.a;
            this.d = var1.b;
            this.e = var1.c;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void c() {
        this.a.o().a(this.c, this.d, this.e, this.b);
    }

    @Override
    public boolean b() {
        return !this.a.o().g() && this.a.l != null;
    }

    @Override
    public void e() {
        if (this.a.aK().nextInt(50) == 0) {
            if (this.a.l instanceof zh) {
                int var1 = this.a.cr();
                int var2 = this.a.cx();
                if (var2 > 0 && this.a.aK().nextInt(var2) < var1) {
                    this.a.h((zh)this.a.l);
                    this.a.o.a(this.a, (byte)7);
                    return;
                }

                this.a.u(5);
            }

            this.a.l.a((ru)null);
            this.a.l = null;
            this.a.cK();
            this.a.o.a(this.a, (byte)6);
        }
    }
}

