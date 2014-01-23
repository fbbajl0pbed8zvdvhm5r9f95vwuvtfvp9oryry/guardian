import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class abx extends adm {
    public static final String[] a = new String[]{"pulling_0", "pulling_1", "pulling_2"};
    @Environment(EnvType.CLIENT)
    private qu[] b;

    public abx() {
        this.h = 1;
        this.f(384);
        this.a(ace.j);
    }

    @Override
    public void a(ado var1, ahn var2, zh var3, int var4) {
        boolean var5 = var3.bE.d || agf.a(agd.x.A, var1) > 0;
        if (var5 || var3.bm.b(adp.g)) {
            int var6 = this.d_(var1) - var4;
            float var7 = var6 / 20.0F;
            var7 = (var7 * var7 + var7 * 2.0F) / 3.0F;
            if (var7 < 0.1) {
                return;
            }

            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            zm var8 = new zm(var2, var3, var7 * 2.0F);
            if (var7 == 1.0F) {
                var8.a(true);
            }

            int var9 = agf.a(agd.u.A, var1);
            if (var9 > 0) {
                var8.b(var8.e() + var9 * 0.5 + 0.5);
            }

            int var10 = agf.a(agd.v.A, var1);
            if (var10 > 0) {
                var8.a(var10);
            }

            if (agf.a(agd.w.A, var1) > 0) {
                var8.e(100);
            }

            var1.a(1, var3);
            var2.a((ru)var3, "random.bow", 1.0F, 1.0F / (g.nextFloat() * 0.4F + 1.2F) + var7 * 0.5F);
            if (var5) {
                var8.a = 2;
            } else {
                var3.bm.a(adp.g);
            }

            if (!var2.C) {
                var2.d(var8);
            }
        }
    }

    @Override
    public ado b(ado var1, ahn var2, zh var3) {
        return var1;
    }

    @Override
    public int d_(ado var1) {
        return 72000;
    }

    @Override
    public aes d(ado var1) {
        return aes.e;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (var3.bE.d || var3.bm.b(adp.g)) {
            var3.a(var1, this.d_(var1));
        }

        return var1;
    }

    @Override
    public int c() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.k = var1.a(this.w() + "_standby");
        this.b = new qu[a.length];

        for (int var2 = 0; var2 < this.b.length; var2++) {
            this.b[var2] = var1.a(this.w() + "_" + a[var2]);
        }
    }

    @Environment(EnvType.CLIENT)
    public qu c(int var1) {
        return this.b[var1];
    }
}

