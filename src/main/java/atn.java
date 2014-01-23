import java.util.Random;

public class atn extends asf {
    public atn(boolean var1) {
        super(var1);
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(3) + var2.nextInt(3) + 5;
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

            aju var20 = var1.c(var3.b());
            if ((var20 == ajz.c || var20 == ajz.d) && var3.o() < 256 - var4 - 1) {
                this.a(var1, var3.b(), ajz.d);
                de var21 = de.b(var2.nextInt(4));
                int var22 = var4 - var2.nextInt(4) - 1;
                int var23 = 3 - var2.nextInt(3);
                int var10 = var3.n();
                int var11 = var3.p();
                int var12 = 0;

                for (int var13 = 0; var13 < var4; var13++) {
                    int var14 = var3.o() + var13;
                    if (var13 >= var22 && var23 > 0) {
                        var10 += var21.f();
                        var11 += var21.h();
                        var23--;
                    }

                    cw var15 = new cw(var10, var14, var11);
                    ayc var16 = var1.c(var15).o();
                    if (var16 == ayc.a || var16 == ayc.j) {
                        this.a(var1, var15, ajz.s, 0);
                        var12 = var14;
                    }
                }

                cw var27 = new cw(var10, var12, var11);

                for (int var30 = -3; var30 <= 3; var30++) {
                    for (int var33 = -3; var33 <= 3; var33++) {
                        if (Math.abs(var30) != 3 || Math.abs(var33) != 3) {
                            this.a(var1, var27.a(var30, 0, var33));
                        }
                    }
                }

                var27 = var27.a();

                for (int var31 = -1; var31 <= 1; var31++) {
                    for (int var34 = -1; var34 <= 1; var34++) {
                        this.a(var1, var27.a(var31, 0, var34));
                    }
                }

                this.a(var1, var27.g(2));
                this.a(var1, var27.f(2));
                this.a(var1, var27.e(2));
                this.a(var1, var27.d(2));
                var10 = var3.n();
                var11 = var3.p();
                de var29 = de.b(var2.nextInt(4));
                if (var29 != var21) {
                    int var32 = var22 - var2.nextInt(2) - 1;
                    int var35 = 1 + var2.nextInt(3);
                    var12 = 0;

                    for (int var36 = var32; var36 < var4 && var35 > 0; var35--) {
                        if (var36 >= 1) {
                            int var17 = var3.o() + var36;
                            var10 += var29.f();
                            var11 += var29.h();
                            cw var18 = new cw(var10, var17, var11);
                            ayc var19 = var1.c(var18).o();
                            if (var19 == ayc.a || var19 == ayc.j) {
                                this.a(var1, var18, ajz.s, 0);
                                var12 = var17;
                            }
                        }

                        var36++;
                    }

                    if (var12 > 0) {
                        cw var37 = new cw(var10, var12, var11);

                        for (int var39 = -2; var39 <= 2; var39++) {
                            for (int var41 = -2; var41 <= 2; var41++) {
                                if (Math.abs(var39) != 2 || Math.abs(var41) != 2) {
                                    this.a(var1, var37.a(var39, 0, var41));
                                }
                            }
                        }

                        var37 = var37.a();

                        for (int var40 = -1; var40 <= 1; var40++) {
                            for (int var42 = -1; var42 <= 1; var42++) {
                                this.a(var1, var37.a(var40, 0, var42));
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

    private void a(ahn var1, cw var2) {
        ayc var3 = var1.c(var2).o();
        if (var3 == ayc.a || var3 == ayc.j) {
            this.a(var1, var2, ajz.u, 0);
        }
    }
}

