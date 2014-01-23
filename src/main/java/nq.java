public class nq {
    public ahn a;
    public np b;
    private ahv c = ahv.a;
    private boolean d;
    private int e;
    private cw f = cw.a;
    private int g;
    private boolean h;
    private cw i = cw.a;
    private int j;
    private int k = -1;

    public nq(ahn var1) {
        this.a = var1;
    }

    public void a(ahv var1) {
        this.c = var1;
        var1.a(this.b.bE);
        this.b.t();
    }

    public ahv b() {
        return this.c;
    }

    public boolean d() {
        return this.c.d();
    }

    public void b(ahv var1) {
        if (this.c == ahv.a) {
            this.c = var1;
        }

        this.a(this.c);
    }

    public void a() {
        this.g++;
        if (this.h) {
            int var1 = this.g - this.j;
            aju var2 = this.a.c(this.i);
            if (var2.o() == ayc.a) {
                this.h = false;
            } else {
                float var3 = var2.a(this.b, this.b.o, this.i) * (var1 + 1);
                int var4 = (int)(var3 * 10.0F);
                if (var4 != this.k) {
                    this.a.c(this.b.A(), this.i, var4);
                    this.k = var4;
                }

                if (var3 >= 1.0F) {
                    this.h = false;
                    this.b(this.i);
                }
            }
        } else if (this.d) {
            aju var5 = this.a.c(this.f);
            if (var5.o() == ayc.a) {
                this.a.c(this.b.A(), this.f, -1);
                this.k = -1;
                this.d = false;
            } else {
                int var6 = this.g - this.e;
                float var7 = var5.a(this.b, this.b.o, this.i) * (var6 + 1);
                int var8 = (int)(var7 * 10.0F);
                if (var8 != this.k) {
                    this.a.c(this.b.A(), this.f, var8);
                    this.k = var8;
                }
            }
        }
    }

    public void a(cw var1, de var2) {
        if (this.d()) {
            if (!this.a.a(null, var1, var2)) {
                this.b(var1);
            }
        } else {
            aju var3 = this.a.c(var1);
            int var4 = this.a.g(var1);
            if (this.c.c() && !this.b.bU()) {
                ado var5 = this.b.bG();
                if (var5 == null) {
                    return;
                }

                if (!var5.c(var3)) {
                    return;
                }
            }

            this.a.a(null, var1, var2);
            this.e = this.g;
            float var7 = 1.0F;
            if (var3.o() != ayc.a) {
                var3.a(this.a, var1, this.b);
                var7 = var3.a(this.b, this.b.o, var1);
            }

            if (var3.o() != ayc.a && var7 >= 1.0F) {
                this.b(var1);
            } else {
                this.d = true;
                this.f = var1;
                int var6 = (int)(var7 * 10.0F);
                this.a.c(this.b.A(), var1, var6);
                this.k = var6;
            }
        }
    }

    public void a(cw var1) {
        if (var1.equals(this.f)) {
            int var2 = this.g - this.e;
            aju var3 = this.a.c(var1);
            if (var3.o() != ayc.a) {
                float var4 = var3.a(this.b, this.b.o, var1) * (var2 + 1);
                if (var4 >= 0.7F) {
                    this.d = false;
                    this.a.c(this.b.A(), var1, -1);
                    this.b(var1);
                } else if (!this.h) {
                    this.d = false;
                    this.h = true;
                    this.i = var1;
                    this.j = this.e;
                }
            }
        }
    }

    public void e() {
        this.d = false;
        this.a.c(this.b.A(), this.f, -1);
    }

    private boolean c(cw var1) {
        aju var2 = this.a.c(var1);
        int var3 = this.a.g(var1);
        var2.a(this.a, var1, var3, this.b);
        boolean var4 = this.a.h(var1);
        if (var4) {
            var2.b(this.a, var1, var3);
        }

        return var4;
    }

    public boolean b(cw var1) {
        if (this.c.d() && this.b.bh() != null && this.b.bh().b() instanceof aer) {
            return false;
        }

        aju var2 = this.a.c(var1);
        int var3 = this.a.g(var1);
        if (this.c.c() && !this.b.bU()) {
            ado var4 = this.b.bG();
            if (var4 == null) {
                return false;
            }

            if (!var4.c(var2)) {
                return false;
            }
        }

        this.a.a(this.b, 2001, var1, aju.b(var2) + (this.a.g(var1) << 12));
        boolean var7 = this.c(var1);
        if (this.d()) {
            this.b.a.a(new gu(this.a, var1));
        } else {
            ado var5 = this.b.bG();
            boolean var6 = this.b.a(var2);
            if (var5 != null) {
                var5.a(this.a, var2, var1, this.b);
                if (var5.b == 0) {
                    this.b.bH();
                }
            }

            if (var7 && var6) {
                var2.a(this.a, this.b, var1, var3);
            }
        }

        return var7;
    }

    public boolean a(zh var1, ahn var2, ado var3) {
        int var4 = var3.b;
        int var5 = var3.k();
        ado var6 = var3.a(var2, var1);
        if (var6 != var3 || var6 != null && (var6.b != var4 || var6.n() > 0 || var6.k() != var5)) {
            var1.bm.a[var1.bm.c] = var6;
            if (this.d()) {
                var6.b = var4;
                if (var6.g()) {
                    var6.b(var5);
                }
            }

            if (var6.b == 0) {
                var1.bm.a[var1.bm.c] = null;
            }

            if (!var1.bz()) {
                ((np)var1).a(var1.bn);
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean a(zh var1, ahn var2, ado var3, cw var4, de var5, float var6, float var7, float var8) {
        if ((!var1.ao() || var1.bh() == null) && var2.c(var4).a(var2, var4, var1, var5, var6, var7, var8)) {
            return true;
        } else if (var3 == null) {
            return false;
        } else if (this.d()) {
            int var9 = var3.k();
            int var10 = var3.b;
            boolean var11 = var3.a(var1, var2, var4, var5, var6, var7, var8);
            var3.b(var9);
            var3.b = var10;
            return var11;
        } else {
            return var3.a(var1, var2, var4, var5, var6, var7, var8);
        }
    }

    public void a(nm var1) {
        this.a = var1;
    }
}

