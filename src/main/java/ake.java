import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ake extends aju {
    private final boolean a;

    protected ake(boolean var1) {
        super(ayc.q);
        this.a(true);
        this.a(ace.d);
        this.a = var1;
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public int a(ahn var1) {
        return this.a ? 30 : 20;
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
    public boolean a(ahn var1, cw var2, de var3) {
        return var1.c(var2.a(var3.c())).r();
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        for (de var6 : de.values()) {
            if (var1.c(var2.a(var6)).r()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        int var8 = var1.g(var2);
        int var9 = var8 & 8;
        if (var1.c(var2.a(var3.c())).r()) {
            var8 = d(var3);
        } else {
            var8 = d(de.a);
        }

        return var8 | var9;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (this.l(var1, var2)) {
            de var4 = b(var1.g(var2));
            if (!var1.c(var2.a(var4.c())).r()) {
                this.b(var1, var2, var1.g(var2), 0);
                var1.h(var2);
            }
        }
    }

    private boolean l(ahn var1, cw var2) {
        if (!this.b(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        this.c(var3);
    }

    private void c(int var1) {
        de var2 = b(var1);
        boolean var3 = (var1 & 8) > 0;
        float var4 = 0.25F;
        float var5 = 0.375F;
        float var6 = (var3 ? 1 : 2) / 16.0F;
        float var7 = 0.125F;
        float var8 = 0.1875F;
        switch (var2) {
            case f:
                this.a(0.0F, 0.375F, 0.3125F, var6, 0.625F, 0.6875F);
                break;
            case e:
                this.a(1.0F - var6, 0.375F, 0.3125F, 1.0F, 0.625F, 0.6875F);
                break;
            case d:
                this.a(0.3125F, 0.375F, 0.0F, 0.6875F, 0.625F, var6);
                break;
            case c:
                this.a(0.3125F, 0.375F, 1.0F - var6, 0.6875F, 0.625F, 1.0F);
                break;
            case b:
                this.a(0.3125F, 0.0F, 0.375F, 0.6875F, 0.0F + var6, 0.625F);
                break;
            case a:
                this.a(0.3125F, 1.0F - var6, 0.375F, 0.6875F, 1.0F, 0.625F);
        }
    }

    @Override
    public void a(ahn var1, cw var2, zh var3) {
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        int var8 = var1.g(var2);
        int var9 = var8 & 7;
        int var10 = 8 - (var8 & 8);
        if (var10 == 0) {
            return true;
        }

        var1.a(var2, var9 + var10, 3);
        var1.b(var2, var2);
        var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "random.click", 0.3F, 0.6F);
        this.a(var1, var2, var9);
        var1.a(var2, this, this.a(var1));
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        if ((var4 & 8) > 0) {
            int var5 = var4 & 7;
            this.a(var1, var2, var5);
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        return (var1.g(var2) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        int var4 = var1.g(var2);
        if ((var4 & 8) == 0) {
            return 0;
        } else {
            return b(var4) == var3 ? 15 : 0;
        }
    }

    @Override
    public boolean e() {
        return true;
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            int var4 = var1.g(var2);
            if ((var4 & 8) != 0) {
                if (this.a) {
                    this.m(var1, var2);
                } else {
                    var1.a(var2, var4 & 7, 3);
                    int var5 = var4 & 7;
                    this.a(var1, var2, var5);
                    var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "random.click", 0.3F, 0.5F);
                    var1.b(var2, var2);
                }
            }
        }
    }

    @Override
    public void f() {
        float var1 = 0.1875F;
        float var2 = 0.125F;
        float var3 = 0.125F;
        this.a(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        if (!var1.C) {
            if (this.a) {
                if ((var1.g(var2) & 8) == 0) {
                    this.m(var1, var2);
                }
            }
        }
    }

    private void m(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        int var4 = var3 & 7;
        boolean var5 = (var3 & 8) != 0;
        this.c(var3);
        List var7 = var1.a(zm.class, new bbd(var2.n() + this.B, var2.o() + this.C, var2.p() + this.D, var2.n() + this.E, var2.o() + this.F, var2.p() + this.G));
        boolean var6 = !var7.isEmpty();
        if (var6 && !var5) {
            var1.a(var2, var4 | 8, 3);
            this.a(var1, var2, var4);
            var1.b(var2, var2);
            var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var6 && var5) {
            var1.a(var2, var4, 3);
            this.a(var1, var2, var4);
            var1.b(var2, var2);
            var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var6) {
            var1.a(var2, this, this.a(var1));
        }
    }

    private void a(ahn var1, cw var2, int var3) {
        var1.d(var2, this);
        var1.d(var2.a(b(var3).c()), this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }

    public static de b(int var0) {
        var0 &= 7;
        switch (var0) {
            case 0:
                return de.a;
            case 1:
                return de.f;
            case 2:
                return de.e;
            case 3:
                return de.d;
            case 4:
                return de.c;
            case 5:
                return de.b;
            default:
                return de.b;
        }
    }

    public static int d(de var0) {
        switch (var0) {
            case f:
                return 1;
            case e:
                return 2;
            case d:
                return 3;
            case c:
                return 4;
            case b:
                return 5;
            case a:
                return 0;
            default:
                return 5;
        }
    }
}

