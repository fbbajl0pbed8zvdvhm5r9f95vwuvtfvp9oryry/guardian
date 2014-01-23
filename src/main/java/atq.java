import java.util.Random;

public class atq extends asf {
    public atq(boolean var1) {
        super(var1);
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = var2.nextInt(4) + 6;
        int var5 = 1 + var2.nextInt(2);
        int var6 = var4 - var5;
        int var7 = 2 + var2.nextInt(2);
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
                            aju var13 = var1.c(new cw(var11, var9, var12));
                            if (var13.o() != ayc.a && var13.o() != ayc.j) {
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

            aju var20 = var1.c(var3.b());
            if ((var20 == ajz.c || var20 == ajz.d || var20 == ajz.ak) && var3.o() < 256 - var4 - 1) {
                this.a(var1, var3.b(), ajz.d);
                int var22 = var2.nextInt(2);
                int var23 = 1;
                byte var24 = 0;

                for (int var25 = 0; var25 <= var6; var25++) {
                    int var14 = var3.o() + var4 - var25;

                    for (int var15 = var3.n() - var22; var15 <= var3.n() + var22; var15++) {
                        int var16 = var15 - var3.n();

                        for (int var17 = var3.p() - var22; var17 <= var3.p() + var22; var17++) {
                            int var18 = var17 - var3.p();
                            if (Math.abs(var16) != var22 || Math.abs(var18) != var22 || var22 <= 0) {
                                cw var19 = new cw(var15, var14, var17);
                                if (!var1.c(var19).j()) {
                                    this.a(var1, var19, ajz.t, 1);
                                }
                            }
                        }
                    }

                    if (var22 >= var23) {
                        var22 = var24;
                        var24 = 1;
                        if (++var23 > var7) {
                            var23 = var7;
                        }
                    } else {
                        var22++;
                    }
                }

                int var26 = var2.nextInt(3);

                for (int var27 = 0; var27 < var4 - var26; var27++) {
                    aju var28 = var1.c(var3.b(var27));
                    if (var28.o() == ayc.a || var28.o() == ayc.j) {
                        this.a(var1, var3.b(var27), ajz.r, 1);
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

