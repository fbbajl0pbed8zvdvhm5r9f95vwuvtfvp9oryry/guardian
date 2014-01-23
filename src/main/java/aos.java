import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aos extends aju {
    public static final String[] a = new String[]{"stone", "granite", "graniteSmooth", "diorite", "dioriteSmooth", "andesite", "andesiteSmooth"};
    private static final String[] b = new String[]{
        "stone", "stone_granite", "stone_granite_smooth", "stone_diorite", "stone_diorite_smooth", "stone_andesite", "stone_andesite_smooth"
    };
    @Environment(EnvType.CLIENT)
    private qu[] M;

    public aos() {
        super(ayc.e);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 < 0 || var2 >= this.M.length) {
            var2 = 0;
        }

        return this.M[var2];
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return var1 == 0 ? adm.a(ajz.e) : adm.a(ajz.b);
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
        var3.add(new ado(var1, 1, 6));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = new qu[b.length];

        for (int var2 = 0; var2 < this.M.length; var2++) {
            this.M[var2] = var1.a(b[var2]);
        }
    }
}

