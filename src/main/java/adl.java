import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class adl extends adm {
    protected adn a;

    public adl(adn var1) {
        this.a = var1;
        this.h = 1;
        this.f(var1.a());
        this.a(ace.i);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        aju var9 = var3.c(var4);
        if (var5 != de.a && var3.c(var4.a()).o() == ayc.a && (var9 == ajz.c || var9 == ajz.d)) {
            aju var10 = ajz.ak;
            var3.a(var4.n() + 0.5F, var4.o() + 0.5F, var4.p() + 0.5F, var10.H.e(), (var10.H.c() + 1.0F) / 2.0F, var10.H.d() * 0.8F);
            if (var3.C) {
                return true;
            }

            var3.b(var4, var10);
            var1.a(1, var2);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean f() {
        return true;
    }

    public String i() {
        return this.a.toString();
    }
}

