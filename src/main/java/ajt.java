import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ajt extends alb {
    private qu[] a = new qu[2];
    private qu[] b = new qu[2];
    private qu[] M = new qu[2];

    public ajt() {
        super(ayc.n);
        this.h();
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        int var8 = var1.g(var2);
        if (!b(var8)) {
            de var9 = k(var8);
            var2 = var2.a(var9);
            if (var1.c(var2) != this) {
                return true;
            }

            var8 = var1.g(var2);
        }

        if (var1.s.e() && var1.a(var2) != aif.w) {
            if (c(var8)) {
                zh var14 = null;

                for (zh var11 : var1.i) {
                    if (var11.bp()) {
                        cw var12 = var11.bB;
                        if (var12.equals(var2)) {
                            var14 = var11;
                            break;
                        }
                    }
                }

                if (var14 != null) {
                    var3.b(new gd("tile.bed.occupied"));
                    return true;
                }

                a(var1, var2, false);
            }

            zj var15 = var3.a(var2);
            if (var15 == zj.a) {
                a(var1, var2, true);
                return true;
            }

            if (var15 == zj.c) {
                var3.b(new gd("tile.bed.noSleep"));
            } else if (var15 == zj.f) {
                var3.b(new gd("tile.bed.notSafe"));
            }

            return true;
        } else {
            var1.h(var2);
            cw var13 = var2.a(k(var8).c());
            if (var1.c(var13) == this) {
                var1.h(var13);
            }

            var1.a(null, var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, 5.0F, true, true);
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.a) {
            return ajz.f.c(var1);
        } else {
            de var3 = k(var2);
            int var4 = b(var2) ? 1 : 0;
            if (var1 == de.b) {
                return this.M[var4];
            } else {
                return var1 != var3 && var1 != var3.c() ? this.b[var4] : this.a[var4];
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        String var2 = this.N();
        this.M[1] = var1.a(var2 + "_head_top");
        this.M[0] = var1.a(var2 + "_feet_top");
        this.b[1] = var1.a(var2 + "_head_side");
        this.b[0] = var1.a(var2 + "_feet_side");
        this.a[1] = var1.a(var2 + "_head_end");
        this.a[0] = var1.a(var2 + "_feet_end");
    }

    @Override
    public int b() {
        return 14;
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
    public void a(ahw var1, cw var2) {
        this.h();
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        int var4 = var1.g(var2);
        de var5 = k(var4);
        if (b(var4)) {
            if (var1.c(var2.a(var5.c())) != this) {
                var1.h(var2);
            }
        } else if (var1.c(var2.a(var5)) != this) {
            var1.h(var2);
            if (!var1.C) {
                this.b(var1, var2, var4, 0);
            }
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return b(var1) ? adm.d(0) : adp.aV;
    }

    private void h() {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.5625F, 1.0F);
    }

    public static boolean b(int var0) {
        return (var0 & 8) != 0;
    }

    public static boolean c(int var0) {
        return (var0 & 4) != 0;
    }

    public static void a(ahn var0, cw var1, boolean var2) {
        int var3 = var0.g(var1);
        if (var2) {
            var3 |= 4;
        } else {
            var3 &= -5;
        }

        var0.a(var1, var3, 4);
    }

    public static cw a(ahn var0, cw var1, int var2) {
        int var3 = var0.g(var1);
        de var4 = k(var3);
        int var5 = var1.n();
        int var6 = var1.o();
        int var7 = var1.p();

        for (int var8 = 0; var8 <= 1; var8++) {
            int var9 = var5 - var4.f() * var8 - 1;
            int var10 = var7 - var4.h() * var8 - 1;
            int var11 = var9 + 2;
            int var12 = var10 + 2;

            for (int var13 = var9; var13 <= var11; var13++) {
                for (int var14 = var10; var14 <= var12; var14++) {
                    cw var15 = new cw(var13, var6, var14);
                    if (ahn.a(var0, var15.b()) && !var0.c(var15).o().k() && !var0.c(var15.a()).o().k()) {
                        if (var2 <= 0) {
                            return var15;
                        }

                        var2--;
                    }
                }
            }
        }

        return null;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        if (!b(var3)) {
            super.a(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public int g() {
        return 1;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, zh var4) {
        if (var4.bE.d && b(var3)) {
            de var5 = k(var3);
            cw var6 = var2.a(var5.c());
            if (var1.c(var6) == this) {
                var1.h(var6);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.aV;
    }
}

