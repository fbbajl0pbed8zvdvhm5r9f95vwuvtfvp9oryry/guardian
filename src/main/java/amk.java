import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class amk extends apa {
    int[] a;
    @Environment(EnvType.CLIENT)
    protected int b;
    protected qu[][] M = new qu[2][];

    public amk() {
        super(ayc.j, false);
        this.a(true);
        this.a(ace.c);
        this.c(0.2F);
        this.g(1);
        this.a(h);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int D() {
        double var1 = 0.5;
        double var3 = 1.0;
        return ahj.a(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int h(int var1) {
        return ahj.c();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
                cw var8 = var2.a(var7, 0, var6);
                int var9 = var1.a(var8).c(var8);
                var3 += (var9 & 0xFF0000) >> 16;
                var4 += (var9 & 0xFF00) >> 8;
                var5 += var9 & 0xFF;
            }
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        byte var5 = 1;
        int var6 = var5 + 1;
        int var7 = var2.n();
        int var8 = var2.o();
        int var9 = var2.p();
        if (var1.a(new cw(var7 - var6, var8 - var6, var9 - var6), new cw(var7 + var6, var8 + var6, var9 + var6))) {
            for (int var10 = -var5; var10 <= var5; var10++) {
                for (int var11 = -var5; var11 <= var5; var11++) {
                    for (int var12 = -var5; var12 <= var5; var12++) {
                        cw var13 = var2.a(var10, var11, var12);
                        if (var1.c(var13).o() == ayc.j) {
                            int var14 = var1.g(var13);
                            var1.a(var13, var14 | 8, 4);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            int var4 = var1.g(var2);
            if ((var4 & 8) != 0 && (var4 & 4) == 0) {
                byte var5 = 4;
                int var6 = var5 + 1;
                int var7 = var2.n();
                int var8 = var2.o();
                int var9 = var2.p();
                byte var10 = 32;
                int var11 = var10 * var10;
                int var12 = var10 / 2;
                if (this.a == null) {
                    this.a = new int[var10 * var10 * var10];
                }

                if (var1.a(new cw(var7 - var6, var8 - var6, var9 - var6), new cw(var7 + var6, var8 + var6, var9 + var6))) {
                    for (int var13 = -var5; var13 <= var5; var13++) {
                        for (int var14 = -var5; var14 <= var5; var14++) {
                            for (int var15 = -var5; var15 <= var5; var15++) {
                                aju var16 = var1.c(new cw(var7 + var13, var8 + var14, var9 + var15));
                                if (var16 != ajz.r && var16 != ajz.s) {
                                    if (var16.o() == ayc.j) {
                                        this.a[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = -2;
                                    } else {
                                        this.a[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = -1;
                                    }
                                } else {
                                    this.a[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = 0;
                                }
                            }
                        }
                    }

                    for (int var17 = 1; var17 <= 4; var17++) {
                        for (int var19 = -var5; var19 <= var5; var19++) {
                            for (int var20 = -var5; var20 <= var5; var20++) {
                                for (int var21 = -var5; var21 <= var5; var21++) {
                                    if (this.a[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12] == var17 - 1) {
                                        if (this.a[(var19 + var12 - 1) * var11 + (var20 + var12) * var10 + var21 + var12] == -2) {
                                            this.a[(var19 + var12 - 1) * var11 + (var20 + var12) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.a[(var19 + var12 + 1) * var11 + (var20 + var12) * var10 + var21 + var12] == -2) {
                                            this.a[(var19 + var12 + 1) * var11 + (var20 + var12) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.a[(var19 + var12) * var11 + (var20 + var12 - 1) * var10 + var21 + var12] == -2) {
                                            this.a[(var19 + var12) * var11 + (var20 + var12 - 1) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.a[(var19 + var12) * var11 + (var20 + var12 + 1) * var10 + var21 + var12] == -2) {
                                            this.a[(var19 + var12) * var11 + (var20 + var12 + 1) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.a[(var19 + var12) * var11 + (var20 + var12) * var10 + (var21 + var12 - 1)] == -2) {
                                            this.a[(var19 + var12) * var11 + (var20 + var12) * var10 + (var21 + var12 - 1)] = var17;
                                        }

                                        if (this.a[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12 + 1] == -2) {
                                            this.a[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12 + 1] = var17;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                int var18 = this.a[var12 * var11 + var12 * var10 + var12];
                if (var18 >= 0) {
                    var1.a(var2, var4 & -9, 4);
                } else {
                    this.l(var1, var2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (var1.B(var2.a()) && !ahn.a(var1, var2.b()) && var3.nextInt(15) == 1) {
            double var4 = var2.n() + var3.nextFloat();
            double var6 = var2.o() - 0.05;
            double var8 = var2.p() + var3.nextFloat();
            var1.a("dripWater", var4, var6, var8, 0.0, 0.0, 0.0);
        }
    }

    private void l(ahn var1, cw var2) {
        this.b(var1, var2, var1.g(var2), 0);
        var1.h(var2);
    }

    @Override
    public int a(Random var1) {
        return var1.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(ajz.g);
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        if (!var1.C) {
            int var6 = this.b(var3);
            if (var5 > 0) {
                var6 -= 2 << var5;
                if (var6 < 10) {
                    var6 = 10;
                }
            }

            if (var1.r.nextInt(var6) == 0) {
                adm var7 = this.a(var3, var1.r, var5);
                this.a(var1, var2, new ado(var7, 1, this.a(var3)));
            }

            var6 = 200;
            if (var5 > 0) {
                var6 -= 10 << var5;
                if (var6 < 40) {
                    var6 = 40;
                }
            }

            this.c(var1, var2, var3, var6);
        }
    }

    protected void c(ahn var1, cw var2, int var3, int var4) {
    }

    protected int b(int var1) {
        return 20;
    }

    @Override
    public void a(ahn var1, zh var2, cw var3, int var4) {
        if (!var1.C && var2.bG() != null && var2.bG().b() == adp.aZ) {
            var2.a(pg.C[aju.b(this)], 1);
            this.a(var1, var3, new ado(adm.a(this), 1, var4 & 3));
        } else {
            super.a(var1, var2, var3, var4);
        }
    }

    @Override
    public int a(int var1) {
        return var1 & 3;
    }

    @Override
    public boolean c() {
        return !this.P;
    }

    @Override
    protected ado i(int var1) {
        return new ado(adm.a(this), 1, var1 & 3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public abstract qu a(de enum_, int i);

    @Environment(EnvType.CLIENT)
    public void b(boolean var1) {
        this.P = var1;
        this.b = var1 ? 0 : 1;
    }

    public abstract String[] h();

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.b;
    }
}

