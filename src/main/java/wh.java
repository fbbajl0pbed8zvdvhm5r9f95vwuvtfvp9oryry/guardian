import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class wh extends we implements qr {
    private static final sf bw = new wi();
    private static final td bx = new tk("horse.jumpStrength", 0.7, 0.0, 2.0).a("Jump Strength").a(true);
    private static final String[] by = new String[]{
        null,
        "textures/entity/horse/armor/horse_armor_iron.png",
        "textures/entity/horse/armor/horse_armor_gold.png",
        "textures/entity/horse/armor/horse_armor_diamond.png"
    };
    private static final String[] bz = new String[]{"", "meo", "goo", "dio"};
    private static final int[] bA = new int[]{0, 5, 7, 11};
    private static final String[] bB = new String[]{
        "textures/entity/horse/horse_white.png",
        "textures/entity/horse/horse_creamy.png",
        "textures/entity/horse/horse_chestnut.png",
        "textures/entity/horse/horse_brown.png",
        "textures/entity/horse/horse_black.png",
        "textures/entity/horse/horse_gray.png",
        "textures/entity/horse/horse_darkbrown.png"
    };
    private static final String[] bC = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
    private static final String[] bD = new String[]{
        null,
        "textures/entity/horse/horse_markings_white.png",
        "textures/entity/horse/horse_markings_whitefield.png",
        "textures/entity/horse/horse_markings_whitedots.png",
        "textures/entity/horse/horse_markings_blackdots.png"
    };
    private static final String[] bE = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
    private int bF;
    private int bG;
    private int bH;
    public int br;
    public int bs;
    protected boolean bt;
    private aad bI;
    private boolean bJ;
    protected int bu;
    protected float bv;
    private boolean bK;
    private float bL;
    private float bM;
    private float bN;
    private float bO;
    private float bP;
    private float bQ;
    private int bR;
    private String bS;
    private String[] bT = new String[3];

    public wh(ahn var1) {
        super(var1);
        this.a((float)1.4F, 1.6F);
        this.ae = false;
        this.l(false);
        this.o().a(true);
        this.e.a(0, new ub(this));
        this.e.a(1, new ux(this, 1.2));
        this.e.a(1, new ve(this, 1.2));
        this.e.a(2, new tw(this, 1.0));
        this.e.a(4, new ud(this, 1.0));
        this.e.a(6, new va(this, 0.7));
        this.e.a(7, new uk(this, zh.class, 6.0F));
        this.e.a(8, new uz(this));
        this.cO();
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Integer.valueOf(0));
        this.af.a(19, Byte.valueOf((byte)0));
        this.af.a(20, Integer.valueOf(0));
        this.af.a(21, String.valueOf(""));
        this.af.a(22, Integer.valueOf(0));
    }

    public void r(int var1) {
        this.af.b(19, (byte)var1);
        this.cQ();
    }

    public int ca() {
        return this.af.a(19);
    }

    public void s(int var1) {
        this.af.b(20, var1);
        this.cQ();
    }

    public int cb() {
        return this.af.c(20);
    }

    @Override
    public String b_() {
        if (this.bI()) {
            return this.bH();
        }

        int var1 = this.ca();
        switch (var1) {
            case 0:
            default:
                return dw.a("entity.horse.name");
            case 1:
                return dw.a("entity.donkey.name");
            case 2:
                return dw.a("entity.mule.name");
            case 3:
                return dw.a("entity.zombiehorse.name");
            case 4:
                return dw.a("entity.skeletonhorse.name");
        }
    }

    private boolean w(int var1) {
        return (this.af.c(16) & var1) != 0;
    }

    private void c(int var1, boolean var2) {
        int var3 = this.af.c(16);
        if (var2) {
            this.af.b(16, var3 | var1);
        } else {
            this.af.b(16, var3 & ~var1);
        }
    }

    public boolean cc() {
        return !this.g();
    }

    public boolean cd() {
        return this.w(2);
    }

    public boolean ch() {
        return this.cc();
    }

    public String ci() {
        return this.af.e(21);
    }

    public void b(String var1) {
        this.af.b(21, var1);
    }

    public float cj() {
        int var1 = this.d();
        return var1 >= 0 ? 1.0F : 0.5F + (-24000 - var1) / -24000.0F * 0.5F;
    }

    @Override
    public void a(boolean var1) {
        if (var1) {
            this.a(this.cj());
        } else {
            this.a(1.0F);
        }
    }

    public boolean ck() {
        return this.bt;
    }

    public void i(boolean var1) {
        this.c(2, var1);
    }

    public void j(boolean var1) {
        this.bt = var1;
    }

    @Override
    public boolean bN() {
        return !this.cF() && super.bN();
    }

    @Override
    protected void n(float var1) {
        if (var1 > 6.0F && this.cn()) {
            this.o(false);
        }
    }

    public boolean cl() {
        return this.w(8);
    }

    public int cm() {
        return this.af.c(22);
    }

    private int f(ado var1) {
        if (var1 == null) {
            return 0;
        } else {
            adm var2 = var1.b();
            if (var2 == adp.bX) {
                return 1;
            } else if (var2 == adp.bY) {
                return 2;
            } else {
                return var2 == adp.bZ ? 3 : 0;
            }
        }
    }

    public boolean cn() {
        return this.w(32);
    }

    public boolean co() {
        return this.w(64);
    }

    public boolean cp() {
        return this.w(16);
    }

    public boolean cq() {
        return this.bJ;
    }

    public void e(ado var1) {
        this.af.b(22, this.f(var1));
        this.cQ();
    }

    public void k(boolean var1) {
        this.c(16, var1);
    }

    public void l(boolean var1) {
        this.c(8, var1);
    }

    public void m(boolean var1) {
        this.bJ = var1;
    }

    public void n(boolean var1) {
        this.c(4, var1);
    }

    public int cr() {
        return this.bu;
    }

    public void t(int var1) {
        this.bu = var1;
    }

    public int u(int var1) {
        int var2 = py.a(this.cr() + var1, 0, this.cx());
        this.t(var2);
        return var2;
    }

    @Override
    public boolean a(ri var1, float var2) {
        ru var3 = var1.j();
        return this.l != null && this.l.equals(var3) ? false : super.a(var1, var2);
    }

    @Override
    public int aY() {
        return bA[this.cm()];
    }

    @Override
    public boolean V() {
        return this.l == null;
    }

    public boolean cs() {
        int var1 = py.c(this.s);
        int var2 = py.c(this.u);
        this.o.a(new cw(var1, 0, var2));
        return true;
    }

    public void ct() {
        if (!this.o.C && this.cl()) {
            this.a(adm.a(ajz.ae), 1);
            this.l(false);
        }
    }

    private void cM() {
        this.cT();
        this.o.a(this, "eating", 1.0F, 1.0F + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F);
    }

    @Override
    public void e(float var1, float var2) {
        if (var1 > 1.0F) {
            this.a("mob.horse.land", (float)0.4F, 1.0F);
        }

        int var3 = py.f((var1 * 0.5F - 3.0F) * var2);
        if (var3 > 0) {
            this.a(ri.h, var3);
            if (this.l != null) {
                this.l.a(ri.h, var3);
            }

            aju var4 = this.o.c(new cw(this.s, this.t - 0.2 - this.A, this.u));
            if (var4.o() != ayc.a) {
                ajy var5 = var4.H;
                this.o.a(this, var5.e(), var5.c() * 0.5F, var5.d() * 0.75F);
            }
        }
    }

    private int cN() {
        int var1 = this.ca();
        return !this.cl() || var1 != 1 && var1 != 2 ? 2 : 17;
    }

    private void cO() {
        aad var1 = this.bI;
        this.bI = new aad("HorseChest", this.cN());
        this.bI.a(this.b_());
        if (var1 != null) {
            var1.b(this);
            int var2 = Math.min(var1.k_(), this.bI.k_());

            for (int var3 = 0; var3 < var2; var3++) {
                ado var4 = var1.a(var3);
                if (var4 != null) {
                    this.bI.a(var3, var4.m());
                }
            }
        }

        this.bI.a(this);
        this.cP();
    }

    private void cP() {
        if (!this.o.C) {
            this.n(this.bI.a(0) != null);
            if (this.cC()) {
                this.e(this.bI.a(1));
            }
        }
    }

    @Override
    public void a(rb var1) {
        int var2 = this.cm();
        boolean var3 = this.cv();
        this.cP();
        if (this.aa > 20) {
            if (var2 == 0 && var2 != this.cm()) {
                this.a("mob.horse.armor", (float)0.5F, 1.0F);
            } else if (var2 != this.cm()) {
                this.a("mob.horse.armor", (float)0.5F, 1.0F);
            }

            if (!var3 && this.cv()) {
                this.a("mob.horse.leather", (float)0.5F, 1.0F);
            }
        }
    }

    @Override
    public boolean bz() {
        this.cs();
        return super.bz();
    }

    protected wh a(ru var1, double var2) {
        double var4 = Double.MAX_VALUE;
        ru var6 = null;

        for (ru var9 : this.o.a(var1, var1.C.a(var2, var2, var2), bw)) {
            double var10 = var9.e(var1.s, var1.t, var1.u);
            if (var10 < var4) {
                var6 = var9;
                var4 = var10;
            }
        }

        return (wh)var6;
    }

    public double cu() {
        return this.a(bx).e();
    }

    @Override
    protected String aW() {
        this.cT();
        int var1 = this.ca();
        if (var1 == 3) {
            return "mob.horse.zombie.death";
        } else if (var1 == 4) {
            return "mob.horse.skeleton.death";
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.death" : "mob.horse.donkey.death";
        }
    }

    @Override
    protected adm w() {
        boolean var1 = this.Z.nextInt(4) == 0;
        int var2 = this.ca();
        if (var2 == 4) {
            return adp.aS;
        } else if (var2 == 3) {
            return var1 ? adm.d(0) : adp.bh;
        } else {
            return adp.aA;
        }
    }

    @Override
    protected String aV() {
        this.cT();
        if (this.Z.nextInt(3) == 0) {
            this.cV();
        }

        int var1 = this.ca();
        if (var1 == 3) {
            return "mob.horse.zombie.hit";
        } else if (var1 == 4) {
            return "mob.horse.skeleton.hit";
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.hit" : "mob.horse.donkey.hit";
        }
    }

    public boolean cv() {
        return this.w(4);
    }

    @Override
    protected String v() {
        this.cT();
        if (this.Z.nextInt(10) == 0 && !this.bk()) {
            this.cV();
        }

        int var1 = this.ca();
        if (var1 == 3) {
            return "mob.horse.zombie.idle";
        } else if (var1 == 4) {
            return "mob.horse.skeleton.idle";
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.idle" : "mob.horse.donkey.idle";
        }
    }

    protected String cw() {
        this.cT();
        this.cV();
        int var1 = this.ca();
        if (var1 == 3 || var1 == 4) {
            return null;
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.angry" : "mob.horse.donkey.angry";
        }
    }

    @Override
    protected void a(cw var1, aju var2) {
        ajy var3 = var2.H;
        if (this.o.c(var1.a()) == ajz.aC) {
            var3 = ajz.aC.H;
        }

        if (!var2.o().d()) {
            int var4 = this.ca();
            if (this.l != null && var4 != 1 && var4 != 2) {
                this.bR++;
                if (this.bR > 5 && this.bR % 3 == 0) {
                    this.a("mob.horse.gallop", (float)(var3.c() * 0.15F), var3.d());
                    if (var4 == 0 && this.Z.nextInt(10) == 0) {
                        this.a("mob.horse.breathe", (float)(var3.c() * 0.6F), var3.d());
                    }
                } else if (this.bR <= 5) {
                    this.a("mob.horse.wood", (float)(var3.c() * 0.15F), var3.d());
                }
            } else if (var3 == aju.f) {
                this.a("mob.horse.wood", (float)(var3.c() * 0.15F), var3.d());
            } else {
                this.a("mob.horse.soft", (float)(var3.c() * 0.15F), var3.d());
            }
        }
    }

    @Override
    protected void aF() {
        super.aF();
        this.bf().b(bx);
        this.a(yk.a).a(53.0);
        this.a(yk.d).a(0.225F);
    }

    @Override
    public int bC() {
        return 6;
    }

    public int cx() {
        return 100;
    }

    @Override
    protected float bi() {
        return 0.8F;
    }

    @Override
    public int s() {
        return 400;
    }

    @Environment(EnvType.CLIENT)
    public boolean cy() {
        return this.ca() == 0 || this.cm() > 0;
    }

    private void cQ() {
        this.bS = null;
    }

    public void g(zh var1) {
        if (!this.o.C && (this.l == null || this.l == var1) && this.cd()) {
            this.bI.a(this.b_());
            var1.a(this, this.bI);
        }
    }

    @Environment(EnvType.CLIENT)
    private void cR() {
        this.bS = "horse/";
        this.bT[0] = null;
        this.bT[1] = null;
        this.bT[2] = null;
        int var1 = this.ca();
        int var2 = this.cb();
        if (var1 == 0) {
            int var3 = var2 & 0xFF;
            int var4 = (var2 & 0xFF00) >> 8;
            this.bT[0] = bB[var3];
            this.bS = this.bS + bC[var3];
            this.bT[1] = bD[var4];
            this.bS = this.bS + bE[var4];
        } else {
            this.bT[0] = "";
            this.bS = this.bS + "_" + var1 + "_";
        }

        int var5 = this.cm();
        this.bT[2] = by[var5];
        this.bS = this.bS + bz[var5];
    }

    @Environment(EnvType.CLIENT)
    public String cz() {
        if (this.bS == null) {
            this.cR();
        }

        return this.bS;
    }

    @Environment(EnvType.CLIENT)
    public String[] cA() {
        if (this.bS == null) {
            this.cR();
        }

        return this.bT;
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.bx) {
            return super.a(var1);
        }

        if (!this.cd() && this.cF()) {
            return false;
        }

        if (this.cd() && this.cc() && var1.ao()) {
            this.g(var1);
            return true;
        }

        if (this.ch() && this.l != null) {
            return super.a(var1);
        }

        if (var2 != null) {
            boolean var3 = false;
            if (this.cC()) {
                byte var4 = -1;
                if (var2.b() == adp.bX) {
                    var4 = 1;
                } else if (var2.b() == adp.bY) {
                    var4 = 2;
                } else if (var2.b() == adp.bZ) {
                    var4 = 3;
                }

                if (var4 >= 0) {
                    if (!this.cd()) {
                        this.cK();
                        return true;
                    }

                    this.g(var1);
                    return true;
                }
            }

            if (!var3 && !this.cF()) {
                float var7 = 0.0F;
                short var5 = 0;
                byte var6 = 0;
                if (var2.b() == adp.O) {
                    var7 = 2.0F;
                    var5 = 60;
                    var6 = 3;
                } else if (var2.b() == adp.aT) {
                    var7 = 1.0F;
                    var5 = 30;
                    var6 = 3;
                } else if (var2.b() == adp.P) {
                    var7 = 7.0F;
                    var5 = 180;
                    var6 = 3;
                } else if (aju.a(var2.b()) == ajz.cf) {
                    var7 = 20.0F;
                    var5 = 180;
                } else if (var2.b() == adp.e) {
                    var7 = 3.0F;
                    var5 = 60;
                    var6 = 3;
                } else if (var2.b() == adp.bK) {
                    var7 = 4.0F;
                    var5 = 60;
                    var6 = 5;
                    if (this.cd() && this.d() == 0) {
                        var3 = true;
                        this.f(var1);
                    }
                } else if (var2.b() == adp.ao) {
                    var7 = 10.0F;
                    var5 = 240;
                    var6 = 10;
                    if (this.cd() && this.d() == 0) {
                        var3 = true;
                        this.f(var1);
                    }
                }

                if (this.aU() < this.bb() && var7 > 0.0F) {
                    this.e(var7);
                    var3 = true;
                }

                if (!this.cc() && var5 > 0) {
                    this.a(var5);
                    var3 = true;
                }

                if (var6 > 0 && (var3 || !this.cd()) && var6 < this.cx()) {
                    var3 = true;
                    this.u(var6);
                }

                if (var3) {
                    this.cM();
                }
            }

            if (!this.cd() && !var3) {
                if (var2 != null && var2.a(var1, this)) {
                    return true;
                }

                this.cK();
                return true;
            }

            if (!var3 && this.cD() && !this.cl() && var2.b() == adm.a(ajz.ae)) {
                this.l(true);
                this.a("mob.chickenplop", (float)1.0F, (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F + 1.0F);
                var3 = true;
                this.cO();
            }

            if (!var3 && this.ch() && !this.cv() && var2.b() == adp.av) {
                this.g(var1);
                return true;
            }

            if (var3) {
                if (!var1.bE.d && --var2.b == 0) {
                    var1.bm.a(var1.bm.c, null);
                }

                return true;
            }
        }

        if (!this.ch() || this.l != null) {
            return super.a(var1);
        }

        if (var2 != null && var2.a(var1, this)) {
            return true;
        }

        this.i(var1);
        return true;
    }

    private void i(zh var1) {
        var1.y = this.y;
        var1.z = this.z;
        this.o(false);
        this.p(false);
        if (!this.o.C) {
            var1.a(this);
        }
    }

    public boolean cC() {
        return this.ca() == 0;
    }

    public boolean cD() {
        int var1 = this.ca();
        return var1 == 2 || var1 == 1;
    }

    @Override
    protected boolean bk() {
        return this.l != null && this.cv() ? true : this.cn() || this.co();
    }

    public boolean cF() {
        int var1 = this.ca();
        return var1 == 3 || var1 == 4;
    }

    public boolean cG() {
        return this.cF() || this.ca() == 2;
    }

    @Override
    public boolean d(ado var1) {
        return false;
    }

    private void cS() {
        this.br = 1;
    }

    @Override
    public void a(ri var1) {
        super.a(var1);
        if (!this.o.C) {
            this.cL();
        }
    }

    @Override
    public void e() {
        if (this.Z.nextInt(200) == 0) {
            this.cS();
        }

        super.e();
        if (!this.o.C) {
            if (this.Z.nextInt(900) == 0 && this.aA == 0) {
                this.e(1.0F);
            }

            if (!this.cn() && this.l == null && this.Z.nextInt(300) == 0 && this.o.c(new cw(py.c(this.s), py.c(this.t) - 1, py.c(this.u))) == ajz.c) {
                this.o(true);
            }

            if (this.cn() && ++this.bF > 50) {
                this.bF = 0;
                this.o(false);
            }

            if (this.cp() && !this.cc() && !this.cn()) {
                wh var1 = this.a(this, 16.0);
                if (var1 != null && this.f(var1) > 4.0) {
                    azo var2 = this.o.a(this, var1, 16.0F, true, false, false, true);
                    this.a(var2);
                }
            }
        }
    }

    @Override
    public void m_() {
        super.m_();
        if (this.o.C && this.af.a()) {
            this.af.e();
            this.cQ();
        }

        if (this.bG > 0 && ++this.bG > 30) {
            this.bG = 0;
            this.c(128, false);
        }

        if (!this.o.C && this.bH > 0 && ++this.bH > 20) {
            this.bH = 0;
            this.p(false);
        }

        if (this.br > 0 && ++this.br > 8) {
            this.br = 0;
        }

        if (this.bs > 0) {
            this.bs++;
            if (this.bs > 300) {
                this.bs = 0;
            }
        }

        this.bM = this.bL;
        if (this.cn()) {
            this.bL = this.bL + ((1.0F - this.bL) * 0.4F + 0.05F);
            if (this.bL > 1.0F) {
                this.bL = 1.0F;
            }
        } else {
            this.bL = this.bL + ((0.0F - this.bL) * 0.4F - 0.05F);
            if (this.bL < 0.0F) {
                this.bL = 0.0F;
            }
        }

        this.bO = this.bN;
        if (this.co()) {
            this.bM = this.bL = 0.0F;
            this.bN = this.bN + ((1.0F - this.bN) * 0.4F + 0.05F);
            if (this.bN > 1.0F) {
                this.bN = 1.0F;
            }
        } else {
            this.bK = false;
            this.bN = this.bN + ((0.8F * this.bN * this.bN * this.bN - this.bN) * 0.6F - 0.05F);
            if (this.bN < 0.0F) {
                this.bN = 0.0F;
            }
        }

        this.bQ = this.bP;
        if (this.w(128)) {
            this.bP = this.bP + ((1.0F - this.bP) * 0.7F + 0.05F);
            if (this.bP > 1.0F) {
                this.bP = 1.0F;
            }
        } else {
            this.bP = this.bP + ((0.0F - this.bP) * 0.7F - 0.05F);
            if (this.bP < 0.0F) {
                this.bP = 0.0F;
            }
        }
    }

    private void cT() {
        if (!this.o.C) {
            this.bG = 1;
            this.c(128, true);
        }
    }

    private boolean cU() {
        return this.l == null && this.m == null && this.cd() && this.cc() && !this.cG() && this.aU() >= this.bb();
    }

    @Override
    public void e(boolean var1) {
        this.c(32, var1);
    }

    public void o(boolean var1) {
        this.e(var1);
    }

    public void p(boolean var1) {
        if (var1) {
            this.o(false);
        }

        this.c(64, var1);
    }

    private void cV() {
        if (!this.o.C) {
            this.bH = 1;
            this.p(true);
        }
    }

    public void cK() {
        this.cV();
        String var1 = this.cw();
        if (var1 != null) {
            this.a(var1, (float)this.bi(), this.bj());
        }
    }

    public void cL() {
        this.a(this, this.bI);
        this.ct();
    }

    private void a(ru var1, aad var2) {
        if (var2 != null && !this.o.C) {
            for (int var3 = 0; var3 < var2.k_(); var3++) {
                ado var4 = var2.a(var3);
                if (var4 != null) {
                    this.a(var4, 0.0F);
                }
            }
        }
    }

    public boolean h(zh var1) {
        this.b(var1.b_());
        this.i(true);
        return true;
    }

    @Override
    public void f(float var1, float var2) {
        if (this.l != null && this.cv()) {
            this.A = this.y = this.l.y;
            this.z = this.l.z * 0.5F;
            this.b(this.y, this.z);
            this.aO = this.aM = this.y;
            var1 = ((sr)this.l).bd * 0.5F;
            var2 = ((sr)this.l).be;
            if (var2 <= 0.0F) {
                var2 *= 0.25F;
                this.bR = 0;
            }

            if (this.D && this.bv == 0.0F && this.co() && !this.bK) {
                var1 = 0.0F;
                var2 = 0.0F;
            }

            if (this.bv > 0.0F && !this.ck() && this.D) {
                this.w = this.cu() * this.bv;
                if (this.a(rp.j)) {
                    this.w = this.w + (this.b(rp.j).c() + 1) * 0.1F;
                }

                this.j(true);
                this.al = true;
                if (var2 > 0.0F) {
                    float var3 = py.a(this.y * (float) Math.PI / 180.0F);
                    float var4 = py.b(this.y * (float) Math.PI / 180.0F);
                    this.v = this.v + -0.4F * var3 * this.bv;
                    this.x = this.x + 0.4F * var4 * this.bv;
                    this.a("mob.horse.jump", (float)0.4F, 1.0F);
                }

                this.bv = 0.0F;
            }

            this.W = 1.0F;
            this.aQ = this.bo() * 0.1F;
            if (!this.o.C) {
                this.h((float)this.a(yk.d).e());
                super.f(var1, var2);
            }

            if (this.D) {
                this.bv = 0.0F;
                this.j(false);
            }

            this.aE = this.aF;
            double var10 = this.s - this.p;
            double var5 = this.u - this.r;
            float var7 = py.a(var10 * var10 + var5 * var5) * 4.0F;
            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            this.aF = this.aF + (var7 - this.aF) * 0.4F;
            this.aG = this.aG + this.aF;
        } else {
            this.W = 0.5F;
            this.aQ = 0.02F;
            super.f(var1, var2);
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("EatingHaystack", this.cn());
        var1.a("ChestedHorse", this.cl());
        var1.a("HasReproduced", this.cq());
        var1.a("Bred", this.cp());
        var1.a("Type", this.ca());
        var1.a("Variant", this.cb());
        var1.a("Temper", this.cr());
        var1.a("Tame", this.cd());
        var1.a("OwnerName", this.ci());
        if (this.cl()) {
            ei var2 = new ei();

            for (int var3 = 2; var3 < this.bI.k_(); var3++) {
                ado var4 = this.bI.a(var3);
                if (var4 != null) {
                    ea var5 = new ea();
                    var5.a("Slot", (byte)var3);
                    var4.b(var5);
                    var2.a(var5);
                }
            }

            var1.a("Items", var2);
        }

        if (this.bI.a(1) != null) {
            var1.a("ArmorItem", this.bI.a(1).b(new ea()));
        }

        if (this.bI.a(0) != null) {
            var1.a("SaddleItem", this.bI.a(0).b(new ea()));
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.o(var1.n("EatingHaystack"));
        this.k(var1.n("Bred"));
        this.l(var1.n("ChestedHorse"));
        this.m(var1.n("HasReproduced"));
        this.r(var1.f("Type"));
        this.s(var1.f("Variant"));
        this.t(var1.f("Temper"));
        this.i(var1.n("Tame"));
        if (var1.b("OwnerName", 8)) {
            this.b(var1.j("OwnerName"));
        }

        te var2 = this.bf().a("Speed");
        if (var2 != null) {
            this.a(yk.d).a(var2.b() * 0.25);
        }

        if (this.cl()) {
            ei var3 = var1.c("Items", 10);
            this.cO();

            for (int var4 = 0; var4 < var3.c(); var4++) {
                ea var5 = var3.b(var4);
                int var6 = var5.d("Slot") & 255;
                if (var6 >= 2 && var6 < this.bI.k_()) {
                    this.bI.a(var6, ado.a(var5));
                }
            }
        }

        if (var1.b("ArmorItem", 10)) {
            ado var7 = ado.a(var1.m("ArmorItem"));
            if (var7 != null && a(var7.b())) {
                this.bI.a(1, var7);
            }
        }

        if (var1.b("SaddleItem", 10)) {
            ado var8 = ado.a(var1.m("SaddleItem"));
            if (var8 != null && var8.b() == adp.av) {
                this.bI.a(0, var8);
            }
        } else if (var1.n("Saddle")) {
            this.bI.a(0, new ado(adp.av));
        }

        this.cP();
    }

    @Override
    public boolean a(we var1) {
        if (var1 == this) {
            return false;
        } else if (var1.getClass() != this.getClass()) {
            return false;
        } else {
            wh var2 = (wh)var1;
            if (this.cU() && var2.cU()) {
                int var3 = this.ca();
                int var4 = var2.ca();
                return var3 == var4 || var3 == 0 && var4 == 1 || var3 == 1 && var4 == 0;
            } else {
                return false;
            }
        }
    }

    @Override
    public rr a(rr var1) {
        wh var2 = (wh)var1;
        wh var3 = new wh(this.o);
        int var4 = this.ca();
        int var5 = var2.ca();
        int var6 = 0;
        if (var4 == var5) {
            var6 = var4;
        } else if (var4 == 0 && var5 == 1 || var4 == 1 && var5 == 0) {
            var6 = 2;
        }

        if (var6 == 0) {
            int var8 = this.Z.nextInt(9);
            int var7;
            if (var8 < 4) {
                var7 = this.cb() & 0xFF;
            } else if (var8 < 8) {
                var7 = var2.cb() & 0xFF;
            } else {
                var7 = this.Z.nextInt(7);
            }

            int var9 = this.Z.nextInt(5);
            if (var9 < 2) {
                var7 |= this.cb() & 0xFF00;
            } else if (var9 < 4) {
                var7 |= var2.cb() & 0xFF00;
            } else {
                var7 |= this.Z.nextInt(5) << 8 & 0xFF00;
            }

            var3.s(var7);
        }

        var3.r(var6);
        double var14 = this.a(yk.a).b() + var1.a(yk.a).b() + this.cW();
        var3.a(yk.a).a(var14 / 3.0);
        double var15 = this.a(bx).b() + var1.a(bx).b() + this.cX();
        var3.a(bx).a(var15 / 3.0);
        double var11 = this.a(yk.d).b() + var1.a(yk.d).b() + this.cY();
        var3.a(yk.d).a(var11 / 3.0);
        return var3;
    }

    @Override
    public su a(su var1) {
        var1 = super.a(var1);
        int var2 = 0;
        int var3 = 0;
        if (var1 instanceof wj) {
            var2 = ((wj)var1).a;
            var3 = ((wj)var1).b & 0xFF | this.Z.nextInt(5) << 8;
        } else {
            if (this.Z.nextInt(10) == 0) {
                var2 = 1;
            } else {
                int var4 = this.Z.nextInt(7);
                int var5 = this.Z.nextInt(5);
                var2 = 0;
                var3 = var4 | var5 << 8;
            }

            var1 = new wj(var2, var3);
        }

        this.r(var2);
        this.s(var3);
        if (this.Z.nextInt(5) == 0) {
            this.b(-24000);
        }

        if (var2 != 4 && var2 != 3) {
            this.a(yk.a).a(this.cW());
            if (var2 == 0) {
                this.a(yk.d).a(this.cY());
            } else {
                this.a(yk.d).a(0.175F);
            }
        } else {
            this.a(yk.a).a(15.0);
            this.a(yk.d).a(0.2F);
        }

        if (var2 != 2 && var2 != 1) {
            this.a(bx).a(this.cX());
        } else {
            this.a(bx).a(0.5);
        }

        this.f(this.bb());
        return var1;
    }

    @Environment(EnvType.CLIENT)
    public float o(float var1) {
        return this.bM + (this.bL - this.bM) * var1;
    }

    @Environment(EnvType.CLIENT)
    public float p(float var1) {
        return this.bO + (this.bN - this.bO) * var1;
    }

    @Environment(EnvType.CLIENT)
    public float q(float var1) {
        return this.bQ + (this.bP - this.bQ) * var1;
    }

    @Override
    protected boolean bn() {
        return true;
    }

    public void v(int var1) {
        if (this.cv()) {
            if (var1 < 0) {
                var1 = 0;
            } else {
                this.bK = true;
                this.cV();
            }

            if (var1 >= 90) {
                this.bv = 1.0F;
            } else {
                this.bv = 0.4F + 0.4F * var1 / 90.0F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected void q(boolean var1) {
        String var2 = var1 ? "heart" : "smoke";

        for (int var3 = 0; var3 < 7; var3++) {
            double var4 = this.Z.nextGaussian() * 0.02;
            double var6 = this.Z.nextGaussian() * 0.02;
            double var8 = this.Z.nextGaussian() * 0.02;
            this.o
                .a(
                    var2,
                    this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                    this.t + 0.5 + this.Z.nextFloat() * this.N,
                    this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                    var4,
                    var6,
                    var8
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 7) {
            this.q(true);
        } else if (var1 == 6) {
            this.q(false);
        } else {
            super.a(var1);
        }
    }

    @Override
    public void ad() {
        super.ad();
        if (this.bO > 0.0F) {
            float var1 = py.a(this.aM * (float) Math.PI / 180.0F);
            float var2 = py.b(this.aM * (float) Math.PI / 180.0F);
            float var3 = 0.7F * this.bO;
            float var4 = 0.15F * this.bO;
            this.l.b(this.s + var3 * var1, this.t + this.af() + this.l.ae() + var4, this.u - var3 * var2);
            if (this.l instanceof sr) {
                ((sr)this.l).aM = this.aM;
            }
        }
    }

    private float cW() {
        return 15.0F + this.Z.nextInt(8) + this.Z.nextInt(9);
    }

    private double cX() {
        return 0.4F + this.Z.nextDouble() * 0.2 + this.Z.nextDouble() * 0.2 + this.Z.nextDouble() * 0.2;
    }

    private double cY() {
        return (0.45F + this.Z.nextDouble() * 0.3 + this.Z.nextDouble() * 0.3 + this.Z.nextDouble() * 0.3) * 0.25;
    }

    public static boolean a(adm var0) {
        return var0 == adp.bX || var0 == adp.bY || var0 == adp.bZ;
    }

    @Override
    public boolean h_() {
        return false;
    }
}

