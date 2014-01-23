import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akj extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;
    @Environment(EnvType.CLIENT)
    private qu M;

    public akj() {
        super(ayc.f);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.b;
        } else {
            return var1 == de.a ? this.M : this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = var1.a(this.N() + "_" + "inner");
        this.b = var1.a(this.N() + "_top");
        this.M = var1.a(this.N() + "_" + "bottom");
        this.L = var1.a(this.N() + "_side");
    }

    @Environment(EnvType.CLIENT)
    public static qu e(String var0) {
        if (var0.equals("inner")) {
            return ajz.bp.a;
        } else {
            return var0.equals("bottom") ? ajz.bp.M : null;
        }
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        float var6 = 0.125F;
        this.a(0.0F, 0.0F, 0.0F, var6, 1.0F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var6);
        super.a(var1, var2, var3, var4, var5);
        this.a(1.0F - var6, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        this.a(0.0F, 0.0F, 1.0F - var6, 1.0F, 1.0F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        this.f();
    }

    @Override
    public void f() {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public int b() {
        return 24;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        int var4 = b(var1.g(var2));
        float var5 = var2.o() + (6.0F + 3 * var4) / 16.0F;
        if (!var1.C && var3.am() && var4 > 0 && var3.C.b <= var5) {
            var3.I();
            this.a(var1, var2, var4 - 1);
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        ado var8 = var3.bm.j();
        if (var8 == null) {
            return true;
        }

        int var9 = var1.g(var2);
        int var10 = b(var9);
        if (var8.b() == adp.as) {
            if (var10 < 3) {
                if (!var3.bE.d) {
                    var3.bm.a(var3.bm.c, new ado(adp.ar));
                }

                this.a(var1, var2, 3);
            }

            return true;
        } else {
            if (var8.b() == adp.bo) {
                if (var10 > 0) {
                    if (!var3.bE.d) {
                        ado var11 = new ado(adp.bn, 1, 0);
                        if (!var3.bm.a(var11)) {
                            var1.d(new xj(var1, var2.n() + 0.5, var2.o() + 1.5, var2.p() + 0.5, var11));
                        } else if (var3 instanceof np) {
                            ((np)var3).a(var3.bn);
                        }

                        var8.b--;
                        if (var8.b <= 0) {
                            var3.bm.a(var3.bm.c, null);
                        }
                    }

                    this.a(var1, var2, var10 - 1);
                }
            } else if (var10 > 0 && var8.b() instanceof abm && ((abm)var8.b()).o_() == abo.a) {
                abm var12 = (abm)var8.b();
                var12.c(var8);
                this.a(var1, var2, var10 - 1);
                return true;
            }

            return false;
        }
    }

    public void a(ahn var1, cw var2, int var3) {
        var1.a(var2, py.a(var3, 0, 3), 2);
        var1.f(var2, this);
    }

    @Override
    public void k(ahn var1, cw var2) {
        if (var1.r.nextInt(20) == 1) {
            int var3 = var1.g(var2);
            if (var3 < 3) {
                var1.a(var2, var3 + 1, 2);
            }
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.bu;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.bu;
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        int var4 = var1.g(var2);
        return b(var4);
    }

    public static int b(int var0) {
        return var0;
    }

    @Environment(EnvType.CLIENT)
    public static float c(int var0) {
        int var1 = py.a(var0, 0, 3);
        return (6 + 3 * var1) / 16.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

