import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apb extends aju {
    protected apb(ayc var1) {
        super(var1);
        float var2 = 0.5F;
        float var3 = 1.0F;
        this.a(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var3, 0.5F + var2);
        this.a(ace.d);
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
        return !d(var1.g(var2));
    }

    @Override
    public int b() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.f(var1, var2);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.b(var1.g(var2));
    }

    @Override
    public void f() {
        float var1 = 0.1875F;
        this.a(0.0F, 0.5F - var1 / 2.0F, 0.0F, 1.0F, 0.5F + var1 / 2.0F, 1.0F);
    }

    public void b(int var1) {
        float var2 = 0.1875F;
        if ((var1 & 8) != 0) {
            this.a(0.0F, 1.0F - var2, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, var2, 1.0F);
        }

        if (d(var1)) {
            if ((var1 & 3) == 0) {
                this.a(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
            }

            if ((var1 & 3) == 1) {
                this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
            }

            if ((var1 & 3) == 2) {
                this.a(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }

            if ((var1 & 3) == 3) {
                this.a(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, zh var3) {
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (this.J == ayc.f) {
            return true;
        }

        int var8 = var1.g(var2);
        var1.a(var2, var8 ^ 4, 2);
        var1.a(var3, 1003, var2, 0);
        return true;
    }

    public void a(ahn var1, cw var2, boolean var3) {
        int var4 = var1.g(var2);
        boolean var5 = (var4 & 4) > 0;
        if (var5 != var3) {
            var1.a(var2, var4 ^ 4, 2);
            var1.a(null, 1003, var2, 0);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            int var4 = var1.g(var2);
            cw var5 = var2;
            if ((var4 & 3) == 0) {
                var5 = var5.d();
            }

            if ((var4 & 3) == 1) {
                var5 = var5.c();
            }

            if ((var4 & 3) == 2) {
                var5 = var5.f();
            }

            if ((var4 & 3) == 3) {
                var5 = var5.e();
            }

            if (!a(var1.c(var5))) {
                var1.h(var2);
                this.b(var1, var2, var4, 0);
            }

            boolean var6 = var1.y(var2);
            if (var6 || var3.e()) {
                this.a(var1, var2, var6);
            }
        }
    }

    @Override
    public bbe a(ahn var1, cw var2, bbg var3, bbg var4) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2, var3, var4);
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        byte var8 = 0;
        if (var3 == de.c) {
            var8 = 0;
        }

        if (var3 == de.d) {
            var8 = 1;
        }

        if (var3 == de.e) {
            var8 = 2;
        }

        if (var3 == de.f) {
            var8 = 3;
        }

        if (var3 != de.b && var3 != de.a && var5 > 0.5F) {
            var8 |= 8;
        }

        return var8;
    }

    @Override
    public boolean a(ahn var1, cw var2, de var3) {
        if (var3 == de.a) {
            return false;
        }

        if (var3 == de.b) {
            return false;
        }

        if (var3 == de.c) {
            var2 = var2.d();
        }

        if (var3 == de.d) {
            var2 = var2.c();
        }

        if (var3 == de.e) {
            var2 = var2.f();
        }

        if (var3 == de.f) {
            var2 = var2.e();
        }

        return a(var1.c(var2));
    }

    public static boolean d(int var0) {
        return (var0 & 4) != 0;
    }

    private static boolean a(aju var0) {
        return var0.J.k() && var0.d() || var0 == ajz.aN || var0 instanceof ama || var0 instanceof aop;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

