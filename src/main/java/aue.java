import java.util.List;
import java.util.Random;

public class aue extends awr {
    private boolean a;
    private boolean b;
    private boolean c;
    private int d;

    public aue() {
    }

    @Override
    protected void a(ea var1) {
        var1.a("hr", this.a);
        var1.a("sc", this.b);
        var1.a("hps", this.c);
        var1.a("Num", this.d);
    }

    @Override
    protected void b(ea var1) {
        this.a = var1.n("hr");
        this.b = var1.n("sc");
        this.c = var1.n("hps");
        this.d = var1.f("Num");
    }

    public aue(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
        this.a = var2.nextInt(3) == 0;
        this.b = !this.a && var2.nextInt(23) == 0;
        if (this.g != de.c && this.g != de.d) {
            this.d = var3.c() / 5;
        } else {
            this.d = var3.e() / 5;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static atz a(List var0, Random var1, int var2, int var3, int var4, de var5) {
        atz var6 = new atz(var2, var3, var4, var2, var3 + 2, var4);

        int var7;
        for (var7 = var1.nextInt(3) + 2; var7 > 0; var7--) {
            int var8 = var7 * 5;
            switch (var5) {
                case c:
                    var6.d = var2 + 2;
                    var6.c = var4 - (var8 - 1);
                    break;
                case d:
                    var6.d = var2 + 2;
                    var6.f = var4 + (var8 - 1);
                    break;
                case e:
                    var6.a = var2 - (var8 - 1);
                    var6.f = var4 + 2;
                    break;
                case f:
                    var6.d = var2 + (var8 - 1);
                    var6.f = var4 + 2;
            }

            if (awr.a(var0, var6) == null) {
                break;
            }
        }

        return var7 > 0 ? var6 : null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void a(awr var1, List var2, Random var3) {
        int var4 = this.d();
        int var5 = var3.nextInt(4);
        if (this.g != null) {
            switch (this.g) {
                case c:
                    if (var5 <= 1) {
                        auc.a(var1, var2, var3, this.f.a, this.f.b - 1 + var3.nextInt(3), this.f.c - 1, this.g, var4);
                    } else if (var5 == 2) {
                        auc.a(var1, var2, var3, this.f.a - 1, this.f.b - 1 + var3.nextInt(3), this.f.c, de.e, var4);
                    } else {
                        auc.a(var1, var2, var3, this.f.d + 1, this.f.b - 1 + var3.nextInt(3), this.f.c, de.f, var4);
                    }
                    break;
                case d:
                    if (var5 <= 1) {
                        auc.a(var1, var2, var3, this.f.a, this.f.b - 1 + var3.nextInt(3), this.f.f + 1, this.g, var4);
                    } else if (var5 == 2) {
                        auc.a(var1, var2, var3, this.f.a - 1, this.f.b - 1 + var3.nextInt(3), this.f.f - 3, de.e, var4);
                    } else {
                        auc.a(var1, var2, var3, this.f.d + 1, this.f.b - 1 + var3.nextInt(3), this.f.f - 3, de.f, var4);
                    }
                    break;
                case e:
                    if (var5 <= 1) {
                        auc.a(var1, var2, var3, this.f.a - 1, this.f.b - 1 + var3.nextInt(3), this.f.c, this.g, var4);
                    } else if (var5 == 2) {
                        auc.a(var1, var2, var3, this.f.a, this.f.b - 1 + var3.nextInt(3), this.f.c - 1, de.c, var4);
                    } else {
                        auc.a(var1, var2, var3, this.f.a, this.f.b - 1 + var3.nextInt(3), this.f.f + 1, de.d, var4);
                    }
                    break;
                case f:
                    if (var5 <= 1) {
                        auc.a(var1, var2, var3, this.f.d + 1, this.f.b - 1 + var3.nextInt(3), this.f.c, this.g, var4);
                    } else if (var5 == 2) {
                        auc.a(var1, var2, var3, this.f.d - 3, this.f.b - 1 + var3.nextInt(3), this.f.c - 1, de.c, var4);
                    } else {
                        auc.a(var1, var2, var3, this.f.d - 3, this.f.b - 1 + var3.nextInt(3), this.f.f + 1, de.d, var4);
                    }
            }
        }

        if (var4 < 8) {
            if (this.g != de.c && this.g != de.d) {
                for (int var8 = this.f.a + 3; var8 + 3 <= this.f.d; var8 += 5) {
                    int var9 = var3.nextInt(5);
                    if (var9 == 0) {
                        auc.a(var1, var2, var3, var8, this.f.b, this.f.c - 1, de.c, var4 + 1);
                    } else if (var9 == 1) {
                        auc.a(var1, var2, var3, var8, this.f.b, this.f.f + 1, de.d, var4 + 1);
                    }
                }
            } else {
                for (int var6 = this.f.c + 3; var6 + 3 <= this.f.f; var6 += 5) {
                    int var7 = var3.nextInt(5);
                    if (var7 == 0) {
                        auc.a(var1, var2, var3, this.f.a - 1, this.f.b, var6, de.e, var4 + 1);
                    } else if (var7 == 1) {
                        auc.a(var1, var2, var3, this.f.d + 1, this.f.b, var6, de.f, var4 + 1);
                    }
                }
            }
        }
    }

    @Override
    protected boolean a(ahn var1, atz var2, Random var3, int var4, int var5, int var6, qo[] var7, int var8) {
        cw var9 = new cw(this.a(var4, var6), this.a(var5), this.b(var4, var6));
        if (var2.b(var9) && var1.c(var9).o() == ayc.a) {
            int var10 = var3.nextBoolean() ? 1 : 0;
            var1.d(var9, ajz.aq, this.a(ajz.aq, var10), 2);
            xn var11 = new xn(var1, var9.n() + 0.5F, var9.o() + 0.5F, var9.p() + 0.5F);
            qo.a(var3, var7, var11, var8);
            var1.d(var11);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        boolean var4 = false;
        byte var5 = 2;
        boolean var6 = false;
        byte var7 = 2;
        int var8 = this.d * 5 - 1;
        this.a(var1, var3, 0, 0, 0, 2, 1, var8, ajz.a, ajz.a, false);
        this.a(var1, var3, var2, 0.8F, 0, 2, 0, 2, 2, var8, ajz.a, ajz.a, false);
        if (this.b) {
            this.a(var1, var3, var2, 0.6F, 0, 0, 0, 2, 1, var8, ajz.G, ajz.a, false);
        }

        for (int var9 = 0; var9 < this.d; var9++) {
            int var10 = 2 + var9 * 5;
            this.a(var1, var3, 0, 0, var10, 0, 1, var10, ajz.aJ, ajz.a, false);
            this.a(var1, var3, 2, 0, var10, 2, 1, var10, ajz.aJ, ajz.a, false);
            if (var2.nextInt(4) == 0) {
                this.a(var1, var3, 0, 2, var10, 0, 2, var10, ajz.f, ajz.a, false);
                this.a(var1, var3, 2, 2, var10, 2, 2, var10, ajz.f, ajz.a, false);
            } else {
                this.a(var1, var3, 0, 2, var10, 2, 2, var10, ajz.f, ajz.a, false);
            }

            this.a(var1, var3, var2, 0.1F, 0, 2, var10 - 1, ajz.G, 0);
            this.a(var1, var3, var2, 0.1F, 2, 2, var10 - 1, ajz.G, 0);
            this.a(var1, var3, var2, 0.1F, 0, 2, var10 + 1, ajz.G, 0);
            this.a(var1, var3, var2, 0.1F, 2, 2, var10 + 1, ajz.G, 0);
            this.a(var1, var3, var2, 0.05F, 0, 2, var10 - 2, ajz.G, 0);
            this.a(var1, var3, var2, 0.05F, 2, 2, var10 - 2, ajz.G, 0);
            this.a(var1, var3, var2, 0.05F, 0, 2, var10 + 2, ajz.G, 0);
            this.a(var1, var3, var2, 0.05F, 2, 2, var10 + 2, ajz.G, 0);
            this.a(var1, var3, var2, 0.05F, 1, 2, var10 - 1, ajz.aa, 0);
            this.a(var1, var3, var2, 0.05F, 1, 2, var10 + 1, ajz.aa, 0);
            if (var2.nextInt(100) == 0) {
                this.a(var1, var3, var2, 2, 0, var10 - 1, qo.a(auc.b(), adp.bR.b(var2)), 3 + var2.nextInt(4));
            }

            if (var2.nextInt(100) == 0) {
                this.a(var1, var3, var2, 0, 0, var10 + 1, qo.a(auc.b(), adp.bR.b(var2)), 3 + var2.nextInt(4));
            }

            if (this.b && !this.c) {
                int var11 = this.a(0);
                int var12 = var10 - 1 + var2.nextInt(3);
                int var13 = this.a(1, var12);
                var12 = this.b(1, var12);
                cw var14 = new cw(var13, var11, var12);
                if (var3.b(var14)) {
                    this.c = true;
                    var1.d(var14, ajz.ac, 0, 2);
                    aqj var15 = (aqj)var1.r(var14);
                    if (var15 != null) {
                        var15.a().a("CaveSpider");
                    }
                }
            }
        }

        for (int var16 = 0; var16 <= 2; var16++) {
            for (int var18 = 0; var18 <= var8; var18++) {
                byte var20 = -1;
                aju var22 = this.a(var1, var16, var20, var18, var3);
                if (var22.o() == ayc.a) {
                    byte var23 = -1;
                    this.a(var1, ajz.f, 0, var16, var23, var18, var3);
                }
            }
        }

        if (this.a) {
            for (int var17 = 0; var17 <= var8; var17++) {
                aju var19 = this.a(var1, 1, -1, var17, var3);
                if (var19.o() != ayc.a && var19.j()) {
                    this.a(var1, var3, var2, 0.7F, 1, 0, var17, ajz.aq, this.a(ajz.aq, 0));
                }
            }
        }

        return true;
    }
}

