import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class als extends aju {
    private int[] a = new int[256];
    private int[] b = new int[256];
    @Environment(EnvType.CLIENT)
    private qu[] M;

    protected als() {
        super(ayc.o);
        this.a(true);
    }

    public static void h() {
        ajz.ab.a(b(ajz.f), 5, 20);
        ajz.ab.a(b(ajz.bw), 5, 20);
        ajz.ab.a(b(ajz.bx), 5, 20);
        ajz.ab.a(b(ajz.aJ), 5, 20);
        ajz.ab.a(b(ajz.ad), 5, 20);
        ajz.ab.a(b(ajz.bG), 5, 20);
        ajz.ab.a(b(ajz.bF), 5, 20);
        ajz.ab.a(b(ajz.bH), 5, 20);
        ajz.ab.a(b(ajz.r), 5, 5);
        ajz.ab.a(b(ajz.s), 5, 5);
        ajz.ab.a(b(ajz.t), 30, 60);
        ajz.ab.a(b(ajz.u), 30, 60);
        ajz.ab.a(b(ajz.X), 30, 20);
        ajz.ab.a(b(ajz.W), 15, 100);
        ajz.ab.a(b(ajz.H), 60, 100);
        ajz.ab.a(b(ajz.cn), 60, 100);
        ajz.ab.a(b(ajz.N), 60, 100);
        ajz.ab.a(b(ajz.O), 60, 100);
        ajz.ab.a(b(ajz.I), 60, 100);
        ajz.ab.a(b(ajz.L), 30, 60);
        ajz.ab.a(b(ajz.bd), 15, 100);
        ajz.ab.a(b(ajz.ci), 5, 5);
        ajz.ab.a(b(ajz.cf), 60, 20);
        ajz.ab.a(b(ajz.cg), 60, 20);
    }

    public void a(int var1, int var2, int var3) {
        this.a[var1] = var2;
        this.b[var1] = var3;
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public int b() {
        return 3;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public int a(ahn var1) {
        return 30;
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (var1.P().b("doFireTick")) {
            boolean var4 = var1.c(var2.b()) == ajz.aL;
            if (var1.s instanceof aru && var1.c(var2.b()) == ajz.h) {
                var4 = true;
            }

            if (!this.b(var1, var2)) {
                var1.h(var2);
            }

            if (var4 || !var1.R() || !var1.B(var2) && !var1.B(var2.e()) && !var1.B(var2.f()) && !var1.B(var2.c()) && !var1.B(var2.d())) {
                int var5 = var1.g(var2);
                if (var5 < 15) {
                    var1.a(var2, var5 + var3.nextInt(3) / 2, 4);
                }

                var1.a(var2, this, this.a(var1) + var3.nextInt(10));
                if (!var4 && !this.l(var1, var2)) {
                    if (!ahn.a(var1, var2.b()) || var5 > 3) {
                        var1.h(var2);
                    }
                } else if (!var4 && !this.e(var1, var2.b()) && var5 == 15 && var3.nextInt(4) == 0) {
                    var1.h(var2);
                } else {
                    boolean var6 = var1.C(var2);
                    byte var7 = 0;
                    if (var6) {
                        var7 = -50;
                    }

                    this.a(var1, var2.f(), 300 + var7, var3, var5);
                    this.a(var1, var2.e(), 300 + var7, var3, var5);
                    this.a(var1, var2.b(), 250 + var7, var3, var5);
                    this.a(var1, var2.a(), 250 + var7, var3, var5);
                    this.a(var1, var2.c(), 300 + var7, var3, var5);
                    this.a(var1, var2.d(), 300 + var7, var3, var5);

                    for (int var8 = -1; var8 <= 1; var8++) {
                        for (int var9 = -1; var9 <= 1; var9++) {
                            for (int var10 = -1; var10 <= 4; var10++) {
                                if (var8 != 0 || var10 != 0 || var9 != 0) {
                                    int var11 = 100;
                                    if (var10 > 1) {
                                        var11 += (var10 - 1) * 100;
                                    }

                                    cw var12 = var2.a(var8, var10, var9);
                                    int var13 = this.m(var1, var12);
                                    if (var13 > 0) {
                                        int var14 = (var13 + 40 + var1.aa().a() * 7) / (var5 + 30);
                                        if (var6) {
                                            var14 /= 2;
                                        }

                                        if (var14 > 0
                                            && var3.nextInt(var11) <= var14
                                            && (!var1.R() || !var1.B(var12))
                                            && !var1.B(var12.e())
                                            && !var1.B(var12.f())
                                            && !var1.B(var12.c())
                                            && !var1.B(var12.d())) {
                                            int var15 = var5 + var3.nextInt(5) / 4;
                                            if (var15 > 15) {
                                                var15 = 15;
                                            }

                                            var1.d(var12, this, var15, 3);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                var1.h(var2);
            }
        }
    }

    @Override
    public boolean L() {
        return false;
    }

    private void a(ahn var1, cw var2, int var3, Random var4, int var5) {
        int var6 = this.b[aju.b(var1.c(var2))];
        if (var4.nextInt(var3) < var6) {
            boolean var7 = var1.c(var2) == ajz.W;
            if (var4.nextInt(var5 + 10) < 5 && !var1.B(var2)) {
                int var8 = var5 + var4.nextInt(5) / 4;
                if (var8 > 15) {
                    var8 = 15;
                }

                var1.d(var2, this, var8, 3);
            } else {
                var1.h(var2);
            }

            if (var7) {
                ajz.W.b(var1, var2, 1);
            }
        }
    }

    private boolean l(ahn var1, cw var2) {
        if (this.e(var1, var2.f())) {
            return true;
        } else if (this.e(var1, var2.e())) {
            return true;
        } else if (this.e(var1, var2.b())) {
            return true;
        } else if (this.e(var1, var2.a())) {
            return true;
        } else {
            return this.e(var1, var2.c()) ? true : this.e(var1, var2.d());
        }
    }

    private int m(ahn var1, cw var2) {
        int var3 = 0;
        if (!var1.d(var2)) {
            return 0;
        }

        var3 = this.a(var1, var2.f(), var3);
        var3 = this.a(var1, var2.e(), var3);
        var3 = this.a(var1, var2.b(), var3);
        var3 = this.a(var1, var2.a(), var3);
        var3 = this.a(var1, var2.c(), var3);
        return this.a(var1, var2.d(), var3);
    }

    @Override
    public boolean w() {
        return false;
    }

    public boolean e(ahw var1, cw var2) {
        return this.a[aju.b(var1.c(var2))] > 0;
    }

    public int a(ahn var1, cw var2, int var3) {
        int var4 = this.a[aju.b(var1.c(var2))];
        return var4 > var3 ? var4 : var3;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return ahn.a(var1, var2.b()) || this.l(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!ahn.a(var1, var2.b()) && !this.l(var1, var2)) {
            var1.h(var2);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        if (var1.s.r() > 0 || !ajz.aO.l(var1, var2)) {
            if (!ahn.a(var1, var2.b()) && !this.l(var1, var2)) {
                var1.h(var2);
            } else {
                var1.a(var2, this, this.a(var1) + var1.r.nextInt(10));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (var3.nextInt(24) == 0) {
            var1.a(var2.n() + 0.5F, var2.o() + 0.5F, var2.p() + 0.5F, "fire.fire", 1.0F + var3.nextFloat(), var3.nextFloat() * 0.7F + 0.3F, false);
        }

        if (!ahn.a(var1, var2.b()) && !ajz.ab.e(var1, var2.b())) {
            if (ajz.ab.e(var1, var2.e())) {
                for (int var8 = 0; var8 < 2; var8++) {
                    float var13 = var2.n() + var3.nextFloat() * 0.1F;
                    float var18 = var2.o() + var3.nextFloat();
                    float var23 = var2.p() + var3.nextFloat();
                    var1.a("largesmoke", var13, var18, var23, 0.0, 0.0, 0.0);
                }
            }

            if (ajz.ab.e(var1, var2.f())) {
                for (int var9 = 0; var9 < 2; var9++) {
                    float var14 = var2.n() + 1 - var3.nextFloat() * 0.1F;
                    float var19 = var2.o() + var3.nextFloat();
                    float var24 = var2.p() + var3.nextFloat();
                    var1.a("largesmoke", var14, var19, var24, 0.0, 0.0, 0.0);
                }
            }

            if (ajz.ab.e(var1, var2.c())) {
                for (int var10 = 0; var10 < 2; var10++) {
                    float var15 = var2.n() + var3.nextFloat();
                    float var20 = var2.o() + var3.nextFloat();
                    float var25 = var2.p() + var3.nextFloat() * 0.1F;
                    var1.a("largesmoke", var15, var20, var25, 0.0, 0.0, 0.0);
                }
            }

            if (ajz.ab.e(var1, var2.d())) {
                for (int var11 = 0; var11 < 2; var11++) {
                    float var16 = var2.n() + var3.nextFloat();
                    float var21 = var2.o() + var3.nextFloat();
                    float var26 = var2.p() + 1 - var3.nextFloat() * 0.1F;
                    var1.a("largesmoke", var16, var21, var26, 0.0, 0.0, 0.0);
                }
            }

            if (ajz.ab.e(var1, var2.a())) {
                for (int var12 = 0; var12 < 2; var12++) {
                    float var17 = var2.n() + var3.nextFloat();
                    float var22 = var2.o() + 1 - var3.nextFloat() * 0.1F;
                    float var27 = var2.p() + var3.nextFloat();
                    var1.a("largesmoke", var17, var22, var27, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for (int var4 = 0; var4 < 3; var4++) {
                float var5 = var2.n() + var3.nextFloat();
                float var6 = var2.o() + var3.nextFloat() * 0.5F + 0.5F;
                float var7 = var2.p() + var3.nextFloat();
                var1.a("largesmoke", var5, var6, var7, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = new qu[]{var1.a(this.N() + "_layer_0"), var1.a(this.N() + "_layer_1")};
    }

    @Environment(EnvType.CLIENT)
    public qu c(int var1) {
        return this.M[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return this.M[0];
    }

    @Override
    public aye f(int var1) {
        return aye.f;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

