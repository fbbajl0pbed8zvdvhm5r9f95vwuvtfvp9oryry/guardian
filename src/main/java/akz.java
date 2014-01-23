import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class akz extends alb {
    protected final boolean a;

    protected akz(boolean var1) {
        super(ayc.q);
        this.a = var1;
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return !ahn.a(var1, var2.b()) ? false : super.b(var1, var2);
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return !ahn.a(var1, var2.b()) ? false : super.i(var1, var2);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2);
        if (!this.b((ahw)var1, var2, var4)) {
            boolean var5 = this.a(var1, var2, var4);
            if (this.a && !var5) {
                var1.d(var2, this.P(), var4, 2);
            } else if (!this.a) {
                var1.d(var2, this.h(), var4, 2);
                if (!var5) {
                    var1.a(var2, this.h(), this.j(var4), -1);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.a) {
            return this.a ? ajz.aA.c(var1) : ajz.az.c(var1);
        } else {
            return var1 == de.b ? this.L : ajz.T.c(de.b);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return var3 != de.a && var3 != de.b;
    }

    @Override
    public int b() {
        return 36;
    }

    protected boolean c(int var1) {
        return this.a;
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        return this.b(var1, var2, var3);
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        int var4 = var1.g(var2);
        if (!this.c(var4)) {
            return 0;
        } else {
            int var5 = k(var4).b();
            if (de.b(var5) == de.d && var3 == de.d) {
                return this.a(var1, var2, var4);
            } else if (de.b(var5) == de.e && var3 == de.e) {
                return this.a(var1, var2, var4);
            } else if (de.b(var5) == de.c && var3 == de.c) {
                return this.a(var1, var2, var4);
            } else {
                return de.b(var5) == de.f && var3 == de.f ? this.a(var1, var2, var4) : 0;
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!this.i(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
            var1.d(var2.f(), this);
            var1.d(var2.e(), this);
            var1.d(var2.d(), this);
            var1.d(var2.c(), this);
            var1.d(var2.b(), this);
            var1.d(var2.a(), this);
        } else {
            this.b(var1, var2, var3);
        }
    }

    protected void b(ahn var1, cw var2, aju var3) {
        int var4 = var1.g(var2);
        if (!this.b((ahw)var1, var2, var4)) {
            boolean var5 = this.a(var1, var2, var4);
            if ((this.a && !var5 || !this.a && var5) && !var1.a(var2, this)) {
                byte var6 = -1;
                if (this.h(var1, var2, var4)) {
                    var6 = -3;
                } else if (this.a) {
                    var6 = -2;
                }

                var1.a(var2, this, this.b(var4), var6);
            }
        }
    }

    public boolean b(ahw var1, cw var2, int var3) {
        return false;
    }

    protected boolean a(ahn var1, cw var2, int var3) {
        return this.g(var1, var2, var3) > 0;
    }

    protected int g(ahn var1, cw var2, int var3) {
        de var4 = k(var3);
        cw var5 = var2.a(var4);
        int var6 = var1.c(var5, var4);
        return var6 >= 15 ? var6 : Math.max(var6, var1.c(var5) == ajz.af ? var1.g(var5) : 0);
    }

    protected int c(ahw var1, cw var2, int var3) {
        switch (k(var3)) {
            case d:
            case c:
                return Math.max(this.f(var1, var2.e(), de.e), this.f(var1, var2.f(), de.f));
            case f:
            case e:
                return Math.max(this.f(var1, var2.d(), de.d), this.f(var1, var2.c(), de.c));
            default:
                return 0;
        }
    }

    @Environment(EnvType.SERVER)
    protected int g(ahw var1, cw var2, de var3) {
        aju var4 = var1.c(var2);
        if (this.a(var4)) {
            return var4 == ajz.af ? var1.g(var2) : var1.a(var2, var3);
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    protected int f(ahw var1, cw var2, de var3) {
        aju var4 = var1.c(var2);
        if (this.a(var4)) {
            return var4 == ajz.af ? var1.g(var2) : var1.a(var2, var3);
        } else {
            return 0;
        }
    }

    @Override
    public boolean e() {
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = ((py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.a(var2, var5, 3);
        boolean var6 = this.a(var1, var2, var5);
        if (var6) {
            var1.a(var2, this, 1);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        this.l(var1, var2);
    }

    protected void l(ahn var1, cw var2) {
        de var3 = k(var1.g(var2));
        cw var4 = var2.a(var3.c());
        var1.e(var4, this);
        var1.a(var4, this, var3);
    }

    @Override
    public void b(ahn var1, cw var2, int var3) {
        if (this.a) {
            var1.d(var2.f(), this);
            var1.d(var2.e(), this);
            var1.d(var2.d(), this);
            var1.d(var2.c(), this);
            var1.d(var2.b(), this);
            var1.d(var2.a(), this);
        }

        super.b(var1, var2, var3);
    }

    @Override
    public boolean c() {
        return false;
    }

    protected boolean a(aju var1) {
        return var1.e();
    }

    protected int a(ahw var1, cw var2, int var3) {
        return 15;
    }

    public static boolean d(aju var0) {
        return ajz.aR.e(var0) || ajz.bU.e(var0);
    }

    public boolean e(aju var1) {
        return var1 == this.h() || var1 == this.P();
    }

    public boolean h(ahn var1, cw var2, int var3) {
        de var4 = k(var3).c();
        cw var5 = var2.a(var4);
        return d(var1.c(var5)) ? k(var1.g(var5)) != var4 : false;
    }

    protected int j(int var1) {
        return this.b(var1);
    }

    protected abstract int b(int i);

    protected abstract akz h();

    protected abstract akz P();

    @Override
    public boolean c(aju var1) {
        return this.e(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

