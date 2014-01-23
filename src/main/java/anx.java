import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anx extends aju {
    protected anx() {
        super(ayc.k);
        float var1 = 0.375F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 1.0F, 0.5F + var1);
        this.a(true);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (var1.c(var2.b()) == ajz.aH || this.l(var1, var2)) {
            if (var1.d(var2.a())) {
                int var4 = 1;

                while (var1.c(var2.c(var4)) == this) {
                    var4++;
                }

                if (var4 < 3) {
                    int var5 = var1.g(var2);
                    if (var5 == 15) {
                        var1.b(var2.a(), this);
                        var1.a(var2, 0, 4);
                    } else {
                        var1.a(var2, var5 + 1, 4);
                    }
                }
            }
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        aju var3 = var1.c(var2.b());
        if (var3 == this) {
            return true;
        } else if (var3 != ajz.c && var3 != ajz.d && var3 != ajz.m) {
            return false;
        } else if (var1.c(var2.e().b()).o() == ayc.h) {
            return true;
        } else if (var1.c(var2.f().b()).o() == ayc.h) {
            return true;
        } else {
            return var1.c(var2.c().b()).o() == ayc.h ? true : var1.c(var2.d().b()).o() == ayc.h;
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        this.l(var1, var2);
    }

    protected final boolean l(ahn var1, cw var2) {
        if (!this.i(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return this.b(var1, var2);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.aE;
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
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.aE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        return var1.a(var2).b(var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

