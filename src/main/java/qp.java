public class qp implements qz {
    private String a;
    private qz b;
    private qz c;

    public qp(String var1, qz var2, qz var3) {
        this.a = var1;
        if (var2 == null) {
            var2 = var3;
        }

        if (var3 == null) {
            var3 = var2;
        }

        this.b = var2;
        this.c = var3;
        if (var2.j()) {
            var3.a(var2.k());
        } else if (var3.j()) {
            var2.a(var3.k());
        }
    }

    @Override
    public int k_() {
        return this.b.k_() + this.c.k_();
    }

    public boolean a(qq var1) {
        return this.b == var1 || this.c == var1;
    }

    @Override
    public String b_() {
        if (this.b.d()) {
            return this.b.b_();
        } else {
            return this.c.d() ? this.c.b_() : this.a;
        }
    }

    @Override
    public boolean d() {
        return this.b.d() || this.c.d();
    }

    @Override
    public fv c_() {
        return this.d() ? new gc(this.b_()) : new gd(this.b_());
    }

    @Override
    public ado a(int var1) {
        return var1 >= this.b.k_() ? this.c.a(var1 - this.b.k_()) : this.b.a(var1);
    }

    @Override
    public ado a(int var1, int var2) {
        return var1 >= this.b.k_() ? this.c.a(var1 - this.b.k_(), var2) : this.b.a(var1, var2);
    }

    @Override
    public ado b(int var1) {
        return var1 >= this.b.k_() ? this.c.b(var1 - this.b.k_()) : this.b.b(var1);
    }

    @Override
    public void a(int var1, ado var2) {
        if (var1 >= this.b.k_()) {
            this.c.a(var1 - this.b.k_(), var2);
        } else {
            this.b.a(var1, var2);
        }
    }

    @Override
    public int e() {
        return this.b.e();
    }

    @Override
    public void f() {
        this.b.f();
        this.c.f();
    }

    @Override
    public boolean a(zh var1) {
        return this.b.a(var1) && this.c.a(var1);
    }

    @Override
    public void g() {
        this.b.g();
        this.c.g();
    }

    @Override
    public void l_() {
        this.b.l_();
        this.c.l_();
    }

    @Override
    public boolean b(int var1, ado var2) {
        return true;
    }

    @Override
    public int a_(int var1) {
        return 0;
    }

    @Override
    public void b(int var1, int var2) {
    }

    @Override
    public int i() {
        return 0;
    }

    @Override
    public boolean j() {
        return this.b.j() || this.c.j();
    }

    @Override
    public void a(qy var1) {
        this.b.a(var1);
        this.c.a(var1);
    }

    @Override
    public qy k() {
        return this.b.k();
    }

    @Override
    public String m() {
        return this.b.m();
    }

    @Override
    public aac a(zf var1) {
        return new aan(var1, this);
    }
}

