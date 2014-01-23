public class aao implements qq {
    private ado[] a;
    private int b;
    private aac c;

    public aao(aac var1, int var2, int var3) {
        int var4 = var2 * var3;
        this.a = new ado[var4];
        this.c = var1;
        this.b = var2;
    }

    @Override
    public int k_() {
        return this.a.length;
    }

    @Override
    public ado a(int var1) {
        return var1 >= this.k_() ? null : this.a[var1];
    }

    public ado c(int var1, int var2) {
        if (var1 >= 0 && var1 < this.b) {
            int var3 = var1 + var2 * this.b;
            return this.a(var3);
        } else {
            return null;
        }
    }

    @Override
    public String b_() {
        return "container.crafting";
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
    public ado b(int var1) {
        if (this.a[var1] != null) {
            ado var2 = this.a[var1];
            this.a[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.a[var1] != null) {
            if (this.a[var1].b <= var2) {
                ado var4 = this.a[var1];
                this.a[var1] = null;
                this.c.a(this);
                return var4;
            }

            ado var3 = this.a[var1].a(var2);
            if (this.a[var1].b == 0) {
                this.a[var1] = null;
            }

            this.c.a(this);
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        this.a[var1] = var2;
        this.c.a(this);
    }

    @Override
    public int e() {
        return 64;
    }

    @Override
    public void f() {
    }

    @Override
    public boolean a(zh var1) {
        return true;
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

