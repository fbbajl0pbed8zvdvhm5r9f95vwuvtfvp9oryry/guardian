import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aaj extends aac {
    private qq a;
    private final abk f;
    private int g;

    public aaj(zf var1, qq var2) {
        this.a = var2;
        this.a(new aal(var1.d, var2, 0, 56, 46));
        this.a(new aal(var1.d, var2, 1, 79, 53));
        this.a(new aal(var1.d, var2, 2, 102, 46));
        this.f = this.a(new aak(this, var2, 3, 79, 17));

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
                this.a(new abk(var1, var4 + var3 * 9 + 9, 8 + var4 * 18, 84 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 9; var5++) {
            this.a(new abk(var1, var5, 8 + var5 * 18, 142));
        }
    }

    @Override
    public void a(aam var1) {
        super.a(var1);
        var1.a(this, this.a);
    }

    @Override
    public void b() {
        super.b();

        for (int var1 = 0; var1 < this.e.size(); var1++) {
            aam var2 = (aam)this.e.get(var1);
            if (this.g != this.a.a_(0)) {
                var2.a(this, 0, this.a.a_(0));
            }
        }

        this.g = this.a.a_(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void b(int var1, int var2) {
        this.a.b(var1, var2);
    }

    @Override
    public boolean a(zh var1) {
        return this.a.a(var1);
    }

    @Override
    public ado b(zh var1, int var2) {
        ado var3 = null;
        abk var4 = (abk)this.c.get(var2);
        if (var4 != null && var4.e()) {
            ado var5 = var4.d();
            var3 = var5.m();
            if ((var2 < 0 || var2 > 2) && var2 != 3) {
                if (!this.f.e() && this.f.a(var5)) {
                    if (!this.a(var5, 3, 4, false)) {
                        return null;
                    }
                } else if (aal.b_(var3)) {
                    if (!this.a(var5, 0, 3, false)) {
                        return null;
                    }
                } else if (var2 >= 4 && var2 < 31) {
                    if (!this.a(var5, 31, 40, false)) {
                        return null;
                    }
                } else if (var2 >= 31 && var2 < 40) {
                    if (!this.a(var5, 4, 31, false)) {
                        return null;
                    }
                } else if (!this.a(var5, 4, 40, false)) {
                    return null;
                }
            } else {
                if (!this.a(var5, 4, 40, true)) {
                    return null;
                }

                var4.a(var5, var3);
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
}

