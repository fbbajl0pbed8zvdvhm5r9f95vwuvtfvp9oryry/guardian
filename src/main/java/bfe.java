import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bfe extends bdw {
    public bfe(bfd var1) {
        super(var1.k, var1.l, var1.m, 32, var1.m - 64, 36);
        this.k = var1;
    }

    @Override
    protected int b() {
        return bfd.a(this.k).size();
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
        bfd.a(this.k, var1);
        boolean var5 = bfd.b(this.k) >= 0 && bfd.b(this.k) < this.b();
        bfd.c(this.k).l = var5;
        bfd.d(this.k).l = var5;
        bfd.e(this.k).l = var5;
        bfd.f(this.k).l = var5;
        if (var2 && var5) {
            this.k.e(var1);
        }
    }

    @Override
    protected boolean a(int var1) {
        return var1 == bfd.b(this.k);
    }

    @Override
    protected int e() {
        return bfd.a(this.k).size() * 36;
    }

    @Override
    protected void a() {
        this.k.s_();
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        bao var8 = (bao)bfd.a(this.k).get(var1);
        String var9 = var8.b();
        if (var9 == null || py.a(var9)) {
            var9 = bfd.g(this.k) + " " + (var1 + 1);
        }

        String var10 = var8.a();
        var10 = var10 + " (" + bfd.h(this.k).format(new Date(var8.e()));
        var10 = var10 + ")";
        String var11 = "";
        if (var8.d()) {
            var11 = bfd.i(this.k) + " " + var11;
        } else {
            var11 = bfd.j(this.k)[var8.f().a()];
            if (var8.g()) {
                var11 = a.e + bxe.a("gameMode.hardcore") + a.v;
            }

            if (var8.h()) {
                var11 = var11 + ", " + bxe.a("selectWorld.cheats");
            }
        }

        this.k.b(this.k.q, var9, var2 + 2, var3 + 1, 16777215);
        this.k.b(this.k.q, var10, var2 + 2, var3 + 12, 8421504);
        this.k.b(this.k.q, var11, var2 + 2, var3 + 12 + 10, 8421504);
    }
}

