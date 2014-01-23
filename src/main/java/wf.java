public class wf extends we {
    public float br;
    public float bs;
    public float bt;
    public float bu;
    public float bv = 1.0F;
    public int bw;
    public boolean bx;

    public wf(ahn var1) {
        super(var1);
        this.a((float)0.3F, 0.7F);
        this.bw = this.Z.nextInt(6000) + 6000;
        this.e.a(0, new ub(this));
        this.e.a(1, new ux(this, 1.4));
        this.e.a(2, new tw(this, 1.0));
        this.e.a(3, new vi(this, 1.0, adp.N, false));
        this.e.a(4, new ud(this, 1.1));
        this.e.a(5, new va(this, 1.0));
        this.e.a(6, new uk(this, zh.class, 6.0F));
        this.e.a(7, new uz(this));
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(4.0);
        this.a(yk.d).a(0.25);
    }

    @Override
    public void e() {
        super.e();
        this.bu = this.br;
        this.bt = this.bs;
        this.bs = (float)(this.bs + (this.D ? -1 : 4) * 0.3);
        if (this.bs < 0.0F) {
            this.bs = 0.0F;
        }

        if (this.bs > 1.0F) {
            this.bs = 1.0F;
        }

        if (!this.D && this.bv < 1.0F) {
            this.bv = 1.0F;
        }

        this.bv = (float)(this.bv * 0.9);
        if (!this.D && this.w < 0.0) {
            this.w *= 0.6;
        }

        this.br = this.br + this.bv * 2.0F;
        if (!this.o.C && !this.g() && !this.ca() && --this.bw <= 0) {
            this.a("mob.chicken.plop", (float)1.0F, (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F);
            this.a(adp.aK, 1);
            this.bw = this.Z.nextInt(6000) + 6000;
        }
    }

    @Override
    public void e(float var1, float var2) {
    }

    @Override
    protected String v() {
        return "mob.chicken.say";
    }

    @Override
    protected String aV() {
        return "mob.chicken.hurt";
    }

    @Override
    protected String aW() {
        return "mob.chicken.hurt";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.chicken.step", (float)0.15F, 1.0F);
    }

    @Override
    protected adm w() {
        return adp.G;
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(3) + this.Z.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.a(adp.G, 1);
        }

        if (this.am()) {
            this.a(adp.bg, 1);
        } else {
            this.a(adp.bf, 1);
        }
    }

    public wf b(rr var1) {
        return new wf(this.o);
    }

    @Override
    public boolean d(ado var1) {
        return var1 != null && var1.b() instanceof aeh;
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.bx = var1.n("IsChickenJockey");
    }

    @Override
    protected int e(zh var1) {
        return this.ca() ? 10 : super.e(var1);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("IsChickenJockey", this.bx);
    }

    @Override
    protected boolean x() {
        return this.ca() && this.l == null;
    }

    @Override
    public void ad() {
        super.ad();
        float var1 = py.a(this.aM * (float) Math.PI / 180.0F);
        float var2 = py.b(this.aM * (float) Math.PI / 180.0F);
        float var3 = 0.1F;
        float var4 = 0.0F;
        this.l.b(this.s + var3 * var1, this.t + this.N * 0.5F + this.l.ae() + var4, this.u - var3 * var2);
        if (this.l instanceof sr) {
            ((sr)this.l).aM = this.aM;
        }
    }

    public boolean ca() {
        return this.bx;
    }

    public void i(boolean var1) {
        this.bx = var1;
    }
}

