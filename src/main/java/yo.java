public class yo extends yh {
    public yo(ahn var1) {
        super(var1);
        this.a((float)1.4F, 0.9F);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, new Byte((byte)0));
    }

    @Override
    public void m_() {
        super.m_();
        if (!this.o.C) {
            this.a(this.E);
        }
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(16.0);
        this.a(yk.d).a(0.8F);
    }

    @Override
    protected ru bS() {
        float var1 = this.c(1.0F);
        if (var1 < 0.5F) {
            double var2 = 16.0;
            return this.o.b(this, var2);
        } else {
            return null;
        }
    }

    @Override
    protected String v() {
        return "mob.spider.say";
    }

    @Override
    protected String aV() {
        return "mob.spider.say";
    }

    @Override
    protected String aW() {
        return "mob.spider.death";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.spider.step", (float)0.15F, 1.0F);
    }

    @Override
    protected void a(ru var1, float var2) {
        float var3 = this.c(1.0F);
        if (var3 > 0.5F && this.Z.nextInt(100) == 0) {
            this.bo = null;
        } else {
            if (!(var2 > 2.0F) || !(var2 < 6.0F) || this.Z.nextInt(10) != 0) {
                super.a(var1, var2);
            } else if (this.D) {
                double var4 = var1.s - this.s;
                double var6 = var1.u - this.u;
                float var8 = py.a(var4 * var4 + var6 * var6);
                this.v = var4 / var8 * 0.5 * 0.8F + this.v * 0.2F;
                this.x = var6 / var8 * 0.5 * 0.8F + this.x * 0.2F;
                this.w = 0.4F;
            }
        }
    }

    @Override
    protected adm w() {
        return adp.F;
    }

    @Override
    protected void b(boolean var1, int var2) {
        super.b(var1, var2);
        if (var1 && (this.Z.nextInt(3) == 0 || this.Z.nextInt(1 + var2) > 0)) {
            this.a(adp.bp, 1);
        }
    }

    @Override
    public boolean h_() {
        return this.ca();
    }

    @Override
    public void at() {
    }

    @Override
    public sv bg() {
        return sv.c;
    }

    @Override
    public boolean d(rq var1) {
        return var1.a() == rp.u.H ? false : super.d(var1);
    }

    public boolean ca() {
        return (this.af.a(16) & 1) != 0;
    }

    public void a(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.af.b(16, var2);
    }

    @Override
    public su a(su var1) {
        var1 = super.a(var1);
        if (this.o.r.nextInt(100) == 0) {
            ym var2 = new ym(this.o);
            var2.b(this.s, this.t, this.u, this.y, 0.0F);
            var2.a((su)null);
            this.o.d(var2);
            var2.a(this);
        }

        if (var1 == null) {
            var1 = new yp();
            if (this.o.aa() == qs.d && this.o.r.nextFloat() < 0.1F * this.o.b(this.s, this.t, this.u)) {
                ((yp)var1).a(this.o.r);
            }
        }

        if (var1 instanceof yp) {
            int var4 = ((yp)var1).a;
            if (var4 > 0 && rp.a[var4] != null) {
                this.c(new rq(var4, Integer.MAX_VALUE));
            }
        }

        return var1;
    }
}

