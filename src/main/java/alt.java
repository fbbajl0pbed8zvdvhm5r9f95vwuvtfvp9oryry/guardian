import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alt extends akd {
    private static final String[][] M = new String[][]{
        {"flower_dandelion"},
        {
                "flower_rose",
                "flower_blue_orchid",
                "flower_allium",
                "flower_houstonia",
                "flower_tulip_red",
                "flower_tulip_orange",
                "flower_tulip_white",
                "flower_tulip_pink",
                "flower_oxeye_daisy"
        }
    };
    public static final String[] a = new String[]{
        "poppy", "blueOrchid", "allium", "houstonia", "tulipRed", "tulipOrange", "tulipWhite", "tulipPink", "oxeyeDaisy"
    };
    public static final String[] b = new String[]{"dandelion"};
    @Environment(EnvType.CLIENT)
    private qu[] N;
    private int O;

    protected alt(int var1) {
        super(ayc.k);
        this.O = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 >= this.N.length) {
            var2 = 0;
        }

        return this.N[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.N = new qu[M[this.O].length];

        for (int var2 = 0; var2 < this.N.length; var2++) {
            this.N[var2] = var1.a(M[this.O][var2]);
        }
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    public static alt e(String var0) {
        for (String var4 : b) {
            if (var4.equals(var0)) {
                return ajz.N;
            }
        }

        for (String var8 : a) {
            if (var8.equals(var0)) {
                return ajz.O;
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < this.N.length; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    public static int f(String var0) {
        for (int var1 = 0; var1 < b.length; var1++) {
            if (b[var1].equals(var0)) {
                return var1;
            }
        }

        for (int var2 = 0; var2 < a.length; var2++) {
            if (a[var2].equals(var0)) {
                return var2;
            }
        }

        return 0;
    }
}

