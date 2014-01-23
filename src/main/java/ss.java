import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ss extends sr {
    public int a_;
    protected int d;
    private tq a;
    private tr b;
    private tp bm;
    private tn bn;
    private vu bo;
    protected final uf e;
    protected final uf f;
    private sr bp;
    private vv bq;
    private ado[] br = new ado[5];
    protected float[] g = new float[5];
    private boolean bs;
    private boolean bt;
    protected float h;
    private ru bu;
    protected int i;
    private boolean bv;
    private ru bw;
    private ea bx;

    public ss(ahn var1) {
        super(var1);
        this.e = new uf(var1 != null && var1.A != null ? var1.A : null);
        this.f = new uf(var1 != null && var1.A != null ? var1.A : null);
        this.a = new tq(this);
        this.b = new tr(this);
        this.bm = new tp(this);
        this.bn = new tn(this);
        this.bo = new vu(this, var1);
        this.bq = new vv(this);

        for (int var2 = 0; var2 < this.g.length; var2++) {
            this.g[var2] = 0.085F;
        }
    }

    @Override
    protected void aF() {
        super.aF();
        this.bf().b(yk.b).a(16.0);
    }

    public tq l() {
        return this.a;
    }

    public tr m() {
        return this.b;
    }

    public tp n() {
        return this.bm;
    }

    public vu o() {
        return this.bo;
    }

    public vv p() {
        return this.bq;
    }

    public sr q() {
        return this.bp;
    }

    public void d(sr var1) {
        this.bp = var1;
    }

    public boolean a(Class var1) {
        return ya.class != var1 && ye.class != var1;
    }

    public void r() {
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(11, Byte.valueOf((byte)0));
        this.af.a(10, "");
    }

    public int s() {
        return 80;
    }

    public void t() {
        String var1 = this.v();
        if (var1 != null) {
            this.a(var1, this.bi(), this.bj());
        }
    }

    @Override
    public void F() {
        super.F();
        this.o.A.a("mobBaseTick");
        if (this.aa() && this.Z.nextInt(1000) < this.a_++) {
            this.a_ = -this.s();
            this.t();
        }

        this.o.A.b();
    }

    @Override
    protected int e(zh var1) {
        if (this.d > 0) {
            int var2 = this.d;
            ado[] var3 = this.al();

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var3[var4] != null && this.g[var4] <= 1.0F) {
                    var2 += 1 + this.Z.nextInt(3);
                }
            }

            return var2;
        } else {
            return this.d;
        }
    }

    public void u() {
        for (int var1 = 0; var1 < 20; var1++) {
            double var2 = this.Z.nextGaussian() * 0.02;
            double var4 = this.Z.nextGaussian() * 0.02;
            double var6 = this.Z.nextGaussian() * 0.02;
            double var8 = 10.0;
            this.o
                .a(
                    "explode",
                    this.s + this.Z.nextFloat() * this.M * 2.0F - this.M - var2 * var8,
                    this.t + this.Z.nextFloat() * this.N - var4 * var8,
                    this.u + this.Z.nextFloat() * this.M * 2.0F - this.M - var6 * var8,
                    var2,
                    var4,
                    var6
                );
        }
    }

    @Override
    public void m_() {
        super.m_();
        if (!this.o.C) {
            this.bM();
        }
    }

    @Override
    protected float g(float var1, float var2) {
        if (this.bn()) {
            this.bn.a();
            return var2;
        } else {
            return super.g(var1, var2);
        }
    }

    protected String v() {
        return null;
    }

    protected adm w() {
        return adm.d(0);
    }

    @Override
    protected void b(boolean var1, int var2) {
        adm var3 = this.w();
        if (var3 != null) {
            int var4 = this.Z.nextInt(3);
            if (var2 > 0) {
                var4 += this.Z.nextInt(var2 + 1);
            }

            for (int var5 = 0; var5 < var4; var5++) {
                this.a(var3, 1);
            }
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("CanPickUpLoot", this.bK());
        var1.a("PersistenceRequired", this.bt);
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.br.length; var3++) {
            ea var4 = new ea();
            if (this.br[var3] != null) {
                this.br[var3].b(var4);
            }

            var2.a(var4);
        }

        var1.a("Equipment", var2);
        ei var6 = new ei();

        for (int var7 = 0; var7 < this.g.length; var7++) {
            var6.a(new ef(this.g[var7]));
        }

        var1.a("DropChances", var6);
        var1.a("CustomName", this.bH());
        var1.a("CustomNameVisible", this.bJ());
        var1.a("Leashed", this.bv);
        if (this.bw != null) {
            ea var8 = new ea();
            if (this.bw instanceof sr) {
                var8.a("UUIDMost", this.bw.aB().getMostSignificantBits());
                var8.a("UUIDLeast", this.bw.aB().getLeastSignificantBits());
            } else if (this.bw instanceof so) {
                so var5 = (so)this.bw;
                var8.a("X", var5.b);
                var8.a("Y", var5.c);
                var8.a("Z", var5.d);
            }

            var1.a("Leash", var8);
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.h(var1.n("CanPickUpLoot"));
        this.bt = var1.n("PersistenceRequired");
        if (var1.b("CustomName", 8) && var1.j("CustomName").length() > 0) {
            this.a(var1.j("CustomName"));
        }

        this.g(var1.n("CustomNameVisible"));
        if (var1.b("Equipment", 9)) {
            ei var2 = var1.c("Equipment", 10);

            for (int var3 = 0; var3 < this.br.length; var3++) {
                this.br[var3] = ado.a(var2.b(var3));
            }
        }

        if (var1.b("DropChances", 9)) {
            ei var4 = var1.c("DropChances", 5);

            for (int var5 = 0; var5 < var4.c(); var5++) {
                this.g[var5] = var4.e(var5);
            }
        }

        this.bv = var1.n("Leashed");
        if (this.bv && var1.b("Leash", 10)) {
            this.bx = var1.m("Leash");
        }
    }

    public void m(float var1) {
        this.be = var1;
    }

    @Override
    public void h(float var1) {
        super.h(var1);
        this.m(var1);
    }

    @Override
    public void e() {
        super.e();
        this.o.A.a("looting");
        if (!this.o.C && this.bK() && !this.aT && this.o.P().b("mobGriefing")) {
            for (xj var3 : this.o.a(xj.class, this.C.b(1.0, 0.0, 1.0))) {
                if (!var3.K && var3.f() != null && !var3.m()) {
                    this.a(var3);
                }
            }
        }

        this.o.A.b();
    }

    protected void a(xj var1) {
        ado var2 = var1.f();
        int var3 = c(var2);
        if (var3 > -1) {
            boolean var4 = true;
            ado var5 = this.p(var3);
            if (var5 != null) {
                if (var3 == 0) {
                    if (var2.b() instanceof aer && !(var5.b() instanceof aer)) {
                        var4 = true;
                    } else if (var2.b() instanceof aer && var5.b() instanceof aer) {
                        aer var8 = (aer)var2.b();
                        aer var10 = (aer)var5.b();
                        if (var8.i() != var10.i()) {
                            var4 = var8.i() > var10.i();
                        } else {
                            var4 = var2.k() > var5.k() || var2.p() && !var5.p();
                        }
                    } else if (var2.b() instanceof abx && var5.b() instanceof abx) {
                        var4 = var2.p() && !var5.p();
                    } else {
                        var4 = false;
                    }
                } else if (var2.b() instanceof abm && !(var5.b() instanceof abm)) {
                    var4 = true;
                } else if (var2.b() instanceof abm && var5.b() instanceof abm) {
                    abm var6 = (abm)var2.b();
                    abm var7 = (abm)var5.b();
                    if (var6.c != var7.c) {
                        var4 = var6.c > var7.c;
                    } else {
                        var4 = var2.k() > var5.k() || var2.p() && !var5.p();
                    }
                } else {
                    var4 = false;
                }
            }

            if (var4 && this.b(var2)) {
                if (var5 != null && this.Z.nextFloat() - 0.1F < this.g[var3]) {
                    this.a(var5, 0.0F);
                }

                if (var2.b() == adp.i && var1.i() != null) {
                    zh var9 = this.o.a(var1.i());
                    if (var9 != null) {
                        var9.a(ot.x);
                    }
                }

                this.c(var3, var2);
                this.g[var3] = 2.0F;
                this.bt = true;
                this.a(var1, 1);
                var1.E();
            }
        }
    }

    protected boolean b(ado var1) {
        return true;
    }

    @Override
    protected boolean bn() {
        return false;
    }

    protected boolean x() {
        return true;
    }

    protected void y() {
        if (this.bt) {
            this.aU = 0;
        } else {
            zh var1 = this.o.a(this, -1.0);
            if (var1 != null) {
                double var2 = var1.s - this.s;
                double var4 = var1.t - this.t;
                double var6 = var1.u - this.u;
                double var8 = var2 * var2 + var4 * var4 + var6 * var6;
                if (this.x() && var8 > 16384.0) {
                    this.E();
                }

                if (this.aU > 600 && this.Z.nextInt(800) == 0 && var8 > 1024.0 && this.x()) {
                    this.E();
                } else if (var8 < 1024.0) {
                    this.aU = 0;
                }
            }
        }
    }

    @Override
    protected void bq() {
        this.aU++;
        this.o.A.a("checkDespawn");
        this.y();
        this.o.A.b();
        this.o.A.a("sensing");
        this.bq.a();
        this.o.A.b();
        this.o.A.a("targetSelector");
        this.f.a();
        this.o.A.b();
        this.o.A.a("goalSelector");
        this.e.a();
        this.o.A.b();
        this.o.A.a("navigation");
        this.bo.f();
        this.o.A.b();
        this.o.A.a("mob tick");
        this.bs();
        this.o.A.b();
        this.o.A.a("controls");
        this.o.A.a("move");
        this.b.c();
        this.o.A.c("look");
        this.a.a();
        this.o.A.c("jump");
        this.bm.b();
        this.o.A.b();
        this.o.A.b();
    }

    @Override
    protected void bt() {
        super.bt();
        this.bd = 0.0F;
        this.be = 0.0F;
        this.y();
        float var1 = 8.0F;
        if (this.Z.nextFloat() < 0.02F) {
            zh var2 = this.o.a(this, var1);
            if (var2 != null) {
                this.bu = var2;
                this.i = 10 + this.Z.nextInt(20);
            } else {
                this.bf = (this.Z.nextFloat() - 0.5F) * 20.0F;
            }
        }

        if (this.bu != null) {
            this.a(this.bu, 10.0F, this.z());
            if (this.i-- <= 0 || this.bu.K || this.bu.f(this) > var1 * var1) {
                this.bu = null;
            }
        } else {
            if (this.Z.nextFloat() < 0.05F) {
                this.bf = (this.Z.nextFloat() - 0.5F) * 20.0F;
            }

            this.y = this.y + this.bf;
            this.z = this.h;
        }

        boolean var4 = this.P();
        boolean var3 = this.S();
        if (var4 || var3) {
            this.bc = this.Z.nextFloat() < 0.8F;
        }
    }

    public int z() {
        return 40;
    }

    public void a(ru var1, float var2, float var3) {
        double var4 = var1.s - this.s;
        double var8 = var1.u - this.u;
        double var6;
        if (var1 instanceof sr) {
            sr var10 = (sr)var1;
            var6 = var10.t + var10.h() - (this.t + this.h());
        } else {
            var6 = (var1.C.b + var1.C.e) / 2.0 - (this.t + this.h());
        }

        double var14 = py.a(var4 * var4 + var8 * var8);
        float var12 = (float)(Math.atan2(var8, var4) * 180.0 / (float) Math.PI) - 90.0F;
        float var13 = (float)(-(Math.atan2(var6, var14) * 180.0 / (float) Math.PI));
        this.z = this.b(this.z, var13, var3);
        this.y = this.b(this.y, var12, var2);
    }

    private float b(float var1, float var2, float var3) {
        float var4 = py.g(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }

    public boolean bz() {
        return this.o.b(this.C) && this.o.a(this, this.C).isEmpty() && !this.o.d(this.C);
    }

    @Environment(EnvType.CLIENT)
    public float bA() {
        return 1.0F;
    }

    public int bC() {
        return 4;
    }

    @Override
    public int ax() {
        if (this.q() == null) {
            return 3;
        }

        int var1 = (int)(this.aU() - this.bb() * 0.33F);
        var1 -= (3 - this.o.aa().a()) * 4;
        if (var1 < 0) {
            var1 = 0;
        }

        return var1 + 3;
    }

    @Override
    public ado bh() {
        return this.br[0];
    }

    @Override
    public ado p(int var1) {
        return this.br[var1];
    }

    public ado q(int var1) {
        return this.br[var1 + 1];
    }

    @Override
    public void c(int var1, ado var2) {
        this.br[var1] = var2;
    }

    @Override
    public ado[] al() {
        return this.br;
    }

    @Override
    protected void a(boolean var1, int var2) {
        for (int var3 = 0; var3 < this.al().length; var3++) {
            ado var4 = this.p(var3);
            boolean var5 = this.g[var3] > 1.0F;
            if (var4 != null && (var1 || var5) && this.Z.nextFloat() - var2 * 0.01F < this.g[var3]) {
                if (!var5 && var4.g()) {
                    int var6 = Math.max(var4.l() - 25, 1);
                    int var7 = var4.l() - this.Z.nextInt(this.Z.nextInt(var6) + 1);
                    if (var7 > var6) {
                        var7 = var6;
                    }

                    if (var7 < 1) {
                        var7 = 1;
                    }

                    var4.b(var7);
                }

                this.a(var4, 0.0F);
            }
        }
    }

    protected void bD() {
        if (this.Z.nextFloat() < 0.15F * this.o.b(this.s, this.t, this.u)) {
            int var1 = this.Z.nextInt(2);
            float var2 = this.o.aa() == qs.d ? 0.1F : 0.25F;
            if (this.Z.nextFloat() < 0.095F) {
                var1++;
            }

            if (this.Z.nextFloat() < 0.095F) {
                var1++;
            }

            if (this.Z.nextFloat() < 0.095F) {
                var1++;
            }

            for (int var3 = 3; var3 >= 0; var3--) {
                ado var4 = this.q(var3);
                if (var3 < 3 && this.Z.nextFloat() < var2) {
                    break;
                }

                if (var4 == null) {
                    adm var5 = a(var3 + 1, var1);
                    if (var5 != null) {
                        this.c(var3 + 1, new ado(var5));
                    }
                }
            }
        }
    }

    public static int c(ado var0) {
        if (var0.b() == adm.a(ajz.aK) || var0.b() == adp.bL) {
            return 4;
        }

        if (var0.b() instanceof abm) {
            switch (((abm)var0.b()).b) {
                case 0:
                    return 4;
                case 1:
                    return 3;
                case 2:
                    return 2;
                case 3:
                    return 1;
            }
        }

        return 0;
    }

    public static adm a(int var0, int var1) {
        switch (var0) {
            case 4:
                if (var1 == 0) {
                    return adp.Q;
                } else if (var1 == 1) {
                    return adp.ag;
                } else if (var1 == 2) {
                    return adp.U;
                } else if (var1 == 3) {
                    return adp.Y;
                } else if (var1 == 4) {
                    return adp.ac;
                }
            case 3:
                if (var1 == 0) {
                    return adp.R;
                } else if (var1 == 1) {
                    return adp.ah;
                } else if (var1 == 2) {
                    return adp.V;
                } else if (var1 == 3) {
                    return adp.Z;
                } else if (var1 == 4) {
                    return adp.ad;
                }
            case 2:
                if (var1 == 0) {
                    return adp.S;
                } else if (var1 == 1) {
                    return adp.ai;
                } else if (var1 == 2) {
                    return adp.W;
                } else if (var1 == 3) {
                    return adp.aa;
                } else if (var1 == 4) {
                    return adp.ae;
                }
            case 1:
                if (var1 == 0) {
                    return adp.T;
                } else if (var1 == 1) {
                    return adp.aj;
                } else if (var1 == 2) {
                    return adp.X;
                } else if (var1 == 3) {
                    return adp.ab;
                } else if (var1 == 4) {
                    return adp.af;
                }
            default:
                return null;
        }
    }

    protected void bE() {
        float var1 = this.o.b(this.s, this.t, this.u);
        if (this.bh() != null && this.Z.nextFloat() < 0.25F * var1) {
            agf.a(this.Z, this.bh(), (int)(5.0F + var1 * this.Z.nextInt(18)));
        }

        for (int var2 = 0; var2 < 4; var2++) {
            ado var3 = this.q(var2);
            if (var3 != null && this.Z.nextFloat() < 0.5F * var1) {
                agf.a(this.Z, var3, (int)(5.0F + var1 * this.Z.nextInt(18)));
            }
        }
    }

    public su a(su var1) {
        this.a(yk.b).a(new tf("Random spawn bonus", this.Z.nextGaussian() * 0.05, 1));
        return var1;
    }

    public boolean bF() {
        return false;
    }

    @Override
    public String b_() {
        return this.bI() ? this.bH() : super.b_();
    }

    public void bG() {
        this.bt = true;
    }

    public void a(String var1) {
        this.af.b(10, var1);
    }

    public String bH() {
        return this.af.e(10);
    }

    public boolean bI() {
        return this.af.e(10).length() > 0;
    }

    public void g(boolean var1) {
        this.af.b(11, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean bJ() {
        return this.af.a(11) == 1;
    }

    public void a(int var1, float var2) {
        this.g[var1] = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean bl() {
        return this.bJ();
    }

    public boolean bK() {
        return this.bs;
    }

    public void h(boolean var1) {
        this.bs = var1;
    }

    public boolean bL() {
        return this.bt;
    }

    @Override
    public final boolean c(zh var1) {
        if (this.bO() && this.bP() == var1) {
            this.a(true, !var1.bE.d);
            return true;
        }

        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.ca && this.bN()) {
            if (!(this instanceof tc) || !((tc)this).ca()) {
                this.a(var1, true);
                var2.b--;
                return true;
            }

            if (var1.b_().equalsIgnoreCase(((tc)this).b())) {
                this.a(var1, true);
                var2.b--;
                return true;
            }
        }

        return this.a(var1) ? true : super.c(var1);
    }

    protected boolean a(zh var1) {
        return false;
    }

    protected void bM() {
        if (this.bx != null) {
            this.bQ();
        }

        if (this.bv) {
            if (this.bw == null || this.bw.K) {
                this.a(true, true);
            }
        }
    }

    public void a(boolean var1, boolean var2) {
        if (this.bv) {
            this.bv = false;
            this.bw = null;
            if (!this.o.C && var2) {
                this.a(adp.ca, 1);
            }

            if (!this.o.C && var1 && this.o instanceof nm) {
                ((nm)this.o).s().a(this, new im(1, this, null));
            }
        }
    }

    public boolean bN() {
        return !this.bO() && !(this instanceof yc);
    }

    public boolean bO() {
        return this.bv;
    }

    public ru bP() {
        return this.bw;
    }

    public void a(ru var1, boolean var2) {
        this.bv = true;
        this.bw = var1;
        if (!this.o.C && var2 && this.o instanceof nm) {
            ((nm)this.o).s().a(this, new im(1, this, this.bw));
        }
    }

    private void bQ() {
        if (this.bv && this.bx != null) {
            if (this.bx.b("UUIDMost", 4) && this.bx.b("UUIDLeast", 4)) {
                UUID var5 = new UUID(this.bx.g("UUIDMost"), this.bx.g("UUIDLeast"));

                for (sr var8 : this.o.a(sr.class, this.C.b(10.0, 10.0, 10.0))) {
                    if (var8.aB().equals(var5)) {
                        this.bw = var8;
                        break;
                    }
                }
            } else if (this.bx.b("X", 99) && this.bx.b("Y", 99) && this.bx.b("Z", 99)) {
                int var1 = this.bx.f("X");
                int var2 = this.bx.f("Y");
                int var3 = this.bx.f("Z");
                sq var4 = sq.b(this.o, var1, var2, var3);
                if (var4 == null) {
                    var4 = sq.a(this.o, var1, var2, var3);
                }

                this.bw = var4;
            } else {
                this.a(false, true);
            }
        }

        this.bx = null;
    }
}

