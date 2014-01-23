import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ajm extends alo {
    private int N = 3;
    public static final String[] a = new String[]{"intact", "slightlyDamaged", "veryDamaged"};
    private static final String[] O = new String[]{"anvil_top_damaged_0", "anvil_top_damaged_1", "anvil_top_damaged_2"};
    @Environment(EnvType.CLIENT)
    public int b;
    @Environment(EnvType.CLIENT)
    private qu[] P;

    protected ajm() {
        super(ayc.g);
        this.g(0);
        this.a(ace.c);
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (this.b == 3 && var1 == de.b) {
            int var3 = this.c(var2);
            return this.P[var3 % this.P.length];
        } else {
            return this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("anvil_base");
        this.P = new qu[O.length];

        for (int var2 = 0; var2 < this.P.length; var2++) {
            this.P[var2] = var1.a(O[var2]);
        }
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        de var5 = de.b(((py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) + 1) % 4);
        int var6 = this.c(var1.g(var2));
        var1.a(var2, var5.c().b() | this.b(var6), 2);
    }

    private int b(int var1) {
        return var1 << 2;
    }

    private int c(int var1) {
        return (var1 & 15) >> 2;
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        var3.a(new ajn(var1, var2));
        return true;
    }

    @Override
    public int b() {
        return 35;
    }

    @Override
    public int a(int var1) {
        return this.c(var1);
    }

    @Override
    public void a(ahw var1, cw var2) {
        de var3 = this.d(var1.g(var2));
        if (var3 != de.f && var3 != de.e) {
            this.a(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
        } else {
            this.a(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
        }
    }

    private de d(int var1) {
        return de.b(var1 & this.N);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
        var3.add(new ado(var1, 1, 2));
    }

    @Override
    protected void a(xi var1) {
        var1.a(true);
    }

    @Override
    public void a(ahn var1, cw var2, int var3) {
        var1.b(1022, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return true;
    }
}

