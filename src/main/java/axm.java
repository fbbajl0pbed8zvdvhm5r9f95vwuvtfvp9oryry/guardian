import java.util.List;
import java.util.Random;

abstract class axm extends awr {
    protected int k = -1;
    private int a;
    private boolean b;

    public axm() {
    }

    protected axm(axj var1, int var2) {
        super(var2);
        if (var1 != null) {
            this.b = var1.b;
        }
    }

    @Override
    protected void a(ea var1) {
        var1.a("HPos", this.k);
        var1.a("VCount", this.a);
        var1.a("Desert", this.b);
    }

    @Override
    protected void b(ea var1) {
        this.k = var1.f("HPos");
        this.a = var1.f("VCount");
        this.b = var1.n("Desert");
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr a(axj var1, List var2, Random var3, int var4, int var5) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return awx.a(var1, var2, var3, this.f.a - 1, this.f.b + var4, this.f.c + var5, de.e, this.d());
                case d:
                    return awx.a(var1, var2, var3, this.f.a - 1, this.f.b + var4, this.f.c + var5, de.e, this.d());
                case e:
                    return awx.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.c - 1, de.c, this.d());
                case f:
                    return awx.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.c - 1, de.c, this.d());
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr b(axj var1, List var2, Random var3, int var4, int var5) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return awx.a(var1, var2, var3, this.f.d + 1, this.f.b + var4, this.f.c + var5, de.f, this.d());
                case d:
                    return awx.a(var1, var2, var3, this.f.d + 1, this.f.b + var4, this.f.c + var5, de.f, this.d());
                case e:
                    return awx.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.f + 1, de.d, this.d());
                case f:
                    return awx.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.f + 1, de.d, this.d());
            }
        }

        return null;
    }

    protected int b(ahn var1, atz var2) {
        int var3 = 0;
        int var4 = 0;

        for (int var5 = this.f.c; var5 <= this.f.f; var5++) {
            for (int var6 = this.f.a; var6 <= this.f.d; var6++) {
                cw var7 = new cw(var6, 64, var5);
                if (var2.b(var7)) {
                    var3 += Math.max(var1.q(var7).o(), var1.s.i());
                    var4++;
                }
            }
        }

        return var4 == 0 ? -1 : var3 / var4;
    }

    protected static boolean a(atz var0) {
        return var0 != null && var0.b > 10;
    }

    protected void a(ahn var1, atz var2, int var3, int var4, int var5, int var6) {
        if (this.a < var6) {
            for (int var7 = this.a; var7 < var6; var7++) {
                int var8 = this.a(var3 + var7, var5);
                int var9 = this.a(var4);
                int var10 = this.b(var3 + var7, var5);
                if (!var2.b(new cw(var8, var9, var10))) {
                    break;
                }

                this.a++;
                yw var11 = new yw(var1);
                var11.b(var8 + 0.5, var9, var10 + 0.5, 0.0F, 0.0F);
                var11.a((su)null);
                var11.r(this.c(var7, var11.ca()));
                var1.d(var11);
            }
        }
    }

    protected int c(int var1, int var2) {
        return var2;
    }

    protected aju b(aju var1, int var2) {
        if (this.b) {
            if (var1 == ajz.r || var1 == ajz.s) {
                return ajz.A;
            }

            if (var1 == ajz.e) {
                return ajz.A;
            }

            if (var1 == ajz.f) {
                return ajz.A;
            }

            if (var1 == ajz.ad) {
                return ajz.bz;
            }

            if (var1 == ajz.ar) {
                return ajz.bz;
            }

            if (var1 == ajz.n) {
                return ajz.A;
            }
        }

        return var1;
    }

    protected int c(aju var1, int var2) {
        if (this.b) {
            if (var1 == ajz.r || var1 == ajz.s) {
                return 0;
            }

            if (var1 == ajz.e) {
                return 0;
            }

            if (var1 == ajz.f) {
                return 2;
            }
        }

        return var2;
    }

    @Override
    protected void a(ahn var1, aju var2, int var3, int var4, int var5, int var6, atz var7) {
        aju var8 = this.b(var2, var3);
        int var9 = this.c(var2, var3);
        super.a(var1, var8, var9, var4, var5, var6, var7);
    }

    @Override
    protected void a(ahn var1, atz var2, int var3, int var4, int var5, int var6, int var7, int var8, aju var9, aju var10, boolean var11) {
        aju var12 = this.b(var9, 0);
        int var13 = this.c(var9, 0);
        aju var14 = this.b(var10, 0);
        int var15 = this.c(var10, 0);
        super.a(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var14, var15, var11);
    }

    @Override
    protected void b(ahn var1, aju var2, int var3, int var4, int var5, int var6, atz var7) {
        aju var8 = this.b(var2, var3);
        int var9 = this.c(var2, var3);
        super.b(var1, var8, var9, var4, var5, var6, var7);
    }
}

