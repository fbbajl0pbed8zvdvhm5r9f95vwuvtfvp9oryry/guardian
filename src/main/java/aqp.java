import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqp extends aju {
    private final boolean a;
    @Environment(EnvType.CLIENT)
    private qu b;
    @Environment(EnvType.CLIENT)
    private qu M;
    @Environment(EnvType.CLIENT)
    private qu N;

    public aqp(boolean var1) {
        super(ayc.H);
        this.a = var1;
        this.a(i);
        this.c(0.5F);
        this.a(ace.d);
    }

    @Environment(EnvType.CLIENT)
    public qu h() {
        return this.N;
    }

    @Environment(EnvType.CLIENT)
    public void b(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.a(var1, var2, var3, var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        de var3 = b(var2);
        if (var3 == null) {
            return this.N;
        } else if (var1 == var3) {
            return !c(var2) && !(this.B > 0.0) && !(this.C > 0.0) && !(this.D > 0.0) && !(this.E < 1.0) && !(this.F < 1.0) && !(this.G < 1.0) ? this.N : this.b;
        } else {
            return var1 == var3.c() ? this.M : this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    public static qu e(String var0) {
        if (var0.equals("piston_side")) {
            return ajz.J.L;
        } else if (var0.equals("piston_top_normal")) {
            return ajz.J.N;
        } else if (var0.equals("piston_top_sticky")) {
            return ajz.F.N;
        } else {
            return var0.equals("piston_inner") ? ajz.J.b : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("piston_side");
        this.N = var1.a(this.a ? "piston_top_sticky" : "piston_top_normal");
        this.b = var1.a("piston_inner");
        this.M = var1.a("piston_bottom");
    }

    @Override
    public int b() {
        return 16;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        return false;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = a(var1, var2, var3).a();
        var1.a(var2, var5, 2);
        if (!var1.C) {
            this.l(var1, var2);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            this.l(var1, var2);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        if (!var1.C && var1.r(var2) == null) {
            this.l(var1, var2);
        }
    }

    private void l(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        de var4 = b(var3);
        if (var4 != null) {
            boolean var5 = this.b(var1, var2, var4);
            if (var5 && !c(var3)) {
                if (c(var1, var2, var4)) {
                    var1.c(var2, this, 0, var4.a());
                }
            } else if (!var5 && c(var3)) {
                var1.a(var2, var4.a(), 2);
                var1.c(var2, this, 1, var4.a());
            }
        }
    }

    private boolean b(ahn var1, cw var2, de var3) {
        if (var3 != de.a && var1.b(var2.b(), de.a)) {
            return true;
        } else if (var3 != de.b && var1.b(var2.a(), de.b)) {
            return true;
        } else if (var3 != de.c && var1.b(var2.c(), de.c)) {
            return true;
        } else if (var3 != de.d && var1.b(var2.d(), de.d)) {
            return true;
        } else if (var3 != de.f && var1.b(var2.f(), de.f)) {
            return true;
        } else if (var3 != de.e && var1.b(var2.e(), de.e)) {
            return true;
        } else if (var1.b(var2, de.c)) {
            return true;
        } else {
            cw var4 = var2.a();
            if (var1.b(var4.a(), de.b)) {
                return true;
            } else if (var1.b(var4.c(), de.c)) {
                return true;
            } else if (var1.b(var4.d(), de.d)) {
                return true;
            } else {
                return var1.b(var4.e(), de.e) ? true : var1.b(var4.f(), de.f);
            }
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, int var3, int var4) {
        de var5 = de.a(var4);
        if (!var1.C) {
            boolean var6 = this.b(var1, var2, var5);
            if (var6 && var3 == 1) {
                var1.a(var2, var4 | 8, 2);
                return false;
            }

            if (!var6 && var3 == 0) {
                return false;
            }
        }

        if (var3 == 0) {
            if (!this.d(var1, var2, var5)) {
                return false;
            }

            var1.a(var2, var4 | 8, 2);
            var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "tile.piston.out", 0.5F, var1.r.nextFloat() * 0.25F + 0.6F);
        } else if (var3 == 1) {
            app var13 = var1.r(var2.a(var5));
            if (var13 instanceof aqu) {
                ((aqu)var13).e();
            }

            var1.d(var2, ajz.M, var4, 3);
            var1.a(var2, aqt.a(this, var4, var5, false, true));
            if (this.a) {
                cw var7 = var2.a(var5.f() * 2, var5.g() * 2, var5.h() * 2);
                aju var8 = var1.c(var7);
                int var9 = var1.g(var7);
                boolean var10 = false;
                if (var8 == ajz.M) {
                    app var11 = var1.r(var7);
                    if (var11 instanceof aqu) {
                        aqu var12 = (aqu)var11;
                        if (var12.c() == var5 && var12.b()) {
                            var12.e();
                            var8 = var12.a();
                            var9 = var12.v();
                            var10 = true;
                        }
                    }
                }

                if (var10 || var8.o() == ayc.a || !a(var8, var1, var7, false) || var8.g() != 0 && var8 != ajz.J && var8 != ajz.F) {
                    if (!var10) {
                        var1.h(var2.a(var5));
                    }
                } else {
                    var2 = var2.a(var5);
                    var1.d(var2, ajz.M, var9, 3);
                    var1.a(var2, aqt.a(var8, var9, var5, false, false));
                    var1.h(var7);
                }
            } else {
                var1.h(var2.a(var5));
            }

            var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "tile.piston.in", 0.5F, var1.r.nextFloat() * 0.15F + 0.6F);
        }

        return true;
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        if (c(var3)) {
            float var4 = 0.25F;
            de var5 = b(var3);
            if (var5 != null) {
                switch (var5) {
                    case a:
                        this.a(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                        break;
                    case b:
                        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                        break;
                    case c:
                        this.a(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                        break;
                    case d:
                        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                        break;
                    case e:
                        this.a(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                        break;
                    case f:
                        this.a(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
                }
            }
        } else {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void f() {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2);
    }

    @Override
    public boolean d() {
        return false;
    }

    public static de b(int var0) {
        int var1 = var0 & 7;
        return var1 > 5 ? null : de.a(var1);
    }

    public static boolean c(int var0) {
        return (var0 & 8) != 0;
    }

    public static de a(ahn var0, cw var1, sr var2) {
        if (py.e((float)var2.s - var1.n()) < 2.0F && py.e((float)var2.u - var1.p()) < 2.0F) {
            double var3 = var2.t + 1.82 - var2.L;
            if (var3 - var1.o() > 2.0) {
                return de.b;
            }

            if (var1.o() - var3 > 0.0) {
                return de.a;
            }
        }

        return var2.aD().c();
    }

    private static boolean a(aju var0, ahn var1, cw var2, boolean var3) {
        if (var0 == ajz.Z) {
            return false;
        }

        if (var0 != ajz.J && var0 != ajz.F) {
            if (var0.e(var1, var2) == -1.0F) {
                return false;
            }

            if (var0.g() == 2) {
                return false;
            }

            if (var0.g() == 1) {
                if (!var3) {
                    return false;
                }

                return true;
            }
        } else if (c(var1.g(var2))) {
            return false;
        }

        return !(var0 instanceof aln);
    }

    private static boolean c(ahn var0, cw var1, de var2) {
        cw var3 = var1.a(var2);

        for (int var4 = 0; var4 < 13; var4++) {
            if (var3.o() <= 0 || var3.o() >= 255) {
                return false;
            }

            aju var5 = var0.c(var3);
            if (var5.o() != ayc.a) {
                if (!a(var5, var0, var3, true)) {
                    return false;
                }

                if (var5.g() != 1) {
                    if (var4 == 12) {
                        return false;
                    }

                    var3 = var3.a(var2);
                    continue;
                }
            }
            break;
        }

        return true;
    }

    private boolean d(ahn var1, cw var2, de var3) {
        cw var4 = var2.a(var3);
        int var5 = 0;

        while (var5 < 13) {
            if (var4.o() <= 0 || var4.o() >= 255) {
                return false;
            }

            aju var6 = var1.c(var4);
            if (var6.o() == ayc.a) {
                break;
            }

            if (!a(var6, var1, var4, true)) {
                return false;
            }

            if (var6.g() != 1) {
                if (var5 == 12) {
                    return false;
                }

                var4 = var4.a(var3);
                var5++;
            } else {
                var6.b(var1, var4, var1.g(var4), 0);
                var1.h(var4);
                break;
            }
        }

        cw var12 = var4;
        int var13 = 0;
        aju[] var7 = new aju[13];

        while (!var4.equals(var2)) {
            cw var8 = var4.a(var3.c());
            aju var9 = var1.c(var8);
            int var10 = var1.g(var8);
            if (var9 == this && var8.equals(var2)) {
                var1.d(var4, ajz.M, var3.a() | (this.a ? 8 : 0), 4);
                var1.a(var4, aqt.a(ajz.K, var3.a() | (this.a ? 8 : 0), var3, true, false));
            } else {
                var1.d(var4, ajz.M, var10, 4);
                var1.a(var4, aqt.a(var9, var10, var3, true, false));
            }

            var7[var13++] = var9;
            var4 = var8;
        }

        var4 = var12;
        var13 = 0;

        while (!var4.equals(var2)) {
            cw var15 = var4.a(var3.c());
            var1.d(var15, var7[var13++]);
            var4 = var15;
        }

        return true;
    }
}

