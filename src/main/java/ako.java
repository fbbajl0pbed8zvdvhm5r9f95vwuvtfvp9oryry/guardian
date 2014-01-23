import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ako extends aju {
    @Environment(EnvType.CLIENT)
    private qu[] a;

    public ako(ayc var1) {
        super(var1);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return this.a[var2 % this.a.length];
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    public static int b(int var0) {
        return c(var0);
    }

    public static int c(int var0) {
        return ~var0 & 15;
    }

    @Override
    public aye f(int var1) {
        return aye.a(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = new qu[16];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.a(this.N() + "_" + acu.b[c(var2)]);
        }
    }
}

