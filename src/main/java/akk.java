import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akk extends ajo {
    private final Random b = new Random();
    public final int a;

    protected akk(int var1) {
        super(ayc.d);
        this.a = var1;
        this.a(ace.c);
        this.a(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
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
        return 22;
    }

    @Override
    public void a(ahw var1, cw var2) {
        if (var1.c(var2.c()) == this) {
            this.a(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.c(var2.d()) == this) {
            this.a(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
        } else if (var1.c(var2.e()) == this) {
            this.a(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.c(var2.f()) == this) {
            this.a(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
        } else {
            this.a(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        this.l(var1, var2);
        aju var3 = var1.c(var2.c());
        aju var4 = var1.c(var2.d());
        aju var5 = var1.c(var2.e());
        aju var6 = var1.c(var2.f());
        if (var3 == this) {
            this.l(var1, var2.c());
        }

        if (var4 == this) {
            this.l(var1, var2.d());
        }

        if (var5 == this) {
            this.l(var1, var2.e());
        }

        if (var6 == this) {
            this.l(var1, var2.f());
        }
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        aju var5 = var1.c(var2.c());
        aju var6 = var1.c(var2.d());
        aju var7 = var1.c(var2.e());
        aju var8 = var1.c(var2.f());
        de var9 = de.a;
        int var10 = py.c(var3.y * 4.0F / 360.0F + 0.5) & 3;
        if (var10 == 0) {
            var9 = de.c;
        }

        if (var10 == 1) {
            var9 = de.f;
        }

        if (var10 == 2) {
            var9 = de.d;
        }

        if (var10 == 3) {
            var9 = de.e;
        }

        if (var5 != this && var6 != this && var7 != this && var8 != this) {
            var1.a(var2, var9.a(), 3);
        } else {
            if ((var5 == this || var6 == this) && (var9 == de.e || var9 == de.f)) {
                if (var5 == this) {
                    var1.a(var2.c(), var9.a(), 3);
                } else {
                    var1.a(var2.d(), var9.a(), 3);
                }

                var1.a(var2, var9.a(), 3);
            }

            if ((var7 == this || var8 == this) && (var9 == de.c || var9 == de.d)) {
                if (var7 == this) {
                    var1.a(var2.e(), var9.a(), 3);
                } else {
                    var1.a(var2.f(), var9.a(), 3);
                }

                var1.a(var2, var9.a(), 3);
            }
        }

        if (var4.u()) {
            ((apu)var1.r(var2)).a(var4.s());
        }
    }

    public void l(ahn var1, cw var2) {
        if (!var1.C) {
            aju var3 = var1.c(var2.c());
            aju var4 = var1.c(var2.d());
            aju var5 = var1.c(var2.e());
            aju var6 = var1.c(var2.f());
            byte var7 = 4;
            if (var3 != this && var4 != this) {
                if (var5 != this && var6 != this) {
                    var7 = 3;
                    if (var3.j() && !var4.j()) {
                        var7 = 3;
                    }

                    if (var4.j() && !var3.j()) {
                        var7 = 2;
                    }

                    if (var5.j() && !var6.j()) {
                        var7 = 5;
                    }

                    if (var6.j() && !var5.j()) {
                        var7 = 4;
                    }
                } else {
                    cw var13 = var5 == this ? var2.e() : var2.f();
                    aju var14 = var1.c(var13.c());
                    aju var15 = var1.c(var13.d());
                    var7 = 3;
                    int var17 = -1;
                    if (var5 == this) {
                        var17 = var1.g(var2.e());
                    } else {
                        var17 = var1.g(var2.f());
                    }

                    if (var17 == 2) {
                        var7 = 2;
                    }

                    if ((var3.j() || var14.j()) && !var4.j() && !var15.j()) {
                        var7 = 3;
                    }

                    if ((var4.j() || var15.j()) && !var3.j() && !var14.j()) {
                        var7 = 2;
                    }
                }
            } else {
                cw var8 = var3 == this ? var2.c() : var2.d();
                aju var9 = var1.c(var8.e());
                aju var10 = var1.c(var8.f());
                var7 = 5;
                int var11 = -1;
                if (var3 == this) {
                    var11 = var1.g(var2.c());
                } else {
                    var11 = var1.g(var2.d());
                }

                if (var11 == 4) {
                    var7 = 4;
                }

                if ((var5.j() || var9.j()) && !var6.j() && !var10.j()) {
                    var7 = 5;
                }

                if ((var6.j() || var10.j()) && !var5.j() && !var9.j()) {
                    var7 = 4;
                }
            }

            var1.a(var2, var7, 3);
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        int var3 = 0;
        if (var1.c(var2.e()) == this) {
            var3++;
        }

        if (var1.c(var2.f()) == this) {
            var3++;
        }

        if (var1.c(var2.c()) == this) {
            var3++;
        }

        if (var1.c(var2.d()) == this) {
            var3++;
        }

        if (var3 > 1) {
            return false;
        } else if (this.n(var1, var2.e())) {
            return false;
        } else if (this.n(var1, var2.f())) {
            return false;
        } else {
            return this.n(var1, var2.c()) ? false : !this.n(var1, var2.d());
        }
    }

    private boolean n(ahn var1, cw var2) {
        if (var1.c(var2) != this) {
            return false;
        } else if (var1.c(var2.e()) == this) {
            return true;
        } else if (var1.c(var2.f()) == this) {
            return true;
        } else {
            return var1.c(var2.c()) == this ? true : var1.c(var2.d()) == this;
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        super.a(var1, var2, var3);
        apu var4 = (apu)var1.r(var2);
        if (var4 != null) {
            var4.B();
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        apu var5 = (apu)var1.r(var2);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.k_(); var6++) {
                ado var7 = var5.a(var6);
                if (var7 != null) {
                    float var8 = this.b.nextFloat() * 0.8F + 0.1F;
                    float var9 = this.b.nextFloat() * 0.8F + 0.1F;
                    float var10 = this.b.nextFloat() * 0.8F + 0.1F;

                    while (var7.b > 0) {
                        int var11 = this.b.nextInt(21) + 10;
                        if (var11 > var7.b) {
                            var11 = var7.b;
                        }

                        var7.b -= var11;
                        xj var12 = new xj(var1, var2.n() + var8, var2.o() + var9, var2.p() + var10, new ado(var7.b(), var11, var7.k()));
                        float var13 = 0.05F;
                        var12.v = this.b.nextGaussian() * var13;
                        var12.w = this.b.nextGaussian() * var13 + 0.2F;
                        var12.x = this.b.nextGaussian() * var13;
                        if (var7.p()) {
                            var12.f().d((ea)var7.q().b());
                        }

                        var1.d(var12);
                    }
                }
            }

            var1.f(var2, var3);
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        qz var8 = this.m(var1, var2);
        if (var8 != null) {
            var3.a(var8);
        }

        return true;
    }

    public qz m(ahn var1, cw var2) {
        qw var3 = (apu)var1.r(var2);
        if (var3 == null) {
            return null;
        }

        if (var1.c(var2.a()).r()) {
            return null;
        }

        if (o(var1, var2)) {
            return null;
        }

        if (var1.c(var2.e()) != this || !var1.c(var2.e().a()).r() && !o(var1, var2.e())) {
            if (var1.c(var2.f()) != this || !var1.c(var2.f().a()).r() && !o(var1, var2.f())) {
                if (var1.c(var2.c()) != this || !var1.c(var2.c().a()).r() && !o(var1, var2.c())) {
                    if (var1.c(var2.d()) != this || !var1.c(var2.d().a()).r() && !o(var1, var2.d())) {
                        if (var1.c(var2.e()) == this) {
                            var3 = new qp("container.chestDouble", (apu)var1.r(var2.e()), var3);
                        }

                        if (var1.c(var2.f()) == this) {
                            var3 = new qp("container.chestDouble", var3, (apu)var1.r(var2.f()));
                        }

                        if (var1.c(var2.c()) == this) {
                            var3 = new qp("container.chestDouble", (apu)var1.r(var2.c()), var3);
                        }

                        if (var1.c(var2.d()) == this) {
                            var3 = new qp("container.chestDouble", var3, (apu)var1.r(var2.d()));
                        }

                        return var3;
                    } else {
                        return null;
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Override
    public app a(ahn var1, int var2) {
        return new apu();
    }

    @Override
    public boolean e() {
        return this.a == 1;
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        if (!this.e()) {
            return 0;
        }

        int var4 = 0;
        app var5 = var1.r(var2);
        if (var5 instanceof apu) {
            var4 = ((apu)var5).l;
        }

        return py.a(var4, 0, 15);
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        return var3 == de.b ? this.b(var1, var2, var3) : 0;
    }

    private static boolean o(ahn var0, cw var1) {
        for (wm var3 : var0.a(wm.class, new bbd(var1.n(), var1.o() + 1, var1.p(), var1.n() + 1, var1.o() + 2, var1.p() + 1))) {
            wm var4 = var3;
            if (var4.cb()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        return aac.b(this.m(var1, var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("planks_oak");
    }
}

