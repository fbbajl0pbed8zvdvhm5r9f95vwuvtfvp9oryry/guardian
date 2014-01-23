import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aod extends aju {
    public static final String[] a = new String[]{"default", "chiseled", "smooth"};
    private static final String[] b = new String[]{"normal", "carved", "smooth"};
    @Environment(EnvType.CLIENT)
    private qu[] M;
    @Environment(EnvType.CLIENT)
    private qu N;
    @Environment(EnvType.CLIENT)
    private qu O;

    public aod() {
        super(ayc.e);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 != de.b && (var1 != de.a || var2 != 1 && var2 != 2)) {
            if (var1 == de.a) {
                return this.O;
            }

            if (var2 < 0 || var2 >= this.M.length) {
                var2 = 0;
            }

            return this.M[var2];
        } else {
            return this.N;
        }
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
        var3.add(new ado(var1, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = new qu[b.length];

        for (int var2 = 0; var2 < this.M.length; var2++) {
            this.M[var2] = var1.a(this.N() + "_" + b[var2]);
        }

        this.N = var1.a(this.N() + "_top");
        this.O = var1.a(this.N() + "_bottom");
    }
}

