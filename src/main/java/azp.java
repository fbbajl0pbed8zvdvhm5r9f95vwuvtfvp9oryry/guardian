public class azp {
    private ahw a;
    private azm b = new azm();
    private pq c = new pq();
    private azn[] d = new azn[32];
    private boolean e;
    private boolean f;
    private boolean g;
    private boolean h;

    public azp(ahw var1, boolean var2, boolean var3, boolean var4, boolean var5) {
        this.a = var1;
        this.e = var2;
        this.f = var3;
        this.g = var4;
        this.h = var5;
    }

    public azo a(ru var1, ru var2, float var3) {
        return this.a(var1, var2.s, var2.C.b, var2.u, var3);
    }

    public azo a(ru var1, cw var2, float var3) {
        return this.a(var1, var2.n() + 0.5F, var2.o() + 0.5F, var2.p() + 0.5F, var3);
    }

    private azo a(ru var1, double var2, double var4, double var6, float var8) {
        this.b.a();
        this.c.c();
        boolean var9 = this.g;
        int var10;
        if (this.h && var1.P()) {
            var10 = (int)var1.C.b;
            aju var11 = this.a.c(new cw(py.c(var1.s), var10, py.c(var1.u)));

            while (var11 == ajz.i || var11 == ajz.j) {
                var11 = this.a.c(new cw(py.c(var1.s), ++var10, py.c(var1.u)));
            }

            var9 = this.g;
            this.g = false;
        } else {
            var10 = py.c(var1.C.b + 0.5);
        }

        azn var15 = this.a(py.c(var1.C.a), var10, py.c(var1.C.c));
        azn var12 = this.a(py.c(var2 - var1.M / 2.0F), py.c(var4), py.c(var6 - var1.M / 2.0F));
        azn var13 = new azn(py.d(var1.M + 1.0F), py.d(var1.N + 1.0F), py.d(var1.M + 1.0F));
        azo var14 = this.a(var1, var15, var12, var13, var8);
        this.g = var9;
        return var14;
    }

    private azo a(ru var1, azn var2, azn var3, azn var4, float var5) {
        var2.e = 0.0F;
        var2.f = var2.b(var3);
        var2.g = var2.f;
        this.b.a();
        this.b.a(var2);
        azn var6 = var2;

        while (!this.b.e()) {
            azn var7 = this.b.c();
            if (var7.equals(var3)) {
                return this.a(var2, var3);
            }

            if (var7.b(var3) < var6.b(var3)) {
                var6 = var7;
            }

            var7.i = true;
            int var8 = this.b(var1, var7, var4, var3, var5);

            for (int var9 = 0; var9 < var8; var9++) {
                azn var10 = this.d[var9];
                float var11 = var7.e + var7.b(var10);
                if (!var10.a() || var11 < var10.e) {
                    var10.h = var7;
                    var10.e = var11;
                    var10.f = var10.b(var3);
                    if (var10.a()) {
                        this.b.a(var10, var10.e + var10.f);
                    } else {
                        var10.g = var10.e + var10.f;
                        this.b.a(var10);
                    }
                }
            }
        }

        return var6 == var2 ? null : this.a(var2, var6);
    }

    private int b(ru var1, azn var2, azn var3, azn var4, float var5) {
        int var6 = 0;
        byte var7 = 0;
        if (this.a(var1, var2.a, var2.b + 1, var2.c, var3) == 1) {
            var7 = 1;
        }

        azn var8 = this.a(var1, var2.a, var2.b, var2.c + 1, var3, var7);
        azn var9 = this.a(var1, var2.a - 1, var2.b, var2.c, var3, var7);
        azn var10 = this.a(var1, var2.a + 1, var2.b, var2.c, var3, var7);
        azn var11 = this.a(var1, var2.a, var2.b, var2.c - 1, var3, var7);
        if (var8 != null && !var8.i && var8.a(var4) < var5) {
            this.d[var6++] = var8;
        }

        if (var9 != null && !var9.i && var9.a(var4) < var5) {
            this.d[var6++] = var9;
        }

        if (var10 != null && !var10.i && var10.a(var4) < var5) {
            this.d[var6++] = var10;
        }

        if (var11 != null && !var11.i && var11.a(var4) < var5) {
            this.d[var6++] = var11;
        }

        return var6;
    }

    private azn a(ru var1, int var2, int var3, int var4, azn var5, int var6) {
        azn var7 = null;
        int var8 = this.a(var1, var2, var3, var4, var5);
        if (var8 == 2) {
            return this.a(var2, var3, var4);
        }

        if (var8 == 1) {
            var7 = this.a(var2, var3, var4);
        }

        if (var7 == null && var6 > 0 && var8 != -3 && var8 != -4 && this.a(var1, var2, var3 + var6, var4, var5) == 1) {
            var7 = this.a(var2, var3 + var6, var4);
            var3 += var6;
        }

        if (var7 != null) {
            int var9 = 0;
            int var10 = 0;

            while (var3 > 0) {
                var10 = this.a(var1, var2, var3 - 1, var4, var5);
                if (this.g && var10 == -1) {
                    return null;
                }

                if (var10 != 1) {
                    break;
                }

                if (var9++ >= var1.ax()) {
                    return null;
                }

                if (--var3 > 0) {
                    var7 = this.a(var2, var3, var4);
                }
            }

            if (var10 == -2) {
                return null;
            }
        }

        return var7;
    }

    private azn a(int var1, int var2, int var3) {
        int var4 = azn.a(var1, var2, var3);
        azn var5 = (azn)this.c.a(var4);
        if (var5 == null) {
            var5 = new azn(var1, var2, var3);
            this.c.a(var4, var5);
        }

        return var5;
    }

    public int a(ru var1, int var2, int var3, int var4, azn var5) {
        return a(var1, var2, var3, var4, var5, this.g, this.f, this.e);
    }

    public static int a(ru var0, int var1, int var2, int var3, azn var4, boolean var5, boolean var6, boolean var7) {
        boolean var8 = false;
        cw var9 = new cw(var0);

        for (int var10 = var1; var10 < var1 + var4.a; var10++) {
            for (int var11 = var2; var11 < var2 + var4.b; var11++) {
                for (int var12 = var3; var12 < var3 + var4.c; var12++) {
                    cw var13 = new cw(var10, var11, var12);
                    aju var14 = var0.o.c(var13);
                    if (var14.o() != ayc.a) {
                        if (var14 == ajz.aT) {
                            var8 = true;
                        } else if (var14 != ajz.i && var14 != ajz.j) {
                            if (!var7 && var14 == ajz.ao) {
                                return 0;
                            }
                        } else {
                            if (var5) {
                                return -1;
                            }

                            var8 = true;
                        }

                        int var15 = var14.b();
                        if (var0.o.c(var13).b() == 9) {
                            if (var0.o.c(var9).b() != 9 && var0.o.c(var9.b()).b() != 9) {
                                return -3;
                            }
                        } else if (!var14.b((ahw)var0.o, var13) && (!var6 || var14 != ajz.ao)) {
                            if (var15 == 11 || var14 == ajz.be || var15 == 32) {
                                return -3;
                            }

                            if (var14 == ajz.aT) {
                                return -4;
                            }

                            ayc var16 = var14.o();
                            if (var16 != ayc.i) {
                                return 0;
                            }

                            if (!var0.S()) {
                                return -2;
                            }
                        }
                    }
                }
            }
        }

        return var8 ? 2 : 1;
    }

    private azo a(azn var1, azn var2) {
        int var3 = 1;

        for (azn var4 = var2; var4.h != null; var4 = var4.h) {
            var3++;
        }

        azn[] var5 = new azn[var3];
        azn var7 = var2;

        for (var5[--var3] = var7; var7.h != null; var5[--var3] = var7) {
            var7 = var7.h;
        }

        return new azo(var5);
    }
}

