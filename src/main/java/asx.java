import java.util.Random;

public class asx extends asr {
    private int a = -1;

    public asx(int var1) {
        super(true);
        this.a = var1;
    }

    public asx() {
        super(false);
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(2);
        if (this.a >= 0) {
            var4 = this.a;
        }

        int var5 = var2.nextInt(3) + 4;
        boolean var6 = true;
        if (var3.o() >= 1 && var3.o() + var5 + 1 < 256) {
            for (int var7 = var3.o(); var7 <= var3.o() + 1 + var5; var7++) {
                byte var8 = 3;
                if (var7 <= var3.o() + 3) {
                    var8 = 0;
                }

                for (int var9 = var3.n() - var8; var9 <= var3.n() + var8 && var6; var9++) {
                    for (int var10 = var3.p() - var8; var10 <= var3.p() + var8 && var6; var10++) {
                        if (var7 >= 0 && var7 < 256) {
                            aju var11 = var1.c(new cw(var9, var7, var10));
                            if (var11.o() != ayc.a && var11.o() != ayc.j) {
                                var6 = false;
                            }
                        } else {
                            var6 = false;
                        }
                    }
                }
            }

            if (!var6) {
                return false;
            }

            aju var15 = var1.c(var3.b());
            if (var15 != ajz.d && var15 != ajz.c && var15 != ajz.bh) {
                return false;
            }

            int var16 = var3.o() + var5;
            if (var4 == 1) {
                var16 = var3.o() + var5 - 3;
            }

            for (int var17 = var16; var17 <= var3.o() + var5; var17++) {
                int var19 = 1;
                if (var17 < var3.o() + var5) {
                    var19++;
                }

                if (var4 == 0) {
                    var19 = 3;
                }

                for (int var21 = var3.n() - var19; var21 <= var3.n() + var19; var21++) {
                    for (int var12 = var3.p() - var19; var12 <= var3.p() + var19; var12++) {
                        int var13 = 5;
                        if (var21 == var3.n() - var19) {
                            var13--;
                        }

                        if (var21 == var3.n() + var19) {
                            var13++;
                        }

                        if (var12 == var3.p() - var19) {
                            var13 -= 3;
                        }

                        if (var12 == var3.p() + var19) {
                            var13 += 3;
                        }

                        if (var4 == 0 || var17 < var3.o() + var5) {
                            if ((var21 == var3.n() - var19 || var21 == var3.n() + var19) && (var12 == var3.p() - var19 || var12 == var3.p() + var19)) {
                                continue;
                            }

                            if (var21 == var3.n() - (var19 - 1) && var12 == var3.p() - var19) {
                                var13 = 1;
                            }

                            if (var21 == var3.n() - var19 && var12 == var3.p() - (var19 - 1)) {
                                var13 = 1;
                            }

                            if (var21 == var3.n() + (var19 - 1) && var12 == var3.p() - var19) {
                                var13 = 3;
                            }

                            if (var21 == var3.n() + var19 && var12 == var3.p() - (var19 - 1)) {
                                var13 = 3;
                            }

                            if (var21 == var3.n() - (var19 - 1) && var12 == var3.p() + var19) {
                                var13 = 7;
                            }

                            if (var21 == var3.n() - var19 && var12 == var3.p() + (var19 - 1)) {
                                var13 = 7;
                            }

                            if (var21 == var3.n() + (var19 - 1) && var12 == var3.p() + var19) {
                                var13 = 9;
                            }

                            if (var21 == var3.n() + var19 && var12 == var3.p() + (var19 - 1)) {
                                var13 = 9;
                            }
                        }

                        if (var13 == 5 && var17 < var3.o() + var5) {
                            var13 = 0;
                        }

                        if (var13 != 0 || var3.o() >= var3.o() + var5 - 1) {
                            cw var14 = new cw(var21, var17, var12);
                            if (!var1.c(var14).j()) {
                                this.a(var1, var14, aju.e(aju.b(ajz.aW) + var4), var13);
                            }
                        }
                    }
                }
            }

            for (int var18 = 0; var18 < var5; var18++) {
                aju var20 = var1.c(var3.b(var18));
                if (!var20.j()) {
                    this.a(var1, var3.b(var18), aju.e(aju.b(ajz.aW) + var4), 10);
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

