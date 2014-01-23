import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akq extends akz implements aln {
    public akq(boolean var1) {
        super(var1);
        this.A = true;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.bS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.bS;
    }

    @Override
    protected int b(int var1) {
        return 2;
    }

    @Override
    protected akz h() {
        return ajz.bV;
    }

    @Override
    protected akz P() {
        return ajz.bU;
    }

    @Override
    public int b() {
        return 37;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        boolean var3 = this.a || (var2 & 8) != 0;
        if (var1 == de.a) {
            return var3 ? ajz.aA.c(var1) : ajz.az.c(var1);
        } else if (var1 == de.b) {
            return var3 ? ajz.bV.L : this.L;
        } else {
            return ajz.T.c(de.b);
        }
    }

    @Override
    protected boolean c(int var1) {
        return this.a || (var1 & 8) != 0;
    }

    @Override
    protected int a(ahw var1, cw var2, int var3) {
        return this.e(var1, var2).a();
    }

    private int i(ahn var1, cw var2, int var3) {
        return !this.d(var3) ? this.g(var1, var2, var3) : Math.max(this.g(var1, var2, var3) - this.c((ahw)var1, var2, var3), 0);
    }

    public boolean d(int var1) {
        return (var1 & 4) == 4;
    }

    @Override
    protected boolean a(ahn var1, cw var2, int var3) {
        int var4 = this.g(var1, var2, var3);
        if (var4 >= 15) {
            return true;
        }

        if (var4 == 0) {
            return false;
        }

        int var5 = this.c((ahw)var1, var2, var3);
        return var5 == 0 ? true : var4 >= var5;
    }

    @Override
    protected int g(ahn var1, cw var2, int var3) {
        int var4 = super.g(var1, var2, var3);
        de var5 = k(var3);
        cw var6 = var2.a(var5);
        aju var7 = var1.c(var6);
        if (var7.M()) {
            var4 = var7.f(var1, var6, var5.c().b());
        } else if (var4 < 15 && var7.r()) {
            var6 = var6.a(var5);
            var7 = var1.c(var6);
            if (var7.M()) {
                var4 = var7.f(var1, var6, var5.c().b());
            } else if (var7 == ajz.a) {
                sp var8 = this.a(var1, var5, var6);
                if (var8 != null) {
                    var4 = var8.l();
                }
            }
        }

        return var4;
    }

    private sp a(ahn var1, de var2, cw var3) {
        List var4 = var1.a(sp.class, new bbd(var3.n(), var3.o(), var3.p(), var3.n() + 1, var3.o() + 1, var3.p() + 1), new akr(this, var2));
        return var4.size() == 1 ? (sp)var4.get(0) : null;
    }

    public apy e(ahw var1, cw var2) {
        return (apy)var1.r(var2);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        int var8 = var1.g(var2);
        boolean var9 = this.a | (var8 & 8) != 0;
        boolean var10 = !this.d(var8);
        int var11 = var10 ? 4 : 0;
        var11 |= var9 ? 8 : 0;
        var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "random.click", 0.3F, var10 ? 0.55F : 0.5F);
        var1.a(var2, var11 | var8 & 3, 2);
        this.c(var1, var2, var1.r);
        return true;
    }

    @Override
    protected void b(ahn var1, cw var2, aju var3) {
        if (!var1.a(var2, this)) {
            int var4 = var1.g(var2);
            int var5 = this.i(var1, var2, var4);
            int var6 = this.e(var1, var2).a();
            if (var5 != var6 || this.c(var4) != this.a(var1, var2, var4)) {
                if (this.h(var1, var2, var4)) {
                    var1.a(var2, this, this.b(0), -1);
                } else {
                    var1.a(var2, this, this.b(0), 0);
                }
            }
        }
    }

    private void c(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2);
        int var5 = this.i(var1, var2, var4);
        int var6 = this.e(var1, var2).a();
        this.e(var1, var2).a(var5);
        if (var6 != var5 || !this.d(var4)) {
            boolean var7 = this.a(var1, var2, var4);
            boolean var8 = this.a || (var4 & 8) != 0;
            if (var8 && !var7) {
                var1.a(var2, var4 & -9, 2);
            } else if (!var8 && var7) {
                var1.a(var2, var4 | 8, 2);
            }

            this.l(var1, var2);
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (this.a) {
            int var4 = var1.g(var2);
            var1.d(var2, this.P(), var4 | 8, 4);
        }

        this.c(var1, var2, var3);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        var1.a(var2, this.a(var1, 0));
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        super.a(var1, var2, var3, var4);
        var1.s(var2);
        this.l(var1, var2);
    }

    @Override
    public boolean a(ahn var1, cw var2, int var3, int var4) {
        super.a(var1, var2, var3, var4);
        app var5 = var1.r(var2);
        return var5 != null ? var5.d(var3, var4) : false;
    }

    @Override
    public app a(ahn var1, int var2) {
        return new apy();
    }
}

