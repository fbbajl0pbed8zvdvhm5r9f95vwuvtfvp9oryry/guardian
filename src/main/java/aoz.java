import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aoz extends aju {
    protected aoz() {
        super(ayc.q);
        this.a(true);
        this.a(ace.c);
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
    public boolean d() {
        return false;
    }

    @Override
    public int b() {
        return 2;
    }

    private boolean m(ahn var1, cw var2) {
        if (ahn.a(var1, var2)) {
            return true;
        }

        aju var3 = var1.c(var2);
        return var3 == ajz.aJ || var3 == ajz.bk || var3 == ajz.w || var3 == ajz.bK;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        if (var1.c(var2.e(), true)) {
            return true;
        } else if (var1.c(var2.f(), true)) {
            return true;
        } else if (var1.c(var2.c(), true)) {
            return true;
        } else {
            return var1.c(var2.d(), true) ? true : this.m(var1, var2.b());
        }
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        int var8 = var7;
        if (var3 == de.b && this.m(var1, var2.b())) {
            var8 = 5;
        }

        if (var3 == de.c && var1.c(var2.d(), true)) {
            var8 = 4;
        }

        if (var3 == de.d && var1.c(var2.c(), true)) {
            var8 = 3;
        }

        if (var3 == de.e && var1.c(var2.f(), true)) {
            var8 = 2;
        }

        if (var3 == de.f && var1.c(var2.e(), true)) {
            var8 = 1;
        }

        return var8;
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        super.b(var1, var2, var3);
        if (var1.g(var2) == 0) {
            this.b_(var1, var2);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        if (var1.g(var2) == 0) {
            if (var1.c(var2.e(), true)) {
                var1.a(var2, 1, 2);
            } else if (var1.c(var2.f(), true)) {
                var1.a(var2, 2, 2);
            } else if (var1.c(var2.c(), true)) {
                var1.a(var2, 3, 2);
            } else if (var1.c(var2.d(), true)) {
                var1.a(var2, 4, 2);
            } else if (this.m(var1, var2.b())) {
                var1.a(var2, 5, 2);
            }
        }

        this.l(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        this.b(var1, var2, var3);
    }

    protected boolean b(ahn var1, cw var2, aju var3) {
        if (this.l(var1, var2)) {
            int var4 = var1.g(var2);
            boolean var5 = false;
            if (!var1.c(var2.e(), true) && var4 == 1) {
                var5 = true;
            }

            if (!var1.c(var2.f(), true) && var4 == 2) {
                var5 = true;
            }

            if (!var1.c(var2.c(), true) && var4 == 3) {
                var5 = true;
            }

            if (!var1.c(var2.d(), true) && var4 == 4) {
                var5 = true;
            }

            if (!this.m(var1, var2.b()) && var4 == 5) {
                var5 = true;
            }

            if (var5) {
                this.b(var1, var2, var1.g(var2), 0);
                var1.h(var2);
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    protected boolean l(ahn var1, cw var2) {
        if (!this.b(var1, var2)) {
            if (var1.c(var2) == this) {
                this.b(var1, var2, var1.g(var2), 0);
                var1.h(var2);
            }

            return false;
        } else {
            return true;
        }
    }

    @Override
    public bbe a(ahn var1, cw var2, bbg var3, bbg var4) {
        int var5 = var1.g(var2) & 7;
        float var6 = 0.15F;
        if (var5 == 1) {
            this.a(0.0F, 0.2F, 0.5F - var6, var6 * 2.0F, 0.8F, 0.5F + var6);
        } else if (var5 == 2) {
            this.a(1.0F - var6 * 2.0F, 0.2F, 0.5F - var6, 1.0F, 0.8F, 0.5F + var6);
        } else if (var5 == 3) {
            this.a(0.5F - var6, 0.2F, 0.0F, 0.5F + var6, 0.8F, var6 * 2.0F);
        } else if (var5 == 4) {
            this.a(0.5F - var6, 0.2F, 1.0F - var6 * 2.0F, 0.5F + var6, 0.8F, 1.0F);
        } else {
            var6 = 0.1F;
            this.a(0.5F - var6, 0.0F, 0.5F - var6, 0.5F + var6, 0.6F, 0.5F + var6);
        }

        return super.a(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2);
        double var5 = var2.n() + 0.5F;
        double var7 = var2.o() + 0.7F;
        double var9 = var2.p() + 0.5F;
        double var11 = 0.22F;
        double var13 = 0.27F;
        if (var4 == 1) {
            var1.a("smoke", var5 - var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            var1.a("flame", var5 - var13, var7 + var11, var9, 0.0, 0.0, 0.0);
        } else if (var4 == 2) {
            var1.a("smoke", var5 + var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            var1.a("flame", var5 + var13, var7 + var11, var9, 0.0, 0.0, 0.0);
        } else if (var4 == 3) {
            var1.a("smoke", var5, var7 + var11, var9 - var13, 0.0, 0.0, 0.0);
            var1.a("flame", var5, var7 + var11, var9 - var13, 0.0, 0.0, 0.0);
        } else if (var4 == 4) {
            var1.a("smoke", var5, var7 + var11, var9 + var13, 0.0, 0.0, 0.0);
            var1.a("flame", var5, var7 + var11, var9 + var13, 0.0, 0.0, 0.0);
        } else {
            var1.a("smoke", var5, var7, var9, 0.0, 0.0, 0.0);
            var1.a("flame", var5, var7, var9, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

