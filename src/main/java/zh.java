import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class zh extends sr implements aa {
    public zf bm = new zf(this);
    private abh a = new abh();
    public aac bn;
    public aac bo;
    protected aab bp = new aab();
    protected int bq;
    public float br;
    public float bs;
    public int bt;
    public double bu;
    public double bv;
    public double bw;
    public double bx;
    public double by;
    public double bz;
    protected boolean bA;
    public cw bB;
    private int b;
    public float bC;
    @Environment(EnvType.CLIENT)
    public float cc;
    public float bD;
    private cw c;
    private boolean d;
    private cw e;
    public ze bE = new ze();
    public int bF;
    public int bG;
    public float bH;
    private int f;
    private ado g;
    private int h;
    protected float bI = 0.1F;
    protected float bJ = 0.02F;
    private int i;
    private final GameProfile bL;
    public xd bK;

    public zh(ahn var1, GameProfile var2) {
        super(var1);
        this.ar = a(var2);
        this.bL = var2;
        this.bn = new abb(this.bm, !var1.C, this);
        this.bo = this.bn;
        this.L = 1.62F;
        cw var3 = var1.L();
        this.b(var3.n() + 0.5, var3.o() + 1, var3.p() + 0.5, 0.0F, 0.0F);
        this.aZ = 180.0F;
        this.ab = 20;
    }

    @Override
    protected void aF() {
        super.aF();
        this.bf().b(yk.e).a(1.0);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Byte.valueOf((byte)0));
        this.af.a(17, 0.0F);
        this.af.a(18, Integer.valueOf(0));
        this.af.a(10, Byte.valueOf((byte)0));
    }

    @Environment(EnvType.CLIENT)
    public ado bx() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public int by() {
        return this.h;
    }

    public boolean bz() {
        return this.g != null;
    }

    public void bB() {
        if (this.g != null) {
            this.g.b(this.o, this, this.h);
        }

        this.bC();
    }

    @Environment(EnvType.CLIENT)
    public int bA() {
        return this.bz() ? this.g.n() - this.h : 0;
    }

    public void bC() {
        this.g = null;
        this.h = 0;
        if (!this.o.C) {
            this.e(false);
        }
    }

    public boolean bD() {
        return this.bz() && this.g.b().d(this.g) == aes.d;
    }

    @Override
    public void m_() {
        if (this.g != null) {
            ado var1 = this.bm.j();
            if (var1 == this.g) {
                if (this.h <= 25 && this.h % 4 == 0) {
                    this.c(var1, 5);
                }

                if (--this.h == 0 && !this.o.C) {
                    this.s();
                }
            } else {
                this.bC();
            }
        }

        if (this.bt > 0) {
            this.bt--;
        }

        if (this.bp()) {
            this.b++;
            if (this.b > 100) {
                this.b = 100;
            }

            if (!this.o.C) {
                if (!this.l()) {
                    this.a(true, true, false);
                } else if (this.o.w()) {
                    this.a(false, true, true);
                }
            }
        } else if (this.b > 0) {
            this.b++;
            if (this.b >= 110) {
                this.b = 0;
            }
        }

        super.m_();
        if (!this.o.C && this.bo != null && !this.bo.a(this)) {
            this.n();
            this.bo = this.bn;
        }

        if (this.am() && this.bE.a) {
            this.I();
        }

        this.bu = this.bx;
        this.bv = this.by;
        this.bw = this.bz;
        double var9 = this.s - this.bx;
        double var3 = this.t - this.by;
        double var5 = this.u - this.bz;
        double var7 = 10.0;
        if (var9 > var7) {
            this.bu = this.bx = this.s;
        }

        if (var5 > var7) {
            this.bw = this.bz = this.u;
        }

        if (var3 > var7) {
            this.bv = this.by = this.t;
        }

        if (var9 < -var7) {
            this.bu = this.bx = this.s;
        }

        if (var5 < -var7) {
            this.bw = this.bz = this.u;
        }

        if (var3 < -var7) {
            this.bv = this.by = this.t;
        }

        this.bx += var9 * 0.25;
        this.bz += var5 * 0.25;
        this.by += var3 * 0.25;
        if (this.m == null) {
            this.e = null;
        }

        if (!this.o.C) {
            this.bp.a(this);
            this.a(pg.g, 1);
        }
    }

    @Override
    public int G() {
        return this.bE.a ? 0 : 80;
    }

    @Override
    protected String K() {
        return "game.player.swim";
    }

    @Override
    protected String R() {
        return "game.player.swim.splash";
    }

    @Override
    public int aj() {
        return 10;
    }

    @Override
    public void a(String var1, float var2, float var3) {
        this.o.a(this, var1, var2, var3);
    }

    protected void c(ado var1, int var2) {
        if (var1.o() == aes.c) {
            this.a("random.drink", 0.5F, this.o.r.nextFloat() * 0.1F + 0.9F);
        }

        if (var1.o() == aes.b) {
            for (int var3 = 0; var3 < var2; var3++) {
                bbg var4 = new bbg((this.Z.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                var4 = var4.a(-this.z * (float) Math.PI / 180.0F);
                var4 = var4.b(-this.y * (float) Math.PI / 180.0F);
                double var5 = -this.Z.nextFloat() * 0.6 - 0.3;
                bbg var7 = new bbg((this.Z.nextFloat() - 0.5) * 0.3, var5, 0.6);
                var7 = var7.a(-this.z * (float) Math.PI / 180.0F);
                var7 = var7.b(-this.y * (float) Math.PI / 180.0F);
                var7 = var7.b(this.s, this.t + this.h(), this.u);
                String var8 = "iconcrack_" + adm.b(var1.b());
                if (var1.h()) {
                    var8 = var8 + "_" + var1.k();
                }

                this.o.a(var8, var7.a, var7.b, var7.c, var4.a, var4.b + 0.05, var4.c);
            }

            this.a("random.eat", 0.5F + 0.5F * this.Z.nextInt(2), (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F);
        }
    }

    protected void s() {
        if (this.g != null) {
            this.c(this.g, 16);
            int var1 = this.g.b;
            ado var2 = this.g.b(this.o, this);
            if (var2 != this.g || var2 != null && var2.b != var1) {
                this.bm.a[this.bm.c] = var2;
                if (var2.b == 0) {
                    this.bm.a[this.bm.c] = null;
                }
            }

            this.bC();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 9) {
            this.s();
        } else {
            super.a(var1);
        }
    }

    @Override
    protected boolean bk() {
        return this.aU() <= 0.0F || this.bp();
    }

    @Override
    protected void n() {
        this.bo = this.bn;
    }

    @Override
    public void a(ru var1) {
        if (this.m != null && var1 == null) {
            if (!this.o.C) {
                this.n(this.m);
            }

            if (this.m != null) {
                this.m.l = null;
            }

            this.m = null;
        } else {
            super.a(var1);
        }
    }

    @Override
    public void ac() {
        if (!this.o.C && this.ao()) {
            this.a((ru)null);
            this.b(false);
        } else {
            double var1 = this.s;
            double var3 = this.t;
            double var5 = this.u;
            float var7 = this.y;
            float var8 = this.z;
            super.ac();
            this.br = this.bs;
            this.bs = 0.0F;
            this.l(this.s - var1, this.t - var3, this.u - var5);
            if (this.m instanceof wn) {
                this.z = var8;
                this.y = var7;
                this.aM = ((wn)this.m).aM;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void D() {
        this.L = 1.62F;
        this.a(0.6F, 1.8F);
        super.D();
        this.f(this.bb());
        this.aA = 0;
    }

    @Override
    protected void bt() {
        super.bt();
        this.be();
    }

    @Override
    public void e() {
        if (this.bq > 0) {
            this.bq--;
        }

        if (this.o.aa() == qs.a && this.aU() < this.bb() && this.o.P().b("naturalRegeneration") && this.aa % 20 * 12 == 0) {
            this.e(1.0F);
        }

        this.bm.m();
        this.br = this.bs;
        super.e();
        te var1 = this.a(yk.d);
        if (!this.o.C) {
            var1.a(this.bE.b());
        }

        this.aQ = this.bJ;
        if (this.ap()) {
            this.aQ = (float)(this.aQ + this.bJ * 0.3);
        }

        this.h((float)var1.e());
        float var2 = py.a(this.v * this.v + this.x * this.x);
        float var3 = (float)(Math.atan(-this.w * 0.2F) * 15.0);
        if (var2 > 0.1F) {
            var2 = 0.1F;
        }

        if (!this.D || this.aU() <= 0.0F) {
            var2 = 0.0F;
        }

        if (this.D || this.aU() <= 0.0F) {
            var3 = 0.0F;
        }

        this.bs = this.bs + (var2 - this.bs) * 0.4F;
        this.aJ = this.aJ + (var3 - this.aJ) * 0.8F;
        if (this.aU() > 0.0F) {
            bbd var4 = null;
            if (this.m != null && !this.m.K) {
                var4 = this.C.a(this.m.C).b(1.0, 0.0, 1.0);
            } else {
                var4 = this.C.b(1.0, 0.5, 1.0);
            }

            List var5 = this.o.b(this, var4);

            for (int var6 = 0; var6 < var5.size(); var6++) {
                ru var7 = (ru)var5.get(var6);
                if (!var7.K) {
                    this.d(var7);
                }
            }
        }
    }

    private void d(ru var1) {
        var1.b_(this);
    }

    public int bE() {
        return this.af.c(18);
    }

    public void r(int var1) {
        this.af.b(18, var1);
    }

    public void s(int var1) {
        int var2 = this.bE();
        this.af.b(18, var2 + var1);
    }

    @Override
    public void a(ri var1) {
        super.a(var1);
        this.a(0.2F, 0.2F);
        this.b(this.s, this.t, this.u);
        this.w = 0.1F;
        if (this.b_().equals("Notch")) {
            this.a(new ado(adp.e, 1), true, false);
        }

        if (!this.o.P().b("keepInventory")) {
            this.bm.o();
        }

        if (var1 != null) {
            this.v = -py.b((this.az + this.y) * (float) Math.PI / 180.0F) * 0.1F;
            this.x = -py.a((this.az + this.y) * (float) Math.PI / 180.0F) * 0.1F;
        } else {
            this.v = this.x = 0.0;
        }

        this.L = 0.1F;
        this.a(pg.v, 1);
    }

    @Override
    protected String aV() {
        return "game.player.hurt";
    }

    @Override
    protected String aW() {
        return "game.player.die";
    }

    @Override
    public void b(ru var1, int var2) {
        this.s(var2);
        Collection var3 = this.bW().a(bbr.e);
        if (var1 instanceof zh) {
            this.a(pg.y, 1);
            var3.addAll(this.bW().a(bbr.d));
        } else {
            this.a(pg.w, 1);
        }

        for (bbh var5 : var3) {
            bbj var6 = this.bW().a(this.b_(), var5);
            var6.a();
        }
    }

    public xj a(boolean var1) {
        return this.a(this.bm.a(this.bm.c, var1 && this.bm.j() != null ? this.bm.j().b : 1), false, true);
    }

    public xj a(ado var1, boolean var2) {
        return this.a(var1, false, false);
    }

    public xj a(ado var1, boolean var2, boolean var3) {
        if (var1 == null) {
            return null;
        }

        if (var1.b == 0) {
            return null;
        }

        xj var4 = new xj(this.o, this.s, this.t - 0.3F + this.h(), this.u, var1);
        var4.a(40);
        if (var3) {
            var4.b(this.b_());
        }

        float var5 = 0.1F;
        if (var2) {
            float var6 = this.Z.nextFloat() * 0.5F;
            float var7 = this.Z.nextFloat() * (float) Math.PI * 2.0F;
            var4.v = -py.a(var7) * var6;
            var4.x = py.b(var7) * var6;
            var4.w = 0.2F;
        } else {
            var5 = 0.3F;
            var4.v = -py.a(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI) * var5;
            var4.x = py.b(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI) * var5;
            var4.w = -py.a(this.z / 180.0F * (float) Math.PI) * var5 + 0.1F;
            var5 = 0.02F;
            float var11 = this.Z.nextFloat() * (float) Math.PI * 2.0F;
            var5 *= this.Z.nextFloat();
            var4.v = var4.v + Math.cos(var11) * var5;
            var4.w = var4.w + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.1F;
            var4.x = var4.x + Math.sin(var11) * var5;
        }

        this.a(var4);
        this.a(pg.s, 1);
        return var4;
    }

    protected void a(xj var1) {
        this.o.d(var1);
    }

    public float a(aju var1, boolean var2) {
        float var3 = this.bm.a(var1);
        if (var3 > 1.0F) {
            int var4 = agf.c(this);
            ado var5 = this.bm.j();
            if (var4 > 0 && var5 != null) {
                float var6 = var4 * var4 + 1;
                if (!var5.b(var1) && !(var3 > 1.0F)) {
                    var3 += var6 * 0.08F;
                } else {
                    var3 += var6;
                }
            }
        }

        if (this.a(rp.e)) {
            var3 *= 1.0F + (this.b(rp.e).c() + 1) * 0.2F;
        }

        if (this.a(rp.f)) {
            var3 *= 1.0F - (this.b(rp.f).c() + 1) * 0.2F;
        }

        if (this.a(ayc.h) && !agf.j(this)) {
            var3 /= 5.0F;
        }

        if (!this.D) {
            var3 /= 5.0F;
        }

        return var3;
    }

    public boolean a(aju var1) {
        return this.bm.b(var1);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.ar = a(this.bL);
        ei var2 = var1.c("Inventory", 10);
        this.bm.b(var2);
        this.bm.c = var1.f("SelectedItemSlot");
        this.bA = var1.n("Sleeping");
        this.b = var1.e("SleepTimer");
        this.bH = var1.h("XpP");
        this.bF = var1.f("XpLevel");
        this.bG = var1.f("XpTotal");
        this.f = var1.f("XpSeed");
        if (this.f == 0) {
            this.f = this.Z.nextInt();
        }

        this.r(var1.f("Score"));
        if (this.bA) {
            this.bB = new cw(this);
            this.a(true, true, false);
        }

        if (var1.b("SpawnX", 99) && var1.b("SpawnY", 99) && var1.b("SpawnZ", 99)) {
            this.c = new cw(var1.f("SpawnX"), var1.f("SpawnY"), var1.f("SpawnZ"));
            this.d = var1.n("SpawnForced");
        }

        this.bp.a(var1);
        this.bE.b(var1);
        if (var1.b("EnderItems", 9)) {
            ei var3 = var1.c("EnderItems", 10);
            this.a.a(var3);
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Inventory", this.bm.a(new ei()));
        var1.a("SelectedItemSlot", this.bm.c);
        var1.a("Sleeping", this.bA);
        var1.a("SleepTimer", (short)this.b);
        var1.a("XpP", this.bH);
        var1.a("XpLevel", this.bF);
        var1.a("XpTotal", this.bG);
        var1.a("XpSeed", this.f);
        var1.a("Score", this.bE());
        if (this.c != null) {
            var1.a("SpawnX", this.c.n());
            var1.a("SpawnY", this.c.o());
            var1.a("SpawnZ", this.c.p());
            var1.a("SpawnForced", this.d);
        }

        this.bp.b(var1);
        this.bE.a(var1);
        var1.a("EnderItems", this.a.j());
    }

    @Override
    public float h() {
        return 0.12F;
    }

    protected void d_() {
        this.L = 1.62F;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (this.bE.a && !var1.g()) {
            return false;
        }

        this.aU = 0;
        if (this.aU() <= 0.0F) {
            return false;
        }

        if (this.bp() && !this.o.C) {
            this.a(true, true, false);
        }

        if (var1.r()) {
            if (this.o.aa() == qs.a) {
                var2 = 0.0F;
            }

            if (this.o.aa() == qs.b) {
                var2 = var2 / 2.0F + 1.0F;
            }

            if (this.o.aa() == qs.d) {
                var2 = var2 * 3.0F / 2.0F;
            }
        }

        if (var2 == 0.0F) {
            return false;
        }

        ru var3 = var1.j();
        if (var3 instanceof zm && ((zm)var3).c != null) {
            var3 = ((zm)var3).c;
        }

        this.a(pg.u, Math.round(var2 * 10.0F));
        return super.a(var1, var2);
    }

    public boolean a(zh var1) {
        bbo var2 = this.bw();
        bbo var3 = var1.bw();
        if (var2 == null) {
            return true;
        } else {
            return !var2.a(var3) ? true : var2.g();
        }
    }

    @Override
    protected void g(float var1) {
        this.bm.a(var1);
    }

    @Override
    public int aY() {
        return this.bm.n();
    }

    public float bF() {
        int var1 = 0;

        for (ado var5 : this.bm.b) {
            if (var5 != null) {
                var1++;
            }
        }

        return (float)var1 / this.bm.b.length;
    }

    @Override
    protected void d(ri var1, float var2) {
        if (!this.b(var1)) {
            if (!var1.e() && this.bD() && var2 > 0.0F) {
                var2 = (1.0F + var2) * 0.5F;
            }

            var2 = this.b(var1, var2);
            var2 = this.c(var1, var2);
            float var3 = var2;
            var2 = Math.max(var2 - this.bv(), 0.0F);
            this.l(this.bv() - (var3 - var2));
            if (var2 != 0.0F) {
                this.a(var1.f());
                float var4 = this.aU();
                this.f(this.aU() - var2);
                this.aZ().a(var1, var4, var2);
            }
        }
    }

    public void a(app var1) {
    }

    public void a(agz var1) {
    }

    public void a(agw var1) {
    }

    public void a(qq var1) {
    }

    public void a(qz var1) {
    }

    public void a(wh var1, qq var2) {
    }

    public void a(qw var1) {
    }

    public void b(ado var1) {
    }

    public boolean r(ru var1) {
        ado var2 = this.bG();
        ado var3 = var2 != null ? var2.m() : null;
        if (!var1.c(this)) {
            if (var2 != null && var1 instanceof sr) {
                if (this.bE.d) {
                    var2 = var3;
                }

                if (var2.a(this, (sr)var1)) {
                    if (var2.b <= 0 && !this.bE.d) {
                        this.bH();
                    }

                    return true;
                }
            }

            return false;
        } else {
            if (var2 != null && var2 == this.bG()) {
                if (var2.b <= 0 && !this.bE.d) {
                    this.bH();
                } else if (var2.b < var3.b && this.bE.d) {
                    var2.b = var3.b;
                }
            }

            return true;
        }
    }

    public ado bG() {
        return this.bm.j();
    }

    public void bH() {
        this.bm.a(this.bm.c, null);
    }

    @Override
    public double ae() {
        return this.L - 0.5F;
    }

    public void s(ru var1) {
        if (var1.aw()) {
            if (!var1.j(this)) {
                float var2 = (float)this.a(yk.e).e();
                int var3 = 0;
                float var4 = 0.0F;
                if (var1 instanceof sr) {
                    var4 = agf.a(this, (sr)var1);
                    var3 += agf.b(this, (sr)var1);
                }

                if (this.ap()) {
                    var3++;
                }

                if (var2 > 0.0F || var4 > 0.0F) {
                    boolean var5 = this.R > 0.0F && !this.D && !this.h_() && !this.P() && !this.a(rp.q) && this.m == null && var1 instanceof sr;
                    if (var5 && var2 > 0.0F) {
                        var2 *= 1.5F;
                    }

                    var2 += var4;
                    boolean var6 = false;
                    int var7 = agf.a(this);
                    if (var1 instanceof sr && var7 > 0 && !var1.am()) {
                        var6 = true;
                        var1.e(1);
                    }

                    boolean var8 = var1.a(ri.a(this), var2);
                    if (var8) {
                        if (var3 > 0) {
                            var1.g(-py.a(this.y * (float) Math.PI / 180.0F) * var3 * 0.5F, 0.1, py.b(this.y * (float) Math.PI / 180.0F) * var3 * 0.5F);
                            this.v *= 0.6;
                            this.x *= 0.6;
                            this.c(false);
                        }

                        if (var5) {
                            this.b(var1);
                        }

                        if (var4 > 0.0F) {
                            this.c(var1);
                        }

                        if (var2 >= 18.0F) {
                            this.a(ot.F);
                        }

                        this.m(var1);
                        if (var1 instanceof sr) {
                            agf.a((sr)var1, this);
                        }

                        agf.b(this, var1);
                        ado var9 = this.bG();
                        ru var10 = var1;
                        if (var1 instanceof wx) {
                            ww var11 = ((wx)var1).a;
                            if (var11 != null && var11 instanceof sr) {
                                var10 = (sr)var11;
                            }
                        }

                        if (var9 != null && var10 instanceof sr) {
                            var9.a((sr)var10, this);
                            if (var9.b <= 0) {
                                this.bH();
                            }
                        }

                        if (var1 instanceof sr) {
                            this.a(pg.t, Math.round(var2 * 10.0F));
                            if (var7 > 0) {
                                var1.e(var7 * 4);
                            }
                        }

                        this.a(0.3F);
                    } else if (var6) {
                        var1.I();
                    }
                }
            }
        }
    }

    public void b(ru var1) {
    }

    public void c(ru var1) {
    }

    @Override
    public void E() {
        super.E();
        this.bn.b(this);
        if (this.bo != null) {
            this.bo.b(this);
        }
    }

    @Environment(EnvType.CLIENT)
    public void bI() {
    }

    @Override
    public boolean ab() {
        return !this.bA && super.ab();
    }

    public GameProfile bK() {
        return this.bL;
    }

    public zj a(cw var1) {
        if (!this.o.C) {
            if (this.bp() || !this.aa()) {
                return zj.e;
            }

            if (!this.o.s.d()) {
                return zj.b;
            }

            if (this.o.w()) {
                return zj.c;
            }

            if (Math.abs(this.s - var1.n()) > 3.0 || Math.abs(this.t - var1.o()) > 2.0 || Math.abs(this.u - var1.p()) > 3.0) {
                return zj.d;
            }

            double var2 = 8.0;
            double var4 = 5.0;
            List var6 = this.o.a(yh.class, new bbd(var1.n() - var2, var1.o() - var4, var1.p() - var2, var1.n() + var2, var1.o() + var4, var1.p() + var2));
            if (!var6.isEmpty()) {
                return zj.f;
            }
        }

        if (this.an()) {
            this.a((ru)null);
        }

        this.a(0.2F, 0.2F);
        this.L = 0.2F;
        if (this.o.e(var1)) {
            int var7 = this.o.g(var1);
            de var3 = alb.k(var7);
            float var8 = 0.5F;
            float var5 = 0.5F;
            switch (var3) {
                case d:
                    var5 = 0.9F;
                    break;
                case c:
                    var5 = 0.1F;
                    break;
                case e:
                    var8 = 0.1F;
                    break;
                case f:
                    var8 = 0.9F;
            }

            this.a(var3);
            this.b(var1.n() + var8, var1.o() + 0.9375F, var1.p() + var5);
        } else {
            this.b(var1.n() + 0.5F, var1.o() + 0.9375F, var1.p() + 0.5F);
        }

        this.bA = true;
        this.b = 0;
        this.bB = var1;
        this.v = this.x = this.w = 0.0;
        if (!this.o.C) {
            this.o.d();
        }

        return zj.a;
    }

    private void a(de var1) {
        this.bC = 0.0F;
        this.bD = 0.0F;
        switch (var1) {
            case d:
                this.bD = -1.8F;
                break;
            case c:
                this.bD = 1.8F;
                break;
            case e:
                this.bC = 1.8F;
                break;
            case f:
                this.bC = -1.8F;
        }
    }

    public void a(boolean var1, boolean var2, boolean var3) {
        this.a(0.6F, 1.8F);
        this.d_();
        cw var4 = this.bB;
        cw var5 = this.bB;
        if (var4 != null && this.o.c(var4) == ajz.C) {
            ajt.a(this.o, var4, false);
            var5 = ajt.a(this.o, var4, 0);
            if (var5 == null) {
                var5 = var4.a();
            }

            this.b(var5.n() + 0.5F, var5.o() + this.L + 0.1F, var5.p() + 0.5F);
        }

        this.bA = false;
        if (!this.o.C && var2) {
            this.o.d();
        }

        if (var1) {
            this.b = 0;
        } else {
            this.b = 100;
        }

        if (var3) {
            this.a(this.bB, false);
        }
    }

    private boolean l() {
        return this.o.c(this.bB) == ajz.C;
    }

    public static cw a(ahn var0, cw var1, boolean var2) {
        aqw var3 = var0.M();
        var3.c(var1.n() - 3 >> 4, var1.p() - 3 >> 4);
        var3.c(var1.n() + 3 >> 4, var1.p() - 3 >> 4);
        var3.c(var1.n() - 3 >> 4, var1.p() + 3 >> 4);
        var3.c(var1.n() + 3 >> 4, var1.p() + 3 >> 4);
        if (var0.c(var1) == ajz.C) {
            return ajt.a(var0, var1, 0);
        }

        ayc var4 = var0.c(var1).o();
        ayc var5 = var0.c(var1.a()).o();
        boolean var6 = !var4.a() && !var4.d();
        boolean var7 = !var5.a() && !var5.d();
        return var2 && var6 && var7 ? var1 : null;
    }

    @Override
    public boolean bp() {
        return this.bA;
    }

    @Environment(EnvType.CLIENT)
    public float bL() {
        if (this.bB != null) {
            int var1 = this.o.g(this.bB);
            de var2 = alb.k(var1);
            switch (var2) {
                case d:
                    return 90.0F;
                case c:
                    return 270.0F;
                case e:
                    return 0.0F;
                case f:
                    return 180.0F;
            }
        }

        return 0.0F;
    }

    public boolean bM() {
        return this.bA && this.b >= 100;
    }

    public void b(fv var1) {
    }

    @Environment(EnvType.CLIENT)
    public int bN() {
        return this.b;
    }

    public cw bO() {
        return this.c;
    }

    public boolean bP() {
        return this.d;
    }

    public void a(cw var1, boolean var2) {
        if (var1 != null) {
            this.c = var1;
            this.d = var2;
        } else {
            this.c = null;
            this.d = false;
        }
    }

    public void a(oy var1) {
        this.a(var1, 1);
    }

    public void a(oy var1, int var2) {
    }

    @Override
    public void bm() {
        super.bm();
        this.a(pg.r, 1);
        if (this.ap()) {
            this.a(0.8F);
        } else {
            this.a(0.2F);
        }
    }

    @Override
    public void f(float var1, float var2) {
        double var3 = this.s;
        double var5 = this.t;
        double var7 = this.u;
        if (this.bE.b && this.m == null) {
            double var9 = this.w;
            float var11 = this.aQ;
            this.aQ = this.bE.a();
            super.f(var1, var2);
            this.w = var9 * 0.6;
            this.aQ = var11;
        } else {
            super.f(var1, var2);
        }

        this.k(this.s - var3, this.t - var5, this.u - var7);
    }

    @Override
    public float bo() {
        return (float)this.a(yk.d).e();
    }

    public void k(double var1, double var3, double var5) {
        if (this.m == null) {
            if (this.a(ayc.h)) {
                int var7 = Math.round(py.a(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
                if (var7 > 0) {
                    this.a(pg.m, var7);
                    this.a(0.015F * var7 * 0.01F);
                }
            } else if (this.P()) {
                int var8 = Math.round(py.a(var1 * var1 + var5 * var5) * 100.0F);
                if (var8 > 0) {
                    this.a(pg.i, var8);
                    this.a(0.015F * var8 * 0.01F);
                }
            } else if (this.h_()) {
                if (var3 > 0.0) {
                    this.a(pg.k, (int)Math.round(var3 * 100.0));
                }
            } else if (this.D) {
                int var9 = Math.round(py.a(var1 * var1 + var5 * var5) * 100.0F);
                if (var9 > 0) {
                    this.a(pg.h, var9);
                    if (this.ap()) {
                        this.a(0.099999994F * var9 * 0.01F);
                    } else {
                        this.a(0.01F * var9 * 0.01F);
                    }
                }
            } else {
                int var10 = Math.round(py.a(var1 * var1 + var5 * var5) * 100.0F);
                if (var10 > 25) {
                    this.a(pg.l, var10);
                }
            }
        }
    }

    private void l(double var1, double var3, double var5) {
        if (this.m != null) {
            int var7 = Math.round(py.a(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
            if (var7 > 0) {
                if (this.m instanceof xk) {
                    this.a(pg.n, var7);
                    if (this.e == null) {
                        this.e = new cw(this);
                    } else if (this.e.c(py.c(this.s), py.c(this.t), py.c(this.u)) >= 1000000.0) {
                        this.a(ot.q, 1);
                    }
                } else if (this.m instanceof xh) {
                    this.a(pg.o, var7);
                } else if (this.m instanceof wn) {
                    this.a(pg.p, var7);
                } else if (this.m instanceof wh) {
                    this.a(pg.q, var7);
                }
            }
        }
    }

    @Override
    public void e(float var1, float var2) {
        if (!this.bE.c) {
            if (var1 >= 2.0F) {
                this.a(pg.j, (int)Math.round(var1 * 100.0));
            }

            super.e(var1, var2);
        }
    }

    @Override
    protected String n(int var1) {
        return var1 > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
    }

    @Override
    public void a(sr var1) {
        if (var1 instanceof yc) {
            this.a(ot.s);
        }

        int var2 = sc.a(var1);
        sd var3 = (sd)sc.a.get(var2);
        if (var3 != null) {
            this.a(var3.d, 1);
        }
    }

    @Override
    public void at() {
        if (!this.bE.b) {
            super.at();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b(ado var1, int var2) {
        qu var3 = super.b(var1, var2);
        if (var1.b() == adp.aM && this.bK != null) {
            var3 = adp.aM.i();
        } else {
            if (var1.b().b()) {
                return var1.b().a(var1.k(), var2);
            }

            if (this.g != null && var1.b() == adp.f) {
                int var4 = var1.n() - this.h;
                if (var4 >= 18) {
                    return adp.f.c(2);
                }

                if (var4 > 13) {
                    return adp.f.c(1);
                }

                if (var4 > 0) {
                    return adp.f.c(0);
                }
            }
        }

        return var3;
    }

    public ado q(int var1) {
        return this.bm.e(var1);
    }

    public void v(int var1) {
        this.s(var1);
        int var2 = Integer.MAX_VALUE - this.bG;
        if (var1 > var2) {
            var1 = var2;
        }

        this.bH = this.bH + (float)var1 / this.bR();

        for (this.bG += var1; this.bH >= 1.0F; this.bH = this.bH / this.bR()) {
            this.bH = (this.bH - 1.0F) * this.bR();
            this.a(1);
        }
    }

    public int bQ() {
        return this.f;
    }

    public void b(int var1) {
        this.bF -= var1;
        System.out.println("withdrawing " + var1);
        if (this.bF < 0) {
            this.bF = 0;
            this.bH = 0.0F;
            this.bG = 0;
        }

        this.f = this.Z.nextInt();
    }

    public void a(int var1) {
        this.bF += var1;
        if (this.bF < 0) {
            this.bF = 0;
            this.bH = 0.0F;
            this.bG = 0;
        }

        if (var1 > 0 && this.bF % 5 == 0 && this.i < this.aa - 100.0F) {
            float var2 = this.bF > 30 ? 1.0F : this.bF / 30.0F;
            this.o.a((ru)this, "random.levelup", var2 * 0.75F, 1.0F);
            this.i = this.aa;
        }
    }

    public int bR() {
        if (this.bF >= 30) {
            return 112 + (this.bF - 30) * 9;
        } else {
            return this.bF >= 15 ? 37 + (this.bF - 15) * 5 : 7 + this.bF * 2;
        }
    }

    public void a(float var1) {
        if (!this.bE.a) {
            if (!this.o.C) {
                this.bp.a(var1);
            }
        }
    }

    public aab bS() {
        return this.bp;
    }

    public boolean g(boolean var1) {
        return (var1 || this.bp.c()) && !this.bE.a;
    }

    public boolean bT() {
        return this.aU() > 0.0F && this.aU() < this.bb();
    }

    public void a(ado var1, int var2) {
        if (var1 != this.g) {
            this.g = var1;
            this.h = var2;
            if (!this.o.C) {
                this.e(true);
            }
        }
    }

    public boolean bU() {
        return this.bE.e;
    }

    public boolean a(cw var1, de var2, ado var3) {
        if (this.bE.e) {
            return true;
        } else {
            return var3 != null ? var3.z() : false;
        }
    }

    @Override
    protected int e(zh var1) {
        if (this.o.P().b("keepInventory")) {
            return 0;
        }

        int var2 = this.bF * 7;
        return var2 > 100 ? 100 : var2;
    }

    @Override
    protected boolean aJ() {
        return true;
    }

    public void a(zh var1, boolean var2) {
        if (var2) {
            this.bm.b(var1.bm);
            this.f(var1.aU());
            this.bp = var1.bp;
            this.bF = var1.bF;
            this.bG = var1.bG;
            this.bH = var1.bH;
            this.r(var1.bE());
            this.aq = var1.aq;
        } else if (this.o.P().b("keepInventory")) {
            this.bm.b(var1.bm);
            this.bF = var1.bF;
            this.bG = var1.bG;
            this.bH = var1.bH;
            this.r(var1.bE());
        }

        this.a = var1.a;
        this.C().b(10, var1.C().a(10));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean bl() {
        return true;
    }

    @Override
    protected boolean f_() {
        return !this.bE.b;
    }

    public void t() {
    }

    public void a(ahv var1) {
    }

    @Override
    public String b_() {
        return this.bL.getName();
    }

    @Override
    public ahn d() {
        return this.o;
    }

    @Override
    public ru g_() {
        return this;
    }

    public abh bV() {
        return this.a;
    }

    @Override
    public ado p(int var1) {
        return var1 == 0 ? this.bm.j() : this.bm.b[var1 - 1];
    }

    @Override
    public ado bh() {
        return this.bm.j();
    }

    @Override
    public void c(int var1, ado var2) {
        this.bm.b[var1] = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean d(zh var1) {
        if (!this.aq()) {
            return false;
        }

        bbo var2 = this.bw();
        return var2 == null || var1 == null || var1.bw() != var2 || !var2.h();
    }

    @Override
    public ado[] al() {
        return this.bm.b;
    }

    @Override
    public boolean aC() {
        return !this.bE.b;
    }

    public bbm bW() {
        return this.o.Y();
    }

    @Override
    public bbo bw() {
        return this.bW().i(this.b_());
    }

    @Override
    public fv c_() {
        gc var1 = new gc(bbi.a(this.bw(), this.b_()));
        var1.b().a(new ft(fu.e, "/msg " + this.b_() + " "));
        var1.b().a(this.aE());
        var1.b().a(this.b_());
        return var1;
    }

    @Override
    public void l(float var1) {
        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        this.C().b(17, var1);
    }

    @Override
    public float bv() {
        return this.C().d(17);
    }

    public static UUID a(GameProfile var0) {
        UUID var1 = s.b(var0.getId());
        if (var1 == null) {
            var1 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0.getName()).getBytes(Charsets.UTF_8));
        }

        return var1;
    }

    public boolean a(qy var1) {
        if (var1.a()) {
            return true;
        }

        ado var2 = this.bG();
        return var2 != null && var2.u() ? var2.s().equals(var1.b()) : false;
    }

    @Environment(EnvType.CLIENT)
    public boolean a(zl var1) {
        return (this.C().a(10) & var1.a()) == var1.a();
    }
}

