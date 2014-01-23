import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alk extends ajo {
    public static boolean a;

    protected alk(ayc var1) {
        super(var1);
        this.a(1.0F);
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqo();
    }

    @Override
    public void a(ahw var1, cw var2) {
        float var3 = 0.0625F;
        this.a(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return var3 != de.a ? false : super.a((ahw)var1, var2, var3);
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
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
    public int a(Random var1) {
        return 0;
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        if (var3.m == null && var3.l == null && !var1.C) {
            var3.c(1);
        }
    }

    @Override
    public int b() {
        return -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        double var4 = var2.n() + var3.nextFloat();
        double var6 = var2.o() + 0.8F;
        double var8 = var2.p() + var3.nextFloat();
        double var10 = 0.0;
        double var12 = 0.0;
        double var14 = 0.0;
        var1.a("smoke", var4, var6, var8, var10, var12, var14);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        if (!a) {
            if (var1.s.r() != 0) {
                var1.h(var2);
            }
        }
    }

    @Override
    public aye f(int var1) {
        return aye.J;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.d(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("portal");
    }
}

