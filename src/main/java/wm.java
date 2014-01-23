public class wm extends tc {
    private vi bs;

    public wm(ahn var1) {
        super(var1);
        this.a((float)0.6F, 0.8F);
        this.o().a(true);
        this.e.a(1, new ub(this));
        this.e.a(2, this.br);
        this.e.a(3, this.bs = new vi(this, 0.6, adp.aP, true));
        this.e.a(4, new ts(this, zh.class, 16.0F, 0.8, 1.33));
        this.e.a(5, new uc(this, 1.0, 10.0F, 5.0F));
        this.e.a(6, new uu(this, 0.8));
        this.e.a(7, new uj(this, 0.3F));
        this.e.a(8, new ut(this));
        this.e.a(9, new tw(this, 0.8));
        this.e.a(10, new va(this, 0.8));
        this.e.a(11, new uk(this, zh.class, 10.0F));
        this.f.a(1, new vq(this, wf.class, 750, false));
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(18, Byte.valueOf((byte)0));
    }

    @Override
    public void bs() {
        if (this.m().a()) {
            double var1 = this.m().b();
            if (var1 == 0.6) {
                this.b(true);
                this.c(false);
            } else if (var1 == 1.33) {
                this.b(false);
                this.c(true);
            } else {
                this.b(false);
                this.c(false);
            }
        } else {
            this.b(false);
            this.c(false);
        }
    }

    @Override
    protected boolean x() {
        return !this.ca() && this.aa > 2400;
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(10.0);
        this.a(yk.d).a(0.3F);
    }

    @Override
    public void e(float var1, float var2) {
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("CatType", this.ch());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.r(var1.f("CatType"));
    }

    @Override
    protected String v() {
        if (this.ca()) {
            if (this.cf()) {
                return "mob.cat.purr";
            } else {
                return this.Z.nextInt(4) == 0 ? "mob.cat.purreow" : "mob.cat.meow";
            }
        } else {
            return "";
        }
    }

    @Override
    protected String aV() {
        return "mob.cat.hitt";
    }

    @Override
    protected String aW() {
        return "mob.cat.hitt";
    }

    @Override
    protected float bi() {
        return 0.4F;
    }

    @Override
    protected adm w() {
        return adp.aA;
    }

    @Override
    public boolean o(ru var1) {
        return var1.a(ri.a(this), 3.0F);
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        this.br.a(false);
        return super.a(var1, var2);
    }

    @Override
    protected void b(boolean var1, int var2) {
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (this.ca()) {
            if (var1.b_().equalsIgnoreCase(this.b()) && !this.o.C && !this.d(var2)) {
                this.br.a(!this.cb());
            }
        } else if (this.bs.f() && var2 != null && var2.b() == adp.aP && var1.f(this) < 9.0) {
            if (!var1.bE.d) {
                var2.b--;
            }

            if (var2.b <= 0) {
                var1.bm.a(var1.bm.c, null);
            }

            if (!this.o.C) {
                if (this.Z.nextInt(3) == 0) {
                    this.j(true);
                    this.r(1 + this.o.r.nextInt(3));
                    this.b(var1.b_());
                    this.i(true);
                    this.br.a(true);
                    this.o.a(this, (byte)7);
                } else {
                    this.i(false);
                    this.o.a(this, (byte)6);
                }
            }

            return true;
        }

        return super.a(var1);
    }

    public wm b(rr var1) {
        wm var2 = new wm(this.o);
        if (this.ca()) {
            var2.b(this.b());
            var2.j(true);
            var2.r(this.ch());
        }

        return var2;
    }

    @Override
    public boolean d(ado var1) {
        return var1 != null && var1.b() == adp.aP;
    }

    @Override
    public boolean a(we var1) {
        if (var1 == this) {
            return false;
        }

        if (!this.ca()) {
            return false;
        }

        if (!(var1 instanceof wm)) {
            return false;
        }

        wm var2 = (wm)var1;
        return !var2.ca() ? false : this.cf() && var2.cf();
    }

    public int ch() {
        return this.af.a(18);
    }

    public void r(int var1) {
        this.af.b(18, (byte)var1);
    }

    @Override
    public boolean bz() {
        if (this.o.r.nextInt(3) == 0) {
            return false;
        }

        if (this.o.b(this.C) && this.o.a(this, this.C).isEmpty() && !this.o.d(this.C)) {
            cw var1 = new cw(this.s, this.C.b, this.u);
            if (var1.o() < 63) {
                return false;
            }

            aju var2 = this.o.c(var1.b());
            if (var2 == ajz.c || var2.o() == ayc.j) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String b_() {
        if (this.bI()) {
            return this.bH();
        } else {
            return this.ca() ? dw.a("entity.Cat.name") : super.b_();
        }
    }

    @Override
    public su a(su var1) {
        var1 = super.a(var1);
        if (this.o.r.nextInt(7) == 0) {
            for (int var2 = 0; var2 < 2; var2++) {
                wm var3 = new wm(this.o);
                var3.b(this.s, this.t, this.u, this.y, 0.0F);
                var3.b(-24000);
                this.o.d(var3);
            }
        }

        return var1;
    }
}

