import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zq extends zo {
    public int e = 1;

    public zq(ahn var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    public zq(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
    }

    public zq(ahn var1, sr var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
    }

    @Override
    protected void a(bbe var1) {
        if (!this.o.C) {
            if (var1.d != null) {
                var1.d.a(ri.a(this, this.a), 6.0F);
            }

            this.o.a(null, this.s, this.t, this.u, this.e, true, this.o.P().b("mobGriefing"));
            this.E();
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("ExplosionPower", this.e);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("ExplosionPower", 99)) {
            this.e = var1.f("ExplosionPower");
        }
    }
}

