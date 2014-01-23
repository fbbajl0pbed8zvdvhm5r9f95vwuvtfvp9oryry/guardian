public class yn extends ss implements yc {
    public float a;
    public float b;
    public float bm;
    private int bn;

    public yn(ahn var1) {
        super(var1);
        int var2 = 1 << this.Z.nextInt(3);
        this.L = 0.0F;
        this.bn = this.Z.nextInt(20) + 10;
        this.a(var2);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, new Byte((byte)1));
    }

    protected void a(int var1) {
        this.af.b(16, new Byte((byte)var1));
        this.a((float)(0.6F * var1), 0.6F * var1);
        this.b(this.s, this.t, this.u);
        this.a(yk.a).a(var1 * var1);
        this.f(this.bb());
        this.d = var1;
    }

    public int bY() {
        return this.af.a(16);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Size", this.bY() - 1);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        int var2 = var1.f("Size");
        if (var2 < 0) {
            var2 = 0;
        }

        this.a(var2 + 1);
    }

    protected String bQ() {
        return "slime";
    }

    protected String bW() {
        return "mob.slime." + (this.bY() > 1 ? "big" : "small");
    }

    @Override
    public void m_() {
        if (!this.o.C && this.o.aa() == qs.a && this.bY() > 0) {
            this.K = true;
        }

        this.b = this.b + (this.a - this.b) * 0.5F;
        this.bm = this.b;
        boolean var1 = this.D;
        super.m_();
        if (this.D && !var1) {
            int var2 = this.bY();

            for (int var3 = 0; var3 < var2 * 8; var3++) {
                float var4 = this.Z.nextFloat() * (float) Math.PI * 2.0F;
                float var5 = this.Z.nextFloat() * 0.5F + 0.5F;
                float var6 = py.a(var4) * var2 * 0.5F * var5;
                float var7 = py.b(var4) * var2 * 0.5F * var5;
                this.o.a(this.bQ(), this.s + var6, this.C.b, this.u + var7, 0.0, 0.0, 0.0);
            }

            if (this.bX()) {
                this.a(this.bW(), (float)this.bi(), ((this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            }

            this.a = -0.5F;
        } else if (!this.D && var1) {
            this.a = 1.0F;
        }

        this.bT();
        if (this.o.C) {
            int var8 = this.bY();
            this.a((float)(0.6F * var8), 0.6F * var8);
        }
    }

    @Override
    protected void bt() {
        this.y();
        zh var1 = this.o.b(this, 16.0);
        if (var1 != null) {
            this.a(var1, 10.0F, 20.0F);
        }

        if (this.D && this.bn-- <= 0) {
            this.bn = this.bS();
            if (var1 != null) {
                this.bn /= 3;
            }

            this.bc = true;
            if (this.bZ()) {
                this.a(this.bW(), (float)this.bi(), ((this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F) * 0.8F);
            }

            this.bd = 1.0F - this.Z.nextFloat() * 2.0F;
            this.be = 1 * this.bY();
        } else {
            this.bc = false;
            if (this.D) {
                this.bd = this.be = 0.0F;
            }
        }
    }

    protected void bT() {
        this.a *= 0.6F;
    }

    protected int bS() {
        return this.Z.nextInt(20) + 10;
    }

    protected yn bR() {
        return new yn(this.o);
    }

    @Override
    public void E() {
        int var1 = this.bY();
        if (!this.o.C && var1 > 1 && this.aU() <= 0.0F) {
            int var2 = 2 + this.Z.nextInt(3);

            for (int var3 = 0; var3 < var2; var3++) {
                float var4 = (var3 % 2 - 0.5F) * var1 / 4.0F;
                float var5 = (var3 / 2 - 0.5F) * var1 / 4.0F;
                yn var6 = this.bR();
                var6.a(var1 / 2);
                var6.b(this.s + var4, this.t + 0.5, this.u + var5, this.Z.nextFloat() * 360.0F, 0.0F);
                this.o.d(var6);
            }
        }

        super.E();
    }

    @Override
    public void b_(zh var1) {
        if (this.bU()) {
            int var2 = this.bY();
            if (this.q(var1) && this.f(var1) < 0.6 * var2 * (0.6 * var2) && var1.a(ri.a(this), this.bV())) {
                this.a("mob.attack", (float)1.0F, (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F);
            }
        }
    }

    protected boolean bU() {
        return this.bY() > 1;
    }

    protected int bV() {
        return this.bY();
    }

    @Override
    protected String aV() {
        return "mob.slime." + (this.bY() > 1 ? "big" : "small");
    }

    @Override
    protected String aW() {
        return "mob.slime." + (this.bY() > 1 ? "big" : "small");
    }

    @Override
    protected adm w() {
        return this.bY() == 1 ? adp.aH : adm.d(0);
    }

    @Override
    public boolean bz() {
        aqz var1 = this.o.f(new cw(py.c(this.s), 0, py.c(this.u)));
        if (this.o.O().u() == ahx.c && this.Z.nextInt(4) != 1) {
            return false;
        }

        if (this.bY() == 1 || this.o.aa() != qs.a) {
            aif var2 = this.o.a(new cw(py.c(this.s), 0, py.c(this.u)));
            if (var2 == aif.u
                && this.t > 50.0
                && this.t < 70.0
                && this.Z.nextFloat() < 0.5F
                && this.Z.nextFloat() < this.o.y()
                && this.o.l(new cw(this)) <= this.Z.nextInt(8)) {
                return super.bz();
            }

            if (this.Z.nextInt(10) == 0 && var1.a(987234911L).nextInt(10) == 0 && this.t < 40.0) {
                return super.bz();
            }
        }

        return false;
    }

    @Override
    protected float bi() {
        return 0.4F * this.bY();
    }

    @Override
    public int z() {
        return 0;
    }

    protected boolean bZ() {
        return this.bY() > 0;
    }

    protected boolean bX() {
        return this.bY() > 2;
    }
}

