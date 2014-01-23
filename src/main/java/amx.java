import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amx extends akd {
    @Environment(EnvType.CLIENT)
    private qu[] a;

    protected amx() {
        this.a(true);
        float var1 = 0.5F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.a((ace)null);
    }

    @Override
    protected boolean a(aju var1) {
        return var1 == ajz.aM;
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return this.a(var1.c(var2.b()));
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2);
        if (var4 < 3 && var3.nextInt(10) == 0) {
            var1.a(var2, ++var4, 2);
        }

        super.b(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 >= 3) {
            return this.a[2];
        } else {
            return var2 > 0 ? this.a[1] : this.a[0];
        }
    }

    @Override
    public int b() {
        return 6;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        if (!var1.C) {
            int var6 = 1;
            if (var3 >= 3) {
                var6 = 2 + var1.r.nextInt(3);
                if (var5 > 0) {
                    var6 += var1.r.nextInt(var5 + 1);
                }
            }

            for (int var7 = 0; var7 < var6; var7++) {
                this.a(var1, var2, new ado(adp.bm));
            }
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.bm;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = new qu[3];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.a(this.N() + "_stage_" + var2);
        }
    }
}

