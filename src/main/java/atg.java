import java.util.Random;

public class atg extends asr {
    private static final qo[] a = new qo[]{
        new qo(adp.av, 0, 1, 1, 10),
        new qo(adp.j, 0, 1, 4, 10),
        new qo(adp.P, 0, 1, 1, 10),
        new qo(adp.O, 0, 1, 4, 10),
        new qo(adp.H, 0, 1, 4, 10),
        new qo(adp.F, 0, 1, 4, 10),
        new qo(adp.ar, 0, 1, 1, 10),
        new qo(adp.ao, 0, 1, 1, 1),
        new qo(adp.ax, 0, 1, 4, 10),
        new qo(adp.cd, 0, 1, 1, 10),
        new qo(adp.ce, 0, 1, 1, 10),
        new qo(adp.cb, 0, 1, 1, 10),
        new qo(adp.bY, 0, 1, 1, 2),
        new qo(adp.bX, 0, 1, 1, 5),
        new qo(adp.bZ, 0, 1, 1, 1)
    };

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        byte var4 = 3;
        int var5 = var2.nextInt(2) + 2;
        int var6 = var2.nextInt(2) + 2;
        int var7 = 0;

        for (int var8 = var3.n() - var5 - 1; var8 <= var3.n() + var5 + 1; var8++) {
            for (int var9 = var3.o() - 1; var9 <= var3.o() + var4 + 1; var9++) {
                for (int var10 = var3.p() - var6 - 1; var10 <= var3.p() + var6 + 1; var10++) {
                    cw var11 = new cw(var8, var9, var10);
                    ayc var12 = var1.c(var11).o();
                    if (var9 == var3.o() - 1 && !var12.a()) {
                        return false;
                    }

                    if (var9 == var3.o() + var4 + 1 && !var12.a()) {
                        return false;
                    }

                    if ((var8 == var3.n() - var5 - 1 || var8 == var3.n() + var5 + 1 || var10 == var3.p() - var6 - 1 || var10 == var3.p() + var6 + 1)
                        && var9 == var3.o()
                        && var1.d(var11)
                        && var1.d(var11.b())) {
                        var7++;
                    }
                }
            }
        }

        if (var7 >= 1 && var7 <= 5) {
            for (int var17 = var3.n() - var5 - 1; var17 <= var3.n() + var5 + 1; var17++) {
                for (int var20 = var3.o() + var4; var20 >= var3.o() - 1; var20--) {
                    for (int var22 = var3.p() - var6 - 1; var22 <= var3.p() + var6 + 1; var22++) {
                        cw var24 = new cw(var17, var20, var22);
                        if (var17 != var3.n() - var5 - 1
                            && var20 != var3.o() - 1
                            && var22 != var3.p() - var6 - 1
                            && var17 != var3.n() + var5 + 1
                            && var20 != var3.o() + var4 + 1
                            && var22 != var3.p() + var6 + 1) {
                            var1.h(var24);
                        } else if (var20 >= 0 && !var1.c(var24.b()).o().a()) {
                            var1.h(var24);
                        } else if (var1.c(var24).o().a()) {
                            if (var20 == var3.o() - 1 && var2.nextInt(4) != 0) {
                                var1.d(var24, ajz.Y, 0, 2);
                            } else {
                                var1.d(var24, ajz.e, 0, 2);
                            }
                        }
                    }
                }
            }

            for (int var18 = 0; var18 < 2; var18++) {
                for (int var21 = 0; var21 < 3; var21++) {
                    int var23 = var3.n() + var2.nextInt(var5 * 2 + 1) - var5;
                    int var25 = var3.o();
                    int var26 = var3.p() + var2.nextInt(var6 * 2 + 1) - var6;
                    cw var13 = new cw(var23, var25, var26);
                    if (var1.d(var13)) {
                        int var14 = 0;
                        if (var1.c(var13.e()).o().a()) {
                            var14++;
                        }

                        if (var1.c(var13.f()).o().a()) {
                            var14++;
                        }

                        if (var1.c(var13.c()).o().a()) {
                            var14++;
                        }

                        if (var1.c(var13.d()).o().a()) {
                            var14++;
                        }

                        if (var14 == 1) {
                            var1.d(var13, ajz.ae, 0, 2);
                            qo[] var15 = qo.a(a, adp.bR.b(var2));
                            apu var16 = (apu)var1.r(var13);
                            if (var16 != null) {
                                qo.a(var2, var15, var16, 8);
                            }
                            break;
                        }
                    }
                }
            }

            var1.d(var3, ajz.ac, 0, 2);
            aqj var19 = (aqj)var1.r(var3);
            if (var19 != null) {
                var19.a().a(this.a(var2));
            } else {
                System.err.println("Failed to fetch mob spawner entity at (" + var3.n() + ", " + var3.o() + ", " + var3.p() + ")");
            }

            return true;
        } else {
            return false;
        }
    }

    private String a(Random var1) {
        int var2 = var1.nextInt(4);
        if (var2 == 0) {
            return "Skeleton";
        } else if (var2 == 1) {
            return "Zombie";
        } else if (var2 == 2) {
            return "Zombie";
        } else {
            return var2 == 3 ? "Spider" : "";
        }
    }
}

