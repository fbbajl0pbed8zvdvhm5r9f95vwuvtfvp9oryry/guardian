import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class boy extends bov {
    public final bms b;
    private final ph bO;
    private double bP;
    private double bQ;
    private double bR;
    private float bS;
    private float bT;
    private boolean bU;
    private boolean bV;
    private int bW;
    private boolean bX;
    private String bY;
    public bow c;
    protected bby d;
    protected int e;
    public int f;
    public float g;
    public float h;
    public float i;
    public float bL;
    private int cd;
    private float ce;
    public float bM;
    public float bN;

    public boy(bby var1, ahn var2, bda var3, bms var4, ph var5) {
        super(var2, var3.e());
        this.b = var4;
        this.bO = var5;
        this.d = var1;
        this.ap = 0;
    }

    @Override
    public boolean a(ri var1, float var2) {
        return false;
    }

    @Override
    public void e(float var1) {
    }

    @Override
    public void a(ru var1) {
        super.a(var1);
        if (var1 instanceof xk) {
            this.d.X().a(new byc(this, (xk)var1));
        }
    }

    @Override
    public void m_() {
        if (this.o.e(new cw(this.s, 0.0, this.u))) {
            super.m_();
            if (this.an()) {
                this.b.a(new jt(this.y, this.z, this.D));
                this.b.a(new jz(this.bd, this.be, this.c.c, this.c.d));
            } else {
                this.l();
            }
        }
    }

    public void l() {
        boolean var1 = this.ap();
        if (var1 != this.bV) {
            if (var1) {
                this.b.a(new jx(this, jy.d));
            } else {
                this.b.a(new jx(this, jy.e));
            }

            this.bV = var1;
        }

        boolean var2 = this.ao();
        if (var2 != this.bU) {
            if (var2) {
                this.b.a(new jx(this, jy.a));
            } else {
                this.b.a(new jx(this, jy.b));
            }

            this.bU = var2;
        }

        double var3 = this.s - this.bP;
        double var5 = this.C.b - this.bQ;
        double var7 = this.u - this.bR;
        double var9 = this.y - this.bS;
        double var11 = this.z - this.bT;
        boolean var13 = var3 * var3 + var5 * var5 + var7 * var7 > 9.0E-4 || this.bW >= 20;
        boolean var14 = var9 != 0.0 || var11 != 0.0;
        if (this.m != null) {
            this.b.a(new js(this.v, -999.0, -999.0, this.x, this.y, this.z, this.D));
            var13 = false;
        } else if (var13 && var14) {
            this.b.a(new js(this.s, this.C.b, this.t, this.u, this.y, this.z, this.D));
        } else if (var13) {
            this.b.a(new jr(this.s, this.C.b, this.t, this.u, this.D));
        } else if (var14) {
            this.b.a(new jt(this.y, this.z, this.D));
        } else {
            this.b.a(new jq(this.D));
        }

        this.bW++;
        if (var13) {
            this.bP = this.s;
            this.bQ = this.C.b;
            this.bR = this.u;
            this.bW = 0;
        }

        if (var14) {
            this.bS = this.y;
            this.bT = this.z;
        }
    }

    @Override
    public xj a(boolean var1) {
        jw var2 = var1 ? jw.d : jw.e;
        this.b.a(new jv(var2, cw.a, de.a));
        return null;
    }

    @Override
    protected void a(xj var1) {
    }

    public void e(String var1) {
        this.b.a(new je(var1));
    }

    @Override
    public void bd() {
        super.bd();
        this.b.a(new kd());
    }

    @Override
    public void bI() {
        this.b.a(new jf(jg.a));
    }

    @Override
    protected void d(ri var1, float var2) {
        if (!this.b(var1)) {
            this.f(this.aU() - var2);
        }
    }

    @Override
    public void n() {
        this.b.a(new jl(this.bo.d));
        this.m();
    }

    public void m() {
        this.bm.b((ado)null);
        super.n();
        this.d.a((bfc)null);
    }

    public void m(float var1) {
        if (this.bX) {
            float var2 = this.aU() - var1;
            if (var2 <= 0.0F) {
                this.f(var1);
                if (var2 < 0.0F) {
                    this.ad = this.aH / 2;
                }
            } else {
                this.bb = var2;
                this.f(this.aU());
                this.ad = this.aH;
                this.d(ri.j, var2);
                this.ax = this.ay = 10;
            }
        } else {
            this.f(var1);
            this.bX = true;
        }
    }

    @Override
    public void a(oy var1, int var2) {
        if (var1 != null) {
            if (var1.f) {
                super.a(var1, var2);
            }
        }
    }

    @Override
    public void t() {
        this.b.a(new ju(this.bE));
    }

    protected void o() {
        this.b.a(new jx(this, jy.f, (int)(this.v() * 100.0F)));
    }

    public void p() {
        this.b.a(new jx(this, jy.g));
    }

    public void f(String var1) {
        this.bY = var1;
    }

    public String q() {
        return this.bY;
    }

    public ph r() {
        return this.bO;
    }

    @Override
    public void b(fv var1) {
        this.d.r.b().a(var1);
    }

    @Override
    protected boolean j(double var1, double var3, double var5) {
        cw var7 = new cw(var1, var3, var5);
        double var8 = var1 - var7.n();
        double var10 = var5 - var7.p();
        if (!this.d(var7)) {
            byte var12 = -1;
            double var13 = 9999.0;
            if (this.d(var7.e()) && var8 < var13) {
                var13 = var8;
                var12 = 0;
            }

            if (this.d(var7.f()) && 1.0 - var8 < var13) {
                var13 = 1.0 - var8;
                var12 = 1;
            }

            if (this.d(var7.c()) && var10 < var13) {
                var13 = var10;
                var12 = 4;
            }

            if (this.d(var7.d()) && 1.0 - var10 < var13) {
                var13 = 1.0 - var10;
                var12 = 5;
            }

            float var15 = 0.1F;
            if (var12 == 0) {
                this.v = -var15;
            }

            if (var12 == 1) {
                this.v = var15;
            }

            if (var12 == 4) {
                this.x = -var15;
            }

            if (var12 == 5) {
                this.x = var15;
            }
        }

        return false;
    }

    private boolean d(cw var1) {
        return !this.o.c(var1).r() && !this.o.c(var1.a()).r();
    }

    @Override
    public void c(boolean var1) {
        super.c(var1);
        this.f = var1 ? 600 : 0;
    }

    public void a(float var1, int var2, int var3) {
        this.bH = var1;
        this.bG = var2;
        this.bF = var3;
    }

    @Override
    public void a(fv var1) {
        this.d.r.b().a(var1);
    }

    @Override
    public boolean a(int var1, String var2) {
        return var1 <= 0;
    }

    @Override
    public cw e_() {
        return new cw(this.s + 0.5, this.t + 0.5, this.u + 0.5);
    }

    @Override
    public void a(String var1, float var2, float var3) {
        this.o.a(this.s, this.t - this.L, this.u, var1, var2, var3, false);
    }

    @Override
    public boolean bu() {
        return true;
    }

    public boolean u() {
        return this.m != null && this.m instanceof wh;
    }

    public float v() {
        return this.ce;
    }

    @Override
    public void a(app var1) {
        if (var1 instanceof aqm) {
            this.d.a(new bhi((aqm)var1));
        } else if (var1 instanceof apw) {
            this.d.a(new bgr(((apw)var1).a()));
        }
    }

    @Override
    public void a(agz var1) {
        this.d.a(new bgr(var1));
    }

    @Override
    public void b(ado var1) {
        adm var2 = var1.b();
        if (var2 == adp.bB) {
            this.d.a(new bgo(this, var1, false));
        } else if (var2 == adp.bA) {
            this.d.a(new bgo(this, var1, true));
        }
    }

    @Override
    public void a(qq var1) {
        this.d.a(new bgs(this.bm, var1));
    }

    @Override
    public void a(qz var1) {
        String var2 = var1.m();
        if ("minecraft:chest".equals(var2)) {
            this.d.a(new bgs(this.bm, var1));
        } else if ("minecraft:hopper".equals(var2)) {
            this.d.a(new bhd(this.bm, var1));
        } else if ("minecraft:furnace".equals(var2)) {
            this.d.a(new bhc(this.bm, var1));
        } else if ("minecraft:brewing_stand".equals(var2)) {
            this.d.a(new bgq(this.bm, var1));
        } else if ("minecraft:beacon".equals(var2)) {
            this.d.a(new bgj(this.bm, var1));
        } else if ("minecraft:dispenser".equals(var2) || "minecraft:dropper".equals(var2)) {
            this.d.a(new bgy(this.bm, var1));
        }
    }

    @Override
    public void a(wh var1, qq var2) {
        this.d.a(new bhe(this.bm, var2, var1));
    }

    @Override
    public void a(qw var1) {
        String var2 = var1.m();
        if ("minecraft:crafting_table".equals(var2)) {
            this.d.a(new bgt(this.bm, this.o));
        } else if ("minecraft:enchanting_table".equals(var2)) {
            this.d.a(new bhb(this.bm, this.o, var1));
        } else if ("minecraft:anvil".equals(var2)) {
            this.d.a(new bgi(this.bm, this.o));
        }
    }

    @Override
    public void a(agw var1) {
        this.d.a(new bhg(this.bm, var1, this.o));
    }

    @Override
    public void b(ru var1) {
        this.d.k.a(new bnl(this.d.f, var1));
    }

    @Override
    public void c(ru var1) {
        bnl var2 = new bnl(this.d.f, var1, "magicCrit");
        this.d.k.a(var2);
    }

    @Override
    public void a(ru var1, int var2) {
        this.d.k.a(new boq(this.d.f, var1, this, -0.5F));
    }

    @Override
    public boolean ao() {
        return this.c.d && !this.bA;
    }

    @Override
    public void bt() {
        super.bt();
        this.bd = this.c.a;
        this.be = this.c.b;
        this.bc = this.c.c;
        this.i = this.g;
        this.bL = this.h;
        this.h = (float)(this.h + (this.z - this.h) * 0.5);
        this.g = (float)(this.g + (this.y - this.g) * 0.5);
    }

    @Override
    public void e() {
        if (this.f > 0) {
            this.f--;
            if (this.f == 0) {
                this.c(false);
            }
        }

        if (this.e > 0) {
            this.e--;
        }

        if (this.d.c.a()) {
            this.s = this.u = 0.5;
            this.s = 0.0;
            this.u = 0.0;
            this.y = this.aa / 12.0F;
            this.z = 10.0F;
            this.t = 68.5;
        } else {
            this.bN = this.bM;
            if (this.an) {
                if (this.d.n != null) {
                    this.d.a((bfc)null);
                }

                if (this.bM == 0.0F) {
                    this.d.X().a(byd.a(new bwp("portal.trigger"), this.Z.nextFloat() * 0.4F + 0.8F));
                }

                this.bM += 0.0125F;
                if (this.bM >= 1.0F) {
                    this.bM = 1.0F;
                }

                this.an = false;
            } else if (this.a(rp.k) && this.b(rp.k).b() > 60) {
                this.bM += 0.006666667F;
                if (this.bM > 1.0F) {
                    this.bM = 1.0F;
                }
            } else {
                if (this.bM > 0.0F) {
                    this.bM -= 0.05F;
                }

                if (this.bM < 0.0F) {
                    this.bM = 0.0F;
                }
            }

            if (this.am > 0) {
                this.am--;
            }

            boolean var1 = this.c.c;
            boolean var2 = this.c.d;
            float var3 = 0.8F;
            boolean var4 = this.c.b >= var3;
            this.c.a();
            if (this.bz() && !this.an()) {
                this.c.a *= 0.2F;
                this.c.b *= 0.2F;
                this.e = 0;
            }

            if (this.c.d && this.V < 0.2F) {
                this.V = 0.2F;
            }

            this.j(this.s - this.M * 0.35, this.C.b + 0.5, this.u + this.M * 0.35);
            this.j(this.s - this.M * 0.35, this.C.b + 0.5, this.u - this.M * 0.35);
            this.j(this.s + this.M * 0.35, this.C.b + 0.5, this.u - this.M * 0.35);
            this.j(this.s + this.M * 0.35, this.C.b + 0.5, this.u + this.M * 0.35);
            boolean var5 = this.bS().a() > 6.0F || this.bE.c;
            if (this.D && !var2 && !var4 && this.c.b >= var3 && !this.ap() && var5 && !this.bz() && !this.a(rp.q)) {
                if (this.e <= 0 && !this.d.u.af.d()) {
                    this.e = 7;
                } else {
                    this.c(true);
                }
            }

            if (!this.ap() && this.c.b >= var3 && var5 && !this.bz() && !this.a(rp.q) && this.d.u.af.d()) {
                this.c(true);
            }

            if (this.ap() && (this.c.b < var3 || this.E || !var5)) {
                this.c(false);
            }

            if (this.bE.c && !var1 && this.c.c) {
                if (this.bq == 0) {
                    this.bq = 7;
                } else {
                    this.bE.b = !this.bE.b;
                    this.t();
                    this.bq = 0;
                }
            }

            if (this.bE.b) {
                if (this.c.d) {
                    this.w -= 0.15;
                }

                if (this.c.c) {
                    this.w += 0.15;
                }
            }

            if (this.u()) {
                if (this.cd < 0) {
                    this.cd++;
                    if (this.cd == 0) {
                        this.ce = 0.0F;
                    }
                }

                if (var1 && !this.c.c) {
                    this.cd = -10;
                    this.o();
                } else if (!var1 && this.c.c) {
                    this.cd = 0;
                    this.ce = 0.0F;
                } else if (var1) {
                    this.cd++;
                    if (this.cd < 10) {
                        this.ce = this.cd * 0.1F;
                    } else {
                        this.ce = 0.8F + 2.0F / (this.cd - 9) * 0.1F;
                    }
                }
            } else {
                this.ce = 0.0F;
            }

            super.e();
            if (this.D && this.bE.b) {
                this.bE.b = false;
                this.t();
            }
        }
    }

    public float w() {
        float var1 = 1.0F;
        if (this.bE.b) {
            var1 *= 1.1F;
        }

        te var2 = this.a(yk.d);
        var1 = (float)(var1 * ((var2.e() / this.bE.b() + 1.0) / 2.0));
        if (this.bE.b() == 0.0F || Float.isNaN(var1) || Float.isInfinite(var1)) {
            var1 = 1.0F;
        }

        if (this.bz() && this.bx().b() == adp.f) {
            int var3 = this.bA();
            float var4 = var3 / 20.0F;
            if (var4 > 1.0F) {
                var4 = 1.0F;
            } else {
                var4 *= var4;
            }

            var1 *= 1.0F - var4 * 0.15F;
        }

        return var1;
    }
}

