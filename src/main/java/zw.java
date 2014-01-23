import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zw extends zu {
    public zw(ahn var1) {
        super(var1);
    }

    public zw(ahn var1, sr var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public zw(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void a(bbe var1) {
        if (var1.d != null) {
            var1.d.a(ri.a(this, this.i()), 0.0F);
        }

        for (int var2 = 0; var2 < 32; var2++) {
            this.o.a("portal", this.s, this.t + this.Z.nextDouble() * 2.0, this.u, this.Z.nextGaussian(), 0.0, this.Z.nextGaussian());
        }

        if (!this.o.C) {
            if (this.i() != null && this.i() instanceof np) {
                np var3 = (np)this.i();
                if (var3.a.b().d() && var3.o == this.o) {
                    if (this.i().an()) {
                        this.i().a((ru)null);
                    }

                    this.i().a(this.s, this.t, this.u);
                    this.i().R = 0.0F;
                    this.i().a(ri.h, 5.0F);
                }
            }

            this.E();
        }
    }
}

