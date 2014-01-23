import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class abw extends adm {
    public abw() {
        this.a(ace.k);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return adp.bn.b_(0);
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        bbe var4 = this.a(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.a == bbf.b) {
            cw var5 = var4.a();
            if (!var2.a(var3, var5)) {
                return var1;
            }

            if (!var3.a(var5, var4.b, var1)) {
                return var1;
            }

            if (var2.c(var5).o() == ayc.h) {
                var1.b--;
                if (var1.b <= 0) {
                    return new ado(adp.bn);
                }

                if (!var3.bm.a(new ado(adp.bn))) {
                    var3.a(new ado(adp.bn, 1, 0), false);
                }
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }
}

