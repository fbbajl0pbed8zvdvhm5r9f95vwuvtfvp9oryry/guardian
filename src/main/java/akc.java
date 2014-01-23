import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akc extends ajo {
    private Random a = new Random();
    @Environment(EnvType.CLIENT)
    private qu b;

    public akc() {
        super(ayc.f);
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public int b() {
        return 25;
    }

    @Override
    public app a(ahn var1, int var2) {
        return new apt();
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        this.a(0.4375F, 0.0F, 0.4375F, 0.5625F, 0.875F, 0.5625F);
        super.a(var1, var2, var3, var4, var5);
        this.f();
        super.a(var1, var2, var3, var4, var5);
    }

    @Override
    public void f() {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        apt var8 = (apt)var1.r(var2);
        if (var8 != null) {
            var3.a(var8);
        }

        return true;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        if (var4.u()) {
            ((apt)var1.r(var2)).a(var4.s());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        double var4 = var2.n() + 0.4F + var3.nextFloat() * 0.2F;
        double var6 = var2.o() + 0.7F + var3.nextFloat() * 0.3F;
        double var8 = var2.p() + 0.4F + var3.nextFloat() * 0.2F;
        var1.a("smoke", var4, var6, var8, 0.0, 0.0, 0.0);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        app var5 = var1.r(var2);
        if (var5 instanceof apt) {
            apt var6 = (apt)var5;

            for (int var7 = 0; var7 < var6.k_(); var7++) {
                ado var8 = var6.a(var7);
                if (var8 != null) {
                    float var9 = this.a.nextFloat() * 0.8F + 0.1F;
                    float var10 = this.a.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.a.nextFloat() * 0.8F + 0.1F;

                    while (var8.b > 0) {
                        int var12 = this.a.nextInt(21) + 10;
                        if (var12 > var8.b) {
                            var12 = var8.b;
                        }

                        var8.b -= var12;
                        xj var13 = new xj(var1, var2.n() + var9, var2.o() + var10, var2.p() + var11, new ado(var8.b(), var12, var8.k()));
                        float var14 = 0.05F;
                        var13.v = this.a.nextGaussian() * var14;
                        var13.w = this.a.nextGaussian() * var14 + 0.2F;
                        var13.x = this.a.nextGaussian() * var14;
                        var1.d(var13);
                    }
                }
            }
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.bt;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.bt;
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        return aac.b((qq)var1.r(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        this.b = var1.a(this.N() + "_base");
    }

    @Environment(EnvType.CLIENT)
    public qu h() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

