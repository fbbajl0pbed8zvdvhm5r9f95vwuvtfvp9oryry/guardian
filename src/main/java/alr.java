import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alr extends alb {
    public alr() {
        super(ayc.d);
        this.a(ace.d);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return ajz.f.c(var1);
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return !var1.c(var2.b()).o().a() ? false : super.b(var1, var2);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        if (b(var3)) {
            return null;
        } else {
            return de.b(var3) != de.c && de.b(var3) != de.d
                ? new bbd(var2.n() + 0.375F, var2.o(), var2.p(), var2.n() + 0.625F, var2.o() + 1.5F, var2.p() + 1)
                : new bbd(var2.n(), var2.o(), var2.p() + 0.375F, var2.n() + 1, var2.o() + 1.5F, var2.p() + 0.625F);
        }
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = k(var1.g(var2)).b();
        if (de.b(var3) != de.c && de.b(var3) != de.d) {
            this.a(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
        } else {
            this.a(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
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
    public boolean b(ahw var1, cw var2) {
        return b(var1.g(var2));
    }

    @Override
    public int b() {
        return 21;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = (py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) % 4;
        var1.a(var2, var5, 2);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        int var8 = var1.g(var2);
        if (b(var8)) {
            var1.a(var2, var8 & -5, 2);
        } else {
            int var9 = (py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) % 4;
            int var10 = k(var8).b();
            if (var10 == (var9 + 2) % 4) {
                var8 = var9;
            }

            var1.a(var2, var8 | 4, 2);
        }

        var1.a(var3, 1003, var2, 0);
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            int var4 = var1.g(var2);
            boolean var5 = var1.y(var2);
            if (var5 || var3.e()) {
                if (var5 && !b(var4) && !c(var4)) {
                    var1.a(var2, var4 | 12, 2);
                    var1.a(null, 1003, var2, 0);
                } else if (!var5 && b(var4) && c(var4)) {
                    var1.a(var2, var4 & -13, 2);
                    var1.a(null, 1003, var2, 0);
                }
            }
        }
    }

    public static boolean b(int var0) {
        return (var0 & 4) != 0;
    }

    public static boolean c(int var0) {
        return (var0 & 8) != 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }
}

