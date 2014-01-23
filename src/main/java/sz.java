import java.util.UUID;

public abstract class sz extends ss {
    public static final UUID bm = UUID.fromString("E199AD21-BA8A-4C53-8D13-6182D5C69D3A");
    public static final tf bn = new tf(bm, "Fleeing speed bonus", 2.0, 2).a(false);
    private azo a;
    protected ru bo;
    protected boolean bp;
    protected int bq;
    private cw b = cw.a;
    private float br = -1.0F;
    private ue bs = new ur(this, 1.0);
    private boolean bt;

    public sz(ahn var1) {
        super(var1);
    }

    protected boolean bQ() {
        return false;
    }

    @Override
    protected void bt() {
        this.o.A.a("ai");
        if (this.bq > 0 && --this.bq == 0) {
            te var1 = this.a(yk.d);
            var1.b(bn);
        }

        this.bp = this.bQ();
        float var21 = 16.0F;
        if (this.bo == null) {
            this.bo = this.bS();
            if (this.bo != null) {
                this.a = this.o.a(this, this.bo, var21, true, false, false, true);
            }
        } else if (this.bo.aa()) {
            float var2 = this.bo.e(this);
            if (this.q(this.bo)) {
                this.a(this.bo, var2);
            }
        } else {
            this.bo = null;
        }

        if (this.bo instanceof np && ((np)this.bo).c.d()) {
            this.bo = null;
        }

        this.o.A.b();
        if (this.bp || this.bo == null || this.a != null && this.Z.nextInt(20) != 0) {
            if (!this.bp && (this.a == null && this.Z.nextInt(180) == 0 || this.Z.nextInt(120) == 0 || this.bq > 0) && this.aU < 100) {
                this.bR();
            }
        } else {
            this.a = this.o.a(this, this.bo, var21, true, false, false, true);
        }

        int var22 = py.c(this.C.b + 0.5);
        boolean var3 = this.P();
        boolean var4 = this.S();
        this.z = 0.0F;
        if (this.a != null && this.Z.nextInt(100) != 0) {
            this.o.A.a("followpath");
            bbg var5 = this.a.a(this);
            double var6 = this.M * 2.0F;

            while (var5 != null && var5.c(this.s, var5.b, this.u) < var6 * var6) {
                this.a.a();
                if (this.a.b()) {
                    var5 = null;
                    this.a = null;
                } else {
                    var5 = this.a.a(this);
                }
            }

            this.bc = false;
            if (var5 != null) {
                double var8 = var5.a - this.s;
                double var10 = var5.c - this.u;
                double var12 = var5.b - var22;
                float var14 = (float)(Math.atan2(var10, var8) * 180.0 / (float) Math.PI) - 90.0F;
                float var15 = py.g(var14 - this.y);
                this.be = (float)this.a(yk.d).e();
                if (var15 > 30.0F) {
                    var15 = 30.0F;
                }

                if (var15 < -30.0F) {
                    var15 = -30.0F;
                }

                this.y += var15;
                if (this.bp && this.bo != null) {
                    double var16 = this.bo.s - this.s;
                    double var18 = this.bo.u - this.u;
                    float var20 = this.y;
                    this.y = (float)(Math.atan2(var18, var16) * 180.0 / (float) Math.PI) - 90.0F;
                    var15 = (var20 - this.y + 90.0F) * (float) Math.PI / 180.0F;
                    this.bd = -py.a(var15) * this.be * 1.0F;
                    this.be = py.b(var15) * this.be * 1.0F;
                }

                if (var12 > 0.0) {
                    this.bc = true;
                }
            }

            if (this.bo != null) {
                this.a(this.bo, (float)30.0F, 30.0F);
            }

            if (this.E && !this.bT()) {
                this.bc = true;
            }

            if (this.Z.nextFloat() < 0.8F && (var3 || var4)) {
                this.bc = true;
            }

            this.o.A.b();
        } else {
            super.bt();
            this.a = null;
        }
    }

    protected void bR() {
        this.o.A.a("stroll");
        boolean var1 = false;
        int var2 = -1;
        int var3 = -1;
        int var4 = -1;
        float var5 = -99999.0F;

        for (int var6 = 0; var6 < 10; var6++) {
            int var7 = py.c(this.s + this.Z.nextInt(13) - 6.0);
            int var8 = py.c(this.t + this.Z.nextInt(7) - 3.0);
            int var9 = py.c(this.u + this.Z.nextInt(13) - 6.0);
            float var10 = this.a(new cw(var7, var8, var9));
            if (var10 > var5) {
                var5 = var10;
                var2 = var7;
                var3 = var8;
                var4 = var9;
                var1 = true;
            }
        }

        if (var1) {
            this.a = this.o.a(this, new cw(var2, var3, var4), 10.0F, true, false, false, true);
        }

        this.o.A.b();
    }

    protected void a(ru var1, float var2) {
    }

    public float a(cw var1) {
        return 0.0F;
    }

    protected ru bS() {
        return null;
    }

    @Override
    public boolean bz() {
        return super.bz() && this.a(new cw(this.s, this.C.b, this.u)) >= 0.0F;
    }

    public boolean bT() {
        return this.a != null;
    }

    public void a(azo var1) {
        this.a = var1;
    }

    public ru bU() {
        return this.bo;
    }

    public void b(ru var1) {
        this.bo = var1;
    }

    public boolean bV() {
        return this.d(new cw(this));
    }

    public boolean d(cw var1) {
        return this.br == -1.0F ? true : this.b.e(var1) < this.br * this.br;
    }

    public void a(cw var1, int var2) {
        this.b = var1;
        this.br = var2;
    }

    public cw bW() {
        return this.b;
    }

    public float bX() {
        return this.br;
    }

    public void bY() {
        this.br = -1.0F;
    }

    public boolean bZ() {
        return this.br != -1.0F;
    }

    @Override
    protected void bM() {
        super.bM();
        if (this.bO() && this.bP() != null && this.bP().o == this.o) {
            ru var1 = this.bP();
            this.a(new cw((int)var1.s, (int)var1.t, (int)var1.u), 5);
            float var2 = this.e(var1);
            if (this instanceof tc && ((tc)this).cb()) {
                if (var2 > 10.0F) {
                    this.a(true, true);
                }

                return;
            }

            if (!this.bt) {
                this.e.a(2, this.bs);
                this.o().a(false);
                this.bt = true;
            }

            this.n(var2);
            if (var2 > 4.0F) {
                this.o().a(var1, 1.0);
            }

            if (var2 > 6.0F) {
                double var3 = (var1.s - this.s) / var2;
                double var5 = (var1.t - this.t) / var2;
                double var7 = (var1.u - this.u) / var2;
                this.v = this.v + var3 * Math.abs(var3) * 0.4;
                this.w = this.w + var5 * Math.abs(var5) * 0.4;
                this.x = this.x + var7 * Math.abs(var7) * 0.4;
            }

            if (var2 > 10.0F) {
                this.a(true, true);
            }
        } else if (!this.bO() && this.bt) {
            this.bt = false;
            this.e.a(this.bs);
            this.o().a(true);
            this.bY();
        }
    }

    protected void n(float var1) {
    }
}

