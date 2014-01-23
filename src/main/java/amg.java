import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amg extends amb {
    public amg() {
        super("ice", ayc.w, false);
        this.K = 0.98F;
        this.a(true);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.d;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return super.a(var1, var2, de.a(1 - var3.a()));
    }

    @Override
    public void a(ahn var1, zh var2, cw var3, int var4) {
        var2.a(pg.C[aju.b(this)], 1);
        var2.a(0.025F);
        if (this.E() && agf.e(var2)) {
            ado var7 = this.i(var4);
            if (var7 != null) {
                this.a(var1, var3, var7);
            }
        } else {
            if (var1.s.o()) {
                var1.h(var3);
                return;
            }

            int var5 = agf.f(var2);
            this.b(var1, var3, var4, var5);
            ayc var6 = var1.c(var3.b()).o();
            if (var6.c() || var6.d()) {
                var1.b(var3, ajz.i);
            }
        }
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (var1.b(ahy.b, var2) > 11 - this.k()) {
            if (var1.s.o()) {
                var1.h(var2);
                return;
            }

            this.b(var1, var2, var1.g(var2), 0);
            var1.b(var2, ajz.j);
        }
    }

    @Override
    public int g() {
        return 0;
    }
}

