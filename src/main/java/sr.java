import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class sr extends ru {
    private static final UUID a = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final tf b = new tf(a, "Sprinting speed boost", 0.3F, 2).a(false);
    private th d;
    private final rh e = new rh(this);
    private final Map f = Maps.newHashMap();
    private final ado[] g = new ado[5];
    public boolean at;
    public int au;
    public int av;
    public float aw;
    public int ax;
    public int ay;
    public float az;
    public int aA;
    public int aB;
    public float aC;
    public float aD;
    public float aE;
    public float aF;
    public float aG;
    public int aH = 20;
    public float aI;
    public float aJ;
    public float aK;
    public float aL;
    public float aM;
    public float aN;
    public float aO;
    public float aP;
    public float aQ = 0.02F;
    protected zh aR;
    protected int aS;
    protected boolean aT;
    protected int aU;
    protected float aV;
    protected float aW;
    protected float aX;
    protected float aY;
    protected float aZ;
    protected int ba;
    protected float bb;
    protected boolean bc;
    public float bd;
    public float be;
    protected float bf;
    protected int bg;
    protected double bh;
    protected double bi;
    protected double bj;
    protected double bk;
    protected double bl;
    private boolean h = true;
    private sr i;
    private int bm;
    private sr bn;
    private int bo;
    private float bp;
    private int bq;
    private float br;

    @Override
    public void B() {
        this.a(ri.i, Float.MAX_VALUE);
    }

    public sr(ahn var1) {
        super(var1);
        this.aF();
        this.f(this.bb());
        this.k = true;
        this.aL = (float)((Math.random() + 1.0) * 0.01F);
        this.b(this.s, this.t, this.u);
        this.aK = (float)Math.random() * 12398.0F;
        this.y = (float)(Math.random() * (float) Math.PI * 2.0);
        this.aO = this.y;
        this.W = 0.5F;
    }

    @Override
    protected void c() {
        this.af.a(7, Integer.valueOf(0));
        this.af.a(8, Byte.valueOf((byte)0));
        this.af.a(9, Byte.valueOf((byte)0));
        this.af.a(6, 1.0F);
    }

    protected void aF() {
        this.bf().b(yk.a);
        this.bf().b(yk.c);
        this.bf().b(yk.d);
        if (!this.bn()) {
            this.a(yk.d).a(0.1F);
        }
    }

    @Override
    protected void a(double var1, boolean var3, aju var4, cw var5) {
        if (!this.P()) {
            this.Q();
        }

        if (!this.o.C && this.R > 3.0F && var3) {
            this.o.b(2006, var5, py.f(this.R - 3.0F));
        }

        super.a(var1, var3, var4, var5);
    }

    public boolean aG() {
        return false;
    }

    @Override
    public void F() {
        this.aC = this.aD;
        super.F();
        this.o.A.a("livingEntityBaseTick");
        if (this.aa() && this.ab()) {
            this.a(ri.d, 1.0F);
        }

        if (this.N() || this.o.C) {
            this.I();
        }

        boolean var1 = this instanceof zh && ((zh)this).bE.a;
        if (this.aa() && this.a(ayc.h)) {
            if (!this.aG() && !this.k(rp.o.H) && !var1) {
                this.h(this.j(this.as()));
                if (this.as() == -20) {
                    this.h(0);

                    for (int var2 = 0; var2 < 8; var2++) {
                        float var3 = this.Z.nextFloat() - this.Z.nextFloat();
                        float var4 = this.Z.nextFloat() - this.Z.nextFloat();
                        float var5 = this.Z.nextFloat() - this.Z.nextFloat();
                        this.o.a("bubble", this.s + var3, this.t + var4, this.u + var5, this.v, this.w, this.x);
                    }

                    this.a(ri.e, 2.0F);
                }
            }

            if (!this.o.C && this.an() && this.m instanceof sr) {
                this.a((ru)null);
            }
        } else {
            this.h(300);
        }

        if (this.aa() && this.O()) {
            this.I();
        }

        this.aI = this.aJ;
        if (this.aB > 0) {
            this.aB--;
        }

        if (this.ax > 0) {
            this.ax--;
        }

        if (this.ad > 0 && !(this instanceof np)) {
            this.ad--;
        }

        if (this.aU() <= 0.0F) {
            this.aH();
        }

        if (this.aS > 0) {
            this.aS--;
        } else {
            this.aR = null;
        }

        if (this.bn != null && !this.bn.aa()) {
            this.bn = null;
        }

        if (this.i != null) {
            if (!this.i.aa()) {
                this.b((sr)null);
            } else if (this.aa - this.bm > 100) {
                this.b((sr)null);
            }
        }

        this.aQ();
        this.aY = this.aX;
        this.aN = this.aM;
        this.aP = this.aO;
        this.A = this.y;
        this.B = this.z;
        this.o.A.b();
    }

    public boolean g() {
        return false;
    }

    protected void aH() {
        this.aA++;
        if (this.aA == 20) {
            if (!this.o.C && (this.aS > 0 || this.aJ()) && this.aI() && this.o.P().b("doMobLoot")) {
                int var1 = this.e(this.aR);

                while (var1 > 0) {
                    int var2 = sm.a(var1);
                    var1 -= var2;
                    this.o.d(new sm(this.o, this.s, this.t, this.u, var2));
                }
            }

            this.E();

            for (int var8 = 0; var8 < 20; var8++) {
                double var9 = this.Z.nextGaussian() * 0.02;
                double var4 = this.Z.nextGaussian() * 0.02;
                double var6 = this.Z.nextGaussian() * 0.02;
                this.o
                    .a(
                        "explode",
                        this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        this.t + this.Z.nextFloat() * this.N,
                        this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        var9,
                        var4,
                        var6
                    );
            }
        }
    }

    protected boolean aI() {
        return !this.g();
    }

    protected int j(int var1) {
        int var2 = agf.b(this);
        return var2 > 0 && this.Z.nextInt(var2 + 1) > 0 ? var1 : var1 - 1;
    }

    protected int e(zh var1) {
        return 0;
    }

    protected boolean aJ() {
        return false;
    }

    public Random aK() {
        return this.Z;
    }

    public sr aL() {
        return this.i;
    }

    public int aM() {
        return this.bm;
    }

    public void b(sr var1) {
        this.i = var1;
        this.bm = this.aa;
    }

    public sr aN() {
        return this.bn;
    }

    public int aO() {
        return this.bo;
    }

    public void m(ru var1) {
        if (var1 instanceof sr) {
            this.bn = (sr)var1;
        } else {
            this.bn = null;
        }

        this.bo = this.aa;
    }

    public int aP() {
        return this.aU;
    }

    @Override
    public void b(ea var1) {
        var1.a("HealF", this.aU());
        var1.a("Health", (short)Math.ceil(this.aU()));
        var1.a("HurtTime", (short)this.ax);
        var1.a("DeathTime", (short)this.aA);
        var1.a("AttackTime", (short)this.aB);
        var1.a("AbsorptionAmount", this.bv());

        for (ado var5 : this.al()) {
            if (var5 != null) {
                this.d.a(var5.D());
            }
        }

        var1.a("Attributes", yk.a(this.bf()));

        for (ado var12 : this.al()) {
            if (var12 != null) {
                this.d.b(var12.D());
            }
        }

        if (!this.f.isEmpty()) {
            ei var7 = new ei();

            for (rq var11 : this.f.values()) {
                var7.a(var11.a(new ea()));
            }

            var1.a("ActiveEffects", var7);
        }
    }

    @Override
    public void a(ea var1) {
        this.l(var1.h("AbsorptionAmount"));
        if (var1.b("Attributes", 9) && this.o != null && !this.o.C) {
            yk.a(this.bf(), var1.c("Attributes", 10));
        }

        if (var1.b("ActiveEffects", 9)) {
            ei var2 = var1.c("ActiveEffects", 10);

            for (int var3 = 0; var3 < var2.c(); var3++) {
                ea var4 = var2.b(var3);
                rq var5 = rq.b(var4);
                if (var5 != null) {
                    this.f.put(var5.a(), var5);
                }
            }
        }

        if (var1.b("HealF", 99)) {
            this.f(var1.h("HealF"));
        } else {
            ep var6 = var1.a("Health");
            if (var6 == null) {
                this.f(this.bb());
            } else if (var6.a() == 5) {
                this.f(((ef)var6).h());
            } else if (var6.a() == 2) {
                this.f(((en)var6).e());
            }
        }

        this.ax = var1.e("HurtTime");
        this.aA = var1.e("DeathTime");
        this.aB = var1.e("AttackTime");
    }

    protected void aQ() {
        Iterator var1 = this.f.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            rq var3 = (rq)this.f.get(var2);
            if (!var3.a(this)) {
                if (!this.o.C) {
                    var1.remove();
                    this.b(var3);
                }
            } else if (var3.b() % 600 == 0) {
                this.a(var3, false);
            }
        }

        if (this.h) {
            if (!this.o.C) {
                if (this.f.isEmpty()) {
                    this.af.b(8, (byte)0);
                    this.af.b(7, 0);
                    this.d(false);
                } else {
                    int var11 = aex.a(this.f.values());
                    this.af.b(8, Byte.valueOf((byte)(aex.b(this.f.values()) ? 1 : 0)));
                    this.af.b(7, var11);
                    this.d(this.k(rp.p.H));
                }
            }

            this.h = false;
        }

        int var12 = this.af.c(7);
        boolean var13 = this.af.a(8) > 0;
        if (var12 > 0) {
            boolean var4 = false;
            if (!this.aq()) {
                var4 = this.Z.nextBoolean();
            } else {
                var4 = this.Z.nextInt(15) == 0;
            }

            if (var13) {
                var4 &= this.Z.nextInt(5) == 0;
            }

            if (var4 && var12 > 0) {
                double var5 = (var12 >> 16 & 0xFF) / 255.0;
                double var7 = (var12 >> 8 & 0xFF) / 255.0;
                double var9 = (var12 >> 0 & 0xFF) / 255.0;
                this.o
                    .a(
                        var13 ? "mobSpellAmbient" : "mobSpell",
                        this.s + (this.Z.nextDouble() - 0.5) * this.M,
                        this.t + this.Z.nextDouble() * this.N - this.L,
                        this.u + (this.Z.nextDouble() - 0.5) * this.M,
                        var5,
                        var7,
                        var9
                    );
            }
        }
    }

    public void aR() {
        Iterator var1 = this.f.keySet().iterator();

        while (var1.hasNext()) {
            Integer var2 = (Integer)var1.next();
            rq var3 = (rq)this.f.get(var2);
            if (!this.o.C) {
                var1.remove();
                this.b(var3);
            }
        }
    }

    public Collection aS() {
        return this.f.values();
    }

    public boolean k(int var1) {
        return this.f.containsKey(var1);
    }

    public boolean a(rp var1) {
        return this.f.containsKey(var1.H);
    }

    public rq b(rp var1) {
        return (rq)this.f.get(var1.H);
    }

    public void c(rq var1) {
        if (this.d(var1)) {
            if (this.f.containsKey(var1.a())) {
                ((rq)this.f.get(var1.a())).a(var1);
                this.a((rq)this.f.get(var1.a()), true);
            } else {
                this.f.put(var1.a(), var1);
                this.a(var1);
            }
        }
    }

    public boolean d(rq var1) {
        if (this.bg() == sv.b) {
            int var2 = var1.a();
            if (var2 == rp.l.H || var2 == rp.u.H) {
                return false;
            }
        }

        return true;
    }

    public boolean aT() {
        return this.bg() == sv.b;
    }

    @Environment(EnvType.CLIENT)
    public void l(int var1) {
        this.f.remove(var1);
    }

    public void m(int var1) {
        rq var2 = (rq)this.f.remove(var1);
        if (var2 != null) {
            this.b(var2);
        }
    }

    protected void a(rq var1) {
        this.h = true;
        if (!this.o.C) {
            rp.a[var1.a()].b(this, this.bf(), var1.c());
        }
    }

    protected void a(rq var1, boolean var2) {
        this.h = true;
        if (var2 && !this.o.C) {
            rp.a[var1.a()].a(this, this.bf(), var1.c());
            rp.a[var1.a()].b(this, this.bf(), var1.c());
        }
    }

    protected void b(rq var1) {
        this.h = true;
        if (!this.o.C) {
            rp.a[var1.a()].a(this, this.bf(), var1.c());
        }
    }

    public void e(float var1) {
        float var2 = this.aU();
        if (var2 > 0.0F) {
            this.f(var2 + var1);
        }
    }

    public final float aU() {
        return this.af.d(6);
    }

    public void f(float var1) {
        this.af.b(6, py.a(var1, 0.0F, this.bb()));
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (this.o.C) {
            return false;
        }

        this.aU = 0;
        if (this.aU() <= 0.0F) {
            return false;
        }

        if (var1.o() && this.a(rp.n)) {
            return false;
        }

        if ((var1 == ri.m || var1 == ri.n) && this.p(4) != null) {
            this.p(4).a((int)(var2 * 4.0F + this.Z.nextFloat() * var2 * 2.0F), this);
            var2 *= 0.75F;
        }

        this.aF = 1.5F;
        boolean var3 = true;
        if (this.ad > this.aH / 2.0F) {
            if (var2 <= this.bb) {
                return false;
            }

            this.d(var1, var2 - this.bb);
            this.bb = var2;
            var3 = false;
        } else {
            this.bb = var2;
            this.aw = this.aU();
            this.ad = this.aH;
            this.d(var1, var2);
            this.ax = this.ay = 10;
        }

        this.az = 0.0F;
        ru var4 = var1.j();
        if (var4 != null) {
            if (var4 instanceof sr) {
                this.b((sr)var4);
            }

            if (var4 instanceof zh) {
                this.aS = 100;
                this.aR = (zh)var4;
            } else if (var4 instanceof wu) {
                wu var5 = (wu)var4;
                if (var5.ca()) {
                    this.aS = 100;
                    this.aR = null;
                }
            }
        }

        if (var3) {
            this.o.a(this, (byte)2);
            if (var1 != ri.e) {
                this.T();
            }

            if (var4 != null) {
                double var9 = var4.s - this.s;

                double var7;
                for (var7 = var4.u - this.u; var9 * var9 + var7 * var7 < 1.0E-4; var7 = (Math.random() - Math.random()) * 0.01) {
                    var9 = (Math.random() - Math.random()) * 0.01;
                }

                this.az = (float)(Math.atan2(var7, var9) * 180.0 / (float) Math.PI - this.y);
                this.a(var4, var2, var9, var7);
            } else {
                this.az = (int)(Math.random() * 2.0) * 180;
            }
        }

        if (this.aU() <= 0.0F) {
            String var10 = this.aW();
            if (var3 && var10 != null) {
                this.a(var10, (float)this.bi(), this.bj());
            }

            this.a(var1);
        } else {
            String var11 = this.aV();
            if (var3 && var11 != null) {
                this.a(var11, (float)this.bi(), this.bj());
            }
        }

        return true;
    }

    public void a(ado var1) {
        this.a("random.break", (float)0.8F, 0.8F + this.o.r.nextFloat() * 0.4F);

        for (int var2 = 0; var2 < 5; var2++) {
            bbg var3 = new bbg((this.Z.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            var3 = var3.a(-this.z * (float) Math.PI / 180.0F);
            var3 = var3.b(-this.y * (float) Math.PI / 180.0F);
            double var4 = -this.Z.nextFloat() * 0.6 - 0.3;
            bbg var6 = new bbg((this.Z.nextFloat() - 0.5) * 0.3, var4, 0.6);
            var6 = var6.a(-this.z * (float) Math.PI / 180.0F);
            var6 = var6.b(-this.y * (float) Math.PI / 180.0F);
            var6 = var6.b(this.s, this.t + this.h(), this.u);
            this.o.a("iconcrack_" + adm.b(var1.b()), var6.a, var6.b, var6.c, var3.a, var3.b + 0.05, var3.c);
        }
    }

    public void a(ri var1) {
        ru var2 = var1.j();
        sr var3 = this.ba();
        if (this.ba >= 0 && var3 != null) {
            var3.b(this, this.ba);
        }

        if (var2 != null) {
            var2.a(this);
        }

        this.aT = true;
        this.aZ().g();
        if (!this.o.C) {
            int var4 = 0;
            if (var2 instanceof zh) {
                var4 = agf.i((sr)var2);
            }

            if (this.aI() && this.o.P().b("doMobLoot")) {
                this.b(this.aS > 0, var4);
                this.a(this.aS > 0, var4);
                if (this.aS > 0 && this.Z.nextFloat() < 2.5F + var4) {
                    this.aX();
                }
            }
        }

        this.o.a(this, (byte)3);
    }

    protected void a(boolean var1, int var2) {
    }

    public void a(ru var1, float var2, double var3, double var5) {
        if (!(this.Z.nextDouble() < this.a(yk.c).e())) {
            this.al = true;
            float var7 = py.a(var3 * var3 + var5 * var5);
            float var8 = 0.4F;
            this.v /= 2.0;
            this.w /= 2.0;
            this.x /= 2.0;
            this.v -= var3 / var7 * var8;
            this.w += var8;
            this.x -= var5 / var7 * var8;
            if (this.w > 0.4F) {
                this.w = 0.4F;
            }
        }
    }

    protected String aV() {
        return "game.neutral.hurt";
    }

    protected String aW() {
        return "game.neutral.die";
    }

    protected void aX() {
    }

    protected void b(boolean var1, int var2) {
    }

    public boolean h_() {
        int var1 = py.c(this.s);
        int var2 = py.c(this.C.b);
        int var3 = py.c(this.u);
        aju var4 = this.o.c(new cw(var1, var2, var3));
        return var4 == ajz.ap || var4 == ajz.bd;
    }

    @Override
    public boolean aa() {
        return !this.K && this.aU() > 0.0F;
    }

    @Override
    public void e(float var1, float var2) {
        super.e(var1, var2);
        rq var3 = this.b(rp.j);
        float var4 = var3 != null ? var3.c() + 1 : 0.0F;
        int var5 = py.f((var1 - 3.0F - var4) * var2);
        if (var5 > 0) {
            this.a(this.n(var5), (float)1.0F, 1.0F);
            this.a(ri.h, var5);
            int var6 = py.c(this.s);
            int var7 = py.c(this.t - 0.2F - this.L);
            int var8 = py.c(this.u);
            aju var9 = this.o.c(new cw(var6, var7, var8));
            if (var9.o() != ayc.a) {
                ajy var10 = var9.H;
                this.a(var10.e(), (float)(var10.c() * 0.5F), var10.d() * 0.75F);
            }
        }
    }

    protected String n(int var1) {
        return var1 > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void ak() {
        this.ax = this.ay = 10;
        this.az = 0.0F;
    }

    public int aY() {
        int var1 = 0;

        for (ado var5 : this.al()) {
            if (var5 != null && var5.b() instanceof abm) {
                int var6 = ((abm)var5.b()).c;
                var1 += var6;
            }
        }

        return var1;
    }

    protected void g(float var1) {
    }

    protected float b(ri var1, float var2) {
        if (!var1.e()) {
            int var3 = 25 - this.aY();
            float var4 = var2 * var3;
            this.g(var2);
            var2 = var4 / 25.0F;
        }

        return var2;
    }

    protected float c(ri var1, float var2) {
        if (var1.h()) {
            return var2;
        }

        if (this instanceof yr) {
            var2 = var2;
        }

        if (this.a(rp.m) && var1 != ri.i) {
            int var3 = (this.b(rp.m).c() + 1) * 5;
            int var4 = 25 - var3;
            float var5 = var2 * var4;
            var2 = var5 / 25.0F;
        }

        if (var2 <= 0.0F) {
            return 0.0F;
        }

        int var6 = agf.a(this.al(), var1);
        if (var6 > 20) {
            var6 = 20;
        }

        if (var6 > 0 && var6 <= 20) {
            int var7 = 25 - var6;
            float var8 = var2 * var7;
            var2 = var8 / 25.0F;
        }

        return var2;
    }

    protected void d(ri var1, float var2) {
        if (!this.b(var1)) {
            var2 = this.b(var1, var2);
            var2 = this.c(var1, var2);
            float var3 = var2;
            var2 = Math.max(var2 - this.bv(), 0.0F);
            this.l(this.bv() - (var3 - var2));
            if (var2 != 0.0F) {
                float var4 = this.aU();
                this.f(var4 - var2);
                this.aZ().a(var1, var4, var2);
                this.l(this.bv() - var2);
            }
        }
    }

    public rh aZ() {
        return this.e;
    }

    public sr ba() {
        if (this.e.c() != null) {
            return this.e.c();
        } else if (this.aR != null) {
            return this.aR;
        } else {
            return this.i != null ? this.i : null;
        }
    }

    public final float bb() {
        return (float)this.a(yk.a).e();
    }

    public final int bc() {
        return this.af.a(9);
    }

    public final void o(int var1) {
        this.af.b(9, (byte)var1);
    }

    private int l() {
        if (this.a(rp.e)) {
            return 6 - (1 + this.b(rp.e).c()) * 1;
        } else {
            return this.a(rp.f) ? 6 + (1 + this.b(rp.f).c()) * 2 : 6;
        }
    }

    public void bd() {
        if (!this.at || this.au >= this.l() / 2 || this.au < 0) {
            this.au = -1;
            this.at = true;
            if (this.o instanceof nm) {
                ((nm)this.o).s().a(this, new gp(this, 0));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 2) {
            this.aF = 1.5F;
            this.ad = this.aH;
            this.ax = this.ay = 10;
            this.az = 0.0F;
            this.a(this.aV(), (float)this.bi(), (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F);
            this.a(ri.j, 0.0F);
        } else if (var1 == 3) {
            this.a(this.aW(), (float)this.bi(), (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F);
            this.f(0.0F);
            this.a(ri.j);
        } else {
            super.a(var1);
        }
    }

    @Override
    protected void J() {
        this.a(ri.i, 4.0F);
    }

    protected void be() {
        int var1 = this.l();
        if (this.at) {
            this.au++;
            if (this.au >= var1) {
                this.au = 0;
                this.at = false;
            }
        } else {
            this.au = 0;
        }

        this.aD = (float)this.au / var1;
    }

    public te a(td var1) {
        return this.bf().a(var1);
    }

    public th bf() {
        if (this.d == null) {
            this.d = new tm();
        }

        return this.d;
    }

    public sv bg() {
        return sv.a;
    }

    public abstract ado bh();

    public abstract ado p(int i);

    @Override
    public abstract void c(int i, ado var2);

    @Override
    public void c(boolean var1) {
        super.c(var1);
        te var2 = this.a(yk.d);
        if (var2.a(a) != null) {
            var2.b(b);
        }

        if (var1) {
            var2.a(b);
        }
    }

    @Override
    public abstract ado[] al();

    protected float bi() {
        return 1.0F;
    }

    protected float bj() {
        return this.g() ? (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.5F : (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F;
    }

    protected boolean bk() {
        return this.aU() <= 0.0F;
    }

    public void a(double var1, double var3, double var5) {
        this.b(var1, var3, var5, this.y, this.z);
    }

    public void n(ru var1) {
        double var3 = var1.s;
        double var5 = var1.C.b + var1.N;
        double var7 = var1.u;
        byte var9 = 1;

        for (int var10 = -var9; var10 <= var9; var10++) {
            for (int var11 = -var9; var11 < var9; var11++) {
                if (var10 != 0 || var11 != 0) {
                    int var12 = (int)(this.s + var10);
                    int var13 = (int)(this.u + var11);
                    bbd var2 = this.C.c(var10, 1.0, var11);
                    if (this.o.a(var2).isEmpty()) {
                        if (ahn.a(this.o, new cw(var12, (int)this.t, var13))) {
                            this.a(this.s + var10, this.t + 1.0, this.u + var11);
                            return;
                        }

                        if (ahn.a(this.o, new cw(var12, (int)this.t - 1, var13)) || this.o.c(new cw(var12, (int)this.t - 1, var13)).o() == ayc.h) {
                            var3 = this.s + var10;
                            var5 = this.t + 1.0;
                            var7 = this.u + var11;
                        }
                    }
                }
            }
        }

        this.a(var3, var5, var7);
    }

    protected void bm() {
        this.w = 0.42F;
        if (this.a(rp.j)) {
            this.w = this.w + (this.b(rp.j).c() + 1) * 0.1F;
        }

        if (this.ap()) {
            float var1 = this.y * (float) (Math.PI / 180.0);
            this.v = this.v - py.a(var1) * 0.2F;
            this.x = this.x + py.b(var1) * 0.2F;
        }

        this.al = true;
    }

    @Environment(EnvType.CLIENT)
    public boolean bl() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public qu b(ado var1, int var2) {
        return var1.b().b() ? var1.b().a(var1.k(), var2) : var1.c();
    }

    public void f(float var1, float var2) {
        if (!this.P() || this instanceof zh && ((zh)this).bE.b) {
            if (!this.S() || this instanceof zh && ((zh)this).bE.b) {
                float var9 = 0.91F;
                if (this.D) {
                    var9 = this.o.c(new cw(py.c(this.s), py.c(this.C.b) - 1, py.c(this.u))).K * 0.91F;
                }

                float var4 = 0.16277136F / (var9 * var9 * var9);
                float var5;
                if (this.D) {
                    var5 = this.bo() * var4;
                } else {
                    var5 = this.aQ;
                }

                this.a(var1, var2, var5);
                var9 = 0.91F;
                if (this.D) {
                    var9 = this.o.c(new cw(py.c(this.s), py.c(this.C.b) - 1, py.c(this.u))).K * 0.91F;
                }

                if (this.h_()) {
                    float var6 = 0.15F;
                    if (this.v < -var6) {
                        this.v = -var6;
                    }

                    if (this.v > var6) {
                        this.v = var6;
                    }

                    if (this.x < -var6) {
                        this.x = -var6;
                    }

                    if (this.x > var6) {
                        this.x = var6;
                    }

                    this.R = 0.0F;
                    if (this.w < -0.15) {
                        this.w = -0.15;
                    }

                    boolean var7 = this.ao() && this instanceof zh;
                    if (var7 && this.w < 0.0) {
                        this.w = 0.0;
                    }
                }

                this.d(this.v, this.w, this.x);
                if (this.E && this.h_()) {
                    this.w = 0.2;
                }

                if (this.o.C && (!this.o.e(new cw((int)this.s, 0, (int)this.u)) || !this.o.f(new cw((int)this.s, 0, (int)this.u)).o())) {
                    if (this.t > 0.0) {
                        this.w = -0.1;
                    } else {
                        this.w = 0.0;
                    }
                } else {
                    this.w -= 0.08;
                }

                this.w *= 0.98F;
                this.v *= var9;
                this.x *= var9;
            } else {
                double var8 = this.t;
                this.a(var1, var2, 0.02F);
                this.d(this.v, this.w, this.x);
                this.v *= 0.5;
                this.w *= 0.5;
                this.x *= 0.5;
                this.w -= 0.02;
                if (this.E && this.c(this.v, this.w + 0.6F - this.t + var8, this.x)) {
                    this.w = 0.3F;
                }
            }
        } else {
            double var3 = this.t;
            this.a(var1, var2, this.bn() ? 0.04F : 0.02F);
            this.d(this.v, this.w, this.x);
            this.v *= 0.8F;
            this.w *= 0.8F;
            this.x *= 0.8F;
            this.w -= 0.02;
            if (this.E && this.c(this.v, this.w + 0.6F - this.t + var3, this.x)) {
                this.w = 0.3F;
            }
        }

        this.aE = this.aF;
        double var11 = this.s - this.p;
        double var12 = this.u - this.r;
        float var13 = py.a(var11 * var11 + var12 * var12) * 4.0F;
        if (var13 > 1.0F) {
            var13 = 1.0F;
        }

        this.aF = this.aF + (var13 - this.aF) * 0.4F;
        this.aG = this.aG + this.aF;
    }

    protected boolean bn() {
        return false;
    }

    public float bo() {
        return this.bn() ? this.bp : 0.1F;
    }

    public void h(float var1) {
        this.bp = var1;
    }

    public boolean o(ru var1) {
        this.m(var1);
        return false;
    }

    public boolean bp() {
        return false;
    }

    @Override
    public void m_() {
        super.m_();
        if (!this.o.C) {
            int var1 = this.bc();
            if (var1 > 0) {
                if (this.av <= 0) {
                    this.av = 20 * (30 - var1);
                }

                this.av--;
                if (this.av <= 0) {
                    this.o(var1 - 1);
                }
            }

            for (int var2 = 0; var2 < 5; var2++) {
                ado var3 = this.g[var2];
                ado var4 = this.p(var2);
                if (!ado.b(var4, var3)) {
                    ((nm)this.o).s().a(this, new io(this.A(), var2, var4));
                    if (var3 != null) {
                        this.d.a(var3.D());
                    }

                    if (var4 != null) {
                        this.d.b(var4.D());
                    }

                    this.g[var2] = var4 == null ? null : var4.m();
                }
            }

            if (this.aa % 20 == 0) {
                this.aZ().g();
            }
        }

        this.e();
        double var9 = this.s - this.p;
        double var10 = this.u - this.r;
        float var5 = (float)(var9 * var9 + var10 * var10);
        float var6 = this.aM;
        float var7 = 0.0F;
        this.aV = this.aW;
        float var8 = 0.0F;
        if (var5 > 0.0025000002F) {
            var8 = 1.0F;
            var7 = (float)Math.sqrt(var5) * 3.0F;
            var6 = (float)Math.atan2(var10, var9) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (this.aD > 0.0F) {
            var6 = this.y;
        }

        if (!this.D) {
            var8 = 0.0F;
        }

        this.aW = this.aW + (var8 - this.aW) * 0.3F;
        this.o.A.a("headTurn");
        var7 = this.g(var6, var7);
        this.o.A.b();
        this.o.A.a("rangeChecks");

        while (this.y - this.A < -180.0F) {
            this.A -= 360.0F;
        }

        while (this.y - this.A >= 180.0F) {
            this.A += 360.0F;
        }

        while (this.aM - this.aN < -180.0F) {
            this.aN -= 360.0F;
        }

        while (this.aM - this.aN >= 180.0F) {
            this.aN += 360.0F;
        }

        while (this.z - this.B < -180.0F) {
            this.B -= 360.0F;
        }

        while (this.z - this.B >= 180.0F) {
            this.B += 360.0F;
        }

        while (this.aO - this.aP < -180.0F) {
            this.aP -= 360.0F;
        }

        while (this.aO - this.aP >= 180.0F) {
            this.aP += 360.0F;
        }

        this.o.A.b();
        this.aX += var7;
    }

    protected float g(float var1, float var2) {
        float var3 = py.g(var1 - this.aM);
        this.aM += var3 * 0.3F;
        float var4 = py.g(this.y - this.aM);
        boolean var5 = var4 < -90.0F || var4 >= 90.0F;
        if (var4 < -75.0F) {
            var4 = -75.0F;
        }

        if (var4 >= 75.0F) {
            var4 = 75.0F;
        }

        this.aM = this.y - var4;
        if (var4 * var4 > 2500.0F) {
            this.aM += var4 * 0.2F;
        }

        if (var5) {
            var2 *= -1.0F;
        }

        return var2;
    }

    public void e() {
        if (this.bq > 0) {
            this.bq--;
        }

        if (this.bg > 0) {
            double var1 = this.s + (this.bh - this.s) / this.bg;
            double var3 = this.t + (this.bi - this.t) / this.bg;
            double var5 = this.u + (this.bj - this.u) / this.bg;
            double var7 = py.g(this.bk - this.y);
            this.y = (float)(this.y + var7 / this.bg);
            this.z = (float)(this.z + (this.bl - this.z) / this.bg);
            this.bg--;
            this.b(var1, var3, var5);
            this.b(this.y, this.z);
        } else if (!this.bu()) {
            this.v *= 0.98;
            this.w *= 0.98;
            this.x *= 0.98;
        }

        if (Math.abs(this.v) < 0.005) {
            this.v = 0.0;
        }

        if (Math.abs(this.w) < 0.005) {
            this.w = 0.0;
        }

        if (Math.abs(this.x) < 0.005) {
            this.x = 0.0;
        }

        this.o.A.a("ai");
        if (this.bk()) {
            this.bc = false;
            this.bd = 0.0F;
            this.be = 0.0F;
            this.bf = 0.0F;
        } else if (this.bu()) {
            if (this.bn()) {
                this.o.A.a("newAi");
                this.bq();
                this.o.A.b();
            } else {
                this.o.A.a("oldAi");
                this.bt();
                this.o.A.b();
                this.aO = this.y;
            }
        }

        this.o.A.b();
        this.o.A.a("jump");
        if (this.bc) {
            if (this.P() || this.S()) {
                this.w += 0.04F;
            } else if (this.D && this.bq == 0) {
                this.bm();
                this.bq = 10;
            }
        } else {
            this.bq = 0;
        }

        this.o.A.b();
        this.o.A.a("travel");
        this.bd *= 0.98F;
        this.be *= 0.98F;
        this.bf *= 0.9F;
        this.f(this.bd, this.be);
        this.o.A.b();
        this.o.A.a("push");
        if (!this.o.C) {
            this.br();
        }

        this.o.A.b();
    }

    protected void bq() {
    }

    protected void br() {
        List var1 = this.o.b(this, this.C.b(0.2F, 0.0, 0.2F));
        if (var1 != null && !var1.isEmpty()) {
            for (int var2 = 0; var2 < var1.size(); var2++) {
                ru var3 = (ru)var1.get(var2);
                if (var3.V()) {
                    this.p(var3);
                }
            }
        }
    }

    protected void p(ru var1) {
        var1.g(this);
    }

    @Override
    public void ac() {
        super.ac();
        this.aV = this.aW;
        this.aW = 0.0F;
        this.R = 0.0F;
    }

    protected void bs() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.L = 0.0F;
        this.bh = var1;
        this.bi = var3;
        this.bj = var5;
        this.bk = var7;
        this.bl = var8;
        this.bg = var9;
    }

    protected void bt() {
        this.aU++;
    }

    public void f(boolean var1) {
        this.bc = var1;
    }

    public void a(ru var1, int var2) {
        if (!var1.K && !this.o.C) {
            ng var3 = ((nm)this.o).s();
            if (var1 instanceof xj) {
                var3.a(var1, new ix(var1.A(), this.A()));
            }

            if (var1 instanceof zm) {
                var3.a(var1, new ix(var1.A(), this.A()));
            }

            if (var1 instanceof sm) {
                var3.a(var1, new ix(var1.A(), this.A()));
            }
        }
    }

    public boolean q(ru var1) {
        return this.o.a(new bbg(this.s, this.t + this.h(), this.u), new bbg(var1.s, var1.t + var1.h(), var1.u)) == null;
    }

    @Override
    public bbg ah() {
        return this.i(1.0F);
    }

    public bbg i(float var1) {
        if (var1 == 1.0F) {
            float var8 = py.b(-this.y * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var9 = py.a(-this.y * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var10 = -py.b(-this.z * (float) (Math.PI / 180.0));
            float var11 = py.a(-this.z * (float) (Math.PI / 180.0));
            return new bbg(var9 * var10, var11, var8 * var10);
        } else {
            float var2 = this.B + (this.z - this.B) * var1;
            float var3 = this.A + (this.y - this.A) * var1;
            float var4 = py.b(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var5 = py.a(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var6 = -py.b(-var2 * (float) (Math.PI / 180.0));
            float var7 = py.a(-var2 * (float) (Math.PI / 180.0));
            return new bbg(var5 * var6, var7, var4 * var6);
        }
    }

    @Environment(EnvType.CLIENT)
    public float j(float var1) {
        float var2 = this.aD - this.aC;
        if (var2 < 0.0F) {
            var2++;
        }

        return this.aC + var2 * var1;
    }

    @Environment(EnvType.CLIENT)
    public bbg k(float var1) {
        if (var1 == 1.0F) {
            return new bbg(this.s, this.t, this.u);
        }

        double var2 = this.p + (this.s - this.p) * var1;
        double var4 = this.q + (this.t - this.q) * var1;
        double var6 = this.r + (this.u - this.r) * var1;
        return new bbg(var2, var4, var6);
    }

    @Environment(EnvType.CLIENT)
    public bbe a(double var1, float var3) {
        bbg var4 = this.k(var3);
        bbg var5 = this.i(var3);
        bbg var6 = var4.b(var5.a * var1, var5.b * var1, var5.c * var1);
        return this.o.a(var4, var6, false, false, true);
    }

    public boolean bu() {
        return !this.o.C;
    }

    @Override
    public boolean U() {
        return !this.K;
    }

    @Override
    public boolean V() {
        return !this.K;
    }

    @Override
    public float h() {
        return this.N * 0.85F;
    }

    @Override
    protected void T() {
        this.H = this.Z.nextDouble() >= this.a(yk.c).e();
    }

    @Override
    public float av() {
        return this.aO;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void d(float var1) {
        this.aO = var1;
    }

    public float bv() {
        return this.br;
    }

    public void l(float var1) {
        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        this.br = var1;
    }

    public bbo bw() {
        return null;
    }

    public boolean c(sr var1) {
        return this.a(var1.bw());
    }

    public boolean a(bbo var1) {
        return this.bw() != null ? this.bw().a(var1) : false;
    }

    public void i() {
    }

    public void j() {
    }
}

