import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class amp extends aoa {
    @Environment(EnvType.CLIENT)
    protected qu[] a;
    @Environment(EnvType.CLIENT)
    protected qu[] b;

    public amp() {
        super(ayc.d);
        this.a(ace.b);
        this.c(2.0F);
        this.a(f);
    }

    public static int c(int var0) {
        return var0 & 3;
    }

    @Override
    public int a(Random var1) {
        return 1;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(this);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        byte var5 = 4;
        int var6 = var5 + 1;
        if (var1.a(var2.a(-var6, -var6, -var6), var2.a(var6, var6, var6))) {
            for (int var7 = -var5; var7 <= var5; var7++) {
                for (int var8 = -var5; var8 <= var5; var8++) {
                    for (int var9 = -var5; var9 <= var5; var9++) {
                        cw var10 = var2.a(var7, var8, var9);
                        if (var1.c(var10).o() == ayc.j) {
                            int var11 = var1.g(var10);
                            if ((var11 & 8) == 0) {
                                var1.a(var10, var11 | 8, 4);
                            }
                        }
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected qu b(int var1) {
        return this.a[var1 % this.a.length];
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected qu d(int var1) {
        return this.b[var1 % this.b.length];
    }
}

