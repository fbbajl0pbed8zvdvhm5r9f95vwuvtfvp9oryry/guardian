import java.util.Calendar;

public class ym extends yh implements yj {
    private vb a = new vb(this, 1.0, 20, 60, 15.0F);
    private un b = new un(this, zh.class, 1.2, false);

    public ym(ahn var1) {
        super(var1);
        this.e.a(1, new ub(this));
        this.e.a(2, new vd(this));
        this.e.a(3, new ua(this, 1.0));
        this.e.a(5, new va(this, 1.0));
        this.e.a(6, new uk(this, zh.class, 8.0F));
        this.e.a(6, new uz(this));
        this.f.a(1, new vm(this, false));
        this.f.a(2, new vn(this, zh.class, 0, true));
        if (var1 != null && !var1.C) {
            this.ca();
        }
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.d).a(0.25);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(13, new Byte((byte)0));
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    protected String v() {
        return "mob.skeleton.say";
    }

    @Override
    protected String aV() {
        return "mob.skeleton.hurt";
    }

    @Override
    protected String aW() {
        return "mob.skeleton.death";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.skeleton.step", (float)0.15F, 1.0F);
    }

    @Override
    public boolean o(ru var1) {
        if (super.o(var1)) {
            if (this.cc() == 1 && var1 instanceof sr) {
                ((sr)var1).c(new rq(rp.v.H, 200));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public sv bg() {
        return sv.b;
    }

    @Override
    public void e() {
        if (this.o.w() && !this.o.C) {
            float var1 = this.c(1.0F);
            if (var1 > 0.5F && this.Z.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F && this.o.j(new cw(this))) {
                boolean var2 = true;
                ado var3 = this.p(4);
                if (var3 != null) {
                    if (var3.g()) {
                        var3.b(var3.j() + this.Z.nextInt(2));
                        if (var3.j() >= var3.l()) {
                            this.a(var3);
                            this.c(4, null);
                        }
                    }

                    var2 = false;
                }

                if (var2) {
                    this.e(8);
                }
            }
        }

        if (this.o.C && this.cc() == 1) {
            this.a((float)0.72F, 2.34F);
        }

        super.e();
    }

    @Override
    public void ac() {
        super.ac();
        if (this.m instanceof sz) {
            sz var1 = (sz)this.m;
            this.aM = var1.aM;
        }
    }

    @Override
    public void a(ri var1) {
        super.a(var1);
        if (var1.i() instanceof zm && var1.j() instanceof zh) {
            zh var2 = (zh)var1.j();
            double var3 = var2.s - this.s;
            double var5 = var2.u - this.u;
            if (var3 * var3 + var5 * var5 >= 2500.0) {
                var2.a(ot.v);
            }
        }
    }

    @Override
    protected adm w() {
        return adp.g;
    }

    @Override
    protected void b(boolean var1, int var2) {
        if (this.cc() == 1) {
            int var3 = this.Z.nextInt(3 + var2) - 1;

            for (int var4 = 0; var4 < var3; var4++) {
                this.a(adp.h, 1);
            }
        } else {
            int var5 = this.Z.nextInt(3 + var2);

            for (int var7 = 0; var7 < var5; var7++) {
                this.a(adp.g, 1);
            }
        }

        int var6 = this.Z.nextInt(3 + var2);

        for (int var8 = 0; var8 < var6; var8++) {
            this.a(adp.aS, 1);
        }
    }

    @Override
    protected void aX() {
        if (this.cc() == 1) {
            this.a(new ado(adp.bL, 1, 1), 0.0F);
        }
    }

    @Override
    protected void bD() {
        super.bD();
        this.c(0, new ado(adp.f));
    }

    @Override
    public su a(su var1) {
        var1 = super.a(var1);
        if (this.o.s instanceof ars && this.aK().nextInt(5) > 0) {
            this.e.a(4, this.b);
            this.a(1);
            this.c(0, new ado(adp.q));
            this.a(yk.e).a(4.0);
        } else {
            this.e.a(4, this.a);
            this.bD();
            this.bE();
        }

        this.h(this.Z.nextFloat() < 0.55F * this.o.b(this.s, this.t, this.u));
        if (this.p(4) == null) {
            Calendar var2 = this.o.X();
            if (var2.get(2) + 1 == 10 && var2.get(5) == 31 && this.Z.nextFloat() < 0.25F) {
                this.c(4, new ado(this.Z.nextFloat() < 0.1F ? ajz.aP : ajz.aK));
                this.g[4] = 0.0F;
            }
        }

        return var1;
    }

    public void ca() {
        this.e.a(this.b);
        this.e.a(this.a);
        ado var1 = this.bh();
        if (var1 != null && var1.b() == adp.f) {
            this.e.a(4, this.a);
        } else {
            this.e.a(4, this.b);
        }
    }

    @Override
    public void a(sr var1, float var2) {
        zm var3 = new zm(this.o, this, var1, 1.6F, 14 - this.o.aa().a() * 4);
        int var4 = agf.a(agd.u.A, this.bh());
        int var5 = agf.a(agd.v.A, this.bh());
        var3.b(var2 * 2.0F + (this.Z.nextGaussian() * 0.25 + this.o.aa().a() * 0.11F));
        if (var4 > 0) {
            var3.b(var3.e() + var4 * 0.5 + 0.5);
        }

        if (var5 > 0) {
            var3.a(var5);
        }

        if (agf.a(agd.w.A, this.bh()) > 0 || this.cc() == 1) {
            var3.e(100);
        }

        this.a("random.bow", (float)1.0F, 1.0F / (this.aK().nextFloat() * 0.4F + 0.8F));
        this.o.d(var3);
    }

    public int cc() {
        return this.af.a(13);
    }

    public void a(int var1) {
        this.af.b(13, (byte)var1);
        this.ae = var1 == 1;
        if (var1 == 1) {
            this.a((float)0.72F, 2.34F);
        } else {
            this.a((float)0.6F, 1.8F);
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("SkeletonType", 99)) {
            byte var2 = var1.d("SkeletonType");
            this.a(var2);
        }

        this.ca();
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("SkeletonType", (byte)this.cc());
    }

    @Override
    public void c(int var1, ado var2) {
        super.c(var1, var2);
        if (!this.o.C && var1 == 0) {
            this.ca();
        }
    }

    @Override
    public double ae() {
        return super.ae() - 0.5;
    }
}

