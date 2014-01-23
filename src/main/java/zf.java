import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zf implements qq {
    public ado[] a = new ado[36];
    public ado[] b = new ado[4];
    public int c;
    @Environment(EnvType.CLIENT)
    private ado f;
    public zh d;
    private ado g;
    public boolean e;

    public zf(zh var1) {
        this.d = var1;
    }

    public ado j() {
        return this.c < 9 && this.c >= 0 ? this.a[this.c] : null;
    }

    public static int k() {
        return 9;
    }

    private int c(adm var1) {
        for (int var2 = 0; var2 < this.a.length; var2++) {
            if (this.a[var2] != null && this.a[var2].b() == var1) {
                return var2;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    private int b(adm var1, int var2) {
        for (int var3 = 0; var3 < this.a.length; var3++) {
            if (this.a[var3] != null && this.a[var3].b() == var1 && this.a[var3].k() == var2) {
                return var3;
            }
        }

        return -1;
    }

    private int d(ado var1) {
        for (int var2 = 0; var2 < this.a.length; var2++) {
            if (this.a[var2] != null
                && this.a[var2].b() == var1.b()
                && this.a[var2].f()
                && this.a[var2].b < this.a[var2].e()
                && this.a[var2].b < this.e()
                && (!this.a[var2].h() || this.a[var2].k() == var1.k())
                && ado.a(this.a[var2], var1)) {
                return var2;
            }
        }

        return -1;
    }

    public int l() {
        for (int var1 = 0; var1 < this.a.length; var1++) {
            if (this.a[var1] == null) {
                return var1;
            }
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public void a(adm var1, int var2, boolean var3, boolean var4) {
        int var5 = -1;
        this.f = this.j();
        if (var3) {
            var5 = this.b(var1, var2);
        } else {
            var5 = this.c(var1);
        }

        if (var5 >= 0 && var5 < 9) {
            this.c = var5;
        } else {
            if (var4 && var1 != null) {
                int var6 = this.l();
                if (var6 >= 0 && var6 < 9) {
                    this.c = var6;
                }

                this.a(var1, var2);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void d(int var1) {
        if (var1 > 0) {
            var1 = 1;
        }

        if (var1 < 0) {
            var1 = -1;
        }

        this.c -= var1;

        while (this.c < 0) {
            this.c += 9;
        }

        while (this.c >= 9) {
            this.c -= 9;
        }
    }

    public int a(adm var1, int var2, int var3, ea var4) {
        int var5 = 0;

        for (int var6 = 0; var6 < this.a.length; var6++) {
            ado var7 = this.a[var6];
            if (var7 != null && (var1 == null || var7.b() == var1) && (var2 <= -1 || var7.k() == var2) && (var4 == null || ci.a(var4, var7.q()))) {
                int var8 = var3 <= 0 ? var7.b : Math.min(var3 - var5, var7.b);
                var5 += var8;
                if (var3 != 0) {
                    this.a[var6].b -= var8;
                    if (this.a[var6].b == 0) {
                        this.a[var6] = null;
                    }

                    if (var3 > 0 && var5 >= var3) {
                        return var5;
                    }
                }
            }
        }

        for (int var9 = 0; var9 < this.b.length; var9++) {
            ado var11 = this.b[var9];
            if (var11 != null && (var1 == null || var11.b() == var1) && (var2 <= -1 || var11.k() == var2) && (var4 == null || ci.a(var4, var11.q()))) {
                int var12 = var3 <= 0 ? var11.b : Math.min(var3 - var5, var11.b);
                var5 += var12;
                if (var3 != 0) {
                    this.b[var9].b -= var12;
                    if (this.b[var9].b == 0) {
                        this.b[var9] = null;
                    }

                    if (var3 > 0 && var5 >= var3) {
                        return var5;
                    }
                }
            }
        }

        if (this.g != null) {
            if (var1 != null && this.g.b() != var1) {
                return var5;
            }

            if (var2 > -1 && this.g.k() != var2) {
                return var5;
            }

            if (var4 != null && !ci.a(var4, this.g.q())) {
                return var5;
            }

            int var10 = var3 <= 0 ? this.g.b : Math.min(var3 - var5, this.g.b);
            var5 += var10;
            if (var3 != 0) {
                this.g.b -= var10;
                if (this.g.b == 0) {
                    this.g = null;
                }

                if (var3 > 0 && var5 >= var3) {
                    return var5;
                }
            }
        }

        return var5;
    }

    private int e(ado var1) {
        adm var2 = var1.b();
        int var3 = var1.b;
        if (var1.e() == 1) {
            int var7 = this.l();
            if (var7 < 0) {
                return var3;
            }

            if (this.a[var7] == null) {
                this.a[var7] = ado.b(var1);
            }

            return 0;
        } else {
            int var4 = this.d(var1);
            if (var4 < 0) {
                var4 = this.l();
            }

            if (var4 < 0) {
                return var3;
            }

            if (this.a[var4] == null) {
                this.a[var4] = new ado(var2, 0, var1.k());
                if (var1.p()) {
                    this.a[var4].d((ea)var1.q().b());
                }
            }

            int var5 = var3;
            if (var5 > this.a[var4].e() - this.a[var4].b) {
                var5 = this.a[var4].e() - this.a[var4].b;
            }

            if (var5 > this.e() - this.a[var4].b) {
                var5 = this.e() - this.a[var4].b;
            }

            if (var5 == 0) {
                return var3;
            }

            var3 -= var5;
            this.a[var4].b += var5;
            this.a[var4].c = 5;
            return var3;
        }
    }

    @Environment(EnvType.CLIENT)
    public void a(adm var1, int var2) {
        if (var1 != null) {
            if (this.f != null && this.f.x() && this.b(this.f.b(), this.f.j()) == this.c) {
                return;
            }

            int var3 = this.b(var1, var2);
            if (var3 >= 0) {
                int var4 = this.a[var3].b;
                this.a[var3] = this.a[this.c];
                this.a[this.c] = new ado(var1, var4, var2);
            } else {
                this.a[this.c] = new ado(var1, 1, var2);
            }
        }
    }

    public void m() {
        for (int var1 = 0; var1 < this.a.length; var1++) {
            if (this.a[var1] != null) {
                this.a[var1].a(this.d.o, this.d, var1, this.c == var1);
            }
        }
    }

    public boolean a(adm var1) {
        int var2 = this.c(var1);
        if (var2 < 0) {
            return false;
        }

        if (--this.a[var2].b <= 0) {
            this.a[var2] = null;
        }

        return true;
    }

    public boolean b(adm var1) {
        int var2 = this.c(var1);
        return var2 >= 0;
    }

    public boolean a(ado var1) {
        if (var1 != null && var1.b != 0 && var1.b() != null) {
            try {
                if (var1.i()) {
                    int var6 = this.l();
                    if (var6 >= 0) {
                        this.a[var6] = ado.b(var1);
                        this.a[var6].c = 5;
                        var1.b = 0;
                        return true;
                    } else if (this.d.bE.d) {
                        var1.b = 0;
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    int var2;
                    do {
                        var2 = var1.b;
                        var1.b = this.e(var1);
                    } while (var1.b > 0 && var1.b < var2);

                    if (var1.b == var2 && this.d.bE.d) {
                        var1.b = 0;
                        return true;
                    } else {
                        return var1.b < var2;
                    }
                }
            } catch (Throwable var5) {
                b var3 = b.a(var5, "Adding item to inventory");
                j var4 = var3.a("Item being added");
                var4.a("Item ID", adm.b(var1.b()));
                var4.a("Item data", var1.k());
                var4.a("Item name", new zg(this, var1));
                throw new q(var3);
            }
        } else {
            return false;
        }
    }

    @Override
    public ado a(int var1, int var2) {
        ado[] var3 = this.a;
        if (var1 >= this.a.length) {
            var3 = this.b;
            var1 -= this.a.length;
        }

        if (var3[var1] != null) {
            if (var3[var1].b <= var2) {
                ado var5 = var3[var1];
                var3[var1] = null;
                return var5;
            }

            ado var4 = var3[var1].a(var2);
            if (var3[var1].b == 0) {
                var3[var1] = null;
            }

            return var4;
        } else {
            return null;
        }
    }

    @Override
    public ado b(int var1) {
        ado[] var2 = this.a;
        if (var1 >= this.a.length) {
            var2 = this.b;
            var1 -= this.a.length;
        }

        if (var2[var1] != null) {
            ado var3 = var2[var1];
            var2[var1] = null;
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        ado[] var3 = this.a;
        if (var1 >= var3.length) {
            var1 -= var3.length;
            var3 = this.b;
        }

        var3[var1] = var2;
    }

    public float a(aju var1) {
        float var2 = 1.0F;
        if (this.a[this.c] != null) {
            var2 *= this.a[this.c].a(var1);
        }

        return var2;
    }

    public ei a(ei var1) {
        for (int var2 = 0; var2 < this.a.length; var2++) {
            if (this.a[var2] != null) {
                ea var3 = new ea();
                var3.a("Slot", (byte)var2);
                this.a[var2].b(var3);
                var1.a(var3);
            }
        }

        for (int var4 = 0; var4 < this.b.length; var4++) {
            if (this.b[var4] != null) {
                ea var5 = new ea();
                var5.a("Slot", (byte)(var4 + 100));
                this.b[var4].b(var5);
                var1.a(var5);
            }
        }

        return var1;
    }

    public void b(ei var1) {
        this.a = new ado[36];
        this.b = new ado[4];

        for (int var2 = 0; var2 < var1.c(); var2++) {
            ea var3 = var1.b(var2);
            int var4 = var3.d("Slot") & 255;
            ado var5 = ado.a(var3);
            if (var5 != null) {
                if (var4 >= 0 && var4 < this.a.length) {
                    this.a[var4] = var5;
                }

                if (var4 >= 100 && var4 < this.b.length + 100) {
                    this.b[var4 - 100] = var5;
                }
            }
        }
    }

    @Override
    public int k_() {
        return this.a.length + 4;
    }

    @Override
    public ado a(int var1) {
        ado[] var2 = this.a;
        if (var1 >= var2.length) {
            var1 -= var2.length;
            var2 = this.b;
        }

        return var2[var1];
    }

    @Override
    public String b_() {
        return "container.inventory";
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

    public boolean b(aju var1) {
        if (var1.o().l()) {
            return true;
        }

        ado var2 = this.a(this.c);
        return var2 != null ? var2.b(var1) : false;
    }

    public ado e(int var1) {
        return this.b[var1];
    }

    public int n() {
        int var1 = 0;

        for (int var2 = 0; var2 < this.b.length; var2++) {
            if (this.b[var2] != null && this.b[var2].b() instanceof abm) {
                int var3 = ((abm)this.b[var2].b()).c;
                var1 += var3;
            }
        }

        return var1;
    }

    public void a(float var1) {
        var1 /= 4.0F;
        if (var1 < 1.0F) {
            var1 = 1.0F;
        }

        for (int var2 = 0; var2 < this.b.length; var2++) {
            if (this.b[var2] != null && this.b[var2].b() instanceof abm) {
                this.b[var2].a((int)var1, this.d);
                if (this.b[var2].b == 0) {
                    this.b[var2] = null;
                }
            }
        }
    }

    public void o() {
        for (int var1 = 0; var1 < this.a.length; var1++) {
            if (this.a[var1] != null) {
                this.d.a(this.a[var1], true, false);
                this.a[var1] = null;
            }
        }

        for (int var2 = 0; var2 < this.b.length; var2++) {
            if (this.b[var2] != null) {
                this.d.a(this.b[var2], true, false);
                this.b[var2] = null;
            }
        }
    }

    @Override
    public void f() {
        this.e = true;
    }

    public void b(ado var1) {
        this.g = var1;
    }

    public ado q() {
        return this.g;
    }

    @Override
    public boolean a(zh var1) {
        return this.d.K ? false : !(var1.f(this.d) > 64.0);
    }

    public boolean c(ado var1) {
        for (int var2 = 0; var2 < this.b.length; var2++) {
            if (this.b[var2] != null && this.b[var2].a(var1)) {
                return true;
            }
        }

        for (int var3 = 0; var3 < this.a.length; var3++) {
            if (this.a[var3] != null && this.a[var3].a(var1)) {
                return true;
            }
        }

        return false;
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

    public void b(zf var1) {
        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = ado.b(var1.a[var2]);
        }

        for (int var3 = 0; var3 < this.b.length; var3++) {
            this.b[var3] = ado.b(var1.b[var3]);
        }

        this.c = var1.c;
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

