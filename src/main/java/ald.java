import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ald extends ajo {
    public static final dr a = new db(new cz());
    protected Random b = new Random();
    @Environment(EnvType.CLIENT)
    protected qu M;
    @Environment(EnvType.CLIENT)
    protected qu N;
    @Environment(EnvType.CLIENT)
    protected qu O;

    protected ald() {
        super(ayc.e);
        this.a(ace.d);
    }

    @Override
    public int a(ahn var1) {
        return 4;
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        this.m(var1, var2);
    }

    private void m(ahn var1, cw var2) {
        if (!var1.C) {
            aju var3 = var1.c(var2.c());
            aju var4 = var1.c(var2.d());
            aju var5 = var1.c(var2.e());
            aju var6 = var1.c(var2.f());
            byte var7 = 3;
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

            var1.a(var2, var7, 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        de var3 = de.a(var2 & 7);
        if (var1 == var3) {
            return var3 != de.b && var3 != de.a ? this.N : this.O;
        } else if (var3 == de.b || var3 == de.a) {
            return this.M;
        } else {
            return var1 != de.b && var1 != de.a ? this.L : this.M;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("furnace_side");
        this.M = var1.a("furnace_top");
        this.N = var1.a(this.N() + "_front_horizontal");
        this.O = var1.a(this.N() + "_front_vertical");
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        aqa var8 = (aqa)var1.r(var2);
        if (var8 != null) {
            var3.a(var8);
        }

        return true;
    }

    protected void l(ahn var1, cw var2) {
        cy var3 = new cy(var1, var2);
        aqa var4 = (aqa)var3.h();
        if (var4 != null) {
            int var5 = var4.o();
            if (var5 < 0) {
                var1.b(1001, var2, 0);
            } else {
                ado var6 = var4.a(var5);
                dc var7 = this.a(var6);
                if (var7 != dc.a) {
                    ado var8 = var7.a(var3, var6);
                    var4.a(var5, var8.b == 0 ? null : var8);
                }
            }
        }
    }

    protected dc a(ado var1) {
        return (dc)a.a(var1.b());
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        boolean var4 = var1.y(var2) || var1.y(var2.a());
        int var5 = var1.g(var2);
        boolean var6 = (var5 & 8) != 0;
        if (var4 && !var6) {
            var1.a(var2, this, this.a(var1));
            var1.a(var2, var5 | 8, 4);
        } else if (!var4 && var6) {
            var1.a(var2, var5 & -9, 4);
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            this.l(var1, var2);
        }
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqa();
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = aqp.a(var1, var2, var3).a();
        var1.a(var2, var5, 2);
        if (var4.u()) {
            ((aqa)var1.r(var2)).a(var4.s());
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        aqa var5 = (aqa)var1.r(var2);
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
                        if (var7.p()) {
                            var12.f().d((ea)var7.q().b());
                        }

                        float var13 = 0.05F;
                        var12.v = this.b.nextGaussian() * var13;
                        var12.w = this.b.nextGaussian() * var13 + 0.2F;
                        var12.x = this.b.nextGaussian() * var13;
                        var1.d(var12);
                    }
                }
            }

            var1.f(var2, var3);
        }

        super.a(var1, var2, var3, var4);
    }

    public static dp a(cx var0) {
        de var1 = b(var0.f());
        double var2 = var0.a() + 0.7 * var1.f();
        double var4 = var0.b() + 0.7 * var1.g();
        double var6 = var0.c() + 0.7 * var1.h();
        return new dq(var2, var4, var6);
    }

    public static de b(int var0) {
        return de.a(var0 & 7);
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        return aac.b((qq)var1.r(var2));
    }
}

