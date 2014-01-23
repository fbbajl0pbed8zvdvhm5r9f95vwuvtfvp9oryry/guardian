import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alu extends ajo {
    public alu() {
        super(ayc.q);
        this.f();
    }

    @Override
    public void f() {
        float var1 = 0.375F;
        float var2 = var1 / 2.0F;
        this.a(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var1, 0.5F + var2);
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public int b() {
        return 33;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        ado var8 = var3.bm.j();
        if (var8 != null && var8.b() instanceof abs) {
            aqe var9 = this.l(var1, var2);
            if (var9 == null) {
                return false;
            }

            if (var9.a() != null) {
                return false;
            }

            aju var10 = aju.a(var8.b());
            if (!this.a(var10, var8.k())) {
                return false;
            }

            var9.a(var8.b(), var8.k());
            var9.f();
            if (!var1.a(var2, var8.k(), 2)) {
                var1.i(var2);
            }

            if (!var3.bE.d && --var8.b <= 0) {
                var3.bm.a(var3.bm.c, null);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean a(aju var1, int var2) {
        return var1 == ajz.N || var1 == ajz.O || var1 == ajz.aF || var1 == ajz.P || var1 == ajz.Q || var1 == ajz.g || var1 == ajz.I
            ? true
            : var1 == ajz.H && var2 == 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        aqe var3 = this.l(var1, var2);
        return var3 != null && var3.a() != null ? var3.a() : adp.bE;
    }

    @Override
    public int j(ahn var1, cw var2) {
        aqe var3 = this.l(var1, var2);
        return var3 != null && var3.a() != null ? var3.b() : 0;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return super.b(var1, var2) && ahn.a(var1, var2.b());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean K() {
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!ahn.a(var1, var2.b())) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        aqe var5 = this.l(var1, var2);
        if (var5 != null && var5.a() != null) {
            this.a(var1, var2, new ado(var5.a(), 1, var5.b()));
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public void a(ahn var1, cw var2, int var3, zh var4) {
        super.a(var1, var2, var3, var4);
        if (var4.bE.d) {
            aqe var5 = this.l(var1, var2);
            if (var5 != null) {
                var5.a(adm.d(0), 0);
            }
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.bE;
    }

    private aqe l(ahn var1, cw var2) {
        app var3 = var1.r(var2);
        return var3 != null && var3 instanceof aqe ? (aqe)var3 : null;
    }

    @Override
    public app a(ahn var1, int var2) {
        aju var3 = null;
        byte var4 = 0;
        switch (var2) {
            case 1:
                var3 = ajz.O;
                var4 = 0;
                break;
            case 2:
                var3 = ajz.N;
                break;
            case 3:
                var3 = ajz.g;
                var4 = 0;
                break;
            case 4:
                var3 = ajz.g;
                var4 = 1;
                break;
            case 5:
                var3 = ajz.g;
                var4 = 2;
                break;
            case 6:
                var3 = ajz.g;
                var4 = 3;
                break;
            case 7:
                var3 = ajz.Q;
                break;
            case 8:
                var3 = ajz.P;
                break;
            case 9:
                var3 = ajz.aF;
                break;
            case 10:
                var3 = ajz.I;
                break;
            case 11:
                var3 = ajz.H;
                var4 = 2;
                break;
            case 12:
                var3 = ajz.g;
                var4 = 4;
                break;
            case 13:
                var3 = ajz.g;
                var4 = 5;
        }

        return new aqe(adm.a(var3), var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

