public class uk extends ue {
    private ss b;
    protected ru a;
    private float c;
    private int d;
    private float e;
    private Class f;

    public uk(ss var1, Class var2, float var3) {
        this.b = var1;
        this.f = var2;
        this.c = var3;
        this.e = 0.02F;
        this.a(2);
    }

    public uk(ss var1, Class var2, float var3, float var4) {
        this.b = var1;
        this.f = var2;
        this.c = var3;
        this.e = var4;
        this.a(2);
    }

    @Override
    public boolean a() {
        if (this.b.aK().nextFloat() >= this.e) {
            return false;
        }

        if (this.b.q() != null) {
            this.a = this.b.q();
        }

        if (this.f == zh.class) {
            this.a = this.b.o.a(this.b, this.c);
        } else {
            this.a = this.b.o.a(this.f, this.b.C.b(this.c, 3.0, this.c), this.b);
        }

        return this.a != null;
    }

    @Override
    public boolean b() {
        if (!this.a.aa()) {
            return false;
        } else {
            return this.b.f(this.a) > this.c * this.c ? false : this.d > 0;
        }
    }

    @Override
    public void c() {
        this.d = 40 + this.b.aK().nextInt(40);
    }

    @Override
    public void d() {
        this.a = null;
    }

    @Override
    public void e() {
        this.b.l().a(this.a.s, this.a.t + this.a.h(), this.a.u, 10.0F, this.b.z());
        this.d--;
    }
}

