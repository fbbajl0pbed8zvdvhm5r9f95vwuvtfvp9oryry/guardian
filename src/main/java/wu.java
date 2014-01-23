import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class wu extends tc {
    private float bs;
    private float bt;
    private boolean bu;
    private boolean bv;
    private float bw;
    private float bx;

    public wu(ahn var1) {
        super(var1);
        this.a((float)0.6F, 0.8F);
        this.o().a(true);
        this.e.a(1, new ub(this));
        this.e.a(2, this.br);
        this.e.a(3, new uj(this, 0.4F));
        this.e.a(4, new un(this, 1.0, true));
        this.e.a(5, new uc(this, 1.0, 10.0F, 2.0F));
        this.e.a(6, new tw(this, 1.0));
        this.e.a(7, new va(this, 1.0));
        this.e.a(8, new tu(this, 8.0F));
        this.e.a(9, new uk(this, zh.class, 8.0F));
        this.e.a(9, new uz(this));
        this.f.a(1, new vr(this));
        this.f.a(2, new vs(this));
        this.f.a(3, new vm(this, true));
        this.f.a(4, new vq(this, wo.class, 200, false));
        this.j(false);
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.d).a(0.3F);
        if (this.ca()) {
            this.a(yk.a).a(20.0);
        } else {
            this.a(yk.a).a(8.0);
        }
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    public void d(sr var1) {
        super.d(var1);
        if (var1 == null) {
            this.l(false);
        } else if (!this.ca()) {
            this.l(true);
        }
    }

    @Override
    protected void bs() {
        this.af.b(18, this.aU());
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(18, new Float(this.aU()));
        this.af.a(19, new Byte((byte)0));
        this.af.a(20, new Byte((byte)ako.b(1)));
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.wolf.step", (float)0.15F, 1.0F);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Angry", this.cj());
        var1.a("CollarColor", (byte)this.ck());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.l(var1.n("Angry"));
        if (var1.b("CollarColor", 99)) {
            this.r(var1.d("CollarColor"));
        }
    }

    @Override
    protected String v() {
        if (this.cj()) {
            return "mob.wolf.growl";
        } else if (this.Z.nextInt(3) == 0) {
            return this.ca() && this.af.d(18) < 10.0F ? "mob.wolf.whine" : "mob.wolf.panting";
        } else {
            return "mob.wolf.bark";
        }
    }

    @Override
    protected String aV() {
        return "mob.wolf.hurt";
    }

    @Override
    protected String aW() {
        return "mob.wolf.death";
    }

    @Override
    protected float bi() {
        return 0.4F;
    }

    @Override
    protected adm w() {
        return adm.d(-1);
    }

    @Override
    public void e() {
        super.e();
        if (!this.o.C && this.bu && !this.bv && !this.bT() && this.D) {
            this.bv = true;
            this.bw = 0.0F;
            this.bx = 0.0F;
            this.o.a(this, (byte)8);
        }
    }

    @Override
    public void m_() {
        super.m_();
        this.bt = this.bs;
        if (this.cl()) {
            this.bs = this.bs + (1.0F - this.bs) * 0.4F;
        } else {
            this.bs = this.bs + (0.0F - this.bs) * 0.4F;
        }

        if (this.cl()) {
            this.i = 10;
        }

        if (this.O()) {
            this.bu = true;
            this.bv = false;
            this.bw = 0.0F;
            this.bx = 0.0F;
        } else if ((this.bu || this.bv) && this.bv) {
            if (this.bw == 0.0F) {
                this.a("mob.wolf.shake", (float)this.bi(), (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F);
            }

            this.bx = this.bw;
            this.bw += 0.05F;
            if (this.bx >= 2.0F) {
                this.bu = false;
                this.bv = false;
                this.bx = 0.0F;
                this.bw = 0.0F;
            }

            if (this.bw > 0.4F) {
                float var1 = (float)this.C.b;
                int var2 = (int)(py.a((this.bw - 0.4F) * (float) Math.PI) * 7.0F);

                for (int var3 = 0; var3 < var2; var3++) {
                    float var4 = (this.Z.nextFloat() * 2.0F - 1.0F) * this.M * 0.5F;
                    float var5 = (this.Z.nextFloat() * 2.0F - 1.0F) * this.M * 0.5F;
                    this.o.a("splash", this.s + var4, var1 + 0.8F, this.u + var5, this.v, this.w, this.x);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean ch() {
        return this.bu;
    }

    @Environment(EnvType.CLIENT)
    public float o(float var1) {
        return 0.75F + (this.bx + (this.bw - this.bx) * var1) / 2.0F * 0.25F;
    }

    @Environment(EnvType.CLIENT)
    public float h(float var1, float var2) {
        float var3 = (this.bx + (this.bw - this.bx) * var1 + var2) / 1.8F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        } else if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        return py.a(var3 * (float) Math.PI) * py.a(var3 * (float) Math.PI * 11.0F) * 0.15F * (float) Math.PI;
    }

    @Environment(EnvType.CLIENT)
    public float p(float var1) {
        return (this.bt + (this.bs - this.bt) * var1) * 0.15F * (float) Math.PI;
    }

    @Override
    public float h() {
        return this.N * 0.8F;
    }

    @Override
    public int z() {
        return this.cb() ? 20 : super.z();
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        ru var3 = var1.j();
        this.br.a(false);
        if (var3 != null && !(var3 instanceof zh) && !(var3 instanceof zm)) {
            var2 = (var2 + 1.0F) / 2.0F;
        }

        return super.a(var1, var2);
    }

    @Override
    public boolean o(ru var1) {
        int var2 = this.ca() ? 4 : 2;
        return var1.a(ri.a(this), var2);
    }

    @Override
    public void j(boolean var1) {
        super.j(var1);
        if (var1) {
            this.a(yk.a).a(20.0);
        } else {
            this.a(yk.a).a(8.0);
        }
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (this.ca()) {
            if (var2 != null) {
                if (var2.b() instanceof adi) {
                    adi var3 = (adi)var2.b();
                    if (var3.i() && this.af.d(18) < 20.0F) {
                        if (!var1.bE.d) {
                            var2.b--;
                        }

                        this.e((float)var3.g(var2));
                        if (var2.b <= 0) {
                            var1.bm.a(var1.bm.c, null);
                        }

                        return true;
                    }
                } else if (var2.b() == adp.aR) {
                    int var4 = ako.b(var2.k());
                    if (var4 != this.ck()) {
                        this.r(var4);
                        if (!var1.bE.d && --var2.b <= 0) {
                            var1.bm.a(var1.bm.c, null);
                        }

                        return true;
                    }
                }
            }

            if (var1.b_().equalsIgnoreCase(this.b()) && !this.o.C && !this.d(var2)) {
                this.br.a(!this.cb());
                this.bc = false;
                this.a((azo)null);
                this.b((ru)null);
                this.d((sr)null);
            }
        } else if (var2 != null && var2.b() == adp.aS && !this.cj()) {
            if (!var1.bE.d) {
                var2.b--;
            }

            if (var2.b <= 0) {
                var1.bm.a(var1.bm.c, null);
            }

            if (!this.o.C) {
                if (this.Z.nextInt(3) == 0) {
                    this.j(true);
                    this.a((azo)null);
                    this.d((sr)null);
                    this.br.a(true);
                    this.f(20.0F);
                    this.b(var1.b_());
                    this.i(true);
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

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 8) {
            this.bv = true;
            this.bw = 0.0F;
            this.bx = 0.0F;
        } else {
            super.a(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public float ci() {
        if (this.cj()) {
            return 1.5393804F;
        } else {
            return this.ca() ? (0.55F - (20.0F - this.af.d(18)) * 0.02F) * (float) Math.PI : (float) (Math.PI / 5);
        }
    }

    @Override
    public boolean d(ado var1) {
        if (var1 == null) {
            return false;
        } else {
            return !(var1.b() instanceof adi) ? false : ((adi)var1.b()).i();
        }
    }

    @Override
    public int bC() {
        return 8;
    }

    public boolean cj() {
        return (this.af.a(16) & 2) != 0;
    }

    public void l(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            this.af.b(16, (byte)(var2 | 2));
        } else {
            this.af.b(16, (byte)(var2 & -3));
        }
    }

    public int ck() {
        return this.af.a(20) & 15;
    }

    public void r(int var1) {
        this.af.b(20, (byte)(var1 & 15));
    }

    public wu b(rr var1) {
        wu var2 = new wu(this.o);
        String var3 = this.b();
        if (var3 != null && var3.trim().length() > 0) {
            var2.b(var3);
            var2.j(true);
        }

        return var2;
    }

    public void m(boolean var1) {
        if (var1) {
            this.af.b(19, (byte)1);
        } else {
            this.af.b(19, (byte)0);
        }
    }

    @Override
    public boolean a(we var1) {
        if (var1 == this) {
            return false;
        } else if (!this.ca()) {
            return false;
        } else if (!(var1 instanceof wu)) {
            return false;
        } else {
            wu var2 = (wu)var1;
            if (!var2.ca()) {
                return false;
            } else {
                return var2.cb() ? false : this.cf() && var2.cf();
            }
        }
    }

    public boolean cl() {
        return this.af.a(19) == 1;
    }

    @Override
    protected boolean x() {
        return !this.ca() && this.aa > 2400;
    }

    @Override
    public boolean a(sr var1, sr var2) {
        if (!(var1 instanceof ya) && !(var1 instanceof ye)) {
            if (var1 instanceof wu) {
                wu var3 = (wu)var1;
                if (var3.ca() && var3.cc() == var2) {
                    return false;
                }
            }

            return var1 instanceof zh && var2 instanceof zh && !((zh)var2).a((zh)var1) ? false : !(var1 instanceof wh) || !((wh)var1).cd();
        } else {
            return false;
        }
    }
}

