import com.google.common.collect.Lists;
import java.util.List;

public class rh {
    private final List a = Lists.newArrayList();
    private final sr b;
    private int c;
    private int d;
    private int e;
    private boolean f;
    private boolean g;
    private String h;

    public rh(sr var1) {
        this.b = var1;
    }

    public void a() {
        this.j();
        if (this.b.h_()) {
            aju var1 = this.b.o.c(new cw(this.b.s, this.b.C.b, this.b.u));
            if (var1 == ajz.ap) {
                this.h = "ladder";
            } else if (var1 == ajz.bd) {
                this.h = "vines";
            }
        } else if (this.b.P()) {
            this.h = "water";
        }
    }

    public void a(ri var1, float var2, float var3) {
        this.g();
        this.a();
        rg var4 = new rg(var1, this.b.aa, var2, var3, this.h, this.b.R);
        this.a.add(var4);
        this.c = this.b.aa;
        this.g = true;
        if (var4.f() && !this.f && this.b.aa()) {
            this.f = true;
            this.d = this.b.aa;
            this.e = this.d;
            this.b.i();
        }
    }

    public fv b() {
        if (this.a.size() == 0) {
            return new gd("death.attack.generic", this.b.c_());
        }

        rg var1 = this.i();
        rg var2 = (rg)this.a.get(this.a.size() - 1);
        fv var4 = var2.h();
        ru var5 = var2.a().j();
        fv var3;
        if (var1 != null && var2.a() == ri.h) {
            fv var6 = var1.h();
            if (var1.a() == ri.h || var1.a() == ri.i) {
                var3 = new gd("death.fell.accident." + this.a(var1), this.b.c_());
            } else if (var6 != null && (var4 == null || !var6.equals(var4))) {
                ru var9 = var1.a().j();
                ado var8 = var9 instanceof sr ? ((sr)var9).bh() : null;
                if (var8 != null && var8.u()) {
                    var3 = new gd("death.fell.assist.item", this.b.c_(), var6, var8.E());
                } else {
                    var3 = new gd("death.fell.assist", this.b.c_(), var6);
                }
            } else if (var4 != null) {
                ado var7 = var5 instanceof sr ? ((sr)var5).bh() : null;
                if (var7 != null && var7.u()) {
                    var3 = new gd("death.fell.finish.item", this.b.c_(), var4, var7.E());
                } else {
                    var3 = new gd("death.fell.finish", this.b.c_(), var4);
                }
            } else {
                var3 = new gd("death.fell.killer", this.b.c_());
            }
        } else {
            var3 = var2.a().b(this.b);
        }

        return var3;
    }

    public sr c() {
        sr var1 = null;
        zh var2 = null;
        float var3 = 0.0F;
        float var4 = 0.0F;

        for (rg var6 : this.a) {
            if (var6.a().j() instanceof zh && (var2 == null || var6.c() > var4)) {
                var4 = var6.c();
                var2 = (zh)var6.a().j();
            }

            if (var6.a().j() instanceof sr && (var1 == null || var6.c() > var3)) {
                var3 = var6.c();
                var1 = (sr)var6.a().j();
            }
        }

        return var2 != null && var4 >= var3 / 3.0F ? var2 : var1;
    }

    private rg i() {
        rg var1 = null;
        rg var2 = null;
        byte var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < this.a.size(); var5++) {
            rg var6 = (rg)this.a.get(var5);
            rg var7 = var5 > 0 ? (rg)this.a.get(var5 - 1) : null;
            if ((var6.a() == ri.h || var6.a() == ri.i) && var6.i() > 0.0F && (var1 == null || var6.i() > var4)) {
                if (var5 > 0) {
                    var1 = var7;
                } else {
                    var1 = var6;
                }

                var4 = var6.i();
            }

            if (var6.g() != null && (var2 == null || var6.c() > var3)) {
                var2 = var6;
            }
        }

        if (var4 > 5.0F && var1 != null) {
            return var1;
        } else {
            return var3 > 5 && var2 != null ? var2 : null;
        }
    }

    private String a(rg var1) {
        return var1.g() == null ? "generic" : var1.g();
    }

    public int f() {
        return this.f ? this.b.aa - this.d : this.e - this.d;
    }

    private void j() {
        this.h = null;
    }

    public void g() {
        int var1 = this.f ? 300 : 100;
        if (this.g && (!this.b.aa() || this.b.aa - this.c > var1)) {
            boolean var2 = this.f;
            this.g = false;
            this.f = false;
            this.e = this.b.aa;
            if (var2) {
                this.b.j();
            }

            this.a.clear();
        }
    }

    public sr h() {
        return this.b;
    }
}

