import java.util.Random;

public class atl extends asf {
    public atl(boolean var1) {
        super(var1);
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(3) + var2.nextInt(2) + 6;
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

            aju var18 = var1.c(var3.b());
            if ((var18 == ajz.c || var18 == ajz.d) && var3.o() < 256 - var4 - 1) {
                this.a(var1, var3.b(), ajz.d);
                this.a(var1, var3.a(1, -1, 0), ajz.d);
                this.a(var1, var3.a(1, -1, 1), ajz.d);
                this.a(var1, var3.a(0, -1, 1), ajz.d);
                de var19 = de.b(var2.nextInt(4));
                int var20 = var4 - var2.nextInt(4);
                int var21 = 2 - var2.nextInt(3);
                int var10 = var3.n();
                int var11 = var3.p();
                int var12 = 0;

                for (int var13 = 0; var13 < var4; var13++) {
                    int var14 = var3.o() + var13;
                    if (var13 >= var20 && var21 > 0) {
                        var10 += var19.f();
                        var11 += var19.h();
                        var21--;
                    }

                    cw var15 = new cw(var10, var14, var11);
                    ayc var16 = var1.c(var15).o();
                    if (var16 == ayc.a || var16 == ayc.j) {
                        this.a(var1, var15, ajz.s, 1);
                        this.a(var1, var15.f(), ajz.s, 1);
                        this.a(var1, var15.d(), ajz.s, 1);
                        this.a(var1, var15.f().d(), ajz.s, 1);
                        var12 = var14;
                    }
                }

                for (int var22 = -2; var22 <= 0; var22++) {
                    for (int var25 = -2; var25 <= 0; var25++) {
                        byte var28 = -1;
                        this.a(var1, var10 + var22, var12 + var28, var11 + var25);
                        this.a(var1, 1 + var10 - var22, var12 + var28, var11 + var25);
                        this.a(var1, var10 + var22, var12 + var28, 1 + var11 - var25);
                        this.a(var1, 1 + var10 - var22, var12 + var28, 1 + var11 - var25);
                        if ((var22 > -2 || var25 > -1) && (var22 != -1 || var25 != -2)) {
                            var28 = 1;
                            this.a(var1, var10 + var22, var12 + var28, var11 + var25);
                            this.a(var1, 1 + var10 - var22, var12 + var28, var11 + var25);
                            this.a(var1, var10 + var22, var12 + var28, 1 + var11 - var25);
                            this.a(var1, 1 + var10 - var22, var12 + var28, 1 + var11 - var25);
                        }
                    }
                }

                if (var2.nextBoolean()) {
                    this.a(var1, var10, var12 + 2, var11);
                    this.a(var1, var10 + 1, var12 + 2, var11);
                    this.a(var1, var10 + 1, var12 + 2, var11 + 1);
                    this.a(var1, var10, var12 + 2, var11 + 1);
                }

                for (int var23 = -3; var23 <= 4; var23++) {
                    for (int var26 = -3; var26 <= 4; var26++) {
                        if ((var23 != -3 || var26 != -3)
                            && (var23 != -3 || var26 != 4)
                            && (var23 != 4 || var26 != -3)
                            && (var23 != 4 || var26 != 4)
                            && (Math.abs(var23) < 3 || Math.abs(var26) < 3)) {
                            this.a(var1, var10 + var23, var12, var11 + var26);
                        }
                    }
                }

                for (int var24 = -1; var24 <= 2; var24++) {
                    for (int var27 = -1; var27 <= 2; var27++) {
                        if ((var24 < 0 || var24 > 1 || var27 < 0 || var27 > 1) && var2.nextInt(3) <= 0) {
                            int var30 = var2.nextInt(3) + 2;

                            for (int var31 = 0; var31 < var30; var31++) {
                                this.a(var1, new cw(var3.n() + var24, var12 - var31 - 1, var3.p() + var27), ajz.s, 1);
                            }

                            for (int var32 = -1; var32 <= 1; var32++) {
                                for (int var17 = -1; var17 <= 1; var17++) {
                                    this.a(var1, var10 + var24 + var32, var12 - 0, var11 + var27 + var17);
                                }
                            }

                            for (int var33 = -2; var33 <= 2; var33++) {
                                for (int var34 = -2; var34 <= 2; var34++) {
                                    if (Math.abs(var33) != 2 || Math.abs(var34) != 2) {
                                        this.a(var1, var10 + var24 + var33, var12 - 1, var11 + var27 + var34);
                                    }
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

    private void a(ahn var1, int var2, int var3, int var4) {
        aju var5 = var1.c(new cw(var2, var3, var4));
        if (var5.o() == ayc.a) {
            this.a(var1, new cw(var2, var3, var4), ajz.u, 1);
        }
    }
}

