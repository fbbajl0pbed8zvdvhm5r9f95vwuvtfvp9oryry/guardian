import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akg extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;

    protected akg() {
        super(ayc.A);
        this.a(true);
        this.a(ace.c);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        cw var4 = var2.a();
        if (var1.d(var4)) {
            int var5 = 1;

            while (var1.c(var2.c(var5)) == this) {
                var5++;
            }

            if (var5 < 3) {
                int var6 = var1.g(var2);
                if (var6 == 15) {
                    var1.b(var4, this);
                    var1.a(var2, 0, 4);
                    this.a(var1, var4, this);
                } else {
                    var1.a(var2, var6 + 1, 4);
                }
            }
        }
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        float var3 = 0.0625F;
        return new bbd(var2.n() + var3, var2.o(), var2.p() + var3, var2.n() + 1 - var3, var2.o() + 1 - var3, var2.p() + 1 - var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        float var3 = 0.0625F;
        return new bbd(var2.n() + var3, var2.o(), var2.p() + var3, var2.n() + 1 - var3, var2.o() + 1, var2.p() + 1 - var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.a;
        } else {
            return var1 == de.a ? this.b : this.L;
        }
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
    public int b() {
        return 13;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return !super.b(var1, var2) ? false : this.i(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!this.i(var1, var2)) {
            var1.a(var2, true);
        }
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        if (var1.c(var2.e()).o().a()) {
            return false;
        }

        if (var1.c(var2.f()).o().a()) {
            return false;
        }

        if (var1.c(var2.c()).o().a()) {
            return false;
        }

        if (var1.c(var2.d()).o().a()) {
            return false;
        }

        aju var3 = var1.c(var2.b());
        return var3 == ajz.aF || var3 == ajz.m;
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        var3.a(ri.g, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.a = var1.a(this.N() + "_top");
        this.b = var1.a(this.N() + "_bottom");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

