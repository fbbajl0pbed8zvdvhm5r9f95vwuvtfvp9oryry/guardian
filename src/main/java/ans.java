import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ans extends aju {
    private boolean a;

    public ans(boolean var1) {
        super(ayc.e);
        if (var1) {
            this.a(true);
        }

        this.a = var1;
    }

    @Override
    public int a(ahn var1) {
        return 30;
    }

    @Override
    public void a(ahn var1, cw var2, zh var3) {
        this.l(var1, var2);
        super.a(var1, var2, var3);
    }

    @Override
    public void b(ahn var1, cw var2, ru var3) {
        this.l(var1, var2);
        super.b(var1, var2, var3);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        this.l(var1, var2);
        return super.a(var1, var2, var3, var4, var5, var6, var7);
    }

    private void l(ahn var1, cw var2) {
        this.m(var1, var2);
        if (this == ajz.ax) {
            var1.b(var2, ajz.ay);
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (this == ajz.ay) {
            var1.b(var2, ajz.ax);
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.ax;
    }

    @Override
    public int a(int var1, Random var2) {
        return this.a(var2) + var2.nextInt(var1 + 1);
    }

    @Override
    public int a(Random var1) {
        return 4 + var1.nextInt(2);
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        super.a(var1, var2, var3, var4, var5);
        if (this.a(var3, var1.r, var5) != adm.a(this)) {
            int var6 = 1 + var1.r.nextInt(5);
            this.c(var1, var2, var6);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (this.a) {
            this.m(var1, var2);
        }
    }

    private void m(ahn var1, cw var2) {
        Random var3 = var1.r;
        double var4 = 0.0625;

        for (int var6 = 0; var6 < 6; var6++) {
            double var7 = var2.n() + var3.nextFloat();
            double var9 = var2.o() + var3.nextFloat();
            double var11 = var2.p() + var3.nextFloat();
            if (var6 == 0 && !var1.c(var2.a()).c()) {
                var9 = var2.o() + 1 + var4;
            }

            if (var6 == 1 && !var1.c(var2.b()).c()) {
                var9 = var2.o() + 0 - var4;
            }

            if (var6 == 2 && !var1.c(var2.d()).c()) {
                var11 = var2.p() + 1 + var4;
            }

            if (var6 == 3 && !var1.c(var2.c()).c()) {
                var11 = var2.p() + 0 - var4;
            }

            if (var6 == 4 && !var1.c(var2.f()).c()) {
                var7 = var2.n() + 1 + var4;
            }

            if (var6 == 5 && !var1.c(var2.e()).c()) {
                var7 = var2.n() + 0 - var4;
            }

            if (var7 < var2.n() || var7 > var2.n() + 1 || var9 < 0.0 || var9 > var2.o() + 1 || var11 < var2.p() || var11 > var2.p() + 1) {
                var1.a("reddust", var7, var9, var11, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected ado i(int var1) {
        return new ado(ajz.ax);
    }
}

