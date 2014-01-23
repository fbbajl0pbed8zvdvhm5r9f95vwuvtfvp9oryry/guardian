import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anh extends amb {
    public anh() {
        super("portal", ayc.E, false);
        this.a(true);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        super.b(var1, var2, var3);
        if (var1.s.d() && var1.P().b("doMobSpawning") && var3.nextInt(2000) < var1.aa().a()) {
            int var4 = var2.o();
            cw var5 = var2;

            while (!ahn.a(var1, var5) && var5.o() > 0) {
                var5 = var5.b();
            }

            if (var4 > 0 && !var1.c(var5.a()).r()) {
                ru var6 = aep.a(var1, 57, var5.n() + 0.5, var5.o() + 1.1, var5.p() + 0.5);
                if (var6 != null) {
                    var6.am = var6.aj();
                }
            }
        }
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public void a(ahw var1, cw var2) {
        dg var3 = b(var1.g(var2));
        if (var3 == null) {
            if (var1.c(var2.e()) != this && var1.c(var2.f()) != this) {
                var3 = dg.c;
            } else {
                var3 = dg.a;
            }

            if (var1 instanceof ahn && !((ahn)var1).C) {
                ((ahn)var1).a(var2, b(var3), 2);
            }
        }

        float var4 = 0.125F;
        float var5 = 0.125F;
        if (var3 == dg.a) {
            var4 = 0.5F;
        }

        if (var3 == dg.c) {
            var5 = 0.5F;
        }

        this.a(0.5F - var4, 0.0F, 0.5F - var5, 0.5F + var4, 1.0F, 0.5F + var5);
    }

    private static int b(dg var0) {
        if (var0 == dg.a) {
            return 1;
        } else {
            return var0 == dg.b ? 2 : 0;
        }
    }

    @Override
    public boolean d() {
        return false;
    }

    public boolean l(ahn var1, cw var2) {
        ani var3 = new ani(var1, var2, dg.a);
        ani var4 = new ani(var1, var2, dg.c);
        if (var3.b() && ani.a(var3) == 0) {
            var3.c();
            return true;
        } else if (var4.b() && ani.a(var4) == 0) {
            var4.c();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        ani var4 = new ani(var1, var2, dg.a);
        ani var5 = new ani(var1, var2, dg.c);
        dg var6 = b(var1.g(var2));
        if (var6 != dg.a || var4.b() && ani.a(var4) >= ani.b(var4) * ani.c(var4)) {
            if (var6 != dg.c || var5.b() && ani.a(var5) >= ani.b(var5) * ani.c(var5)) {
                if (var6 == null && !var4.b() && !var5.b()) {
                    var1.b(var2, ajz.a);
                }
            } else {
                var1.b(var2, ajz.a);
            }
        } else {
            var1.b(var2, ajz.a);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        dg var4 = null;
        if (var1.c(var2) == this) {
            var4 = b(var1.g(var2));
            if (var4 == null) {
                return false;
            }

            if (var4 == dg.c && var3 != de.f && var3 != de.e) {
                return false;
            }

            if (var4 == dg.a && var3 != de.d && var3 != de.c) {
                return false;
            }
        }

        boolean var5 = var1.c(var2.e()) == this && var1.c(var2.f(2)) != this;
        boolean var6 = var1.c(var2.f()) == this && var1.c(var2.g(2)) != this;
        boolean var7 = var1.c(var2.c()) == this && var1.c(var2.d(2)) != this;
        boolean var8 = var1.c(var2.d()) == this && var1.c(var2.e(2)) != this;
        boolean var9 = var5 || var6 || var4 == dg.a;
        boolean var10 = var7 || var8 || var4 == dg.c;
        if (var9 && var3 == de.e) {
            return true;
        } else if (var9 && var3 == de.f) {
            return true;
        } else {
            return var10 && var3 == de.c ? true : var10 && var3 == de.d;
        }
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        if (var3.m == null && var3.l == null) {
            var3.ai();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.d;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (var3.nextInt(100) == 0) {
            var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "portal.portal", 0.5F, var3.nextFloat() * 0.4F + 0.8F, false);
        }

        for (int var4 = 0; var4 < 4; var4++) {
            double var5 = var2.n() + var3.nextFloat();
            double var7 = var2.o() + var3.nextFloat();
            double var9 = var2.p() + var3.nextFloat();
            int var11 = var3.nextInt(2) * 2 - 1;
            double var12 = (var3.nextFloat() - 0.5) * 0.5;
            double var14 = (var3.nextFloat() - 0.5) * 0.5;
            double var16 = (var3.nextFloat() - 0.5) * 0.5;
            if (var1.c(var2.e()) != this && var1.c(var2.f()) != this) {
                var5 = var2.n() + 0.5 + 0.25 * var11;
                var12 = var3.nextFloat() * 2.0F * var11;
            } else {
                var9 = var2.p() + 0.5 + 0.25 * var11;
                var16 = var3.nextFloat() * 2.0F * var11;
            }

            var1.a("portal", var5, var7, var9, var12, var14, var16);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.d(0);
    }

    public static dg b(int var0) {
        int var1 = var0 & 3;
        if (var1 == 1) {
            return dg.a;
        } else {
            return var1 == 2 ? dg.c : null;
        }
    }
}

