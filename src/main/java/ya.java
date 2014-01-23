import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ya extends yh {
    private int a;
    private int b;
    private int br = 30;
    private int bs = 3;

    public ya(ahn var1) {
        super(var1);
        this.e.a(1, new ub(this));
        this.e.a(2, new vg(this));
        this.e.a(3, new ts(this, wm.class, 6.0F, 1.0, 1.2));
        this.e.a(4, new un(this, 1.0, false));
        this.e.a(5, new va(this, 0.8));
        this.e.a(6, new uk(this, zh.class, 8.0F));
        this.e.a(6, new uz(this));
        this.f.a(1, new vn(this, zh.class, 0, true));
        this.f.a(2, new vm(this, false));
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.d).a(0.25);
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    public int ax() {
        return this.q() == null ? 3 : 3 + (int)(this.aU() - 1.0F);
    }

    @Override
    public void e(float var1, float var2) {
        super.e(var1, var2);
        this.b = (int)(this.b + var1 * 1.5F);
        if (this.b > this.br - 5) {
            this.b = this.br - 5;
        }
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Byte.valueOf((byte)-1));
        this.af.a(17, Byte.valueOf((byte)0));
        this.af.a(18, Byte.valueOf((byte)0));
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        if (this.af.a(17) == 1) {
            var1.a("powered", true);
        }

        var1.a("Fuse", (short)this.br);
        var1.a("ExplosionRadius", (byte)this.bs);
        var1.a("ignited", this.cd());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.af.b(17, (byte)(var1.n("powered") ? 1 : 0));
        if (var1.b("Fuse", 99)) {
            this.br = var1.e("Fuse");
        }

        if (var1.b("ExplosionRadius", 99)) {
            this.bs = var1.d("ExplosionRadius");
        }

        if (var1.n("ignited")) {
            this.ce();
        }
    }

    @Override
    public void m_() {
        if (this.aa()) {
            this.a = this.b;
            if (this.cd()) {
                this.a(1);
            }

            int var1 = this.cc();
            if (var1 > 0 && this.b == 0) {
                this.a("creeper.primed", (float)1.0F, 0.5F);
            }

            this.b += var1;
            if (this.b < 0) {
                this.b = 0;
            }

            if (this.b >= this.br) {
                this.b = this.br;
                this.cf();
            }
        }

        super.m_();
    }

    @Override
    protected String aV() {
        return "mob.creeper.say";
    }

    @Override
    protected String aW() {
        return "mob.creeper.death";
    }

    @Override
    public void a(ri var1) {
        super.a(var1);
        if (var1.j() instanceof ym) {
            int var2 = adm.b(adp.cd);
            int var3 = adm.b(adp.co);
            int var4 = var2 + this.Z.nextInt(var3 - var2 + 1);
            this.a(adm.d(var4), 1);
        }
    }

    @Override
    public boolean o(ru var1) {
        return true;
    }

    public boolean ca() {
        return this.af.a(17) == 1;
    }

    @Environment(EnvType.CLIENT)
    public float a(float var1) {
        return (this.a + (this.b - this.a) * var1) / (this.br - 2);
    }

    @Override
    protected adm w() {
        return adp.H;
    }

    public int cc() {
        return this.af.a(16);
    }

    public void a(int var1) {
        this.af.b(16, (byte)var1);
    }

    @Override
    public void a(xg var1) {
        super.a(var1);
        this.af.b(17, (byte)1);
    }

    @Override
    protected boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.d) {
            this.o.a(this.s + 0.5, this.t + 0.5, this.u + 0.5, "fire.ignite", 1.0F, this.Z.nextFloat() * 0.4F + 0.8F);
            var1.bd();
            if (!this.o.C) {
                this.ce();
                var2.a(1, var1);
                return true;
            }
        }

        return super.a(var1);
    }

    private void cf() {
        if (!this.o.C) {
            boolean var1 = this.o.P().b("mobGriefing");
            if (this.ca()) {
                this.o.a(this, this.s, this.t, this.u, this.bs * 2, var1);
            } else {
                this.o.a(this, this.s, this.t, this.u, this.bs, var1);
            }

            this.E();
        }
    }

    public boolean cd() {
        return this.af.a(18) != 0;
    }

    public void ce() {
        this.af.b(18, (byte)1);
    }
}

