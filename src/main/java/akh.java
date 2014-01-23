import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akh extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;
    @Environment(EnvType.CLIENT)
    private qu M;

    protected akh() {
        super(ayc.F);
        this.a(true);
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        this.a(var5, 0.0F, var4, 1.0F - var4, var6, 1.0F - var4);
    }

    @Override
    public void f() {
        float var1 = 0.0625F;
        float var2 = 0.5F;
        this.a(var1, 0.0F, var1, 1.0F - var1, var2, 1.0F - var1);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        return new bbd(var2.n() + var5, var2.o(), var2.p() + var4, var2.n() + 1 - var4, var2.o() + var6 - var4, var2.p() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        return new bbd(var2.n() + var5, var2.o(), var2.p() + var4, var2.n() + 1 - var4, var2.o() + var6 - var4, var2.p() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.a;
        } else if (var1 == de.a) {
            return this.b;
        } else {
            return var2 > 0 && var1 == de.e ? this.M : this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.M = var1.a(this.N() + "_inner");
        this.a = var1.a(this.N() + "_top");
        this.b = var1.a(this.N() + "_bottom");
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        this.b(var1, var2, var3);
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, zh var3) {
        this.b(var1, var2, var3);
    }

    private void b(ahn var1, cw var2, zh var3) {
        if (var3.g(false)) {
            var3.bS().a(2, 0.1F);
            int var4 = var1.g(var2) + 1;
            if (var4 >= 6) {
                var1.h(var2);
            } else {
                var1.a(var2, var4, 2);
            }
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return !super.b(var1, var2) ? false : this.i(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!this.i(var1, var2)) {
            var1.h(var2);
        }
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return var1.c(var2.b()).o().a();
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.aU;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

