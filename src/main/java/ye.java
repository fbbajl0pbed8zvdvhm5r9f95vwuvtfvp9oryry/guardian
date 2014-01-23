import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ye extends sn implements yc {
    public int a;
    public double b;
    public double bm;
    public double bn;
    private ru bq;
    private int br;
    public int bo;
    public int bp;
    private int bs = 1;

    public ye(ahn var1) {
        super(var1);
        this.a((float)4.0F, 4.0F);
        this.ae = true;
        this.d = 5;
    }

    @Environment(EnvType.CLIENT)
    public boolean bQ() {
        return this.af.a(16) != 0;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        } else if ("fireball".equals(var1.p()) && var1.j() instanceof zh) {
            super.a(var1, 1000.0F);
            ((zh)var1.j()).a(ot.z);
            return true;
        } else {
            return super.a(var1, var2);
        }
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Byte.valueOf((byte)0));
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(10.0);
    }

    @Override
    protected void bt() {
        if (!this.o.C && this.o.aa() == qs.a) {
            this.E();
        }

        this.y();
        this.bo = this.bp;
        double var1 = this.b - this.s;
        double var3 = this.bm - this.t;
        double var5 = this.bn - this.u;
        double var7 = var1 * var1 + var3 * var3 + var5 * var5;
        if (var7 < 1.0 || var7 > 3600.0) {
            this.b = this.s + (this.Z.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.bm = this.t + (this.Z.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.bn = this.u + (this.Z.nextFloat() * 2.0F - 1.0F) * 16.0F;
        }

        if (this.a-- <= 0) {
            this.a = this.a + this.Z.nextInt(5) + 2;
            var7 = py.a(var7);
            if (this.a(this.b, this.bm, this.bn, var7)) {
                this.v += var1 / var7 * 0.1;
                this.w += var3 / var7 * 0.1;
                this.x += var5 / var7 * 0.1;
            } else {
                this.b = this.s;
                this.bm = this.t;
                this.bn = this.u;
            }
        }

        if (this.bq != null && this.bq.K) {
            this.bq = null;
        }

        if (this.bq == null || this.br-- <= 0) {
            this.bq = this.o.b(this, 100.0);
            if (this.bq != null) {
                this.br = 20;
            }
        }

        double var9 = 64.0;
        if (this.bq != null && this.bq.f(this) < var9 * var9) {
            double var11 = this.bq.s - this.s;
            double var13 = this.bq.C.b + this.bq.N / 2.0F - (this.t + this.N / 2.0F);
            double var15 = this.bq.u - this.u;
            this.aM = this.y = -((float)Math.atan2(var11, var15)) * 180.0F / (float) Math.PI;
            if (this.q(this.bq)) {
                if (this.bp == 10) {
                    this.o.a(null, 1007, new cw((int)this.s, (int)this.t, (int)this.u), 0);
                }

                this.bp++;
                if (this.bp == 20) {
                    this.o.a(null, 1008, new cw((int)this.s, (int)this.t, (int)this.u), 0);
                    zq var17 = new zq(this.o, this, var11, var13, var15);
                    var17.e = this.bs;
                    double var18 = 4.0;
                    bbg var20 = this.i(1.0F);
                    var17.s = this.s + var20.a * var18;
                    var17.t = this.t + this.N / 2.0F + 0.5;
                    var17.u = this.u + var20.c * var18;
                    this.o.d(var17);
                    this.bp = -40;
                }
            } else if (this.bp > 0) {
                this.bp--;
            }
        } else {
            this.aM = this.y = -((float)Math.atan2(this.v, this.x)) * 180.0F / (float) Math.PI;
            if (this.bp > 0) {
                this.bp--;
            }
        }

        if (!this.o.C) {
            byte var22 = this.af.a(16);
            byte var12 = (byte)(this.bp > 10 ? 1 : 0);
            if (var22 != var12) {
                this.af.b(16, var12);
            }
        }
    }

    private boolean a(double var1, double var3, double var5, double var7) {
        double var9 = (this.b - this.s) / var7;
        double var11 = (this.bm - this.t) / var7;
        double var13 = (this.bn - this.u) / var7;
        bbd var15 = this.C;

        for (int var16 = 1; var16 < var7; var16++) {
            var15 = var15.c(var9, var11, var13);
            if (!this.o.a(this, var15).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    protected String v() {
        return "mob.ghast.moan";
    }

    @Override
    protected String aV() {
        return "mob.ghast.scream";
    }

    @Override
    protected String aW() {
        return "mob.ghast.death";
    }

    @Override
    protected adm w() {
        return adp.H;
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(2) + this.Z.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.a(adp.bk, 1);
        }

        var3 = this.Z.nextInt(3) + this.Z.nextInt(1 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            this.a(adp.H, 1);
        }
    }

    @Override
    protected float bi() {
        return 10.0F;
    }

    @Override
    public boolean bz() {
        return this.Z.nextInt(20) == 0 && super.bz() && this.o.aa() != qs.a;
    }

    @Override
    public int bC() {
        return 1;
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("ExplosionPower", this.bs);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("ExplosionPower", 99)) {
            this.bs = var1.f("ExplosionPower");
        }
    }
}

