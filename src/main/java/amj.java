import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amj extends aju {
    protected amj() {
        super(ayc.q);
        this.a(ace.c);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.f(var1, var2);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.b(var1.g(var2));
    }

    public void b(int var1) {
        int var2 = var1;
        float var3 = 0.125F;
        if (var2 == 2) {
            this.a(0.0F, 0.0F, 1.0F - var3, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 3) {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var3);
        }

        if (var2 == 4) {
            this.a(1.0F - var3, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 5) {
            this.a(0.0F, 0.0F, 0.0F, var3, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public int b() {
        return 8;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        if (var1.c(var2.e()).r()) {
            return true;
        } else if (var1.c(var2.f()).r()) {
            return true;
        } else {
            return var1.c(var2.c()).r() ? true : var1.c(var2.d()).r();
        }
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        int var8 = var7;
        if ((var8 == 0 || var3 == de.c) && var1.c(var2.d()).r()) {
            var8 = 2;
        }

        if ((var8 == 0 || var3 == de.d) && var1.c(var2.c()).r()) {
            var8 = 3;
        }

        if ((var8 == 0 || var3 == de.e) && var1.c(var2.f()).r()) {
            var8 = 4;
        }

        if ((var8 == 0 || var3 == de.f) && var1.c(var2.e()).r()) {
            var8 = 5;
        }

        return var8;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        int var4 = var1.g(var2);
        boolean var5 = false;
        if (var4 == 2 && var1.c(var2.d()).r()) {
            var5 = true;
        }

        if (var4 == 3 && var1.c(var2.c()).r()) {
            var5 = true;
        }

        if (var4 == 4 && var1.c(var2.f()).r()) {
            var5 = true;
        }

        if (var4 == 5 && var1.c(var2.e()).r()) {
            var5 = true;
        }

        if (!var5) {
            this.b(var1, var2, var4, 0);
            var1.h(var2);
        }

        super.a(var1, var2, var3);
    }

    @Override
    public int a(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

