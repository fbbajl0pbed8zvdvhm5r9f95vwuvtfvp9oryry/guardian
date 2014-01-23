public class uv extends ue {
    private ws a;
    private yw b;
    private int c;

    public uv(ws var1) {
        this.a = var1;
        this.a(3);
    }

    @Override
    public boolean a() {
        if (!this.a.o.w()) {
            return false;
        }

        if (this.a.aK().nextInt(8000) != 0) {
            return false;
        }

        this.b = (yw)this.a.o.a(yw.class, this.a.C.b(6.0, 2.0, 6.0), this.a);
        return this.b != null;
    }

    @Override
    public boolean b() {
        return this.c > 0;
    }

    @Override
    public void c() {
        this.c = 400;
        this.a.a(true);
    }

    @Override
    public void d() {
        this.a.a(false);
        this.b = null;
    }

    @Override
    public void e() {
        this.a.l().a(this.b, 30.0F, 30.0F);
        this.c--;
    }
}

