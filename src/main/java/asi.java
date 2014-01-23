import java.util.Random;

public class asi extends asf {
    private boolean a;

    public asi(boolean var1, boolean var2) {
        super(var1);
        this.a = var2;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(3) + 5;
        if (this.a) {
            var4 += var2.nextInt(7);
        }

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

            aju var16 = var1.c(var3.b());
            if ((var16 == ajz.c || var16 == ajz.d || var16 == ajz.ak) && var3.o() < 256 - var4 - 1) {
                this.a(var1, var3.b(), ajz.d);

                for (int var17 = var3.o() - 3 + var4; var17 <= var3.o() + var4; var17++) {
                    int var19 = var17 - (var3.o() + var4);
                    int var21 = 1 - var19 / 2;

                    for (int var10 = var3.n() - var21; var10 <= var3.n() + var21; var10++) {
                        int var11 = var10 - var3.n();

                        for (int var12 = var3.p() - var21; var12 <= var3.p() + var21; var12++) {
                            int var13 = var12 - var3.p();
                            if (Math.abs(var11) != var21 || Math.abs(var13) != var21 || var2.nextInt(2) != 0 && var19 != 0) {
                                cw var14 = new cw(var10, var17, var12);
                                aju var15 = var1.c(var14);
                                if (var15.o() == ayc.a || var15.o() == ayc.j) {
                                    this.a(var1, var14, ajz.t, 2);
                                }
                            }
                        }
                    }
                }

                for (int var18 = 0; var18 < var4; var18++) {
                    aju var20 = var1.c(var3.b(var18));
                    if (var20.o() == ayc.a || var20.o() == ayc.j) {
                        this.a(var1, var3.b(var18), ajz.r, 2);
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

