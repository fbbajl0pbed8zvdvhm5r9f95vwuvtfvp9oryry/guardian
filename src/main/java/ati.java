import java.util.Random;

public class ati extends asf {
    public ati() {
        super(false);
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(5) + 7;
        int var5 = var4 - var2.nextInt(2) - 3;
        int var6 = var4 - var5;
        int var7 = 1 + var2.nextInt(var6 + 1);
        boolean var8 = true;
        if (var3.o() >= 1 && var3.o() + var4 + 1 <= 256) {
            for (int var9 = var3.o(); var9 <= var3.o() + 1 + var4 && var8; var9++) {
                int var10 = 1;
                if (var9 - var3.o() < var5) {
                    var10 = 0;
                } else {
                    var10 = var7;
                }

                for (int var11 = var3.n() - var10; var11 <= var3.n() + var10 && var8; var11++) {
                    for (int var12 = var3.p() - var10; var12 <= var3.p() + var10 && var8; var12++) {
                        if (var9 >= 0 && var9 < 256) {
                            if (!this.a(var1.c(new cw(var11, var9, var12)))) {
                                var8 = false;
                            }
                        } else {
                            var8 = false;
                        }
                    }
                }
            }

            if (!var8) {
                return false;
            }

            aju var17 = var1.c(var3.b());
            if ((var17 == ajz.c || var17 == ajz.d) && var3.o() < 256 - var4 - 1) {
                this.a(var1, var3.b(), ajz.d);
                int var19 = 0;

                for (int var20 = var3.o() + var4; var20 >= var3.o() + var5; var20--) {
                    for (int var22 = var3.n() - var19; var22 <= var3.n() + var19; var22++) {
                        int var13 = var22 - var3.n();

                        for (int var14 = var3.p() - var19; var14 <= var3.p() + var19; var14++) {
                            int var15 = var14 - var3.p();
                            if (Math.abs(var13) != var19 || Math.abs(var15) != var19 || var19 <= 0) {
                                cw var16 = new cw(var22, var20, var14);
                                if (!var1.c(var16).j()) {
                                    this.a(var1, var16, ajz.t, 1);
                                }
                            }
                        }
                    }

                    if (var19 >= 1 && var20 == var3.o() + var5 + 1) {
                        var19--;
                    } else if (var19 < var7) {
                        var19++;
                    }
                }

                for (int var21 = 0; var21 < var4 - 1; var21++) {
                    aju var23 = var1.c(var3.b(var21));
                    if (var23.o() == ayc.a || var23.o() == ayc.j) {
                        this.a(var1, var3.b(var21), ajz.r, 1);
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
}

