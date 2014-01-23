public class vc extends ue {
    private sz a;
    private vx b;

    public vc(sz var1) {
        this.a = var1;
    }

    @Override
    public boolean a() {
        if (this.a.o.w()) {
            return false;
        }

        cw var1 = new cw(this.a);
        vy var2 = this.a.o.ae().a(var1, 16);
        if (var2 == null) {
            return false;
        }

        this.b = var2.b(var1);
        return this.b == null ? false : this.b.b(var1) < 2.25;
    }

    @Override
    public boolean b() {
        return this.a.o.w() ? false : !this.b.i() && this.b.c(new cw(this.a));
    }

    @Override
    public void c() {
        this.a.o().b(false);
        this.a.o().c(false);
    }

    @Override
    public void d() {
        this.a.o().b(true);
        this.a.o().c(true);
        this.b = null;
    }

    @Override
    public void e() {
        this.b.b();
    }
}

