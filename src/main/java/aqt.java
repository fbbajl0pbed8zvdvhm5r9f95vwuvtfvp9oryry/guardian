import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqt extends ajo {
    public aqt() {
        super(ayc.H);
        this.c(-1.0F);
    }

    @Override
    public app a(ahn var1, int var2) {
        return null;
    }

    @Override
    public void b_(ahn var1, cw var2) {
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        app var5 = var1.r(var2);
        if (var5 instanceof aqu) {
            ((aqu)var5).e();
        } else {
            super.a(var1, var2, var3, var4);
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return false;
    }

    @Override
    public boolean a(ahn var1, cw var2, de var3) {
        return false;
    }

    @Override
    public int b() {
        return -1;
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
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (!var1.C && var1.r(var2) == null) {
            var1.h(var2);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        if (!var1.C) {
            aqu var6 = this.e(var1, var2);
            if (var6 != null) {
                var6.a().b(var1, var2, var6.v(), 0);
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            var1.r(var2);
        }
    }

    public static app a(aju var0, int var1, de var2, boolean var3, boolean var4) {
        return new aqu(var0, var1, var2, var3, var4);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        aqu var3 = this.e(var1, var2);
        if (var3 == null) {
            return null;
        }

        float var4 = var3.a(0.0F);
        if (var3.b()) {
            var4 = 1.0F - var4;
        }

        return this.a(var1, var2, var3.a(), var4, var3.c());
    }

    @Override
    public void a(ahw var1, cw var2) {
        aqu var3 = this.e(var1, var2);
        if (var3 != null) {
            aju var4 = var3.a();
            if (var4 == this || var4.o() == ayc.a) {
                return;
            }

            var4.a(var1, var2);
            float var5 = var3.a(0.0F);
            if (var3.b()) {
                var5 = 1.0F - var5;
            }

            de var6 = var3.c();
            this.B = var4.x() - var6.f() * var5;
            this.C = var4.z() - var6.g() * var5;
            this.D = var4.B() - var6.h() * var5;
            this.E = var4.y() - var6.f() * var5;
            this.F = var4.A() - var6.g() * var5;
            this.G = var4.C() - var6.h() * var5;
        }
    }

    public bbd a(ahn var1, cw var2, aju var3, float var4, de var5) {
        if (var3 != this && var3.o() != ayc.a) {
            bbd var6 = var3.a(var1, var2);
            if (var6 == null) {
                return null;
            }

            double var7 = var6.a;
            double var9 = var6.b;
            double var11 = var6.c;
            double var13 = var6.d;
            double var15 = var6.e;
            double var17 = var6.f;
            if (var5.f() < 0) {
                var7 -= var5.f() * var4;
            } else {
                var13 -= var5.f() * var4;
            }

            if (var5.g() < 0) {
                var9 -= var5.g() * var4;
            } else {
                var15 -= var5.g() * var4;
            }

            if (var5.h() < 0) {
                var11 -= var5.h() * var4;
            } else {
                var17 -= var5.h() * var4;
            }

            return new bbd(var7, var9, var11, var13, var15, var17);
        } else {
            return null;
        }
    }

    private aqu e(ahw var1, cw var2) {
        app var3 = var1.r(var2);
        return var3 instanceof aqu ? (aqu)var3 : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.d(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("piston_top_normal");
    }
}

