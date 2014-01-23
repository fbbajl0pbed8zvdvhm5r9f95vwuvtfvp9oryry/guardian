import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amz extends amk {
    public static final String[][] N = new String[][]{{"leaves_acacia", "leaves_big_oak"}, {"leaves_acacia_opaque", "leaves_big_oak_opaque"}};
    public static final String[] O = new String[]{"acacia", "big_oak"};

    @Override
    protected void c(ahn var1, cw var2, int var3, int var4) {
        if ((var3 & 3) == 1 && var1.r.nextInt(var4) == 0) {
            this.a(var1, var2, new ado(adp.e, 1, 0));
        }
    }

    @Override
    public int a(int var1) {
        return super.a(var1) + 4;
    }

    @Override
    public int j(ahn var1, cw var2) {
        return var1.g(var2) & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return (var2 & 3) == 1 ? this.M[this.b][1] : this.M[this.b][0];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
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

