import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aem extends adm {
    private static final String[] b = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};
    public static final String[] a = new String[]{"skeleton", "wither", "zombie", "steve", "creeper"};
    @Environment(EnvType.CLIENT)
    private qu[] c;

    public aem() {
        this.a(ace.c);
        this.f(0);
        this.a(true);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var5 == de.a) {
            return false;
        }

        if (!var3.c(var4).o().a()) {
            return false;
        }

        var4 = var4.a(var5);
        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        if (!ajz.bP.b(var3, var4)) {
            return false;
        }

        var3.d(var4, ajz.bP, var5.a(), 2);
        int var9 = 0;
        if (var5 == de.b) {
            var9 = py.c(var2.y * 16.0F / 360.0F + 0.5) & 15;
        }

        app var10 = var3.r(var4);
        if (var10 != null && var10 instanceof aqn) {
            String var11 = "";
            if (var1.p() && var1.q().b("SkullOwner", 8)) {
                var11 = var1.q().j("SkullOwner");
            }

            ((aqn)var10).a(var1.k(), var11);
            ((aqn)var10).a(var9);
            ((aog)ajz.bP).a(var3, var4, (aqn)var10);
        }

        var1.b--;
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < b.length; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        if (var1 < 0 || var1 >= b.length) {
            var1 = 0;
        }

        return this.c[var1];
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Override
    public String a(ado var1) {
        int var2 = var1.k();
        if (var2 < 0 || var2 >= b.length) {
            var2 = 0;
        }

        return super.a() + "." + b[var2];
    }

    @Override
    public String n(ado var1) {
        return var1.k() == 3 && var1.p() && var1.q().b("SkullOwner", 8) ? dw.a("item.skull.player.name", var1.q().j("SkullOwner")) : super.n(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.c = new qu[a.length];

        for (int var2 = 0; var2 < a.length; var2++) {
            this.c[var2] = var1.a(this.w() + "_" + a[var2]);
        }
    }
}

