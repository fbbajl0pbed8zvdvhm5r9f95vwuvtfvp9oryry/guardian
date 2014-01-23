import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ane extends amp {
    public static final String[] M = new String[]{"oak", "spruce", "birch", "jungle"};

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
        var3.add(new ado(var1, 1, 2));
        var3.add(new ado(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = new qu[M.length];
        this.b = new qu[M.length];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.a(this.N() + "_" + M[var2]);
            this.b[var2] = var1.a(this.N() + "_" + M[var2] + "_top");
        }
    }
}

