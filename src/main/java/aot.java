import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aot extends aju {
    public static final String[] a = new String[]{"default", "mossy", "cracked", "chiseled"};
    public static final String[] b = new String[]{null, "mossy", "cracked", "carved"};
    @Environment(EnvType.CLIENT)
    private qu[] M;

    public aot() {
        super(ayc.e);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 < 0 || var2 >= b.length) {
            var2 = 0;
        }

        return this.M[var2];
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = new qu[b.length];

        for (int var2 = 0; var2 < this.M.length; var2++) {
            String var3 = this.N();
            if (b[var2] != null) {
                var3 = var3 + "_" + b[var2];
            }

            this.M[var2] = var1.a(var3);
        }
    }
}

