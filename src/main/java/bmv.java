import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bmv {
    private final bby a;
    private final bms b;
    private cw c = new cw(-1, -1, -1);
    private ado d;
    private float e;
    private float f;
    private int g;
    private boolean h;
    private ahv i = ahv.b;
    private int j;

    public bmv(bby var1, bms var2) {
        this.a = var1;
        this.b = var2;
    }

    public static void a(bby var0, bmv var1, cw var2, de var3) {
        if (!var0.f.a(var0.h, var2, var3)) {
            var1.a(var2, var3);
        }
    }

    public void a(zh var1) {
        this.i.a(var1.bE);
    }

    public boolean a() {
        return false;
    }

    public void a(ahv var1) {
        this.i = var1;
        this.i.a(this.a.h.bE);
    }

    public void b(zh var1) {
        var1.y = -180.0F;
    }

    public boolean b() {
        return this.i.e();
    }

    public boolean a(cw var1, de var2) {
        if (this.i.c() && !this.a.h.bU()) {
            aju var3 = this.a.f.c(var1);
            int var4 = this.a.f.g(var1);
            ado var5 = this.a.h.bG();
            if (var5 == null) {
                return false;
            }

            if (!var5.c(var3)) {
                return false;
            }
        }

        if (this.i.d() && this.a.h.bh() != null && this.a.h.bh().b() instanceof aer) {
            return false;
        }

        bmw var8 = this.a.f;
        aju var9 = var8.c(var1);
        if (var9.o() == ayc.a) {
            return false;
        }

        var8.b(2001, var1, aju.b(var9) + (var8.g(var1) << 12));
        int var10 = var8.g(var1);
        boolean var6 = var8.h(var1);
        if (var6) {
            var9.b(var8, var1, var10);
        }

        this.c = new cw(this.c.n(), -1, this.c.p());
        if (!this.i.d()) {
            ado var7 = this.a.h.bG();
            if (var7 != null) {
                var7.a(var8, var9, var1, this.a.h);
                if (var7.b == 0) {
                    this.a.h.bH();
                }
            }
        }

        return var6;
    }

    public boolean b(cw var1, de var2) {
        if (this.i.c() && !this.a.h.bU()) {
            aju var3 = this.a.f.c(var1);
            int var4 = this.a.f.g(var1);
            ado var5 = this.a.h.bG();
            if (var5 == null) {
                return false;
            }

            if (!var5.c(var3)) {
                return false;
            }
        }

        if (this.i.d()) {
            this.b.a(new jv(jw.a, var1, var2));
            a(this.a, this, var1, var2);
            this.g = 5;
        } else if (!this.h || !this.a(var1)) {
            if (this.h) {
                this.b.a(new jv(jw.b, this.c, var2));
            }

            this.b.a(new jv(jw.a, var1, var2));
            aju var6 = this.a.f.c(var1);
            boolean var7 = var6.o() != ayc.a;
            if (var7 && this.e == 0.0F) {
                var6.a(this.a.f, var1, this.a.h);
            }

            if (var7 && var6.a(this.a.h, this.a.h.o, var1) >= 1.0F) {
                this.a(var1, var2);
            } else {
                this.h = true;
                this.c = var1;
                this.d = this.a.h.bh();
                this.e = 0.0F;
                this.f = 0.0F;
                this.a.f.c(this.a.h.A(), this.c, (int)(this.e * 10.0F) - 1);
            }
        }

        return true;
    }

    public void c() {
        if (this.h) {
            this.b.a(new jv(jw.b, this.c, de.a));
        }

        this.h = false;
        this.e = 0.0F;
        this.a.f.c(this.a.h.A(), this.c, -1);
    }

    public boolean c(cw var1, de var2) {
        this.k();
        if (this.g > 0) {
            this.g--;
            return true;
        }

        if (this.i.d()) {
            this.g = 5;
            this.b.a(new jv(jw.a, var1, var2));
            a(this.a, this, var1, var2);
            return true;
        }

        if (this.a(var1)) {
            aju var3 = this.a.f.c(var1);
            if (var3.o() == ayc.a) {
                this.h = false;
                return false;
            }

            this.e = this.e + var3.a(this.a.h, this.a.h.o, var1);
            if (this.f % 4.0F == 0.0F) {
                this.a.X().a(new byd(new bwp(var3.H.e()), (var3.H.c() + 1.0F) / 8.0F, var3.H.d() * 0.5F, var1.n() + 0.5F, var1.o() + 0.5F, var1.p() + 0.5F));
            }

            this.f++;
            if (this.e >= 1.0F) {
                this.h = false;
                this.b.a(new jv(jw.c, var1, var2));
                this.a(var1, var2);
                this.e = 0.0F;
                this.f = 0.0F;
                this.g = 5;
            }

            this.a.f.c(this.a.h.A(), this.c, (int)(this.e * 10.0F) - 1);
            return true;
        } else {
            return this.b(var1, var2);
        }
    }

    public float d() {
        return this.i.d() ? 5.0F : 4.5F;
    }

    public void e() {
        this.k();
        if (this.b.b().d()) {
            this.b.b().a();
        } else if (this.b.b().f() != null) {
            this.b.b().e().a(this.b.b().f());
        } else {
            this.b.b().e().a(new gc("Disconnected from server"));
        }
    }

    private boolean a(cw var1) {
        ado var2 = this.a.h.bh();
        boolean var3 = this.d == null && var2 == null;
        if (this.d != null && var2 != null) {
            var3 = var2.b() == this.d.b() && ado.a(var2, this.d) && (var2.g() || var2.k() == this.d.k());
        }

        return var1.equals(this.c) && var3;
    }

    private void k() {
        int var1 = this.a.h.bm.c;
        if (var1 != this.j) {
            this.j = var1;
            this.b.a(new ka(this.j));
        }
    }

    public boolean a(boy var1, bmw var2, ado var3, cw var4, de var5, bbg var6) {
        this.k();
        float var7 = (float)var6.a - var4.n();
        float var8 = (float)var6.b - var4.o();
        float var9 = (float)var6.c - var4.p();
        boolean var10 = false;
        if ((!var1.ao() || var1.bh() == null) && var2.c(var4).a(var2, var4, var1, var5, var7, var8, var9)) {
            var10 = true;
        }

        if (!var10 && var3 != null && var3.b() instanceof abs) {
            abs var11 = (abs)var3.b();
            if (!var11.a(var2, var4, var5, var1, var3)) {
                return false;
            }
        }

        this.b.a(new ke(var4, var5.a(), var1.bm.j(), var7, var8, var9));
        if (var10) {
            return true;
        } else if (var3 == null) {
            return false;
        } else if (this.i.d()) {
            int var14 = var3.k();
            int var12 = var3.b;
            boolean var13 = var3.a(var1, var2, var4, var5, var7, var8, var9);
            var3.b(var14);
            var3.b = var12;
            return var13;
        } else {
            return var3.a(var1, var2, var4, var5, var7, var8, var9);
        }
    }

    public boolean a(zh var1, ahn var2, ado var3) {
        this.k();
        this.b.a(new ke(var1.bm.j()));
        int var4 = var3.b;
        ado var5 = var3.a(var2, var1);
        if (var5 != var3 || var5 != null && var5.b != var4) {
            var1.bm.a[var1.bm.c] = var5;
            if (var5.b == 0) {
                var1.bm.a[var1.bm.c] = null;
            }

            return true;
        } else {
            return false;
        }
    }

    public boy a(ahn var1, ph var2) {
        return new boy(this.a, var1, this.a.M(), this.b, var2);
    }

    public void a(zh var1, ru var2) {
        this.k();
        this.b.a(new jn(var2, jo.b));
        var1.s(var2);
    }

    public boolean b(zh var1, ru var2) {
        this.k();
        this.b.a(new jn(var2, jo.a));
        return var1.r(var2);
    }

    public ado a(int var1, int var2, int var3, int var4, zh var5) {
        short var6 = var5.bo.a(var5.bm);
        ado var7 = var5.bo.a(var2, var3, var4, var5);
        this.b.a(new jk(var1, var2, var3, var4, var7, var6));
        return var7;
    }

    public void a(int var1, int var2) {
        this.b.a(new jj(var1, var2));
    }

    public void a(ado var1, int var2) {
        if (this.i.d()) {
            this.b.a(new kb(var2, var1));
        }
    }

    public void a(ado var1) {
        if (this.i.d() && var1 != null) {
            this.b.a(new kb(-1, var1));
        }
    }

    public void c(zh var1) {
        this.k();
        this.b.a(new jv(jw.f, cw.a, de.a));
        var1.bB();
    }

    public boolean f() {
        return this.i.e();
    }

    public boolean g() {
        return !this.i.d();
    }

    public boolean h() {
        return this.i.d();
    }

    public boolean i() {
        return this.i.d();
    }

    public boolean j() {
        return this.a.h.an() && this.a.h.m instanceof wh;
    }
}

