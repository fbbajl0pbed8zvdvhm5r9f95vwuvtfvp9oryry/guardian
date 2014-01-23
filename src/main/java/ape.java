import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ape extends aju {
    public static final int a = d(de.d);
    public static final int b = d(de.c);
    public static final int M = d(de.f);
    public static final int N = d(de.e);

    public ape() {
        super(ayc.l);
        this.a(true);
        this.a(ace.c);
    }

    @Override
    public void f() {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int b() {
        return 20;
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
    public void a(ahw var1, cw var2) {
        float var3 = 0.0625F;
        int var4 = var1.g(var2);
        float var5 = 1.0F;
        float var6 = 1.0F;
        float var7 = 1.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        boolean var11 = var4 > 0;
        if ((var4 & N) != 0) {
            var8 = Math.max(var8, 0.0625F);
            var5 = 0.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var11 = true;
        }

        if ((var4 & M) != 0) {
            var5 = Math.min(var5, 0.9375F);
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var11 = true;
        }

        if ((var4 & b) != 0) {
            var10 = Math.max(var10, 0.0625F);
            var7 = 0.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var11 = true;
        }

        if ((var4 & a) != 0) {
            var7 = Math.min(var7, 0.9375F);
            var10 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var11 = true;
        }

        if (!var11 && this.a(var1.c(var2.a()))) {
            var6 = Math.min(var6, 0.9375F);
            var9 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
        }

        this.a(var5, var6, var7, var8, var9, var10);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public boolean a(ahn var1, cw var2, de var3) {
        switch (var3) {
            case b:
                return this.a(var1.c(var2.a()));
            case c:
            case d:
            case f:
            case e:
                return this.a(var1.c(var2.a(var3.c())));
            default:
                return false;
        }
    }

    private boolean a(aju var1) {
        return var1.d() && var1.J.c();
    }

    private boolean l(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        int var4 = var3;
        if (var4 > 0) {
            for (int var5 = 0; var5 <= 3; var5++) {
                de var6 = de.b(var5);
                int var7 = d(var6);
                if ((var3 & var7) != 0 && !this.a(var1.c(var2.a(var6)))) {
                    cw var8 = var2.a();
                    if (var1.c(var8) != this || (var1.g(var8) & var7) == 0) {
                        var4 &= ~var7;
                    }
                }
            }
        }

        if (var4 == 0 && !this.a(var1.c(var2.a()))) {
            return false;
        }

        if (var4 != var3) {
            var1.a(var2, var4, 2);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int D() {
        return ahj.c();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int h(int var1) {
        return ahj.c();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        return var1.a(var2).c(var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C && !this.l(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C && var1.r.nextInt(4) == 0) {
            byte var4 = 4;
            int var5 = 5;
            boolean var6 = false;

            label145:
            for (int var7 = -var4; var7 <= var4; var7++) {
                for (int var8 = -var4; var8 <= var4; var8++) {
                    for (int var9 = -1; var9 <= 1; var9++) {
                        if (var1.c(var2.a(var7, var9, var8)) == this && --var5 <= 0) {
                            var6 = true;
                            break label145;
                        }
                    }
                }
            }

            int var18 = var1.g(var2);
            de var19 = de.a(var3);
            if (var19 == de.b && var2.o() < 255 && var1.d(var2.a())) {
                if (var6) {
                    return;
                }

                int var22 = var1.r.nextInt(16) & var18;
                if (var22 > 0) {
                    for (int var25 = 0; var25 <= 3; var25++) {
                        de var27 = de.b(var25);
                        if (!this.a(var1.c(var2.a(var27).a()))) {
                            var22 &= ~d(var27);
                        }
                    }

                    if (var22 > 0) {
                        var1.d(var2.a(), this, var22, 2);
                    }
                }
            } else if (var19.j().c() && (var18 & d(var19)) == 0) {
                if (var6) {
                    return;
                }

                cw var21 = var2.a(var19);
                aju var24 = var1.c(var21);
                if (var24.J == ayc.a) {
                    de var26 = var19.d();
                    de var12 = var19.e();
                    boolean var13 = (var18 & d(var26)) != 0;
                    boolean var14 = (var18 & d(var12)) != 0;
                    cw var15 = var21.a(var26);
                    cw var16 = var21.a(var12);
                    if (var13 && this.a(var1.c(var15))) {
                        var1.d(var21, this, d(var26), 2);
                    } else if (var14 && this.a(var1.c(var16))) {
                        var1.d(var21, this, d(var12), 2);
                    } else {
                        int var17 = d(var19.c());
                        if (var13 && var1.d(var15) && this.a(var1.c(var2.a(var26)))) {
                            var1.d(var15, this, var17, 2);
                        } else if (var14 && var1.d(var16) && this.a(var1.c(var2.a(var12)))) {
                            var1.d(var16, this, var17, 2);
                        } else if (this.a(var1.c(var21.a()))) {
                            var1.d(var21, this, 0, 2);
                        }
                    }
                } else if (var24.J.k() && var24.d()) {
                    var1.a(var2, var18 | d(var19), 2);
                }
            } else if (var2.o() > 1) {
                aju var20 = var1.c(var2.b());
                if (var20.J == ayc.a) {
                    int var10 = var1.r.nextInt(16) & var18;
                    if (var10 > 0) {
                        var1.d(var2.b(), this, var10, 2);
                    }
                } else if (var20 == this) {
                    int var23 = var1.r.nextInt(16) & var18;
                    int var11 = var1.g(var2.b());
                    if (var11 != (var11 | var23)) {
                        var1.a(var2.b(), var11 | var23, 2);
                    }
                }
            }
        }
    }

    private static int d(de var0) {
        return 1 << var0.b();
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        int var8 = 0;
        switch (var3) {
            case c:
                var8 = a;
                break;
            case d:
                var8 = b;
                break;
            case f:
                var8 = N;
                break;
            case e:
                var8 = M;
        }

        return var8 != 0 ? var8 : var7;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public void a(ahn var1, zh var2, cw var3, int var4) {
        if (!var1.C && var2.bG() != null && var2.bG().b() == adp.aZ) {
            var2.a(pg.C[aju.b(this)], 1);
            this.a(var1, var3, new ado(ajz.bd, 1, 0));
        } else {
            super.a(var1, var2, var3, var4);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

