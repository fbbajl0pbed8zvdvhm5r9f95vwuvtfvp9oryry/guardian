import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alf extends akd implements aka {
    public static final String[] a = new String[]{"sunflower", "syringa", "grass", "fern", "rose", "paeonia"};
    @Environment(EnvType.CLIENT)
    private qu[] M;
    @Environment(EnvType.CLIENT)
    private qu[] N;
    @Environment(EnvType.CLIENT)
    public qu[] b;

    public alf() {
        super(ayc.k);
        this.c(0.0F);
        this.a(h);
        this.c("doublePlant");
    }

    @Override
    public int b() {
        return 40;
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public int e(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        return !c(var3) ? var3 & 7 : var1.g(var2.b()) & 7;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return super.b(var1, var2) && var1.d(var2.a());
    }

    @Override
    protected void l(ahn var1, cw var2) {
        if (!this.i(var1, var2)) {
            int var3 = var1.g(var2);
            if (!c(var3)) {
                this.b(var1, var2, var3, 0);
                if (var1.c(var2.a()) == this) {
                    var1.d(var2.a(), ajz.a, 0, 2);
                }
            }

            var1.d(var2, ajz.a, 0, 2);
        }
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        return c(var3) ? var1.c(var2.b()) == this : var1.c(var2.a()) == this && super.i(var1, var2);
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        if (c(var1)) {
            return null;
        }

        int var4 = d(var1);
        return var4 != 3 && var4 != 2 ? adm.a(this) : null;
    }

    @Override
    public int a(int var1) {
        return c(var1) ? 0 : var1 & 7;
    }

    public static boolean c(int var0) {
        return (var0 & 8) != 0;
    }

    public static int d(int var0) {
        return var0 & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return !c(var2) && var2 < this.M.length ? this.M[var2 & 7] : this.M[0];
    }

    @Environment(EnvType.CLIENT)
    public qu a(boolean var1, int var2) {
        return !var1 && var2 < this.N.length ? this.M[var2] : this.N[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        int var3 = this.e(var1, var2);
        return var3 != 2 && var3 != 3 ? 16777215 : var1.a(var2).b(var2);
    }

    public void c(ahn var1, cw var2, int var3, int var4) {
        var1.d(var2, this, var3, var4);
        var1.d(var2.a(), this, 8, var4);
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = ((py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.d(var2.a(), this, 8 | var5, 2);
    }

    @Override
    public void a(ahn var1, zh var2, cw var3, int var4) {
        if (var1.C || var2.bG() == null || var2.bG().b() != adp.aZ || c(var4) || !this.b(var1, var3, var4, var2)) {
            super.a(var1, var2, var3, var4);
        }
    }

    @Override
    public void a(ahn var1, cw var2, int var3, zh var4) {
        if (c(var3)) {
            if (var1.c(var2.b()) == this) {
                if (!var4.bE.d) {
                    int var5 = var1.g(var2.b());
                    int var6 = d(var5);
                    if (var6 != 3 && var6 != 2) {
                        var1.a(var2.b(), true);
                    } else {
                        if (!var1.C && var4.bG() != null && var4.bG().b() == adp.aZ) {
                            this.b(var1, var2, var5, var4);
                        }

                        var1.h(var2.b());
                    }
                } else {
                    var1.h(var2.b());
                }
            }
        } else if (var4.bE.d && var1.c(var2.a()) == this) {
            var1.d(var2.a(), ajz.a, 0, 2);
        }

        super.a(var1, var2, var3, var4);
    }

    private boolean b(ahn var1, cw var2, int var3, zh var4) {
        int var5 = d(var3);
        if (var5 != 3 && var5 != 2) {
            return false;
        }

        var4.a(pg.C[aju.b(this)], 1);
        byte var6 = 1;
        if (var5 == 3) {
            var6 = 2;
        }

        this.a(var1, var2, new ado(ajz.H, 2, var6));
        return true;
    }

    @Override
    public int j(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        return c(var3) ? d(var1.g(var2.b())) : d(var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = new qu[a.length];
        this.N = new qu[a.length];

        for (int var2 = 0; var2 < this.M.length; var2++) {
            this.M[var2] = var1.a("double_plant_" + a[var2] + "_bottom");
            this.N[var2] = var1.a("double_plant_" + a[var2] + "_top");
        }

        this.b = new qu[2];
        this.b[0] = var1.a("double_plant_sunflower_front");
        this.b[1] = var1.a("double_plant_sunflower_back");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < this.M.length; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        int var4 = this.e(var1, var2);
        return var4 != 2 && var4 != 3;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return true;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        int var4 = this.e(var1, var3);
        this.a(var1, var3, new ado(this, 1, var4));
    }
}

