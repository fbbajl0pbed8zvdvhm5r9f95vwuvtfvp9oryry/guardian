import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ada extends adm {
    public ada() {
        this.a(ace.f);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean e(ado var1) {
        return true;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (!var3.bE.d) {
            var1.b--;
        }

        var2.a((ru)var3, "random.bow", 0.5F, 0.4F / (g.nextFloat() * 0.4F + 0.8F));
        if (!var2.C) {
            var2.d(new zx(var2, var3));
        }

        return var1;
    }
}

