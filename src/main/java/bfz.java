import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bfz extends bdw {
    private final List l;

    public bfz(bft var1) {
        super(bft.p(var1), var1.l, var1.m, 32, var1.m - 64, bft.q(var1).a * 4);
        this.k = var1;
        this.l = Lists.newArrayList();
        this.a(false);

        for (sd var3 : sc.a.values()) {
            if (bft.c(var1).a(var3.d) > 0 || bft.c(var1).a(var3.e) > 0) {
                this.l.add(var3);
            }
        }
    }

    @Override
    protected int b() {
        return this.l.size();
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean a(int var1) {
        return false;
    }

    @Override
    protected int e() {
        return this.b() * bft.r(this.k).a * 4;
    }

    @Override
    protected void a() {
        this.k.s_();
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        sd var8 = (sd)this.l.get(var1);
        String var9 = bxe.a("entity." + sc.b(var8.a) + ".name");
        int var10 = bft.c(this.k).a(var8.d);
        int var11 = bft.c(this.k).a(var8.e);
        String var12 = bxe.a("stat.entityKills", var10, var9);
        String var13 = bxe.a("stat.entityKilledBy", var9, var11);
        if (var10 == 0) {
            var12 = bxe.a("stat.entityKills.none", var9);
        }

        if (var11 == 0) {
            var13 = bxe.a("stat.entityKilledBy.none", var9);
        }

        this.k.b(bft.s(this.k), var9, var2 + 2 - 10, var3 + 1, 16777215);
        this.k.b(bft.t(this.k), var12, var2 + 2, var3 + 1 + bft.u(this.k).a, var10 == 0 ? 6316128 : 9474192);
        this.k.b(bft.v(this.k), var13, var2 + 2, var3 + 1 + bft.w(this.k).a * 2, var11 == 0 ? 6316128 : 9474192);
    }
}

