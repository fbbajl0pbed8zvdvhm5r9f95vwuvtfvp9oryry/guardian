import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class xj extends ru {
    private static final Logger c = LogManager.getLogger();
    public int a;
    private int d;
    private int e = 5;
    private String f;
    private String g;
    public float b = (float)(Math.random() * Math.PI * 2.0);

    public xj(ahn var1, double var2, double var4, double var6) {
        super(var1);
        this.a(0.25F, 0.25F);
        this.L = this.N / 2.0F;
        this.b(var2, var4, var6);
        this.y = (float)(Math.random() * 360.0);
        this.v = (float)(Math.random() * 0.2F - 0.1F);
        this.w = 0.2F;
        this.x = (float)(Math.random() * 0.2F - 0.1F);
    }

    public xj(ahn var1, double var2, double var4, double var6, ado var8) {
        this(var1, var2, var4, var6);
        this.a(var8);
    }

    @Override
    protected boolean f_() {
        return false;
    }

    public xj(ahn var1) {
        super(var1);
        this.a(0.25F, 0.25F);
        this.L = this.N / 2.0F;
    }

    @Override
    protected void c() {
        this.C().a(10, 5);
    }

    @Override
    public void m_() {
        if (this.f() == null) {
            this.E();
        } else {
            super.m_();
            if (this.d > 0) {
                this.d--;
            }

            this.p = this.s;
            this.q = this.t;
            this.r = this.u;
            this.w -= 0.04F;
            this.X = this.j(this.s, (this.C.b + this.C.e) / 2.0, this.u);
            this.d(this.v, this.w, this.x);
            boolean var1 = (int)this.p != (int)this.s || (int)this.q != (int)this.t || (int)this.r != (int)this.u;
            if (var1 || this.aa % 25 == 0) {
                if (this.o.c(new cw(this)).o() == ayc.i) {
                    this.w = 0.2F;
                    this.v = (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F;
                    this.x = (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F;
                    this.a("random.fizz", (float)0.4F, 2.0F + this.Z.nextFloat() * 0.4F);
                }

                if (!this.o.C) {
                    this.n();
                }
            }

            float var2 = 0.98F;
            if (this.D) {
                var2 = this.o.c(new cw(py.c(this.s), py.c(this.C.b) - 1, py.c(this.u))).K * 0.98F;
            }

            this.v *= var2;
            this.w *= 0.98F;
            this.x *= var2;
            if (this.D) {
                this.w *= -0.5;
            }

            this.a++;
            if (!this.o.C && this.a >= 6000) {
                this.E();
            }
        }
    }

    private void n() {
        for (xj var2 : this.o.a(xj.class, this.C.b(0.5, 0.0, 0.5))) {
            this.a(var2);
        }
    }

    public boolean a(xj var1) {
        if (var1 == this) {
            return false;
        }

        if (var1.aa() && this.aa()) {
            ado var2 = this.f();
            ado var3 = var1.f();
            if (var3.b() != var2.b()) {
                return false;
            }

            if (var3.p() ^ var2.p()) {
                return false;
            }

            if (var3.p() && !var3.q().equals(var2.q())) {
                return false;
            }

            if (var3.b() == null) {
                return false;
            }

            if (var3.b().n() && var3.k() != var2.k()) {
                return false;
            }

            if (var3.b < var2.b) {
                return var1.a(this);
            }

            if (var3.b + var2.b > var3.e()) {
                return false;
            }

            var3.b = var3.b + var2.b;
            var1.d = Math.max(var1.d, this.d);
            var1.a = Math.min(var1.a, this.a);
            var1.a(var3);
            this.E();
            return true;
        } else {
            return false;
        }
    }

    public void e() {
        this.a = 4800;
    }

    @Override
    public boolean Q() {
        return this.o.a(this.C, ayc.h, this);
    }

    @Override
    protected void f(int var1) {
        this.a(ri.a, var1);
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (this.f() != null && this.f().b() == adp.bN && var1.c()) {
            return false;
        }

        this.T();
        this.e = (int)(this.e - var2);
        if (this.e <= 0) {
            this.E();
        }

        return false;
    }

    @Override
    public void b(ea var1) {
        var1.a("Health", (short)((byte)this.e));
        var1.a("Age", (short)this.a);
        if (this.i() != null) {
            var1.a("Thrower", this.f);
        }

        if (this.g() != null) {
            var1.a("Owner", this.g);
        }

        if (this.f() != null) {
            var1.a("Item", this.f().b(new ea()));
        }
    }

    @Override
    public void a(ea var1) {
        this.e = var1.e("Health") & 255;
        this.a = var1.e("Age");
        if (var1.c("Owner")) {
            this.g = var1.j("Owner");
        }

        if (var1.c("Thrower")) {
            this.f = var1.j("Thrower");
        }

        ea var2 = var1.m("Item");
        this.a(ado.a(var2));
        if (this.f() == null) {
            this.E();
        }
    }

    @Override
    public void b_(zh var1) {
        if (!this.o.C) {
            ado var2 = this.f();
            int var3 = var2.b;
            if (this.d == 0 && (this.g == null || 6000 - this.a <= 200 || this.g.equals(var1.b_())) && var1.bm.a(var2)) {
                if (var2.b() == adm.a(ajz.r)) {
                    var1.a(ot.g);
                }

                if (var2.b() == adm.a(ajz.s)) {
                    var1.a(ot.g);
                }

                if (var2.b() == adp.aA) {
                    var1.a(ot.t);
                }

                if (var2.b() == adp.i) {
                    var1.a(ot.w);
                }

                if (var2.b() == adp.bj) {
                    var1.a(ot.A);
                }

                if (var2.b() == adp.i && this.i() != null) {
                    zh var4 = this.o.a(this.i());
                    if (var4 != null && var4 != var1) {
                        var4.a(ot.x);
                    }
                }

                this.o.a((ru)var1, "random.pop", 0.2F, ((this.Z.nextFloat() - this.Z.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                var1.a(this, var3);
                if (var2.b <= 0) {
                    this.E();
                }
            }
        }
    }

    @Override
    public String b_() {
        return dw.a("item." + this.f().a());
    }

    @Override
    public boolean aw() {
        return false;
    }

    @Override
    public void c(int var1) {
        super.c(var1);
        if (!this.o.C) {
            this.n();
        }
    }

    public ado f() {
        ado var1 = this.C().f(10);
        if (var1 == null) {
            if (this.o != null) {
                c.error("Item entity " + this.A() + " has no item?!");
            }

            return new ado(ajz.b);
        } else {
            return var1;
        }
    }

    public void a(ado var1) {
        this.C().b(10, var1);
        this.C().h(10);
    }

    public String g() {
        return this.g;
    }

    public void a(String var1) {
        this.g = var1;
    }

    public String i() {
        return this.f;
    }

    public void b(String var1) {
        this.f = var1;
    }

    public void j() {
        this.d = 10;
    }

    public void l() {
        this.d = 0;
    }

    public void a(int var1) {
        this.d = var1;
    }

    public boolean m() {
        return this.d > 0;
    }
}

