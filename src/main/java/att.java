import java.util.Random;

public class att extends asf {
    private final int a;
    private final boolean b;
    private final int c;
    private final int d;

    public att(boolean var1) {
        this(var1, 4, 0, 0, false);
    }

    public att(boolean var1, int var2, int var3, int var4, boolean var5) {
        super(var1);
        this.a = var2;
        this.c = var3;
        this.d = var4;
        this.b = var5;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(3) + this.a;
        boolean var5 = true;
        if (var3.o() >= 1 && var3.o() + var4 + 1 <= 256) {
            for (int var6 = var3.o(); var6 <= var3.o() + 1 + var4; var6++) {
                byte var7 = 1;
                if (var6 == var3.o()) {
                    var7 = 0;
                }

                if (var6 >= var3.o() + 1 + var4 - 2) {
                    var7 = 2;
                }

                for (int var8 = var3.n() - var7; var8 <= var3.n() + var7 && var5; var8++) {
                    for (int var9 = var3.p() - var7; var9 <= var3.p() + var7 && var5; var9++) {
                        if (var6 >= 0 && var6 < 256) {
                            if (!this.a(var1.c(new cw(var8, var6, var9)))) {
                                var5 = false;
                            }
                        } else {
                            var5 = false;
                        }
                    }
                }
            }

            if (!var5) {
                return false;
            }

            aju var19 = var1.c(var3.b());
            if ((var19 == ajz.c || var19 == ajz.d || var19 == ajz.ak) && var3.o() < 256 - var4 - 1) {
                this.a(var1, var3.b(), ajz.d);
                byte var20 = 3;
                byte var21 = 0;

                for (int var22 = var3.o() - var20 + var4; var22 <= var3.o() + var4; var22++) {
                    int var10 = var22 - (var3.o() + var4);
                    int var11 = var21 + 1 - var10 / 2;

                    for (int var12 = var3.n() - var11; var12 <= var3.n() + var11; var12++) {
                        int var13 = var12 - var3.n();

                        for (int var14 = var3.p() - var11; var14 <= var3.p() + var11; var14++) {
                            int var15 = var14 - var3.p();
                            if (Math.abs(var13) != var11 || Math.abs(var15) != var11 || var2.nextInt(2) != 0 && var10 != 0) {
                                cw var16 = new cw(var12, var22, var14);
                                aju var17 = var1.c(var16);
                                if (var17.o() == ayc.a || var17.o() == ayc.j) {
                                    this.a(var1, var16, ajz.t, this.d);
                                }
                            }
                        }
                    }
                }

                for (int var23 = 0; var23 < var4; var23++) {
                    aju var26 = var1.c(var3.b(var23));
                    if (var26.o() == ayc.a || var26.o() == ayc.j) {
                        this.a(var1, var3.b(var23), ajz.r, this.c);
                        if (this.b && var23 > 0) {
                            if (var2.nextInt(3) > 0 && var1.d(var3.a(-1, var23, 0))) {
                                this.a(var1, var3.a(-1, var23, 0), ajz.bd, ape.M);
                            }

                            if (var2.nextInt(3) > 0 && var1.d(var3.a(1, var23, 0))) {
                                this.a(var1, var3.a(1, var23, 0), ajz.bd, ape.N);
                            }

                            if (var2.nextInt(3) > 0 && var1.d(var3.a(0, var23, -1))) {
                                this.a(var1, var3.a(0, var23, -1), ajz.bd, ape.a);
                            }

                            if (var2.nextInt(3) > 0 && var1.d(var3.a(0, var23, 1))) {
                                this.a(var1, var3.a(0, var23, 1), ajz.bd, ape.b);
                            }
                        }
                    }
                }

                if (this.b) {
                    for (int var24 = var3.o() - 3 + var4; var24 <= var3.o() + var4; var24++) {
                        int var27 = var24 - (var3.o() + var4);
                        int var29 = 2 - var27 / 2;

                        for (int var31 = var3.n() - var29; var31 <= var3.n() + var29; var31++) {
                            for (int var33 = var3.p() - var29; var33 <= var3.p() + var29; var33++) {
                                cw var34 = new cw(var31, var24, var33);
                                if (var1.c(var34).o() == ayc.j) {
                                    cw var35 = var34.e();
                                    cw var36 = var34.f();
                                    cw var37 = var34.c();
                                    cw var18 = var34.d();
                                    if (var2.nextInt(4) == 0 && var1.c(var35).o() == ayc.a) {
                                        this.a(var1, var35, ape.M);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.c(var36).o() == ayc.a) {
                                        this.a(var1, var36, ape.N);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.c(var37).o() == ayc.a) {
                                        this.a(var1, var37, ape.a);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.c(var18).o() == ayc.a) {
                                        this.a(var1, var18, ape.b);
                                    }
                                }
                            }
                        }
                    }

                    if (var2.nextInt(5) == 0 && var4 > 5) {
                        for (int var25 = 0; var25 < 2; var25++) {
                            for (int var28 = 0; var28 < 4; var28++) {
                                if (var2.nextInt(4 - var25) == 0) {
                                    int var30 = var2.nextInt(3);
                                    de var32 = de.b(var28).c();
                                    this.a(var1, var3.a(var32.f(), var4 - 5 + var25, var32.h()), ajz.by, var30 << 2 | de.b(var28).b());
                                }
                            }
                        }
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void a(ahn var1, cw var2, int var3) {
        this.a(var1, var2, ajz.bd, var3);
        int var4 = 4;

        for (cw var5 = var2.b(); var1.c(var5).o() == ayc.a && var4 > 0; var4--) {
            this.a(var1, var5, ajz.bd, var3);
            var5 = var5.b();
        }
    }
}

