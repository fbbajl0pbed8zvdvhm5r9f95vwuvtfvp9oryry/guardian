import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amh extends ajo {
    @Environment(EnvType.CLIENT)
    private qu a;

    protected amh() {
        super(ayc.d);
        this.a(ace.c);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var1 == de.b ? this.a : this.L;
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.g(var2) == 0) {
            return false;
        }

        this.l(var1, var2);
        return true;
    }

    public void b(ahn var1, cw var2, ado var3) {
        if (!var1.C) {
            ami var4 = (ami)var1.r(var2);
            if (var4 != null) {
                var4.a(var3.m());
                var1.a(var2, 1, 2);
            }
        }
    }

    public void l(ahn var1, cw var2) {
        if (!var1.C) {
            ami var3 = (ami)var1.r(var2);
            if (var3 != null) {
                ado var4 = var3.a();
                if (var4 != null) {
                    var1.b(1005, var2, 0);
                    var1.a(var2, (String)null);
                    var3.a((ado)null);
                    var1.a(var2, 0, 2);
                    float var5 = 0.7F;
                    double var6 = var1.r.nextFloat() * var5 + (1.0F - var5) * 0.5;
                    double var8 = var1.r.nextFloat() * var5 + (1.0F - var5) * 0.2 + 0.6;
                    double var10 = var1.r.nextFloat() * var5 + (1.0F - var5) * 0.5;
                    ado var12 = var4.m();
                    xj var13 = new xj(var1, var2.n() + var6, var2.o() + var8, var2.p() + var10, var12);
                    var13.j();
                    var1.d(var13);
                }
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        this.l(var1, var2);
        super.a(var1, var2, var3, var4);
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        if (!var1.C) {
            super.a(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public app a(ahn var1, int var2) {
        return new ami();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.a = var1.a(this.N() + "_top");
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        ado var4 = ((ami)var1.r(var2)).a();
        return var4 == null ? 0 : adm.b(var4.b()) + 1 - adm.b(adp.cd);
    }
}

