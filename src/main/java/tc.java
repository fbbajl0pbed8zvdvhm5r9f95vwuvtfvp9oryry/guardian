import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class tc extends we implements sw {
    protected vf br = new vf(this);

    public tc(ahn var1) {
        super(var1);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Byte.valueOf((byte)0));
        this.af.a(17, "");
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        if (this.b() == null) {
            var1.a("Owner", "");
        } else {
            var1.a("Owner", this.b());
        }

        var1.a("Sitting", this.cb());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        String var2 = var1.j("Owner");
        if (var2.length() > 0) {
            this.b(var2);
            this.j(true);
        }

        this.br.a(var1.n("Sitting"));
        this.k(var1.n("Sitting"));
    }

    protected void i(boolean var1) {
        String var2 = "heart";
        if (!var1) {
            var2 = "smoke";
        }

        for (int var3 = 0; var3 < 7; var3++) {
            double var4 = this.Z.nextGaussian() * 0.02;
            double var6 = this.Z.nextGaussian() * 0.02;
            double var8 = this.Z.nextGaussian() * 0.02;
            this.o
                .a(
                    var2,
                    this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                    this.t + 0.5 + this.Z.nextFloat() * this.N,
                    this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                    var4,
                    var6,
                    var8
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 7) {
            this.i(true);
        } else if (var1 == 6) {
            this.i(false);
        } else {
            super.a(var1);
        }
    }

    public boolean ca() {
        return (this.af.a(16) & 4) != 0;
    }

    public void j(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            this.af.b(16, (byte)(var2 | 4));
        } else {
            this.af.b(16, (byte)(var2 & -5));
        }
    }

    public boolean cb() {
        return (this.af.a(16) & 1) != 0;
    }

    public void k(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            this.af.b(16, (byte)(var2 | 1));
        } else {
            this.af.b(16, (byte)(var2 & -2));
        }
    }

    @Override
    public String b() {
        return this.af.e(17);
    }

    public void b(String var1) {
        this.af.b(17, var1);
    }

    public sr cc() {
        return this.o.a(this.b());
    }

    public vf cd() {
        return this.br;
    }

    public boolean a(sr var1, sr var2) {
        return true;
    }

    @Override
    public bbo bw() {
        if (this.ca()) {
            sr var1 = this.cc();
            if (var1 != null) {
                return var1.bw();
            }
        }

        return super.bw();
    }

    @Override
    public boolean c(sr var1) {
        if (this.ca()) {
            sr var2 = this.cc();
            if (var1 == var2) {
                return true;
            }

            if (var2 != null) {
                return var2.c(var1);
            }
        }

        return super.c(var1);
    }
}

