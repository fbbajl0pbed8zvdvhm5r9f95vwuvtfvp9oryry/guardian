import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ant extends aju {
    private boolean a = true;
    private Set b = Sets.newHashSet();
    @Environment(EnvType.CLIENT)
    private qu M;
    @Environment(EnvType.CLIENT)
    private qu N;
    @Environment(EnvType.CLIENT)
    private qu O;
    @Environment(EnvType.CLIENT)
    private qu P;

    public ant() {
        super(ayc.q);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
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
        return 5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        return 8388608;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return ahn.a(var1, var2.b()) || var1.c(var2.b()) == ajz.aN;
    }

    private void l(ahn var1, cw var2) {
        this.a(var1, var2, var2);
        ArrayList var3 = Lists.newArrayList(this.b);
        this.b.clear();

        for (int var4 = 0; var4 < var3.size(); var4++) {
            cw var5 = (cw)var3.get(var4);
            var1.d(var5, this);
        }
    }

    private void a(ahn var1, cw var2, cw var3) {
        int var4 = var1.g(var2);
        int var5 = 0;
        var5 = this.a(var1, var3, var5);
        this.a = false;
        int var6 = var1.z(var2);
        this.a = true;
        if (var6 > 0 && var6 > var5 - 1) {
            var5 = var6;
        }

        int var7 = 0;

        for (int var8 = 0; var8 < 4; var8++) {
            int var9 = var2.n();
            int var10 = var2.p();
            if (var8 == 0) {
                var9--;
            }

            if (var8 == 1) {
                var9++;
            }

            if (var8 == 2) {
                var10--;
            }

            if (var8 == 3) {
                var10++;
            }

            cw var11 = new cw(var9, var2.o(), var10);
            if (var9 != var3.n() || var10 != var3.p()) {
                var7 = this.a(var1, var11, var7);
            }

            if (var1.c(var11).r() && !var1.c(var2.a()).r()) {
                if ((var9 != var3.n() || var10 != var3.p()) && var2.o() >= var3.o()) {
                    var7 = this.a(var1, var11.a(), var7);
                }
            } else if (!var1.c(var11).r() && (var9 != var3.n() || var10 != var3.o()) && var2.o() <= var3.o()) {
                var7 = this.a(var1, var11.b(), var7);
            }
        }

        if (var7 > var5) {
            var5 = var7 - 1;
        } else if (var5 > 0) {
            var5--;
        } else {
            var5 = 0;
        }

        if (var6 > var5 - 1) {
            var5 = var6;
        }

        if (var4 != var5) {
            var1.a(var2, var5, 2);
            this.b.add(var2);
            this.b.add(var2.e());
            this.b.add(var2.f());
            this.b.add(var2.b());
            this.b.add(var2.a());
            this.b.add(var2.c());
            this.b.add(var2.d());
        }
    }

    private void m(ahn var1, cw var2) {
        if (var1.c(var2) == this) {
            var1.d(var2, this);
            var1.d(var2.e(), this);
            var1.d(var2.f(), this);
            var1.d(var2.c(), this);
            var1.d(var2.d(), this);
            var1.d(var2.b(), this);
            var1.d(var2.a(), this);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        if (!var1.C) {
            this.l(var1, var2);
            var1.d(var2.a(), this);
            var1.d(var2.b(), this);
            this.m(var1, var2.e());
            this.m(var1, var2.f());
            this.m(var1, var2.c());
            this.m(var1, var2.d());
            if (var1.c(var2.e()).r()) {
                this.m(var1, var2.e().a());
            } else {
                this.m(var1, var2.e().b());
            }

            if (var1.c(var2.f()).r()) {
                this.m(var1, var2.f().a());
            } else {
                this.m(var1, var2.f().b());
            }

            if (var1.c(var2.c()).r()) {
                this.m(var1, var2.c().a());
            } else {
                this.m(var1, var2.c().b());
            }

            if (var1.c(var2.d()).r()) {
                this.m(var1, var2.d().a());
            } else {
                this.m(var1, var2.d().b());
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        super.a(var1, var2, var3, var4);
        if (!var1.C) {
            var1.d(var2.a(), this);
            var1.d(var2.b(), this);
            var1.d(var2.f(), this);
            var1.d(var2.e(), this);
            var1.d(var2.d(), this);
            var1.d(var2.c(), this);
            this.l(var1, var2);
            this.m(var1, var2.e());
            this.m(var1, var2.f());
            this.m(var1, var2.c());
            this.m(var1, var2.d());
            if (var1.c(var2.e()).r()) {
                this.m(var1, var2.e().a());
            } else {
                this.m(var1, var2.e().b());
            }

            if (var1.c(var2.f()).r()) {
                this.m(var1, var2.f().a());
            } else {
                this.m(var1, var2.f().b());
            }

            if (var1.c(var2.c()).r()) {
                this.m(var1, var2.c().a());
            } else {
                this.m(var1, var2.c().b());
            }

            if (var1.c(var2.d()).r()) {
                this.m(var1, var2.d().a());
            } else {
                this.m(var1, var2.d().b());
            }
        }
    }

    private int a(ahn var1, cw var2, int var3) {
        if (var1.c(var2) != this) {
            return var3;
        }

        int var4 = var1.g(var2);
        return var4 > var3 ? var4 : var3;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            boolean var4 = this.b(var1, var2);
            if (var4) {
                this.l(var1, var2);
            } else {
                this.b(var1, var2, 0, 0);
                var1.h(var2);
            }

            super.a(var1, var2, var3);
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.ax;
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        return !this.a ? 0 : this.b(var1, var2, var3);
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        if (!this.a) {
            return 0;
        }

        int var4 = var1.g(var2);
        if (var4 == de.a.a()) {
            return 0;
        }

        if (var3 == de.b) {
            return var4;
        }

        cw var5 = var2.e();
        cw var6 = var2.f();
        cw var7 = var2.c();
        cw var8 = var2.d();
        boolean var9 = g(var1, var5, de.e) || !var1.c(var5).r() && f(var1, var5.b());
        boolean var10 = g(var1, var6, de.f) || !var1.c(var6).r() && f(var1, var6.b());
        boolean var11 = g(var1, var7, de.c) || !var1.c(var7).r() && f(var1, var7.b());
        boolean var12 = g(var1, var8, de.d) || !var1.c(var8).r() && f(var1, var8.b());
        if (!var1.c(var2.a()).r()) {
            cw var13 = var5.a();
            if (var1.c(var5).r() && f(var1, var13)) {
                var9 = true;
            }

            if (var1.c(var6).r() && f(var1, var6.a())) {
                var10 = true;
            }

            if (var1.c(var7).r() && f(var1, var7.a())) {
                var11 = true;
            }

            if (var1.c(var8).r() && f(var1, var8.a())) {
                var12 = true;
            }
        }

        if (!var11 && !var10 && !var9 && !var12 && var3.j().c()) {
            return var4;
        } else if (var3 == de.c && var11 && !var9 && !var10) {
            return var4;
        } else if (var3 == de.d && var12 && !var9 && !var10) {
            return var4;
        } else if (var3 == de.e && var9 && !var11 && !var12) {
            return var4;
        } else {
            return var3 == de.f && var10 && !var11 && !var12 ? var4 : 0;
        }
    }

    @Override
    public boolean e() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2);
        if (var4 > 0) {
            double var5 = var2.n() + 0.5 + (var3.nextFloat() - 0.5) * 0.2;
            double var7 = var2.o() + 0.0625F;
            double var9 = var2.p() + 0.5 + (var3.nextFloat() - 0.5) * 0.2;
            float var11 = var4 / 15.0F;
            float var12 = var11 * 0.6F + 0.4F;
            if (var4 == 0) {
                var12 = 0.0F;
            }

            float var13 = var11 * var11 * 0.7F - 0.5F;
            float var14 = var11 * var11 * 0.6F - 0.7F;
            if (var13 < 0.0F) {
                var13 = 0.0F;
            }

            if (var14 < 0.0F) {
                var14 = 0.0F;
            }

            var1.a("reddust", var5, var7, var9, var12, var13, var14);
        }
    }

    @Environment(EnvType.CLIENT)
    public static boolean e(ahw var0, cw var1) {
        return f(var0, var1, null);
    }

    @Environment(EnvType.CLIENT)
    public static boolean f(ahw var0, cw var1, de var2) {
        aju var3 = var0.c(var1);
        if (var3 == ajz.af) {
            return true;
        }

        if (!ajz.aR.e(var3)) {
            return var3.e() && var2 != null;
        }

        int var4 = var0.g(var1) & 3;
        de var5 = de.b(var4);
        return var5 == var2 || var5.c() == var2;
    }

    public static boolean f(ahw var0, cw var1) {
        return f(var0, var1, null);
    }

    @Environment(EnvType.SERVER)
    public static boolean h(ahw var0, cw var1, de var2) {
        if (g(var0, var1, var2)) {
            return true;
        } else {
            return var0.c(var1) == ajz.aS ? de.b(var0.g(var1) & 3) == var2 : false;
        }
    }

    public static boolean g(ahw var0, cw var1, de var2) {
        if (f(var0, var1, var2)) {
            return true;
        } else {
            return var0.c(var1) == ajz.aS ? de.b(var0.g(var1) & 3) == var2 : false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.ax;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = var1.a(this.N() + "_" + "cross");
        this.N = var1.a(this.N() + "_" + "line");
        this.O = var1.a(this.N() + "_" + "cross_overlay");
        this.P = var1.a(this.N() + "_" + "line_overlay");
        this.L = this.M;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }

    @Environment(EnvType.CLIENT)
    public static qu e(String var0) {
        if (var0.equals("cross")) {
            return ajz.af.M;
        } else if (var0.equals("line")) {
            return ajz.af.N;
        } else if (var0.equals("cross_overlay")) {
            return ajz.af.O;
        } else {
            return var0.equals("line_overlay") ? ajz.af.P : null;
        }
    }
}

