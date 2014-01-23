import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ajq extends aju {
    protected final boolean a;

    public static boolean c_(ahn var0, cw var1) {
        return a(var0.c(var1));
    }

    public static boolean a(aju var0) {
        return var0 == ajz.aq || var0 == ajz.D || var0 == ajz.E || var0 == ajz.cc;
    }

    protected ajq(boolean var1) {
        super(ayc.q);
        this.a = var1;
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.a(ace.e);
    }

    public boolean h() {
        return this.a;
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public bbe a(ahn var1, cw var2, bbg var3, bbg var4) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2, var3, var4);
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        if (var3 >= 2 && var3 <= 5) {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        } else {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        }
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public int b() {
        return 9;
    }

    @Override
    public int a(Random var1) {
        return 1;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return ahn.a(var1, var2.b());
    }

    @Override
    public void b_(ahn var1, cw var2) {
        if (!var1.C) {
            this.a(var1, var2, true);
            if (this.a) {
                this.a(var1, var2, this);
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            int var4 = var1.g(var2);
            int var5 = var4;
            if (this.a) {
                var5 &= 7;
            }

            boolean var6 = false;
            if (!ahn.a(var1, var2.b())) {
                var6 = true;
            }

            if (var5 == 2 && !ahn.a(var1, var2.f())) {
                var6 = true;
            } else if (var5 == 3 && !ahn.a(var1, var2.e())) {
                var6 = true;
            } else if (var5 == 4 && !ahn.a(var1, var2.c())) {
                var6 = true;
            } else if (var5 == 5 && !ahn.a(var1, var2.d())) {
                var6 = true;
            }

            if (var6) {
                this.b(var1, var2, var1.g(var2), 0);
                var1.h(var2);
            } else {
                this.a(var1, var2, var4, var5, var3);
            }
        }
    }

    protected void a(ahn var1, cw var2, int var3, int var4, aju var5) {
    }

    protected void a(ahn var1, cw var2, boolean var3) {
        if (!var1.C) {
            new ajr(this, var1, var2).a(var1.y(var2), var3);
        }
    }

    @Override
    public int g() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        int var5 = var4;
        if (this.a) {
            var5 &= 7;
        }

        super.a(var1, var2, var3, var4);
        if (var5 >= 2 && var5 <= 5) {
            var1.d(var2.a(), var3);
        }

        if (this.a) {
            var1.d(var2, var3);
            var1.d(var2.b(), var3);
        }
    }
}

