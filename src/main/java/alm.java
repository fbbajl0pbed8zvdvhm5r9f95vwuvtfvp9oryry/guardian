import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alm extends ajo {
    protected alm() {
        super(ayc.e);
        this.a(ace.c);
        this.a(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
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
        return 22;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(ajz.Z);
    }

    @Override
    public int a(Random var1) {
        return 8;
    }

    @Override
    protected boolean E() {
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        de var5 = de.a;
        int var6 = py.c(var3.y * 4.0F / 360.0F + 0.5) & 3;
        if (var6 == 0) {
            var5 = de.c;
        }

        if (var6 == 1) {
            var5 = de.f;
        }

        if (var6 == 2) {
            var5 = de.d;
        }

        if (var6 == 3) {
            var5 = de.e;
        }

        var1.a(var2, var5.a(), 2);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        abh var8 = var3.bV();
        aqd var9 = (aqd)var1.r(var2);
        if (var8 == null || var9 == null) {
            return true;
        }

        if (var1.c(var2.a()).r()) {
            return true;
        }

        if (var1.C) {
            return true;
        }

        var8.a(var9);
        var3.a(var8);
        return true;
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqd();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        for (int var4 = 0; var4 < 3; var4++) {
            double var5 = var2.n() + var3.nextFloat();
            double var7 = var2.o() + var3.nextFloat();
            double var9 = var2.p() + var3.nextFloat();
            double var11 = 0.0;
            double var13 = 0.0;
            double var15 = 0.0;
            int var17 = var3.nextInt(2) * 2 - 1;
            int var18 = var3.nextInt(2) * 2 - 1;
            var11 = (var3.nextFloat() - 0.5) * 0.125;
            var13 = (var3.nextFloat() - 0.5) * 0.125;
            var15 = (var3.nextFloat() - 0.5) * 0.125;
            var9 = var2.p() + 0.5 + 0.25 * var18;
            var15 = var3.nextFloat() * 1.0F * var18;
            var5 = var2.n() + 0.5 + 0.25 * var17;
            var11 = var3.nextFloat() * 1.0F * var17;
            var1.a("portal", var5, var7, var9, var11, var13, var15);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("obsidian");
    }
}

