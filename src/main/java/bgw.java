import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bgw extends aac {
    public List a = Lists.newArrayList();

    public bgw(zh var1) {
        zf var2 = var1.bm;

        for (int var3 = 0; var3 < 5; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
                this.a(new abk(bgv.h(), var3 * 9 + var4, 9 + var4 * 18, 18 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 9; var5++) {
            this.a(new abk(var2, var5, 9 + var5 * 18, 112));
        }

        this.a(0.0F);
    }

    @Override
    public boolean a(zh var1) {
        return true;
    }

    public void a(float var1) {
        int var2 = this.a.size() / 9 - 5 + 1;
        int var3 = (int)(var1 * var2 + 0.5);
        if (var3 < 0) {
            var3 = 0;
        }

        for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                int var6 = var5 + (var4 + var3) * 9;
                if (var6 >= 0 && var6 < this.a.size()) {
                    bgv.h().a(var5 + var4 * 9, (ado)this.a.get(var6));
                } else {
                    bgv.h().a(var5 + var4 * 9, null);
                }
            }
        }
    }

    public boolean e() {
        return this.a.size() > 45;
    }

    @Override
    protected void a(int var1, int var2, boolean var3, zh var4) {
    }

    @Override
    public ado b(zh var1, int var2) {
        if (var2 >= this.c.size() - 9 && var2 < this.c.size()) {
            abk var3 = (abk)this.c.get(var2);
            if (var3 != null && var3.e()) {
                var3.c(null);
            }
        }

        return null;
    }

    @Override
    public boolean a(ado var1, abk var2) {
        return var2.g > 90;
    }

    @Override
    public boolean b(abk var1) {
        return var1.d instanceof zf || var1.g > 90 && var1.f <= 162;
    }
}

