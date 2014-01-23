import java.util.List;

public class apt extends aqi implements rf {
    private static final int[] a = new int[]{3};
    private static final int[] f = new int[]{0, 1, 2};
    private ado[] g = new ado[4];
    private int h;
    private int i;
    private adm j;
    private String k;

    @Override
    public String b_() {
        return this.d() ? this.k : "container.brewing";
    }

    @Override
    public boolean d() {
        return this.k != null && this.k.length() > 0;
    }

    public void a(String var1) {
        this.k = var1;
    }

    @Override
    public int k_() {
        return this.g.length;
    }

    @Override
    public void n() {
        if (this.h > 0) {
            this.h--;
            if (this.h == 0) {
                this.q();
                this.f();
            } else if (!this.p()) {
                this.h = 0;
                this.f();
            } else if (this.j != this.g[3].b()) {
                this.h = 0;
                this.f();
            }
        } else if (this.p()) {
            this.h = 400;
            this.j = this.g[3].b();
        }

        int var1 = this.o();
        if (var1 != this.i) {
            this.i = var1;
            this.b.a(this.c, var1, 2);
        }

        super.n();
    }

    private boolean p() {
        if (this.g[3] != null && this.g[3].b > 0) {
            ado var1 = this.g[3];
            if (!var1.b().m(var1)) {
                return false;
            }

            boolean var2 = false;

            for (int var3 = 0; var3 < 3; var3++) {
                if (this.g[var3] != null && this.g[var3].b() == adp.bn) {
                    int var4 = this.g[var3].k();
                    int var5 = this.c(var4, var1);
                    if (!aea.g(var4) && aea.g(var5)) {
                        var2 = true;
                        break;
                    }

                    List var6 = adp.bn.c(var4);
                    List var7 = adp.bn.c(var5);
                    if ((var4 <= 0 || var6 != var7) && (var6 == null || !var6.equals(var7) && var7 != null) && var4 != var5) {
                        var2 = true;
                        break;
                    }
                }
            }

            return var2;
        } else {
            return false;
        }
    }

    private void q() {
        if (this.p()) {
            ado var1 = this.g[3];

            for (int var2 = 0; var2 < 3; var2++) {
                if (this.g[var2] != null && this.g[var2].b() == adp.bn) {
                    int var3 = this.g[var2].k();
                    int var4 = this.c(var3, var1);
                    List var5 = adp.bn.c(var3);
                    List var6 = adp.bn.c(var4);
                    if (var3 > 0 && var5 == var6 || var5 != null && (var5.equals(var6) || var6 == null)) {
                        if (!aea.g(var3) && aea.g(var4)) {
                            this.g[var2].b(var4);
                        }
                    } else if (var3 != var4) {
                        this.g[var2].b(var4);
                    }
                }
            }

            if (var1.b().u()) {
                this.g[3] = new ado(var1.b().t());
            } else {
                this.g[3].b--;
                if (this.g[3].b <= 0) {
                    this.g[3] = null;
                }
            }
        }
    }

    private int c(int var1, ado var2) {
        if (var2 == null) {
            return var1;
        } else {
            return var2.b().m(var2) ? aex.a(var1, var2.b().i(var2)) : var1;
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        ei var2 = var1.c("Items", 10);
        this.g = new ado[this.k_()];

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            byte var5 = var4.d("Slot");
            if (var5 >= 0 && var5 < this.g.length) {
                this.g[var5] = ado.a(var4);
            }
        }

        this.h = var1.e("BrewTime");
        if (var1.b("CustomName", 8)) {
            this.k = var1.j("CustomName");
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("BrewTime", (short)this.h);
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.g.length; var3++) {
            if (this.g[var3] != null) {
                ea var4 = new ea();
                var4.a("Slot", (byte)var3);
                this.g[var3].b(var4);
                var2.a(var4);
            }
        }

        var1.a("Items", var2);
        if (this.d()) {
            var1.a("CustomName", this.k);
        }
    }

    @Override
    public ado a(int var1) {
        return var1 >= 0 && var1 < this.g.length ? this.g[var1] : null;
    }

    @Override
    public ado a(int var1, int var2) {
        if (var1 >= 0 && var1 < this.g.length) {
            ado var3 = this.g[var1];
            this.g[var1] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ado b(int var1) {
        if (var1 >= 0 && var1 < this.g.length) {
            ado var2 = this.g[var1];
            this.g[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        if (var1 >= 0 && var1 < this.g.length) {
            this.g[var1] = var2;
        }
    }

    @Override
    public int e() {
        return 64;
    }

    @Override
    public boolean a(zh var1) {
        return this.b.r(this.c) != this ? false : !(var1.e(this.c.n() + 0.5, this.c.o() + 0.5, this.c.p() + 0.5) > 64.0);
    }

    @Override
    public void g() {
    }

    @Override
    public void l_() {
    }

    @Override
    public boolean b(int var1, ado var2) {
        return var1 == 3 ? var2.b().m(var2) : var2.b() == adp.bn || var2.b() == adp.bo;
    }

    public int o() {
        int var1 = 0;

        for (int var2 = 0; var2 < 3; var2++) {
            if (this.g[var2] != null) {
                var1 |= 1 << var2;
            }
        }

        return var1;
    }

    @Override
    public int[] a(de var1) {
        return var1 == de.b ? a : f;
    }

    @Override
    public boolean a(int var1, ado var2, de var3) {
        return this.b(var1, var2);
    }

    @Override
    public boolean b(int var1, ado var2, de var3) {
        return true;
    }

    @Override
    public String m() {
        return "minecraft:brewing_stand";
    }

    @Override
    public aac a(zf var1) {
        return new aaj(var1, this);
    }

    @Override
    public int a_(int var1) {
        switch (var1) {
            case 0:
                return this.h;
            default:
                return 0;
        }
    }

    @Override
    public void b(int var1, int var2) {
        switch (var1) {
            case 0:
                this.h = var2;
        }
    }

    @Override
    public int i() {
        return 1;
    }
}

