public class wg extends we {
    public wg(ahn var1) {
        super(var1);
        this.a((float)0.9F, 1.3F);
        this.o().a(true);
        this.e.a(0, new ub(this));
        this.e.a(1, new ux(this, 2.0));
        this.e.a(2, new tw(this, 1.0));
        this.e.a(3, new vi(this, 1.25, adp.O, false));
        this.e.a(4, new ud(this, 1.25));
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
        this.a(yk.a).a(10.0);
        this.a(yk.d).a(0.2F);
    }

    @Override
    protected String v() {
        return "mob.cow.say";
    }

    @Override
    protected String aV() {
        return "mob.cow.hurt";
    }

    @Override
    protected String aW() {
        return "mob.cow.hurt";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.cow.step", (float)0.15F, 1.0F);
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
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(3) + this.Z.nextInt(1 + var2);

        for (int var4 = 0; var4 < var3; var4++) {
            this.a(adp.aA, 1);
        }

        var3 = this.Z.nextInt(3) + 1 + this.Z.nextInt(1 + var2);

        for (int var6 = 0; var6 < var3; var6++) {
            if (this.am()) {
                this.a(adp.be, 1);
            } else {
                this.a(adp.bd, 1);
            }
        }
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.ar && !var1.bE.d) {
            if (var2.b-- == 1) {
                var1.bm.a(var1.bm.c, new ado(adp.aB));
            } else if (!var1.bm.a(new ado(adp.aB))) {
                var1.a(new ado(adp.aB, 1, 0), false);
            }

            return true;
        } else {
            return super.a(var1);
        }
    }

    public wg b(rr var1) {
        return new wg(this.o);
    }
}

