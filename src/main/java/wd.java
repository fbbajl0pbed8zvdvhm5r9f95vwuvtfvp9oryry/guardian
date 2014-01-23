import java.util.Calendar;

public class wd extends wc {
    private cw a;

    public wd(ahn var1) {
        super(var1);
        this.a((float)0.5F, 0.9F);
        this.a(true);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, new Byte((byte)0));
    }

    @Override
    protected float bi() {
        return 0.1F;
    }

    @Override
    protected float bj() {
        return super.bj() * 0.95F;
    }

    @Override
    protected String v() {
        return this.bQ() && this.Z.nextInt(4) != 0 ? null : "mob.bat.idle";
    }

    @Override
    protected String aV() {
        return "mob.bat.hurt";
    }

    @Override
    protected String aW() {
        return "mob.bat.death";
    }

    @Override
    public boolean V() {
        return false;
    }

    @Override
    protected void p(ru var1) {
    }

    @Override
    protected void br() {
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(6.0);
    }

    public boolean bQ() {
        return (this.af.a(16) & 1) != 0;
    }

    public void a(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            this.af.b(16, (byte)(var2 | 1));
        } else {
            this.af.b(16, (byte)(var2 & -2));
        }
    }

    @Override
    protected boolean bn() {
        return true;
    }

    @Override
    public void m_() {
        super.m_();
        if (this.bQ()) {
            this.v = this.w = this.x = 0.0;
            this.t = py.c(this.t) + 1.0 - this.N;
        } else {
            this.w *= 0.6F;
        }
    }

    @Override
    protected void bq() {
        super.bq();
        cw var1 = new cw(this);
        cw var2 = var1.a();
        if (this.bQ()) {
            if (!this.o.c(var2).r()) {
                this.a(false);
                this.o.a(null, 1015, var1, 0);
            } else {
                if (this.Z.nextInt(200) == 0) {
                    this.aO = this.Z.nextInt(360);
                }

                if (this.o.a(this, 4.0) != null) {
                    this.a(false);
                    this.o.a(null, 1015, var1, 0);
                }
            }
        } else {
            if (this.a != null && (!this.o.d(this.a) || this.a.o() < 1)) {
                this.a = null;
            }

            if (this.a == null || this.Z.nextInt(30) == 0 || this.a.c((int)this.s, (int)this.t, (int)this.u) < 4.0) {
                this.a = new cw(
                    (int)this.s + this.Z.nextInt(7) - this.Z.nextInt(7),
                    (int)this.t + this.Z.nextInt(6) - 2,
                    (int)this.u + this.Z.nextInt(7) - this.Z.nextInt(7)
                );
            }

            double var3 = this.a.n() + 0.5 - this.s;
            double var5 = this.a.o() + 0.1 - this.t;
            double var7 = this.a.p() + 0.5 - this.u;
            this.v = this.v + (Math.signum(var3) * 0.5 - this.v) * 0.1F;
            this.w = this.w + (Math.signum(var5) * 0.7F - this.w) * 0.1F;
            this.x = this.x + (Math.signum(var7) * 0.5 - this.x) * 0.1F;
            float var9 = (float)(Math.atan2(this.x, this.v) * 180.0 / (float) Math.PI) - 90.0F;
            float var10 = py.g(var9 - this.y);
            this.be = 0.5F;
            this.y += var10;
            if (this.Z.nextInt(100) == 0 && this.o.c(var2).r()) {
                this.a(true);
            }
        }
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    public void e(float var1, float var2) {
    }

    @Override
    protected void a(double var1, boolean var3, aju var4, cw var5) {
    }

    @Override
    public boolean az() {
        return true;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (!this.o.C && this.bQ()) {
            this.a(false);
        }

        return super.a(var1, var2);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.af.b(16, var1.d("BatFlags"));
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("BatFlags", this.af.a(16));
    }

    @Override
    public boolean bz() {
        cw var1 = new cw(this.s, this.C.b, this.u);
        if (var1.o() >= 63) {
            return false;
        }

        int var2 = this.o.l(var1);
        byte var3 = 4;
        if (this.a(this.o.X())) {
            var3 = 7;
        } else if (this.Z.nextBoolean()) {
            return false;
        }

        return var2 > this.Z.nextInt(var3) ? false : super.bz();
    }

    private boolean a(Calendar var1) {
        return var1.get(2) + 1 == 10 && var1.get(5) >= 20 || var1.get(2) + 1 == 11 && var1.get(5) <= 3;
    }
}

