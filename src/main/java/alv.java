import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alv extends ajo {
    private final Random a = new Random();
    private final boolean b;
    private static boolean M;
    @Environment(EnvType.CLIENT)
    private qu N;
    @Environment(EnvType.CLIENT)
    private qu O;

    protected alv(boolean var1) {
        super(ayc.e);
        this.b = var1;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(ajz.al);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        this.l(var1, var2);
    }

    private void l(ahn var1, cw var2) {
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
        if (var1 == de.b) {
            return this.N;
        } else if (var1 == de.a) {
            return this.N;
        } else {
            return var1 != de.a(var2) ? this.L : this.O;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("furnace_side");
        this.O = var1.a(this.b ? "furnace_front_on" : "furnace_front_off");
        this.N = var1.a("furnace_top");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (this.b) {
            int var4 = var1.g(var2);
            float var5 = var2.n() + 0.5F;
            float var6 = var2.o() + 0.0F + var3.nextFloat() * 6.0F / 16.0F;
            float var7 = var2.p() + 0.5F;
            float var8 = 0.52F;
            float var9 = var3.nextFloat() * 0.6F - 0.3F;
            if (var4 == 4) {
                var1.a("smoke", var5 - var8, var6, var7 + var9, 0.0, 0.0, 0.0);
                var1.a("flame", var5 - var8, var6, var7 + var9, 0.0, 0.0, 0.0);
            } else if (var4 == 5) {
                var1.a("smoke", var5 + var8, var6, var7 + var9, 0.0, 0.0, 0.0);
                var1.a("flame", var5 + var8, var6, var7 + var9, 0.0, 0.0, 0.0);
            } else if (var4 == 2) {
                var1.a("smoke", var5 + var9, var6, var7 - var8, 0.0, 0.0, 0.0);
                var1.a("flame", var5 + var9, var6, var7 - var8, 0.0, 0.0, 0.0);
            } else if (var4 == 3) {
                var1.a("smoke", var5 + var9, var6, var7 + var8, 0.0, 0.0, 0.0);
                var1.a("flame", var5 + var9, var6, var7 + var8, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        aqf var8 = (aqf)var1.r(var2);
        if (var8 != null) {
            var3.a(var8);
        }

        return true;
    }

    public static void a(boolean var0, ahn var1, cw var2) {
        int var3 = var1.g(var2);
        app var4 = var1.r(var2);
        M = true;
        if (var0) {
            var1.b(var2, ajz.am);
        } else {
            var1.b(var2, ajz.al);
        }

        M = false;
        var1.a(var2, var3, 2);
        if (var4 != null) {
            var4.A();
            var1.a(var2, var4);
        }
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqf();
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = py.c(var3.y * 4.0F / 360.0F + 0.5) & 3;
        if (var5 == 0) {
            var1.a(var2, de.c.a(), 2);
        }

        if (var5 == 1) {
            var1.a(var2, de.f.a(), 2);
        }

        if (var5 == 2) {
            var1.a(var2, de.d.a(), 2);
        }

        if (var5 == 3) {
            var1.a(var2, de.e.a(), 2);
        }

        if (var4.u()) {
            ((aqf)var1.r(var2)).a(var4.s());
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        if (!M) {
            aqf var5 = (aqf)var1.r(var2);
            if (var5 != null) {
                for (int var6 = 0; var6 < var5.k_(); var6++) {
                    ado var7 = var5.a(var6);
                    if (var7 != null) {
                        float var8 = this.a.nextFloat() * 0.8F + 0.1F;
                        float var9 = this.a.nextFloat() * 0.8F + 0.1F;
                        float var10 = this.a.nextFloat() * 0.8F + 0.1F;

                        while (var7.b > 0) {
                            int var11 = this.a.nextInt(21) + 10;
                            if (var11 > var7.b) {
                                var11 = var7.b;
                            }

                            var7.b -= var11;
                            xj var12 = new xj(var1, var2.n() + var8, var2.o() + var9, var2.p() + var10, new ado(var7.b(), var11, var7.k()));
                            if (var7.p()) {
                                var12.f().d((ea)var7.q().b());
                            }

                            float var13 = 0.05F;
                            var12.v = this.a.nextGaussian() * var13;
                            var12.w = this.a.nextGaussian() * var13 + 0.2F;
                            var12.x = this.a.nextGaussian() * var13;
                            var1.d(var12);
                        }
                    }
                }

                var1.f(var2, var3);
            }
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        return aac.b((qq)var1.r(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.a(ajz.al);
    }
}

