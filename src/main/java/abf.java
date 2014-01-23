import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class abf extends aac {
    private agw a;
    private abe f;
    private final ahn g;

    public abf(zf var1, agw var2, ahn var3) {
        this.a = var2;
        this.g = var3;
        this.f = new abe(var1.d, var2);
        this.a(new abk(this.f, 0, 36, 53));
        this.a(new abk(this.f, 1, 62, 53));
        this.a(new abg(var1.d, var2, this.f, 2, 120, 53));

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.a(new abk(var1, var5 + var4 * 9 + 9, 8 + var5 * 18, 84 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.a(new abk(var1, var6, 8 + var6 * 18, 142));
        }
    }

    public abe e() {
        return this.f;
    }

    @Override
    public void a(aam var1) {
        super.a(var1);
    }

    @Override
    public void b() {
        super.b();
    }

    @Override
    public void a(qq var1) {
        this.f.j();
        super.a(var1);
    }

    public void e(int var1) {
        this.f.d(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void b(int var1, int var2) {
    }

    @Override
    public boolean a(zh var1) {
        return this.a.n_() == var1;
    }

    @Override
    public ado b(zh var1, int var2) {
        ado var3 = null;
        abk var4 = (abk)this.c.get(var2);
        if (var4 != null && var4.e()) {
            ado var5 = var4.d();
            var3 = var5.m();
            if (var2 == 2) {
                if (!this.a(var5, 3, 39, true)) {
                    return null;
                }

                var4.a(var5, var3);
            } else if (var2 != 0 && var2 != 1) {
                if (var2 >= 3 && var2 < 30) {
                    if (!this.a(var5, 30, 39, false)) {
                        return null;
                    }
                } else if (var2 >= 30 && var2 < 39 && !this.a(var5, 3, 30, false)) {
                    return null;
                }
            } else if (!this.a(var5, 3, 39, false)) {
                return null;
            }

            if (var5.b == 0) {
                var4.c(null);
            } else {
                var4.f();
            }

            if (var5.b == var3.b) {
                return null;
            }

            var4.a(var1, var5);
        }

        return var3;
    }

    @Override
    public void b(zh var1) {
        super.b(var1);
        this.a.a_((zh)null);
        super.b(var1);
        if (!this.g.C) {
            ado var2 = this.f.b(0);
            if (var2 != null) {
                var1.a(var2, false);
            }

            var2 = this.f.b(1);
            if (var2 != null) {
                var1.a(var2, false);
            }
        }
    }
}

