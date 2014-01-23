import java.util.Random;

public class atr extends asf {
    public atr() {
        super(false);
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(4) + 5;

        while (var1.c(var3.b()).o() == ayc.h) {
            var3 = var3.b();
        }

        boolean var5 = true;
        if (var3.o() >= 1 && var3.o() + var4 + 1 <= 256) {
            for (int var6 = var3.o(); var6 <= var3.o() + 1 + var4; var6++) {
                byte var7 = 1;
                if (var6 == var3.o()) {
                    var7 = 0;
                }

                if (var6 >= var3.o() + 1 + var4 - 2) {
                    var7 = 3;
                }

                for (int var8 = var3.n() - var7; var8 <= var3.n() + var7 && var5; var8++) {
                    for (int var9 = var3.p() - var7; var9 <= var3.p() + var7 && var5; var9++) {
                        if (var6 >= 0 && var6 < 256) {
                            aju var10 = var1.c(new cw(var8, var6, var9));
                            if (var10.o() != ayc.a && var10.o() != ayc.j) {
                                if (var10 != ajz.j && var10 != ajz.i) {
                                    var5 = false;
                                } else if (var6 > var3.o()) {
                                    var5 = false;
                                }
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

            aju var17 = var1.c(var3.b());
            if ((var17 == ajz.c || var17 == ajz.d) && var3.o() < 256 - var4 - 1) {
                this.a(var1, var3.b(), ajz.d);

                for (int var18 = var3.o() - 3 + var4; var18 <= var3.o() + var4; var18++) {
                    int var21 = var18 - (var3.o() + var4);
                    int var24 = 2 - var21 / 2;

                    for (int var26 = var3.n() - var24; var26 <= var3.n() + var24; var26++) {
                        int var11 = var26 - var3.n();

                        for (int var12 = var3.p() - var24; var12 <= var3.p() + var24; var12++) {
                            int var13 = var12 - var3.p();
                            if (Math.abs(var11) != var24 || Math.abs(var13) != var24 || var2.nextInt(2) != 0 && var21 != 0) {
                                cw var14 = new cw(var26, var18, var12);
                                if (!var1.c(var14).j()) {
                                    this.a(var1, var14, ajz.t);
                                }
                            }
                        }
                    }
                }

                for (int var19 = 0; var19 < var4; var19++) {
                    aju var22 = var1.c(var3.b(var19));
                    if (var22.o() == ayc.a || var22.o() == ayc.j || var22 == ajz.i || var22 == ajz.j) {
                        this.a(var1, var3.b(var19), ajz.r);
                    }
                }

                for (int var20 = var3.o() - 3 + var4; var20 <= var3.o() + var4; var20++) {
                    int var23 = var20 - (var3.o() + var4);
                    int var25 = 2 - var23 / 2;

                    for (int var27 = var3.n() - var25; var27 <= var3.n() + var25; var27++) {
                        for (int var28 = var3.p() - var25; var28 <= var3.p() + var25; var28++) {
                            cw var29 = new cw(var27, var20, var28);
                            if (var1.c(var29).o() == ayc.j) {
                                cw var30 = var29.e();
                                cw var31 = var29.f();
                                cw var15 = var29.c();
                                cw var16 = var29.d();
                                if (var2.nextInt(4) == 0 && var1.c(var30).o() == ayc.a) {
                                    this.a(var1, var30, ape.M);
                                }

                                if (var2.nextInt(4) == 0 && var1.c(var31).o() == ayc.a) {
                                    this.a(var1, var31, ape.N);
                                }

                                if (var2.nextInt(4) == 0 && var1.c(var15).o() == ayc.a) {
                                    this.a(var1, var15, ape.a);
                                }

                                if (var2.nextInt(4) == 0 && var1.c(var16).o() == ayc.a) {
                                    this.a(var1, var16, ape.b);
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

