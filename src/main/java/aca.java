import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aca extends adm {
    public aca() {
        this.a(ace.e);
        this.e(1);
        this.f(25);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean f() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean g() {
        return true;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (var3.an() && var3.m instanceof wn) {
            wn var4 = (wn)var3.m;
            if (var4.cb().h() && var1.l() - var1.k() >= 7) {
                var4.cb().g();
                var1.a(7, var3);
                if (var1.b == 0) {
                    ado var5 = new ado(adp.aM);
                    var5.d(var1.d);
                    return var5;
                }
            }
        }

        return var1;
    }
}

