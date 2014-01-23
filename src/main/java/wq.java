public class wq extends wk implements yj {
    public wq(ahn var1) {
        super(var1);
        this.a((float)0.4F, 1.8F);
        this.o().a(true);
        this.e.a(1, new vb(this, 1.25, 20, 10.0F));
        this.e.a(2, new va(this, 1.0));
        this.e.a(3, new uk(this, zh.class, 6.0F));
        this.e.a(4, new uz(this));
        this.f.a(1, new vn(this, ss.class, 0, true, false, yc.c));
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(4.0);
        this.a(yk.d).a(0.2F);
    }

    @Override
    public void e() {
        super.e();
        int var1 = py.c(this.s);
        int var2 = py.c(this.t);
        int var3 = py.c(this.u);
        if (this.O()) {
            this.a(ri.e, 1.0F);
        }

        if (this.o.a(new cw(var1, 0, var3)).a(new cw(var1, var2, var3)) > 1.0F) {
            this.a(ri.b, 1.0F);
        }

        for (int var4 = 0; var4 < 4; var4++) {
            var1 = py.c(this.s + (var4 % 2 * 2 - 1) * 0.25F);
            var2 = py.c(this.t);
            var3 = py.c(this.u + (var4 / 2 % 2 * 2 - 1) * 0.25F);
            if (this.o.c(new cw(var1, var2, var3)).o() == ayc.a
                && this.o.a(new cw(var1, 0, var3)).a(new cw(var1, var2, var3)) < 0.8F
                && ajz.aC.b(this.o, new cw(var1, var2, var3))) {
                this.o.b(new cw(var1, var2, var3), ajz.aC);
            }
        }
    }

    @Override
    protected adm w() {
        return adp.ay;
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(16);

        for (int var4 = 0; var4 < var3; var4++) {
            this.a(adp.ay, 1);
        }
    }

    @Override
    public void a(sr var1, float var2) {
        zt var3 = new zt(this.o, this);
        double var4 = var1.s - this.s;
        double var6 = var1.t + var1.h() - 1.1F - var3.t;
        double var8 = var1.u - this.u;
        float var10 = py.a(var4 * var4 + var8 * var8) * 0.2F;
        var3.c(var4, var6 + var10, var8, 1.6F, 12.0F);
        this.a("random.bow", (float)1.0F, 1.0F / (this.aK().nextFloat() * 0.4F + 0.8F));
        this.o.d(var3);
    }
}

