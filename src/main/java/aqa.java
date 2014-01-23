import java.util.Random;

public class aqa extends aqi implements qq {
    private ado[] f = new ado[9];
    private Random g = new Random();
    protected String a;

    @Override
    public int k_() {
        return 9;
    }

    @Override
    public ado a(int var1) {
        return this.f[var1];
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.f[var1] != null) {
            if (this.f[var1].b <= var2) {
                ado var4 = this.f[var1];
                this.f[var1] = null;
                this.f();
                return var4;
            }

            ado var3 = this.f[var1].a(var2);
            if (this.f[var1].b == 0) {
                this.f[var1] = null;
            }

            this.f();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ado b(int var1) {
        if (this.f[var1] != null) {
            ado var2 = this.f[var1];
            this.f[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    public int o() {
        int var1 = -1;
        int var2 = 1;

        for (int var3 = 0; var3 < this.f.length; var3++) {
            if (this.f[var3] != null && this.g.nextInt(var2++) == 0) {
                var1 = var3;
            }
        }

        return var1;
    }

    @Override
    public void a(int var1, ado var2) {
        this.f[var1] = var2;
        if (var2 != null && var2.b > this.e()) {
            var2.b = this.e();
        }

        this.f();
    }

    public int a(ado var1) {
        for (int var2 = 0; var2 < this.f.length; var2++) {
            if (this.f[var2] == null || this.f[var2].b() == null) {
                this.a(var2, var1);
                return var2;
            }
        }

        return -1;
    }

    @Override
    public String b_() {
        return this.d() ? this.a : "container.dispenser";
    }

    public void a(String var1) {
        this.a = var1;
    }

    @Override
    public boolean d() {
        return this.a != null;
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        ei var2 = var1.c("Items", 10);
        this.f = new ado[this.k_()];

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            int var5 = var4.d("Slot") & 255;
            if (var5 >= 0 && var5 < this.f.length) {
                this.f[var5] = ado.a(var4);
            }
        }

        if (var1.b("CustomName", 8)) {
            this.a = var1.j("CustomName");
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.f.length; var3++) {
            if (this.f[var3] != null) {
                ea var4 = new ea();
                var4.a("Slot", (byte)var3);
                this.f[var3].b(var4);
                var2.a(var4);
            }
        }

        var1.a("Items", var2);
        if (this.d()) {
            var1.a("CustomName", this.a);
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
        return true;
    }

    @Override
    public String m() {
        return "minecraft:dispenser";
    }

    @Override
    public aac a(zf var1) {
        return new aaq(var1, this);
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

