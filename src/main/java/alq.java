import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alq extends aju {
    private final String a;

    public alq(String var1, ayc var2) {
        super(var2);
        this.a = var1;
        this.a(ace.c);
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        boolean var6 = this.e(var1, var2.c());
        boolean var7 = this.e(var1, var2.d());
        boolean var8 = this.e(var1, var2.e());
        boolean var9 = this.e(var1, var2.f());
        float var10 = 0.375F;
        float var11 = 0.625F;
        float var12 = 0.375F;
        float var13 = 0.625F;
        if (var6) {
            var12 = 0.0F;
        }

        if (var7) {
            var13 = 1.0F;
        }

        if (var6 || var7) {
            this.a(var10, 0.0F, var12, var11, 1.5F, var13);
            super.a(var1, var2, var3, var4, var5);
        }

        var12 = 0.375F;
        var13 = 0.625F;
        if (var8) {
            var10 = 0.0F;
        }

        if (var9) {
            var11 = 1.0F;
        }

        if (var8 || var9 || !var6 && !var7) {
            this.a(var10, 0.0F, var12, var11, 1.5F, var13);
            super.a(var1, var2, var3, var4, var5);
        }

        if (var6) {
            var12 = 0.0F;
        }

        if (var7) {
            var13 = 1.0F;
        }

        this.a(var10, 0.0F, var12, var11, 1.0F, var13);
    }

    @Override
    public void a(ahw var1, cw var2) {
        boolean var3 = this.e(var1, var2.c());
        boolean var4 = this.e(var1, var2.d());
        boolean var5 = this.e(var1, var2.e());
        boolean var6 = this.e(var1, var2.f());
        float var7 = 0.375F;
        float var8 = 0.625F;
        float var9 = 0.375F;
        float var10 = 0.625F;
        if (var3) {
            var9 = 0.0F;
        }

        if (var4) {
            var10 = 1.0F;
        }

        if (var5) {
            var7 = 0.0F;
        }

        if (var6) {
            var8 = 1.0F;
        }

        this.a(var7, 0.0F, var9, var8, 1.0F, var10);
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
    public boolean b(ahw var1, cw var2) {
        return false;
    }

    @Override
    public int b() {
        return 11;
    }

    public boolean e(ahw var1, cw var2) {
        aju var3 = var1.c(var2);
        if (var3 == this || var3 == ajz.be) {
            return true;
        } else {
            return var3.J.k() && var3.d() ? var3.J != ayc.C : false;
        }
    }

    public static boolean a(aju var0) {
        return var0 == ajz.aJ || var0 == ajz.bk;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.a);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        return var1.C ? true : adq.a(var3, var1, var2);
    }
}

