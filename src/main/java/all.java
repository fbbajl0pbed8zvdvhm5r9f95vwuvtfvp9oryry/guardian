import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class all extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;

    public all() {
        super(ayc.e);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.a;
        } else {
            return var1 == de.a ? ajz.bs.c(var1) : this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.a = var1.a(this.N() + "_top");
        this.b = var1.a(this.N() + "_eye");
    }

    @Environment(EnvType.CLIENT)
    public qu h() {
        return this.b;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public int b() {
        return 26;
    }

    @Override
    public void f() {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
        super.a(var1, var2, var3, var4, var5);
        int var6 = var1.g(var2);
        if (b(var6)) {
            this.a(0.3125F, 0.8125F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
            super.a(var1, var2, var3, var4, var5);
        }

        this.f();
    }

    public static boolean b(int var0) {
        return (var0 & 4) != 0;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = ((py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.a(var2, var5, 2);
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        int var4 = var1.g(var2);
        return b(var4) ? 15 : 0;
    }
}

