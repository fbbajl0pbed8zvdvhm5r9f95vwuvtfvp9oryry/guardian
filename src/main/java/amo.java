import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class amo extends aju {
    @Environment(EnvType.CLIENT)
    private qu[] a;

    protected amo(ayc var1) {
        super(var1);
        float var2 = 0.0F;
        float var3 = 0.0F;
        this.a(0.0F + var3, 0.0F + var2, 0.0F + var3, 1.0F + var3, 1.0F + var2, 1.0F + var3);
        this.a(true);
    }

    @Override
    public boolean b(ahw var1, cw var2) {
        return this.J != ayc.i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int D() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        if (this.J != ayc.h) {
            return 16777215;
        }

        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
                int var8 = var1.a(var2.a(var7, 0, var6)).ar;
                var3 += (var8 & 0xFF0000) >> 16;
                var4 += (var8 & 0xFF00) >> 8;
                var5 += var8 & 0xFF;
            }
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
    }

    public static float b(int var0) {
        if (var0 >= 8) {
            var0 = 0;
        }

        return (var0 + 1) / 9.0F;
    }

    protected int l(ahn var1, cw var2) {
        return var1.c(var2).o() == this.J ? var1.g(var2) : -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var1 != de.a && var1 != de.b ? this.a[1] : this.a[0];
    }

    protected int e(ahw var1, cw var2) {
        if (var1.c(var2).o() != this.J) {
            return -1;
        }

        int var3 = var1.g(var2);
        if (var3 >= 8) {
            var3 = 0;
        }

        return var3;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean a(int var1, boolean var2) {
        return var2 && var1 == 0;
    }

    @Override
    public boolean d(ahw var1, cw var2, de var3) {
        ayc var4 = var1.c(var2).o();
        if (var4 == this.J) {
            return false;
        } else if (var3 == de.b) {
            return true;
        } else {
            return var4 == ayc.w ? false : super.d(var1, var2, var3);
        }
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        ayc var4 = var1.c(var2).o();
        if (var4 == this.J) {
            return false;
        } else {
            return var3 == de.b ? true : super.a(var1, var2, var3);
        }
    }

    @Override
    public int b() {
        return 4;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    private bbg f(ahw var1, cw var2) {
        bbg var3 = new bbg(0.0, 0.0, 0.0);
        int var4 = this.e(var1, var2);

        for (int var5 = 0; var5 < 4; var5++) {
            cw var6 = var2;
            if (var5 == 0) {
                var6 = var6.e();
            }

            if (var5 == 1) {
                var6 = var6.c();
            }

            if (var5 == 2) {
                var6 = var6.f();
            }

            if (var5 == 3) {
                var6 = var6.d();
            }

            int var7 = this.e(var1, var6);
            if (var7 < 0) {
                if (!var1.c(var6).o().c()) {
                    var7 = this.e(var1, var6.b());
                    if (var7 >= 0) {
                        int var8 = var7 - (var4 - 8);
                        var3 = var3.b((var6.n() - var2.n()) * var8, (var6.o() - var2.o()) * var8, (var6.p() - var2.p()) * var8);
                    }
                }
            } else if (var7 >= 0) {
                int var11 = var7 - var4;
                var3 = var3.b((var6.n() - var2.n()) * var11, (var6.o() - var2.o()) * var11, (var6.p() - var2.p()) * var11);
            }
        }

        if (var1.g(var2) >= 8) {
            boolean var9 = false;
            if (var9 || this.d(var1, var2.c(), de.c)) {
                var9 = true;
            }

            if (var9 || this.d(var1, var2.d(), de.d)) {
                var9 = true;
            }

            if (var9 || this.d(var1, var2.e(), de.e)) {
                var9 = true;
            }

            if (var9 || this.d(var1, var2.f(), de.f)) {
                var9 = true;
            }

            if (var9 || this.d(var1, var2.c().a(), de.c)) {
                var9 = true;
            }

            if (var9 || this.d(var1, var2.d().a(), de.d)) {
                var9 = true;
            }

            if (var9 || this.d(var1, var2.e().a(), de.e)) {
                var9 = true;
            }

            if (var9 || this.d(var1, var2.f().a(), de.f)) {
                var9 = true;
            }

            if (var9) {
                var3 = var3.a().b(0.0, -6.0, 0.0);
            }
        }

        return var3.a();
    }

    @Override
    public bbg a(ahn var1, cw var2, ru var3, bbg var4) {
        return var4.e(this.f(var1, var2));
    }

    @Override
    public int a(ahn var1) {
        if (this.J == ayc.h) {
            return 5;
        } else if (this.J == ayc.i) {
            return var1.s.p() ? 10 : 30;
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int c(ahw var1, cw var2) {
        int var3 = var1.b(var2, 0);
        int var4 = var1.b(var2.a(), 0);
        int var5 = var3 & 0xFF;
        int var6 = var4 & 0xFF;
        int var7 = var3 >> 16 & 0xFF;
        int var8 = var4 >> 16 & 0xFF;
        return (var5 > var6 ? var5 : var6) | (var7 > var8 ? var7 : var8) << 16;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return this.J == ayc.h ? ahf.d : ahf.a;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        double var4 = var2.n();
        double var6 = var2.o();
        double var8 = var2.p();
        if (this.J == ayc.h && var3.nextInt(10) == 0) {
            int var10 = var1.g(var2);
            if (var10 <= 0 || var10 >= 8) {
                var1.a("suspended", var4 + var3.nextFloat(), var6 + var3.nextFloat(), var8 + var3.nextFloat(), 0.0, 0.0, 0.0);
            }
        }

        if (this.J == ayc.h && var3.nextInt(64) == 0) {
            int var16 = var1.g(var2);
            if (var16 > 0 && var16 < 8) {
                var1.a(var4 + 0.5, var6 + 0.5, var8 + 0.5, "liquid.water", var3.nextFloat() * 0.25F + 0.75F, var3.nextFloat() * 1.0F + 0.5F, false);
            }
        }

        if (this.J == ayc.i && var1.c(var2.a()).o() == ayc.a && !var1.c(var2.a()).c()) {
            if (var3.nextInt(100) == 0) {
                double var17 = var4 + var3.nextFloat();
                double var12 = var6 + this.F;
                double var14 = var8 + var3.nextFloat();
                var1.a("lava", var17, var12, var14, 0.0, 0.0, 0.0);
                var1.a(var17, var12, var14, "liquid.lavapop", 0.2F + var3.nextFloat() * 0.2F, 0.9F + var3.nextFloat() * 0.15F, false);
            }

            if (var3.nextInt(200) == 0) {
                var1.a(var4, var6, var8, "liquid.lava", 0.2F + var3.nextFloat() * 0.2F, 0.9F + var3.nextFloat() * 0.15F, false);
            }
        }

        if (var3.nextInt(10) == 0 && ahn.a(var1, var2.b()) && !var1.c(var2.c(2)).o().c()) {
            double var18 = var4 + var3.nextFloat();
            double var19 = var6 - 1.05;
            double var20 = var8 + var3.nextFloat();
            if (this.J == ayc.h) {
                var1.a("dripWater", var18, var19, var20, 0.0, 0.0, 0.0);
            } else {
                var1.a("dripLava", var18, var19, var20, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static double a(ahw var0, cw var1, ayc var2) {
        bbg var3 = null;
        if (var2 == ayc.h) {
            var3 = ajz.i.f(var0, var1);
        }

        if (var2 == ayc.i) {
            var3 = ajz.k.f(var0, var1);
        }

        return var3.a == 0.0 && var3.c == 0.0 ? -1000.0 : Math.atan2(var3.c, var3.a) - (Math.PI / 2);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        this.n(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        this.n(var1, var2);
    }

    private void n(ahn var1, cw var2) {
        if (var1.c(var2) == this) {
            if (this.J == ayc.i) {
                boolean var3 = false;
                if (var3 || var1.c(var2.c()).o() == ayc.h) {
                    var3 = true;
                }

                if (var3 || var1.c(var2.d()).o() == ayc.h) {
                    var3 = true;
                }

                if (var3 || var1.c(var2.e()).o() == ayc.h) {
                    var3 = true;
                }

                if (var3 || var1.c(var2.f()).o() == ayc.h) {
                    var3 = true;
                }

                if (var3 || var1.c(var2.a()).o() == ayc.h) {
                    var3 = true;
                }

                if (var3) {
                    int var4 = var1.g(var2);
                    if (var4 == 0) {
                        var1.b(var2, ajz.Z);
                    } else if (var4 <= 4) {
                        var1.b(var2, ajz.e);
                    }

                    this.m(var1, var2);
                }
            }
        }
    }

    protected void m(ahn var1, cw var2) {
        double var3 = var2.n();
        double var5 = var2.o();
        double var7 = var2.p();
        var1.a(var3 + 0.5, var5 + 0.5, var7 + 0.5, "random.fizz", 0.5F, 2.6F + (var1.r.nextFloat() - var1.r.nextFloat()) * 0.8F);

        for (int var9 = 0; var9 < 8; var9++) {
            var1.a("largesmoke", var3 + Math.random(), var5 + 1.2, var7 + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        if (this.J == ayc.i) {
            this.a = new qu[]{var1.a("lava_still"), var1.a("lava_flow")};
        } else {
            this.a = new qu[]{var1.a("water_still"), var1.a("water_flow")};
        }
    }

    @Environment(EnvType.CLIENT)
    public static qu e(String var0) {
        if (var0 == "water_still") {
            return ajz.i.a[0];
        } else if (var0 == "water_flow") {
            return ajz.i.a[1];
        } else if (var0 == "lava_still") {
            return ajz.k.a[0];
        } else {
            return var0 == "lava_flow" ? ajz.k.a[1] : null;
        }
    }
}

