import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class abs extends adm {
    protected final aju a;
    @Environment(EnvType.CLIENT)
    private qu b;

    public abs(aju var1) {
        this.a = var1;
    }

    public abs b(String var1) {
        super.c(var1);
        return this;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d() {
        return this.a.O() != null ? 1 : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return this.b != null ? this.b : this.a.c(de.b);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        aju var9 = var3.c(var4);
        if (var9 == ajz.aC && (var3.g(var4) & 7) < 1) {
            var5 = de.b;
        } else if (var9 != ajz.bd && var9 != ajz.H && var9 != ajz.I) {
            var4 = var4.a(var5);
        }

        if (var1.b == 0) {
            return false;
        }

        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        if (var4.o() == 255 && this.a.o().a()) {
            return false;
        }

        if (var3.a(this.a, var4, false, var5, null, var1)) {
            int var10 = this.a(var1.k());
            int var11 = this.a.a(var3, var4, var5, var6, var7, var8, var10);
            if (var3.d(var4, this.a, var11, 3)) {
                if (var3.c(var4) == this.a) {
                    this.a.a(var3, var4, var2, var1);
                    this.a.d(var3, var4, var11);
                }

                var3.a(var4.n() + 0.5F, var4.o() + 0.5F, var4.p() + 0.5F, this.a.H.b(), (this.a.H.c() + 1.0F) / 2.0F, this.a.H.d() * 0.8F);
                var1.b--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public String a(ado var1) {
        return this.a.a();
    }

    @Environment(EnvType.CLIENT)
    public boolean a(ahn var1, cw var2, de var3, zh var4, ado var5) {
        aju var6 = var1.c(var2);
        if (var6 == ajz.aC) {
            var3 = de.b;
        } else if (var6 != ajz.bd && var6 != ajz.H && var6 != ajz.I) {
            var2 = var2.a(var3);
        }

        return var1.a(this.a, var2, false, var3, null, var5);
    }

    @Override
    public String a() {
        return this.a.a();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ace p_() {
        return this.a.J();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        this.a.a(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        String var2 = this.a.O();
        if (var2 != null) {
            this.b = var1.a(var2);
        }
    }
}

