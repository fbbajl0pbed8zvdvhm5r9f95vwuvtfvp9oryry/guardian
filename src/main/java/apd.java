import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apd extends aju {
    public apd() {
        super(ayc.q);
        this.a(ace.d);
        this.a(true);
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
        return 29;
    }

    @Override
    public int a(ahn var1) {
        return 10;
    }

    @Override
    public boolean a(ahn var1, cw var2, de var3) {
        if (var3 == de.c && var1.c(var2.d()).r()) {
            return true;
        } else if (var3 == de.d && var1.c(var2.c()).r()) {
            return true;
        } else {
            return var3 == de.e && var1.c(var2.f()).r() ? true : var3 == de.f && var1.c(var2.e()).r();
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        if (var1.c(var2.e()).r()) {
            return true;
        } else if (var1.c(var2.f()).r()) {
            return true;
        } else {
            return var1.c(var2.c()).r() ? true : var1.c(var2.d()).r();
        }
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        int var8 = 0;
        if (var3 == de.c && var1.c(var2.d(), true)) {
            var8 = de.c.b();
        }

        if (var3 == de.d && var1.c(var2.c(), true)) {
            var8 = de.d.b();
        }

        if (var3 == de.e && var1.c(var2.f(), true)) {
            var8 = de.e.b();
        }

        if (var3 == de.f && var1.c(var2.e(), true)) {
            var8 = de.f.b();
        }

        return var8;
    }

    @Override
    public void d(ahn var1, cw var2, int var3) {
        this.a(var1, var2, false, var3, false, -1, 0);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (var3 != this) {
            if (this.l(var1, var2)) {
                int var4 = var1.g(var2);
                int var5 = var4 & 3;
                boolean var6 = false;
                if (!var1.c(var2.e()).r() && de.b(var5) == de.f) {
                    var6 = true;
                }

                if (!var1.c(var2.f()).r() && de.b(var5) == de.e) {
                    var6 = true;
                }

                if (!var1.c(var2.c()).r() && de.b(var5) == de.d) {
                    var6 = true;
                }

                if (!var1.c(var2.d()).r() && de.b(var5) == de.c) {
                    var6 = true;
                }

                if (var6) {
                    this.b(var1, var2, var4, 0);
                    var1.h(var2);
                }
            }
        }
    }

    public void a(ahn var1, cw var2, boolean var3, int var4, boolean var5, int var6, int var7) {
        de var8 = de.b(var4 & 3);
        boolean var9 = (var4 & 4) == 4;
        boolean var10 = (var4 & 8) == 8;
        boolean var11 = !var3;
        boolean var12 = false;
        boolean var13 = !ahn.a(var1, var2.b());
        int var14 = 0;
        int[] var15 = new int[42];

        for (int var16 = 1; var16 < 42; var16++) {
            cw var17 = var2.a(var8, var16);
            aju var18 = var1.c(var17);
            if (var18 == ajz.bC) {
                int var31 = var1.g(var17);
                if ((var31 & 3) == var8.c().b()) {
                    var14 = var16;
                }
                break;
            }

            if (var18 != ajz.bD && var16 != var6) {
                var15[var16] = -1;
                var11 = false;
            } else {
                int var19 = var16 == var6 ? var7 : var1.g(var17);
                boolean var20 = (var19 & 8) != 8;
                boolean var21 = (var19 & 1) == 1;
                boolean var22 = (var19 & 2) == 2;
                var11 &= var22 == var13;
                var12 |= var20 && var21;
                var15[var16] = var19;
                if (var16 == var6) {
                    var1.a(var2, this, this.a(var1));
                    var11 &= var20;
                }
            }
        }

        var11 &= var14 > 1;
        var12 &= var11;
        int var26 = (var11 ? 4 : 0) | (var12 ? 8 : 0);
        var4 = var8.b() | var26;
        if (var14 > 0) {
            cw var27 = var2.a(var8, var14);
            int var29 = var8.c().b();
            var1.a(var27, var29 | var26, 3);
            this.a(var1, var27, var29);
            this.a(var1, var27, var11, var12, var9, var10);
        }

        this.a(var1, var2, var11, var12, var9, var10);
        if (!var3) {
            var1.a(var2, var4, 3);
            if (var5) {
                this.a(var1, var2, var8.b());
            }
        }

        if (var9 != var11) {
            for (int var28 = 1; var28 < var14; var28++) {
                cw var30 = var2.a(var8, var28);
                int var32 = var15[var28];
                if (var32 >= 0) {
                    if (var11) {
                        var32 |= 4;
                    } else {
                        var32 &= -5;
                    }

                    var1.a(var30, var32, 3);
                }
            }
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        this.a(var1, var2, false, var1.g(var2), true, -1, 0);
    }

    private void a(ahn var1, cw var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        if (var4 && !var6) {
            var1.a(var2.n() + 0.5, var2.o() + 0.1, var2.p() + 0.5, "random.click", 0.4F, 0.6F);
        } else if (!var4 && var6) {
            var1.a(var2.n() + 0.5, var2.o() + 0.1, var2.p() + 0.5, "random.click", 0.4F, 0.5F);
        } else if (var3 && !var5) {
            var1.a(var2.n() + 0.5, var2.o() + 0.1, var2.p() + 0.5, "random.click", 0.4F, 0.7F);
        } else if (!var3 && var5) {
            var1.a(var2.n() + 0.5, var2.o() + 0.1, var2.p() + 0.5, "random.bowhit", 0.4F, 1.2F / (var1.r.nextFloat() * 0.2F + 0.9F));
        }
    }

    private void a(ahn var1, cw var2, int var3) {
        var1.d(var2, this);
        if (de.b(var3) == de.f) {
            var1.d(var2.e(), this);
        } else if (de.b(var3) == de.e) {
            var1.d(var2.f(), this);
        } else if (de.b(var3) == de.d) {
            var1.d(var2.c(), this);
        } else if (de.b(var3) == de.c) {
            var1.d(var2.d(), this);
        }
    }

    private boolean l(ahn var1, cw var2) {
        if (!this.b(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2) & 3;
        float var4 = 0.1875F;
        if (de.b(var3) == de.f) {
            this.a(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
        } else if (de.b(var3) == de.e) {
            this.a(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
        } else if (de.b(var3) == de.d) {
            this.a(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
        } else if (de.b(var3) == de.c) {
            this.a(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        boolean var5 = (var4 & 4) == 4;
        boolean var6 = (var4 & 8) == 8;
        if (var5 || var6) {
            this.a(var1, var2, true, var4, false, -1, 0);
        }

        if (var6) {
            var1.d(var2, this);
            int var7 = var4 & 3;
            if (de.b(var7) == de.f) {
                var1.d(var2.e(), this);
            } else if (de.b(var7) == de.e) {
                var1.d(var2.f(), this);
            } else if (de.b(var7) == de.d) {
                var1.d(var2.c(), this);
            } else if (de.b(var7) == de.c) {
                var1.d(var2.d(), this);
            }
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        return (var1.g(var2) & 8) == 8 ? 15 : 0;
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        int var4 = var1.g(var2);
        if ((var4 & 8) != 8) {
            return 0;
        } else {
            int var5 = var4 & 3;
            if (de.b(var5) == de.c && var3 == de.c) {
                return 15;
            } else if (de.b(var5) == de.d && var3 == de.d) {
                return 15;
            } else if (de.b(var5) == de.e && var3 == de.e) {
                return 15;
            } else {
                return de.b(var5) == de.f && var3 == de.f ? 15 : 0;
            }
        }
    }

    @Override
    public boolean e() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.b;
    }
}

