import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class and extends amk {
    public static final String[][] N = new String[][]{
        {"leaves_oak", "leaves_spruce", "leaves_birch", "leaves_jungle"},
        {"leaves_oak_opaque", "leaves_spruce_opaque", "leaves_birch_opaque", "leaves_jungle_opaque"}
    };
    public static final String[] O = new String[]{"oak", "spruce", "birch", "jungle"};

    @Environment(EnvType.CLIENT)
    @Override
    public int h(int var1) {
        if ((var1 & 3) == 1) {
            return ahj.a();
        } else {
            return (var1 & 3) == 2 ? ahj.b() : super.h(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        if ((var3 & 3) == 1) {
            return ahj.a();
        } else {
            return (var3 & 3) == 2 ? ahj.b() : super.d(var1, var2);
        }
    }

    @Override
    protected void c(ahn var1, cw var2, int var3, int var4) {
        if ((var3 & 3) == 0 && var1.r.nextInt(var4) == 0) {
            this.a(var1, var2, new ado(adp.e, 1, 0));
        }
    }

    @Override
    protected int b(int var1) {
        int var2 = super.b(var1);
        if ((var1 & 3) == 3) {
            var2 = 40;
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if ((var2 & 3) == 1) {
            return this.M[this.b][1];
        } else if ((var2 & 3) == 3) {
            return this.M[this.b][3];
        } else {
            return (var2 & 3) == 2 ? this.M[this.b][2] : this.M[this.b][0];
        }
    }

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
        for (int var2 = 0; var2 < N.length; var2++) {
            this.M[var2] = new qu[N[var2].length];

            for (int var3 = 0; var3 < N[var2].length; var3++) {
                this.M[var2][var3] = var1.a(N[var2][var3]);
            }
        }
    }

    @Override
    public String[] h() {
        return O;
    }
}

