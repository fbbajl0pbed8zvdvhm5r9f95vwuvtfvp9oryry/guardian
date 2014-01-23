import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aph extends akd {
    protected aph() {
        float var1 = 0.5F;
        float var2 = 0.015625F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
        this.a(ace.c);
    }

    @Override
    public int b() {
        return 23;
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        if (var5 == null || !(var5 instanceof xh)) {
            super.a(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return new bbd(var2.n() + this.B, var2.o() + this.C, var2.p() + this.D, var2.n() + this.E, var2.o() + this.F, var2.p() + this.G);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int D() {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int h(int var1) {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        return 2129968;
    }

    @Override
    protected boolean a(aju var1) {
        return var1 == ajz.j;
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return var2.o() >= 0 && var2.o() < 256 ? var1.c(var2.b()).o() == ayc.h && var1.g(var2.b()) == 0 : false;
    }
}

