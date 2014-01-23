import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = wv.class))
public class xb extends yh implements wv, yj {
    private float[] a = new float[2];
    private float[] b = new float[2];
    private float[] br = new float[2];
    private float[] bs = new float[2];
    private int[] bt = new int[2];
    private int[] bu = new int[2];
    private int bv;
    private static final sf bw = new xc();

    public xb(ahn var1) {
        super(var1);
        this.f(this.bb());
        this.a((float)0.9F, 4.0F);
        this.ae = true;
        this.o().e(true);
        this.e.a(0, new ub(this));
        this.e.a(2, new vb(this, 1.0, 40, 20.0F));
        this.e.a(5, new va(this, 1.0));
        this.e.a(6, new uk(this, zh.class, 8.0F));
        this.e.a(7, new uz(this));
        this.f.a(1, new vm(this, false));
        this.f.a(2, new vn(this, ss.class, 0, false, false, bw));
        this.d = 50;
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(17, new Integer(0));
        this.af.a(18, new Integer(0));
        this.af.a(19, new Integer(0));
        this.af.a(20, new Integer(0));
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Invul", this.cb());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.r(var1.f("Invul"));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return this.N / 8.0F;
    }

    @Override
    protected String v() {
        return "mob.wither.idle";
    }

    @Override
    protected String aV() {
        return "mob.wither.hurt";
    }

    @Override
    protected String aW() {
        return "mob.wither.death";
    }

    @Override
    public void e() {
        this.w *= 0.6F;
        if (!this.o.C && this.s(0) > 0) {
            ru var1 = this.o.a(this.s(0));
            if (var1 != null) {
                if (this.t < var1.t || !this.cc() && this.t < var1.t + 5.0) {
                    if (this.w < 0.0) {
                        this.w = 0.0;
                    }

                    this.w = this.w + (0.5 - this.w) * 0.6F;
                }

                double var2 = var1.s - this.s;
                double var4 = var1.u - this.u;
                double var6 = var2 * var2 + var4 * var4;
                if (var6 > 9.0) {
                    double var8 = py.a(var6);
                    this.v = this.v + (var2 / var8 * 0.5 - this.v) * 0.6F;
                    this.x = this.x + (var4 / var8 * 0.5 - this.x) * 0.6F;
                }
            }
        }

        if (this.v * this.v + this.x * this.x > 0.05F) {
            this.y = (float)Math.atan2(this.x, this.v) * (180.0F / (float)Math.PI) - 90.0F;
        }

        super.e();

        for (int var20 = 0; var20 < 2; var20++) {
            this.bs[var20] = this.b[var20];
            this.br[var20] = this.a[var20];
        }

        for (int var21 = 0; var21 < 2; var21++) {
            int var23 = this.s(var21 + 1);
            ru var3 = null;
            if (var23 > 0) {
                var3 = this.o.a(var23);
            }

            if (var3 != null) {
                double var27 = this.t(var21 + 1);
                double var28 = this.u(var21 + 1);
                double var29 = this.v(var21 + 1);
                double var10 = var3.s - var27;
                double var12 = var3.t + var3.h() - var28;
                double var14 = var3.u - var29;
                double var16 = py.a(var10 * var10 + var14 * var14);
                float var18 = (float)(Math.atan2(var14, var10) * 180.0 / (float) Math.PI) - 90.0F;
                float var19 = (float)(-(Math.atan2(var12, var16) * 180.0 / (float) Math.PI));
                this.a[var21] = this.b(this.a[var21], var19, 40.0F);
                this.b[var21] = this.b(this.b[var21], var18, 10.0F);
            } else {
                this.b[var21] = this.b(this.b[var21], this.aM, 10.0F);
            }
        }

        boolean var22 = this.cc();

        for (int var24 = 0; var24 < 3; var24++) {
            double var26 = this.t(var24);
            double var5 = this.u(var24);
            double var7 = this.v(var24);
            this.o.a("smoke", var26 + this.Z.nextGaussian() * 0.3F, var5 + this.Z.nextGaussian() * 0.3F, var7 + this.Z.nextGaussian() * 0.3F, 0.0, 0.0, 0.0);
            if (var22 && this.o.r.nextInt(4) == 0) {
                this.o
                    .a(
                        "mobSpell",
                        var26 + this.Z.nextGaussian() * 0.3F,
                        var5 + this.Z.nextGaussian() * 0.3F,
                        var7 + this.Z.nextGaussian() * 0.3F,
                        0.7F,
                        0.7F,
                        0.5
                    );
            }
        }

        if (this.cb() > 0) {
            for (int var25 = 0; var25 < 3; var25++) {
                this.o
                    .a(
                        "mobSpell",
                        this.s + this.Z.nextGaussian() * 1.0,
                        this.t + this.Z.nextFloat() * 3.3F,
                        this.u + this.Z.nextGaussian() * 1.0,
                        0.7F,
                        0.7F,
                        0.9F
                    );
            }
        }
    }

    @Override
    protected void bq() {
        if (this.cb() > 0) {
            int var13 = this.cb() - 1;
            if (var13 <= 0) {
                this.o.a(this, this.s, this.t + this.h(), this.u, 7.0F, false, this.o.P().b("mobGriefing"));
                this.o.a(1013, new cw(this), 0);
            }

            this.r(var13);
            if (this.aa % 10 == 0) {
                this.e(10.0F);
            }
        } else {
            super.bq();

            for (int var1 = 1; var1 < 3; var1++) {
                if (this.aa >= this.bt[var1 - 1]) {
                    this.bt[var1 - 1] = this.aa + 10 + this.Z.nextInt(10);
                    if ((this.o.aa() == qs.c || this.o.aa() == qs.d) && this.bu[var1 - 1]++ > 15) {
                        float var2 = 10.0F;
                        float var3 = 5.0F;
                        double var4 = py.a(this.Z, this.s - var2, this.s + var2);
                        double var6 = py.a(this.Z, this.t - var3, this.t + var3);
                        double var8 = py.a(this.Z, this.u - var2, this.u + var2);
                        this.a(var1 + 1, var4, var6, var8, true);
                        this.bu[var1 - 1] = 0;
                    }

                    int var14 = this.s(var1);
                    if (var14 > 0) {
                        ru var17 = this.o.a(var14);
                        if (var17 != null && var17.aa() && !(this.f(var17) > 900.0) && this.q(var17)) {
                            this.a(var1 + 1, (sr)var17);
                            this.bt[var1 - 1] = this.aa + 40 + this.Z.nextInt(20);
                            this.bu[var1 - 1] = 0;
                        } else {
                            this.b(var1, 0);
                        }
                    } else {
                        List var16 = this.o.a(sr.class, this.C.b(20.0, 8.0, 20.0), bw);

                        for (int var19 = 0; var19 < 10 && !var16.isEmpty(); var19++) {
                            sr var5 = (sr)var16.get(this.Z.nextInt(var16.size()));
                            if (var5 != this && var5.aa() && this.q(var5)) {
                                if (var5 instanceof zh) {
                                    if (!((zh)var5).bE.a) {
                                        this.b(var1, var5.A());
                                    }
                                } else {
                                    this.b(var1, var5.A());
                                }
                                break;
                            }

                            var16.remove(var5);
                        }
                    }
                }
            }

            if (this.q() != null) {
                this.b(0, this.q().A());
            } else {
                this.b(0, 0);
            }

            if (this.bv > 0) {
                this.bv--;
                if (this.bv == 0 && this.o.P().b("mobGriefing")) {
                    int var12 = py.c(this.t);
                    int var15 = py.c(this.s);
                    int var18 = py.c(this.u);
                    boolean var20 = false;

                    for (int var21 = -1; var21 <= 1; var21++) {
                        for (int var22 = -1; var22 <= 1; var22++) {
                            for (int var7 = 0; var7 <= 3; var7++) {
                                int var23 = var15 + var21;
                                int var9 = var12 + var7;
                                int var10 = var18 + var22;
                                aju var11 = this.o.c(new cw(var23, var9, var10));
                                if (var11.o() != ayc.a && var11 != ajz.h && var11 != ajz.bq && var11 != ajz.br && var11 != ajz.bI) {
                                    var20 = this.o.a(new cw(var23, var9, var10), true) || var20;
                                }
                            }
                        }
                    }

                    if (var20) {
                        this.o.a(null, 1012, new cw(this), 0);
                    }
                }
            }

            if (this.aa % 20 == 0) {
                this.e(1.0F);
            }
        }
    }

    public void ca() {
        this.r(220);
        this.f(this.bb() / 3.0F);
    }

    @Override
    public void at() {
    }

    @Override
    public int aY() {
        return 4;
    }

    private double t(int var1) {
        if (var1 <= 0) {
            return this.s;
        }

        float var2 = (this.aM + 180 * (var1 - 1)) / 180.0F * (float) Math.PI;
        float var3 = py.b(var2);
        return this.s + var3 * 1.3;
    }

    private double u(int var1) {
        return var1 <= 0 ? this.t + 3.0 : this.t + 2.2;
    }

    private double v(int var1) {
        if (var1 <= 0) {
            return this.u;
        }

        float var2 = (this.aM + 180 * (var1 - 1)) / 180.0F * (float) Math.PI;
        float var3 = py.a(var2);
        return this.u + var3 * 1.3;
    }

    private float b(float var1, float var2, float var3) {
        float var4 = py.g(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }

    private void a(int var1, sr var2) {
        this.a(var1, var2.s, var2.t + var2.h() * 0.5, var2.u, var1 == 0 && this.Z.nextFloat() < 0.001F);
    }

    private void a(int var1, double var2, double var4, double var6, boolean var8) {
        this.o.a(null, 1014, new cw(this), 0);
        double var9 = this.t(var1);
        double var11 = this.u(var1);
        double var13 = this.v(var1);
        double var15 = var2 - var9;
        double var17 = var4 - var11;
        double var19 = var6 - var13;
        zz var21 = new zz(this.o, this, var15, var17, var19);
        if (var8) {
            var21.a(true);
        }

        var21.t = var11;
        var21.s = var9;
        var21.u = var13;
        this.o.d(var21);
    }

    @Override
    public void a(sr var1, float var2) {
        this.a(0, var1);
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (var1 == ri.e || var1.j() instanceof xb) {
            return false;
        }

        if (this.cb() > 0) {
            return false;
        }

        if (this.cc()) {
            ru var3 = var1.i();
            if (var3 instanceof zm) {
                return false;
            }
        }

        ru var5 = var1.j();
        if (var5 != null && !(var5 instanceof zh) && var5 instanceof sr && ((sr)var5).bg() == this.bg()) {
            return false;
        }

        if (this.bv <= 0) {
            this.bv = 20;
        }

        for (int var4 = 0; var4 < this.bu.length; var4++) {
            this.bu[var4] = this.bu[var4] + 3;
        }

        return super.a(var1, var2);
    }

    @Override
    protected void b(boolean var1, int var2) {
        this.a(adp.bN, 1);
        if (!this.o.C) {
            for (zh var4 : this.o.a(zh.class, this.C.b(50.0, 100.0, 50.0))) {
                var4.a(ot.J);
            }
        }
    }

    @Override
    protected void y() {
        this.aU = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(float var1) {
        return 15728880;
    }

    @Override
    public void e(float var1, float var2) {
    }

    @Override
    public void c(rq var1) {
    }

    @Override
    protected boolean bn() {
        return true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(300.0);
        this.a(yk.d).a(0.6F);
        this.a(yk.b).a(40.0);
    }

    @Environment(EnvType.CLIENT)
    public float a(int var1) {
        return this.b[var1];
    }

    @Environment(EnvType.CLIENT)
    public float b(int var1) {
        return this.a[var1];
    }

    public int cb() {
        return this.af.c(20);
    }

    public void r(int var1) {
        this.af.b(20, var1);
    }

    public int s(int var1) {
        return this.af.c(17 + var1);
    }

    public void b(int var1, int var2) {
        this.af.b(17 + var1, var2);
    }

    public boolean cc() {
        return this.aU() <= this.bb() / 2.0F;
    }

    @Override
    public sv bg() {
        return sv.b;
    }

    @Override
    public void a(ru var1) {
        this.m = null;
    }
}

