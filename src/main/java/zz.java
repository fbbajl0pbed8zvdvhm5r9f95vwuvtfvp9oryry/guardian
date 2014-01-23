import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zz extends zo {
    public zz(ahn var1) {
        super(var1);
        this.a(0.3125F, 0.3125F);
    }

    public zz(ahn var1, sr var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
        this.a(0.3125F, 0.3125F);
    }

    @Override
    protected float e() {
        return this.f() ? 0.73F : super.e();
    }

    @Environment(EnvType.CLIENT)
    public zz(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.a(0.3125F, 0.3125F);
    }

    @Override
    public boolean am() {
        return false;
    }

    @Override
    public float a(ahi var1, ahn var2, cw var3, aju var4) {
        float var5 = super.a(var1, var2, var3, var4);
        if (this.f() && var4 != ajz.h && var4 != ajz.bq && var4 != ajz.br && var4 != ajz.bI) {
            var5 = Math.min(0.8F, var5);
        }

        return var5;
    }

    @Override
    protected void a(bbe var1) {
        if (!this.o.C) {
            if (var1.d != null) {
                if (this.a != null) {
                    if (var1.d.a(ri.a(this.a), 8.0F) && !var1.d.aa()) {
                        this.a.e(5.0F);
                    }
                } else {
                    var1.d.a(ri.k, 5.0F);
                }

                if (var1.d instanceof sr) {
                    byte var2 = 0;
                    if (this.o.aa() == qs.c) {
                        var2 = 10;
                    } else if (this.o.aa() == qs.d) {
                        var2 = 40;
                    }

                    if (var2 > 0) {
                        ((sr)var1.d).c(new rq(rp.v.H, 20 * var2, 1));
                    }
                }
            }

            this.o.a(this, this.s, this.t, this.u, 1.0F, false, this.o.P().b("mobGriefing"));
            this.E();
        }
    }

    @Override
    public boolean U() {
        return false;
    }

    @Override
    public boolean a(ri var1, float var2) {
        return false;
    }

    @Override
    protected void c() {
        this.af.a(10, Byte.valueOf((byte)0));
    }

    public boolean f() {
        return this.af.a(10) == 1;
    }

    public void a(boolean var1) {
        this.af.b(10, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }
}

