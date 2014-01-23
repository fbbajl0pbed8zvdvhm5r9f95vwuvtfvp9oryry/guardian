public class abe implements qq {
    private final agw a;
    private ado[] b = new ado[3];
    private final zh c;
    private agx d;
    private int e;

    public abe(zh var1, agw var2) {
        this.c = var1;
        this.a = var2;
    }

    @Override
    public int k_() {
        return this.b.length;
    }

    @Override
    public ado a(int var1) {
        return this.b[var1];
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.b[var1] != null) {
            if (var1 == 2) {
                ado var5 = this.b[var1];
                this.b[var1] = null;
                return var5;
            }

            if (this.b[var1].b <= var2) {
                ado var4 = this.b[var1];
                this.b[var1] = null;
                if (this.e(var1)) {
                    this.j();
                }

                return var4;
            } else {
                ado var3 = this.b[var1].a(var2);
                if (this.b[var1].b == 0) {
                    this.b[var1] = null;
                }

                if (this.e(var1)) {
                    this.j();
                }

                return var3;
            }
        } else {
            return null;
        }
    }

    private boolean e(int var1) {
        return var1 == 0 || var1 == 1;
    }

    @Override
    public ado b(int var1) {
        if (this.b[var1] != null) {
            ado var2 = this.b[var1];
            this.b[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        this.b[var1] = var2;
        if (var2 != null && var2.b > this.e()) {
            var2.b = this.e();
        }

        if (this.e(var1)) {
            this.j();
        }
    }

    @Override
    public String b_() {
        return "mob.villager";
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public fv c_() {
        return this.d() ? new gc(this.b_()) : new gd(this.b_());
    }

    @Override
    public int e() {
        return 64;
    }

    @Override
    public boolean a(zh var1) {
        return this.a.n_() == var1;
    }

    @Override
    public void g() {
    }

    @Override
    public void l_() {
    }

    @Override
    public boolean b(int var1, ado var2) {
        return true;
    }

    @Override
    public void f() {
        this.j();
    }

    public void j() {
        this.d = null;
        ado var1 = this.b[0];
        ado var2 = this.b[1];
        if (var1 == null) {
            var1 = var2;
            var2 = null;
        }

        if (var1 == null) {
            this.a(2, null);
        } else {
            agy var3 = this.a.b(this.c);
            if (var3 != null) {
                agx var4 = var3.a(var1, var2, this.e);
                if (var4 != null && !var4.h()) {
                    this.d = var4;
                    this.a(2, var4.d().m());
                } else if (var2 != null) {
                    var4 = var3.a(var2, var1, this.e);
                    if (var4 != null && !var4.h()) {
                        this.d = var4;
                        this.a(2, var4.d().m());
                    } else {
                        this.a(2, null);
                    }
                } else {
                    this.a(2, null);
                }
            }
        }

        this.a.a_(this.a(2));
    }

    public agx k() {
        return this.d;
    }

    public void d(int var1) {
        this.e = var1;
        this.j();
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
}

