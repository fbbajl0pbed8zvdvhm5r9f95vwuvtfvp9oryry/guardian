public class wa {
    private ahn a;
    private boolean b;
    private int c = -1;
    private int d;
    private int e;
    private vy f;
    private int g;
    private int h;
    private int i;

    public wa(ahn var1) {
        this.a = var1;
    }

    public void a() {
        boolean var1 = false;
        if (var1) {
            if (this.c == 2) {
                this.d = 100;
                return;
            }
        } else {
            if (this.a.w()) {
                this.c = 0;
                return;
            }

            if (this.c == 2) {
                return;
            }

            if (this.c == 0) {
                float var2 = this.a.c(0.0F);
                if (var2 < 0.5 || var2 > 0.501) {
                    return;
                }

                this.c = this.a.r.nextInt(10) == 0 ? 1 : 2;
                this.b = false;
                if (this.c == 2) {
                    return;
                }
            }
        }

        if (!this.b) {
            if (!this.b()) {
                return;
            }

            this.b = true;
        }

        if (this.e > 0) {
            this.e--;
        } else {
            this.e = 2;
            if (this.d > 0) {
                this.c();
                this.d--;
            } else {
                this.c = 2;
            }
        }
    }

    private boolean b() {
        for (zh var3 : this.a.i) {
            this.f = this.a.ae().a(new cw(var3), 1);
            if (this.f != null && this.f.c() >= 10 && this.f.d() >= 20 && this.f.e() >= 20) {
                cw var4 = this.f.a();
                float var5 = this.f.b();
                boolean var6 = false;

                for (int var7 = 0; var7 < 10; var7++) {
                    this.g = var4.n() + (int)(py.b(this.a.r.nextFloat() * (float) Math.PI * 2.0F) * var5 * 0.9);
                    this.h = var4.o();
                    this.i = var4.p() + (int)(py.a(this.a.r.nextFloat() * (float) Math.PI * 2.0F) * var5 * 0.9);
                    var6 = false;

                    for (vy var9 : this.a.ae().b()) {
                        if (var9 != this.f && var9.a(new cw(this.g, this.h, this.i))) {
                            var6 = true;
                            break;
                        }
                    }

                    if (!var6) {
                        break;
                    }
                }

                if (var6) {
                    return false;
                }

                bbg var10 = this.a(new cw(this.g, this.h, this.i));
                if (var10 != null) {
                    this.e = 0;
                    this.d = 20;
                    return true;
                }
            }
        }

        return false;
    }

    private boolean c() {
        bbg var1 = this.a(new cw(this.g, this.h, this.i));
        if (var1 == null) {
            return false;
        }

        yr var2;
        try {
            var2 = new yr(this.a);
            var2.a((su)null);
            var2.j(false);
        } catch (Exception var4) {
            var4.printStackTrace();
            return false;
        }

        var2.b(var1.a, var1.b, var1.c, this.a.r.nextFloat() * 360.0F, 0.0F);
        this.a.d(var2);
        cw var3 = this.f.a();
        var2.a(var3, this.f.b());
        return true;
    }

    private bbg a(cw var1) {
        for (int var2 = 0; var2 < 10; var2++) {
            cw var3 = var1.a(this.a.r.nextInt(16) - 8, this.a.r.nextInt(6) - 3, this.a.r.nextInt(16) - 8);
            if (this.f.a(var3) && ahz.a(st.a, this.a, var3)) {
                new bbg(var3.n(), var3.o(), var3.p());
            }
        }

        return null;
    }
}

