import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ame extends ajo {
    private final Random a = new Random();
    @Environment(EnvType.CLIENT)
    private qu b;
    @Environment(EnvType.CLIENT)
    private qu M;
    @Environment(EnvType.CLIENT)
    private qu N;

    public ame() {
        super(ayc.f);
        this.a(ace.d);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        float var6 = 0.125F;
        this.a(0.0F, 0.0F, 0.0F, var6, 1.0F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var6);
        super.a(var1, var2, var3, var4, var5);
        this.a(1.0F - var6, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        this.a(0.0F, 0.0F, 1.0F - var6, 1.0F, 1.0F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        de var8 = var3.c();
        if (var8 == de.b) {
            var8 = de.a;
        }

        return var8.a();
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqh();
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        super.a(var1, var2, var3, var4);
        if (var4.u()) {
            aqh var5 = e(var1, var2);
            var5.a(var4.s());
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        this.l(var1, var2);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        aqh var8 = e(var1, var2);
        if (var8 != null) {
            var3.a(var8);
        }

        return true;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        this.l(var1, var2);
    }

    private void l(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        de var4 = b(var3);
        boolean var5 = !var1.y(var2);
        boolean var6 = c(var3);
        if (var5 != var6) {
            var1.a(var2, var4.a() | (var5 ? 0 : 8), 4);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        aqh var5 = (aqh)var1.r(var2);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.k_(); var6++) {
                ado var7 = var5.a(var6);
                if (var7 != null) {
                    float var8 = this.a.nextFloat() * 0.8F + 0.1F;
                    float var9 = this.a.nextFloat() * 0.8F + 0.1F;
                    float var10 = this.a.nextFloat() * 0.8F + 0.1F;

                    while (var7.b > 0) {
                        int var11 = this.a.nextInt(21) + 10;
                        if (var11 > var7.b) {
                            var11 = var7.b;
                        }

                        var7.b -= var11;
                        xj var12 = new xj(var1, var2.n() + var8, var2.o() + var9, var2.p() + var10, new ado(var7.b(), var11, var7.k()));
                        if (var7.p()) {
                            var12.f().d((ea)var7.q().b());
                        }

                        float var13 = 0.05F;
                        var12.v = this.a.nextGaussian() * var13;
                        var12.w = this.a.nextGaussian() * var13 + 0.2F;
                        var12.x = this.a.nextGaussian() * var13;
                        var1.d(var12);
                    }
                }
            }

            var1.f(var2, var3);
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public int b() {
        return 38;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var1 == de.b ? this.M : this.b;
    }

    public static de b(int var0) {
        return de.a(var0 & 7);
    }

    public static boolean c(int var0) {
        return (var0 & 8) != 8;
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        return aac.b(e(var1, var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.b = var1.a("hopper_outside");
        this.M = var1.a("hopper_top");
        this.N = var1.a("hopper_inside");
    }

    @Environment(EnvType.CLIENT)
    public static qu e(String var0) {
        if (var0.equals("hopper_outside")) {
            return ajz.bZ.b;
        } else {
            return var0.equals("hopper_inside") ? ajz.bZ.N : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String O() {
        return "hopper";
    }

    public static aqh e(ahw var0, cw var1) {
        return (aqh)var0.r(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.b;
    }
}

