import java.util.UUID;

public class yb extends yh {
    private static final UUID a = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final tf b = new tf(a, "Attacking speed boost", 6.2F, 0).a(false);
    private static boolean[] br = new boolean[256];
    private int bs;
    private int bt;
    private ru bu;
    private boolean bv;

    public yb(ahn var1) {
        super(var1);
        this.a((float)0.6F, 2.9F);
        this.W = 1.0F;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(40.0);
        this.a(yk.d).a(0.3F);
        this.a(yk.e).a(7.0);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, new Short((short)0));
        this.af.a(17, new Byte((byte)0));
        this.af.a(18, new Byte((byte)0));
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("carried", (short)aju.b(this.cc()));
        var1.a("carriedData", (short)this.cd());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        aju var2 = ajz.a;
        if (var1.b("carried", 8)) {
            var2 = aju.b(var1.j("carried"));
        } else {
            var2 = aju.e(var1.e("carried"));
        }

        this.a(var2);
        this.a(var1.e("carriedData"));
    }

    @Override
    protected ru bS() {
        zh var1 = this.o.b(this, 64.0);
        if (var1 != null) {
            if (this.f(var1)) {
                this.bv = true;
                if (this.bt == 0) {
                    this.o.a(var1.s, var1.t, var1.u, "mob.endermen.stare", 1.0F, 1.0F);
                }

                if (this.bt++ == 5) {
                    this.bt = 0;
                    this.a(true);
                    return var1;
                }
            } else {
                this.bt = 0;
            }
        }

        return null;
    }

    private boolean f(zh var1) {
        ado var2 = var1.bm.b[3];
        if (var2 != null && var2.b() == adm.a(ajz.aK)) {
            return false;
        }

        bbg var3 = var1.i(1.0F).a();
        bbg var4 = new bbg(this.s - var1.s, this.C.b + this.N / 2.0F - (var1.t + var1.h()), this.u - var1.u);
        double var5 = var4.b();
        var4 = var4.a();
        double var7 = var3.b(var4);
        return var7 > 1.0 - 0.025 / var5 ? var1.q(this) : false;
    }

    @Override
    public void e() {
        if (this.O()) {
            this.a(ri.e, 1.0F);
        }

        if (this.bu != this.bo) {
            te var1 = this.a(yk.d);
            var1.b(b);
            if (this.bo != null) {
                var1.a(b);
            }
        }

        this.bu = this.bo;
        if (!this.o.C && this.o.P().b("mobGriefing")) {
            if (this.cc().o() == ayc.a) {
                if (this.Z.nextInt(20) == 0) {
                    int var7 = py.c(this.s - 2.0 + this.Z.nextDouble() * 4.0);
                    int var2 = py.c(this.t + this.Z.nextDouble() * 3.0);
                    int var3 = py.c(this.u - 2.0 + this.Z.nextDouble() * 4.0);
                    cw var4 = new cw(var7, var2, var3);
                    aju var5 = this.o.c(var4);
                    if (br[aju.b(var5)]) {
                        this.a(var5);
                        this.a(this.o.g(var4));
                        this.o.b(var4, ajz.a);
                    }
                }
            } else if (this.Z.nextInt(2000) == 0) {
                int var8 = py.c(this.s - 1.0 + this.Z.nextDouble() * 2.0);
                int var11 = py.c(this.t + this.Z.nextDouble() * 2.0);
                int var12 = py.c(this.u - 1.0 + this.Z.nextDouble() * 2.0);
                cw var13 = new cw(var8, var11, var12);
                aju var14 = this.o.c(var13);
                aju var6 = this.o.c(var13.b());
                if (var14.o() == ayc.a && var6.o() != ayc.a && var6.d()) {
                    this.o.d(var13, this.cc(), this.cd(), 3);
                    this.a(ajz.a);
                }
            }
        }

        for (int var9 = 0; var9 < 2; var9++) {
            this.o
                .a(
                    "portal",
                    this.s + (this.Z.nextDouble() - 0.5) * this.M,
                    this.t + this.Z.nextDouble() * this.N - 0.25,
                    this.u + (this.Z.nextDouble() - 0.5) * this.M,
                    (this.Z.nextDouble() - 0.5) * 2.0,
                    -this.Z.nextDouble(),
                    (this.Z.nextDouble() - 0.5) * 2.0
                );
        }

        if (this.o.w() && !this.o.C) {
            float var10 = this.c(1.0F);
            if (var10 > 0.5F && this.o.j(new cw(this)) && this.Z.nextFloat() * 30.0F < (var10 - 0.4F) * 2.0F) {
                this.bo = null;
                this.a(false);
                this.bv = false;
                this.ca();
            }
        }

        if (this.O() || this.am()) {
            this.bo = null;
            this.a(false);
            this.bv = false;
            this.ca();
        }

        if (this.ce() && !this.bv && this.Z.nextInt(100) == 0) {
            this.a(false);
        }

        this.bc = false;
        if (this.bo != null) {
            this.a(this.bo, (float)100.0F, 100.0F);
        }

        if (!this.o.C && this.aa()) {
            if (this.bo != null) {
                if (this.bo instanceof zh && this.f((zh)this.bo)) {
                    if (this.bo.f(this) < 16.0) {
                        this.ca();
                    }

                    this.bs = 0;
                } else if (this.bo.f(this) > 256.0 && this.bs++ >= 30 && this.c(this.bo)) {
                    this.bs = 0;
                }
            } else {
                this.a(false);
                this.bs = 0;
            }
        }

        super.e();
    }

    protected boolean ca() {
        double var1 = this.s + (this.Z.nextDouble() - 0.5) * 64.0;
        double var3 = this.t + (this.Z.nextInt(64) - 32);
        double var5 = this.u + (this.Z.nextDouble() - 0.5) * 64.0;
        return this.k(var1, var3, var5);
    }

    protected boolean c(ru var1) {
        bbg var2 = new bbg(this.s - var1.s, this.C.b + this.N / 2.0F - var1.t + var1.h(), this.u - var1.u);
        var2 = var2.a();
        double var3 = 16.0;
        double var5 = this.s + (this.Z.nextDouble() - 0.5) * 8.0 - var2.a * var3;
        double var7 = this.t + (this.Z.nextInt(16) - 8) - var2.b * var3;
        double var9 = this.u + (this.Z.nextDouble() - 0.5) * 8.0 - var2.c * var3;
        return this.k(var5, var7, var9);
    }

    protected boolean k(double var1, double var3, double var5) {
        double var7 = this.s;
        double var9 = this.t;
        double var11 = this.u;
        this.s = var1;
        this.t = var3;
        this.u = var5;
        boolean var13 = false;
        cw var14 = new cw(this.s, this.t, this.u);
        if (this.o.e(var14)) {
            boolean var15 = false;

            while (!var15 && var14.o() > 0) {
                cw var16 = var14.b();
                aju var17 = this.o.c(var16);
                if (var17.o().c()) {
                    var15 = true;
                } else {
                    this.t--;
                    var14 = var16;
                }
            }

            if (var15) {
                this.b(this.s, this.t, this.u);
                if (this.o.a(this, this.C).isEmpty() && !this.o.d(this.C)) {
                    var13 = true;
                }
            }
        }

        if (!var13) {
            this.b(var7, var9, var11);
            return false;
        }

        short var28 = 128;

        for (int var29 = 0; var29 < var28; var29++) {
            double var30 = var29 / (var28 - 1.0);
            float var19 = (this.Z.nextFloat() - 0.5F) * 0.2F;
            float var20 = (this.Z.nextFloat() - 0.5F) * 0.2F;
            float var21 = (this.Z.nextFloat() - 0.5F) * 0.2F;
            double var22 = var7 + (this.s - var7) * var30 + (this.Z.nextDouble() - 0.5) * this.M * 2.0;
            double var24 = var9 + (this.t - var9) * var30 + this.Z.nextDouble() * this.N;
            double var26 = var11 + (this.u - var11) * var30 + (this.Z.nextDouble() - 0.5) * this.M * 2.0;
            this.o.a("portal", var22, var24, var26, var19, var20, var21);
        }

        this.o.a(var7, var9, var11, "mob.endermen.portal", 1.0F, 1.0F);
        this.a("mob.endermen.portal", (float)1.0F, 1.0F);
        return true;
    }

    @Override
    protected String v() {
        return this.ce() ? "mob.endermen.scream" : "mob.endermen.idle";
    }

    @Override
    protected String aV() {
        return "mob.endermen.hit";
    }

    @Override
    protected String aW() {
        return "mob.endermen.death";
    }

    @Override
    protected adm w() {
        return adp.bi;
    }

    @Override
    protected void b(boolean var1, int var2) {
        adm var3 = this.w();
        if (var3 != null) {
            int var4 = this.Z.nextInt(2 + var2);

            for (int var5 = 0; var5 < var4; var5++) {
                this.a(var3, 1);
            }
        }
    }

    public void a(aju var1) {
        this.af.b(16, (short)(aju.b(var1) & 65535));
    }

    public aju cc() {
        return aju.e(this.af.b(16));
    }

    public void a(int var1) {
        this.af.b(17, (byte)(var1 & 0xFF));
    }

    public int cd() {
        return this.af.a(17);
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        this.a(true);
        if (var1 instanceof rj && var1.j() instanceof zh) {
            this.bv = true;
        }

        if (var1 instanceof rk) {
            this.bv = false;

            for (int var3 = 0; var3 < 64; var3++) {
                if (this.ca()) {
                    return true;
                }
            }

            return false;
        } else {
            return super.a(var1, var2);
        }
    }

    public boolean ce() {
        return this.af.a(18) > 0;
    }

    public void a(boolean var1) {
        this.af.b(18, (byte)(var1 ? 1 : 0));
    }

    static {
        br[aju.b(ajz.c)] = true;
        br[aju.b(ajz.d)] = true;
        br[aju.b(ajz.m)] = true;
        br[aju.b(ajz.n)] = true;
        br[aju.b(ajz.N)] = true;
        br[aju.b(ajz.O)] = true;
        br[aju.b(ajz.P)] = true;
        br[aju.b(ajz.Q)] = true;
        br[aju.b(ajz.W)] = true;
        br[aju.b(ajz.aF)] = true;
        br[aju.b(ajz.aG)] = true;
        br[aju.b(ajz.aK)] = true;
        br[aju.b(ajz.ba)] = true;
        br[aju.b(ajz.bh)] = true;
    }
}

