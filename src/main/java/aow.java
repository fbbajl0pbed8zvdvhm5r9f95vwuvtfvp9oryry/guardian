import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aow extends akd implements aka {
    private static final String[] a = new String[]{"deadbush", "tallgrass", "fern"};
    @Environment(EnvType.CLIENT)
    private qu[] b;

    protected aow() {
        super(ayc.l);
        float var1 = 0.4F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 >= this.b.length) {
            var2 = 0;
        }

        return this.b[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int D() {
        double var1 = 0.5;
        double var3 = 1.0;
        return ahm.a(var1, var3);
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return this.a(var1.c(var2.b()));
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return var2.nextInt(8) == 0 ? adp.N : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int h(int var1) {
        return var1 == 0 ? 16777215 : ahm.a(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        return var3 == 0 ? 16777215 : var1.a(var2).b(var2);
    }

    @Override
    public int a(int var1, Random var2) {
        return 1 + var2.nextInt(var1 * 2 + 1);
    }

    @Override
    public void a(ahn var1, zh var2, cw var3, int var4) {
        if (!var1.C && var2.bG() != null && var2.bG().b() == adp.aZ) {
            var2.a(pg.C[aju.b(this)], 1);
            this.a(var1, var3, new ado(ajz.H, 1, var4));
        } else {
            super.a(var1, var2, var3, var4);
        }
    }

    @Override
    public int j(ahn var1, cw var2) {
        return var1.g(var2);
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        int var4 = var1.g(var2);
        return var4 != 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 1; var4 < 3; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.b = new qu[a.length];

        for (int var2 = 0; var2 < this.b.length; var2++) {
            this.b[var2] = var1.a(a[var2]);
        }
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return true;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        int var4 = var1.g(var3);
        byte var5 = 2;
        if (var4 == 2) {
            var5 = 3;
        }

        if (ajz.cn.b(var1, var3)) {
            ajz.cn.c(var1, var3, var5, 2);
        }
    }
}

