import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apk extends aju {
    public static final String[] a = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};
    @Environment(EnvType.CLIENT)
    private qu[] b;

    public apk() {
        super(ayc.d);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 < 0 || var2 >= this.b.length) {
            var2 = 0;
        }

        return this.b[var2];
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
        var3.add(new ado(var1, 1, 3));
        var3.add(new ado(var1, 1, 4));
        var3.add(new ado(var1, 1, 5));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.b = new qu[a.length];

        for (int var2 = 0; var2 < this.b.length; var2++) {
            this.b[var2] = var1.a(this.N() + "_" + a[var2]);
        }
    }
}

