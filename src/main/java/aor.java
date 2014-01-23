import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aor extends akd implements aka {
    private final aju a;
    @Environment(EnvType.CLIENT)
    private qu b;

    protected aor(aju var1) {
        this.a = var1;
        this.a(true);
        float var2 = 0.125F;
        this.a(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.a((ace)null);
    }

    @Override
    protected boolean a(aju var1) {
        return var1 == ajz.ak;
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        super.b(var1, var2, var3);
        if (var1.l(var2.a()) >= 9) {
            float var4 = this.n(var1, var2);
            if (var3.nextInt((int)(25.0F / var4) + 1) == 0) {
                int var5 = var1.g(var2);
                if (var5 < 7) {
                    var1.a(var2, ++var5, 2);
                } else {
                    if (var1.c(var2.e()) == this.a) {
                        return;
                    }

                    if (var1.c(var2.f()) == this.a) {
                        return;
                    }

                    if (var1.c(var2.c()) == this.a) {
                        return;
                    }

                    if (var1.c(var2.d()) == this.a) {
                        return;
                    }

                    int var6 = var3.nextInt(4);
                    if (var6 == 0) {
                        var2 = var2.e();
                    }

                    if (var6 == 1) {
                        var2 = var2.f();
                    }

                    if (var6 == 2) {
                        var2 = var2.c();
                    }

                    if (var6 == 3) {
                        var2 = var2.d();
                    }

                    aju var7 = var1.c(var2.b());
                    if (var1.c(var2).J == ayc.a && (var7 == ajz.ak || var7 == ajz.d || var7 == ajz.c)) {
                        var1.b(var2, this.a);
                    }
                }
            }
        }
    }

    public void m(ahn var1, cw var2) {
        int var3 = var1.g(var2) + py.a(var1.r, 2, 5);
        if (var3 > 7) {
            var3 = 7;
        }

        var1.a(var2, var3, 2);
    }

    private float n(ahn var1, cw var2) {
        float var3 = 1.0F;
        aju var4 = var1.c(var2.c());
        aju var5 = var1.c(var2.d());
        aju var6 = var1.c(var2.e());
        aju var7 = var1.c(var2.f());
        aju var8 = var1.c(var2.e().c());
        aju var9 = var1.c(var2.f().c());
        aju var10 = var1.c(var2.f().d());
        aju var11 = var1.c(var2.e().d());
        boolean var12 = var6 == this || var7 == this;
        boolean var13 = var4 == this || var5 == this;
        boolean var14 = var8 == this || var9 == this || var10 == this || var11 == this;

        for (int var15 = -1; var15 <= 1; var15++) {
            for (int var16 = -1; var16 <= 1; var16++) {
                cw var17 = var2.a(var15, -1, var16);
                aju var18 = var1.c(var17);
                float var19 = 0.0F;
                if (var18 == ajz.ak) {
                    var19 = 1.0F;
                    if (var1.g(var17) > 0) {
                        var19 = 3.0F;
                    }
                }

                if (var15 != 0 || var16 != 0) {
                    var19 /= 4.0F;
                }

                var3 += var19;
            }
        }

        if (var14 || var12 && var13) {
            var3 /= 2.0F;
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int h(int var1) {
        int var2 = var1 * 32;
        int var3 = 255 - var1 * 8;
        int var4 = var1 * 4;
        return var2 << 16 | var3 << 8 | var4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        return this.h(var1.g(var2));
    }

    @Override
    public void f() {
        float var1 = 0.125F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.F = (var1.g(var2) * 2 + 2) / 16.0F;
        float var3 = 0.125F;
        this.a(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, (float)this.F, 0.5F + var3);
    }

    @Override
    public int b() {
        return 19;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        super.a(var1, var2, var3, var4, var5);
        if (!var1.C) {
            adm var6 = null;
            if (this.a == ajz.aK) {
                var6 = adp.bb;
            }

            if (this.a == ajz.ba) {
                var6 = adp.bc;
            }

            for (int var7 = 0; var7 < 3; var7++) {
                if (var1.r.nextInt(15) <= var3) {
                    this.a(var1, var2, new ado(var6));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public int e(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        if (var3 < 7) {
            return -1;
        } else if (var1.c(var2.e()) == this.a) {
            return 0;
        } else if (var1.c(var2.f()) == this.a) {
            return 1;
        } else if (var1.c(var2.c()) == this.a) {
            return 2;
        } else {
            return var1.c(var2.d()) == this.a ? 3 : -1;
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int a(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        if (this.a == ajz.aK) {
            return adp.bb;
        } else {
            return this.a == ajz.ba ? adp.bc : adm.d(0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_disconnected");
        this.b = var1.a(this.N() + "_connected");
    }

    @Environment(EnvType.CLIENT)
    public qu h() {
        return this.b;
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        return var1.g(var2) != 7;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return true;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        this.m(var1, var3);
    }
}

