import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alg extends aju {
    public alg() {
        super(ayc.D);
        this.a(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        var1.a(var2, this, this.a(var1));
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        var1.a(var2, this, this.a(var1));
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        this.l(var1, var2);
    }

    private void l(ahn var1, cw var2) {
        if (alo.l(var1, var2.b()) && var2.o() >= 0) {
            byte var3 = 32;
            if (!alo.M && var1.a(var2.a(-var3, -var3, -var3), var2.a(var3, var3, var3))) {
                xi var5 = new xi(var1, var2.n() + 0.5F, var2.o() + 0.5F, var2.p() + 0.5F, this);
                var1.d(var5);
            } else {
                var1.h(var2);
                cw var4 = var2;

                while (alo.l(var1, var4) && var4.o() > 0) {
                    var4 = var4.b();
                }

                if (var4.o() > 0) {
                    var1.d(var4, this, 0, 2);
                }
            }
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        this.m(var1, var2);
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, zh var3) {
        this.m(var1, var2);
    }

    private void m(ahn var1, cw var2) {
        if (var1.c(var2) == this) {
            for (int var3 = 0; var3 < 1000; var3++) {
                cw var4 = var2.a(var1.r.nextInt(16) - var1.r.nextInt(16), var1.r.nextInt(8) - var1.r.nextInt(8), var1.r.nextInt(16) - var1.r.nextInt(16));
                if (var1.c(var4).J == ayc.a) {
                    if (!var1.C) {
                        var1.d(var4, this, var1.g(var2), 2);
                        var1.h(var2);
                    } else {
                        short var5 = 128;

                        for (int var6 = 0; var6 < var5; var6++) {
                            double var7 = var1.r.nextDouble();
                            float var9 = (var1.r.nextFloat() - 0.5F) * 0.2F;
                            float var10 = (var1.r.nextFloat() - 0.5F) * 0.2F;
                            float var11 = (var1.r.nextFloat() - 0.5F) * 0.2F;
                            double var12 = var4.n() + (var2.n() - var4.n()) * var7 + (var1.r.nextDouble() - 0.5) * 1.0 + 0.5;
                            double var14 = var4.o() + (var2.o() - var4.o()) * var7 + var1.r.nextDouble() * 1.0 - 0.5;
                            double var16 = var4.p() + (var2.p() - var4.p()) * var7 + (var1.r.nextDouble() - 0.5) * 1.0 + 0.5;
                            var1.a("portal", var12, var14, var16, var9, var10, var11);
                        }
                    }

                    return;
                }
            }
        }
    }

    @Override
    public int a(ahn var1) {
        return 5;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return true;
    }

    @Override
    public int b() {
        return 27;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.d(0);
    }
}

