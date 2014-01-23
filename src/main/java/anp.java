import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anp extends aju {
    public static final String[] a = new String[]{"default", "chiseled", "lines"};
    private static final String[] b = new String[]{"side", "chiseled", "lines", null, null};
    @Environment(EnvType.CLIENT)
    private qu[] M;
    @Environment(EnvType.CLIENT)
    private qu N;
    @Environment(EnvType.CLIENT)
    private qu O;
    @Environment(EnvType.CLIENT)
    private qu P;
    @Environment(EnvType.CLIENT)
    private qu Q;

    public anp() {
        super(ayc.e);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 != 2 && var2 != 3 && var2 != 4) {
            if (var1 != de.b && (var1 != de.a || var2 != 1)) {
                if (var1 == de.a) {
                    return this.Q;
                }

                if (var2 < 0 || var2 >= this.M.length) {
                    var2 = 0;
                }

                return this.M[var2];
            } else {
                return var2 == 1 ? this.N : this.P;
            }
        } else if (var2 != 2 || var1 != de.b && var1 != de.a) {
            if (var2 != 3 || var1 != de.f && var1 != de.e) {
                return var2 != 4 || var1 != de.c && var1 != de.d ? this.M[var2] : this.O;
            } else {
                return this.O;
            }
        } else {
            return this.O;
        }
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        if (var7 == 2) {
            switch (var3) {
                case c:
                case d:
                    var7 = 4;
                    break;
                case f:
                case e:
                    var7 = 3;
                    break;
                case b:
                case a:
                    var7 = 2;
            }
        }

        return var7;
    }

    @Override
    public int a(int var1) {
        return var1 != 3 && var1 != 4 ? var1 : 2;
    }

    @Override
    protected ado i(int var1) {
        return var1 != 3 && var1 != 4 ? super.i(var1) : new ado(adm.a(this), 1, 2);
    }

    @Override
    public int b() {
        return 39;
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
            if (b[var2] == null) {
                this.M[var2] = this.M[var2 - 1];
            } else {
                this.M[var2] = var1.a(this.N() + "_" + b[var2]);
            }
        }

        this.P = var1.a(this.N() + "_" + "top");
        this.N = var1.a(this.N() + "_" + "chiseled_top");
        this.O = var1.a(this.N() + "_" + "lines_top");
        this.Q = var1.a(this.N() + "_" + "bottom");
    }

    @Override
    public aye f(int var1) {
        return aye.p;
    }
}

