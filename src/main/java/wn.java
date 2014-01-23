public class wn extends we {
    private final tx br;

    public wn(ahn var1) {
        super(var1);
        this.a((float)0.9F, 0.9F);
        this.o().a(true);
        this.e.a(0, new ub(this));
        this.e.a(1, new ux(this, 1.25));
        this.e.a(2, this.br = new tx(this, 0.3F));
        this.e.a(3, new tw(this, 1.0));
        this.e.a(4, new vi(this, 1.2, adp.bM, false));
        this.e.a(4, new vi(this, 1.2, adp.bF, false));
        this.e.a(5, new ud(this, 1.1));
        this.e.a(6, new va(this, 1.0));
        this.e.a(7, new uk(this, zh.class, 6.0F));
        this.e.a(8, new uz(this));
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(10.0);
        this.a(yk.d).a(0.25);
    }

    @Override
    protected void bq() {
        super.bq();
    }

    @Override
    public boolean bF() {
        ado var1 = ((zh)this.l).bh();
        return var1 != null && var1.b() == adp.bM;
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Byte.valueOf((byte)0));
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Saddle", this.ca());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.i(var1.n("Saddle"));
    }

    @Override
    protected String v() {
        return "mob.pig.say";
    }

    @Override
    protected String aV() {
        return "mob.pig.say";
    }

    @Override
    protected String aW() {
        return "mob.pig.death";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.pig.step", (float)0.15F, 1.0F);
    }

    @Override
    public boolean a(zh var1) {
        if (super.a(var1)) {
            return true;
        }

        if (!this.ca() || this.o.C || this.l != null && this.l != var1) {
            return false;
        }

        var1.a(this);
        return true;
    }

    @Override
    protected adm w() {
        return this.am() ? adp.am : adp.al;
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(3) + 1 + this.Z.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            if (this.am()) {
                this.a(adp.am, 1);
            } else {
                this.a(adp.al, 1);
            }
        }

        if (this.ca()) {
            this.a(adp.av, 1);
        }
    }

    public boolean ca() {
        return (this.af.a(16) & 1) != 0;
    }

    public void i(boolean var1) {
        if (var1) {
            this.af.b(16, (byte)1);
        } else {
            this.af.b(16, (byte)0);
        }
    }

    @Override
    public void a(xg var1) {
        if (!this.o.C) {
            yi var2 = new yi(this.o);
            var2.c(0, new ado(adp.B));
            var2.b(this.s, this.t, this.u, this.y, this.z);
            this.o.d(var2);
            this.E();
        }
    }

    @Override
    public void e(float var1, float var2) {
        super.e(var1, var2);
        if (var1 > 5.0F && this.l instanceof zh) {
            ((zh)this.l).a(ot.u);
        }
    }

    public wn b(rr var1) {
        return new wn(this.o);
    }

    @Override
    public boolean d(ado var1) {
        return var1 != null && var1.b() == adp.bF;
    }

    public tx cb() {
        return this.br;
    }
}

