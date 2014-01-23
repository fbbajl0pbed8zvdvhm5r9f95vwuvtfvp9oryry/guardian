import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aet extends acc {
    public aet(aju var1) {
        super(var1, false);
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

            cw var6 = var5.a();
            if (var2.c(var5).o() == ayc.h && var2.g(var5) == 0 && var2.d(var6)) {
                var2.b(var6, ajz.bi);
                if (!var3.bE.d) {
                    var1.b--;
                }
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        return ajz.bi.h(var1.k());
    }
}

