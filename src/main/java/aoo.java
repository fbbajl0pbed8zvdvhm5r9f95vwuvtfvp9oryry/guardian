import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aoo extends aox {
    private static final qu[] a = new qu[16];
    private static final qu[] b = new qu[16];

    public aoo() {
        super("glass", "glass_pane_top", ayc.s, false);
        this.a(ace.c);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b(de var1, int var2) {
        return a[var2 % a.length];
    }

    @Environment(EnvType.CLIENT)
    public qu b(int var1) {
        return b[~var1 & 15];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        int var3 = ~var2 & 15;
        return this.b(var1, var3);
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    public static int c(int var0) {
        return var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < a.length; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.d;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);

        for (int var2 = 0; var2 < a.length; var2++) {
            a[var2] = var1.a(this.N() + "_" + acu.b[c(var2)]);
            b[var2] = var1.a(this.N() + "_pane_top_" + acu.b[c(var2)]);
        }
    }
}

