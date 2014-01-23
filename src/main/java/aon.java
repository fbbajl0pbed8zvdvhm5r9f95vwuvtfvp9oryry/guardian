import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aon extends amb {
    private static final qu[] a = new qu[16];

    public aon(ayc var1) {
        super("glass", var1, false);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return a[var2 % a.length];
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public static int b(int var0) {
        return ~var0 & 15;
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
        for (int var2 = 0; var2 < a.length; var2++) {
            a[var2] = var1.a(this.N() + "_" + acu.b[b(var2)]);
        }
    }

    @Override
    protected boolean E() {
        return true;
    }

    @Override
    public boolean d() {
        return false;
    }
}

