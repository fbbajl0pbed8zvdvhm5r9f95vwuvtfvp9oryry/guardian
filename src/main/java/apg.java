import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apg extends aju {
    public static final String[] a = new String[]{"normal", "mossy"};

    public apg(aju var1) {
        super(var1.J);
        this.c(var1.v);
        this.b(var1.w / 3.0F);
        this.a(var1.H);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var2 == 1 ? ajz.Y.c(var1) : ajz.e.c(var1);
    }

    @Override
    public int b() {
        return 32;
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
    public boolean c() {
        return false;
    }

    @Override
    public void a(ahw var1, cw var2) {
        boolean var3 = this.e(var1, var2.c());
        boolean var4 = this.e(var1, var2.d());
        boolean var5 = this.e(var1, var2.e());
        boolean var6 = this.e(var1, var2.f());
        float var7 = 0.25F;
        float var8 = 0.75F;
        float var9 = 0.25F;
        float var10 = 0.75F;
        float var11 = 1.0F;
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

        if (var3 && var4 && !var5 && !var6) {
            var11 = 0.8125F;
            var7 = 0.3125F;
            var8 = 0.6875F;
        } else if (!var3 && !var4 && var5 && var6) {
            var11 = 0.8125F;
            var9 = 0.3125F;
            var10 = 0.6875F;
        }

        this.a(var7, 0.0F, var9, var8, var11, var10);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        this.F = 1.5;
        return super.a(var1, var2);
    }

    public boolean e(ahw var1, cw var2) {
        aju var3 = var1.c(var2);
        if (var3 == this || var3 == ajz.be) {
            return true;
        } else {
            return var3.J.k() && var3.d() ? var3.J != ayc.C : false;
        }
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return var3 == de.a ? super.a(var1, var2, var3) : true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }
}

