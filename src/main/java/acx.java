import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class acx extends adm {
    @Environment(EnvType.CLIENT)
    @Override
    public boolean e(ado var1) {
        return true;
    }

    @Override
    public boolean e_(ado var1) {
        return false;
    }

    @Override
    public aeb f(ado var1) {
        return this.g(var1).c() > 0 ? aeb.b : super.f(var1);
    }

    public ei g(ado var1) {
        return var1.d != null && var1.d.b("StoredEnchantments", 9) ? (ei)var1.d.a("StoredEnchantments") : new ei();
    }

    public void a(ado var1, agm var2) {
        ei var3 = this.g(var1);
        boolean var4 = true;

        for (int var5 = 0; var5 < var3.c(); var5++) {
            ea var6 = var3.b(var5);
            if (var6.e("id") == var2.b.A) {
                if (var6.e("lvl") < var2.c) {
                    var6.a("lvl", (short)var2.c);
                }

                var4 = false;
                break;
            }
        }

        if (var4) {
            ea var7 = new ea();
            var7.a("id", (short)var2.b.A);
            var7.a("lvl", (short)var2.c);
            var3.a(var7);
        }

        if (!var1.p()) {
            var1.d(new ea());
        }

        var1.q().a("StoredEnchantments", var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ado var1, zh var2, List var3, boolean var4) {
        super.a(var1, var2, var3, var4);
        ei var5 = this.g(var1);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.c(); var6++) {
                short var7 = var5.b(var6).e("id");
                short var8 = var5.b(var6).e("lvl");
                if (agd.c(var7) != null) {
                    var3.add(agd.c(var7).d(var8));
                }
            }
        }
    }

    public ado a(agm var1) {
        ado var2 = new ado(this);
        this.a(var2, var1);
        return var2;
    }

    public qo b(Random var1) {
        return this.a(var1, 1, 1, 1);
    }

    @Environment(EnvType.CLIENT)
    public void a(agd var1, List var2) {
        for (int var3 = var1.d(); var3 <= var1.b(); var3++) {
            var2.add(this.a(new agm(var1, var3)));
        }
    }

    public qo a(Random var1, int var2, int var3, int var4) {
        ado var5 = new ado(adp.aG, 1, 0);
        agf.a(var1, var5, 30);
        return new qo(var5, var2, var3, var4);
    }
}

