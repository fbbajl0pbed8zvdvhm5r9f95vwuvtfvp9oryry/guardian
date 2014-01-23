import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aah extends aac {
    private qq a;
    private final aai f;

    public aah(qq var1, qq var2) {
        this.a = var2;
        this.a(this.f = new aai(this, var2, 0, 136, 110));
        byte var3 = 36;
        short var4 = 137;

        for (int var5 = 0; var5 < 3; var5++) {
            for (int var6 = 0; var6 < 9; var6++) {
                this.a(new abk(var1, var6 + var5 * 9 + 9, var3 + var6 * 18, var4 + var5 * 18));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.a(new abk(var1, var7, var3 + var7 * 18, 58 + var4));
        }
    }

    @Override
    public void a(aam var1) {
        super.a(var1);
        var1.a(this, this.a);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void b(int var1, int var2) {
        this.a.b(var1, var2);
    }

    public qq e() {
        return this.a;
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
            if (var2 == 0) {
                if (!this.a(var5, 1, 37, true)) {
                    return null;
                }

                var4.a(var5, var3);
            } else if (!this.f.e() && this.f.a(var5) && var5.b == 1) {
                if (!this.a(var5, 0, 1, false)) {
                    return null;
                }
            } else if (var2 >= 1 && var2 < 28) {
                if (!this.a(var5, 28, 37, false)) {
                    return null;
                }
            } else if (var2 >= 28 && var2 < 37) {
                if (!this.a(var5, 1, 28, false)) {
                    return null;
                }
            } else if (!this.a(var5, 1, 37, false)) {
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
}

