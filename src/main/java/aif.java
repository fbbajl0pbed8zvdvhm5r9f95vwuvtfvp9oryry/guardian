import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.awt.Color;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class aif {
    private static final Logger aD = LogManager.getLogger();
    protected static final aig a = new aig(0.1F, 0.2F);
    protected static final aig b = new aig(-0.5F, 0.0F);
    protected static final aig c = new aig(-1.0F, 0.1F);
    protected static final aig d = new aig(-1.8F, 0.1F);
    protected static final aig e = new aig(0.125F, 0.05F);
    protected static final aig f = new aig(0.2F, 0.2F);
    protected static final aig g = new aig(0.45F, 0.3F);
    protected static final aig h = new aig(1.5F, 0.025F);
    protected static final aig i = new aig(1.0F, 0.5F);
    protected static final aig j = new aig(0.0F, 0.025F);
    protected static final aig k = new aig(0.1F, 0.8F);
    protected static final aig l = new aig(0.2F, 0.3F);
    protected static final aig m = new aig(-0.2F, 0.1F);
    private static final aif[] aE = new aif[256];
    public static final Set n = Sets.newHashSet();
    public static final aif o = new aiz(0).b(112).a("Ocean").a(c);
    public static final aif p = new aja(1).b(9286496).a("Plains");
    public static final aif q = new ain(2).b(16421912).a("Desert").b().a(2.0F, 0.0F).a(e);
    public static final aif r = new aio(3, false).b(6316128).a("Extreme Hills").a(i).a(0.2F, 0.3F);
    public static final aif s = new aiq(4, 0).b(353825).a("Forest");
    public static final aif t = new ajh(5, 0).b(747097).a("Taiga").a(5159473).a(0.25F, 0.8F).a(f);
    public static final aif u = new ajg(6).b(522674).a("Swampland").a(9154376).a(m).a(0.8F, 0.9F);
    public static final aif v = new ajc(7).b(255).a("River").a(b);
    public static final aif w = new ait(8).b(16711680).a("Hell").b().a(2.0F, 0.0F);
    public static final aif x = new aji(9).b(8421631).a("Sky").b();
    public static final aif y = new aiz(10).b(9474208).a("FrozenOcean").c().a(c).a(0.0F, 0.5F);
    public static final aif z = new ajc(11).b(10526975).a("FrozenRiver").c().a(b).a(0.0F, 0.5F);
    public static final aif A = new aiu(12, false).b(16777215).a("Ice Plains").c().a(0.0F, 0.5F).a(e);
    public static final aif B = new aiu(13, false).b(10526880).a("Ice Mountains").c().a(g).a(0.0F, 0.5F);
    public static final aif C = new aix(14).b(16711935).a("MushroomIsland").a(0.9F, 1.0F).a(l);
    public static final aif D = new aix(15).b(10486015).a("MushroomIslandShore").a(0.9F, 1.0F).a(j);
    public static final aif E = new aie(16).b(16440917).a("Beach").a(0.8F, 0.4F).a(j);
    public static final aif F = new ain(17).b(13786898).a("DesertHills").b().a(2.0F, 0.0F).a(g);
    public static final aif G = new aiq(18, 0).b(2250012).a("ForestHills").a(g);
    public static final aif H = new ajh(19, 0).b(1456435).a("TaigaHills").a(5159473).a(0.25F, 0.8F).a(g);
    public static final aif I = new aio(20, true).b(7501978).a("Extreme Hills Edge").a(i.a()).a(0.2F, 0.3F);
    public static final aif J = new aiv(21, false).b(5470985).a("Jungle").a(5470985).a(0.95F, 0.9F);
    public static final aif K = new aiv(22, false).b(2900485).a("JungleHills").a(5470985).a(0.95F, 0.9F).a(g);
    public static final aif L = new aiv(23, true).b(6458135).a("JungleEdge").a(5470985).a(0.95F, 0.8F);
    public static final aif M = new aiz(24).b(48).a("Deep Ocean").a(d);
    public static final aif N = new ajf(25).b(10658436).a("Stone Beach").a(0.2F, 0.3F).a(k);
    public static final aif O = new aie(26).b(16445632).a("Cold Beach").a(0.05F, 0.3F).a(j).c();
    public static final aif P = new aiq(27, 2).a("Birch Forest").b(3175492);
    public static final aif Q = new aiq(28, 2).a("Birch Forest Hills").b(2055986).a(g);
    public static final aif R = new aiq(29, 3).b(4215066).a("Roofed Forest");
    public static final aif S = new ajh(30, 0).b(3233098).a("Cold Taiga").a(5159473).c().a(-0.5F, 0.4F).a(f).c(16777215);
    public static final aif T = new ajh(31, 0).b(2375478).a("Cold Taiga Hills").a(5159473).c().a(-0.5F, 0.4F).a(g).c(16777215);
    public static final aif U = new ajh(32, 1).b(5858897).a("Mega Taiga").a(5159473).a(0.3F, 0.8F).a(f);
    public static final aif V = new ajh(33, 1).b(4542270).a("Mega Taiga Hills").a(5159473).a(0.3F, 0.8F).a(g);
    public static final aif W = new aio(34, true).b(5271632).a("Extreme Hills+").a(i).a(0.2F, 0.3F);
    public static final aif X = new ajd(35).b(12431967).a("Savanna").a(1.2F, 0.0F).b().a(e);
    public static final aif Y = new ajd(36).b(10984804).a("Savanna Plateau").a(1.0F, 0.0F).b().a(h);
    public static final aif Z = new aiw(37, false, false).b(14238997).a("Mesa");
    public static final aif aa = new aiw(38, false, true).b(11573093).a("Mesa Plateau F").a(h);
    public static final aif ab = new aiw(39, false, false).b(13274213).a("Mesa Plateau").a(h);
    public static final aif ac = o;
    protected static final axu ad;
    protected static final axu ae;
    protected static final asq af;
    public String ag;
    public int ah;
    public int ai;
    public aju aj = ajz.c;
    public int ak = 0;
    public aju al = ajz.d;
    public int am = 5169201;
    public float an = a.a;
    public float ao = a.b;
    public float ap = 0.5F;
    public float aq = 0.5F;
    public int ar = 16777215;
    public ail as;
    protected List at = Lists.newArrayList();
    protected List au = Lists.newArrayList();
    protected List av = Lists.newArrayList();
    protected List aw = Lists.newArrayList();
    protected boolean ax;
    protected boolean ay = true;
    public final int az;
    protected att aA = new att(false);
    protected asg aB = new asg(false);
    protected atr aC = new atr();

    protected aif(int var1) {
        this.az = var1;
        aE[var1] = this;
        this.as = this.a();
        this.au.add(new aii(wo.class, 12, 4, 4));
        this.au.add(new aii(wn.class, 10, 4, 4));
        this.au.add(new aii(wf.class, 10, 4, 4));
        this.au.add(new aii(wg.class, 8, 4, 4));
        this.at.add(new aii(yo.class, 100, 4, 4));
        this.at.add(new aii(yr.class, 100, 4, 4));
        this.at.add(new aii(ym.class, 100, 4, 4));
        this.at.add(new aii(ya.class, 100, 4, 4));
        this.at.add(new aii(yn.class, 100, 4, 4));
        this.at.add(new aii(yb.class, 10, 1, 4));
        this.at.add(new aii(yq.class, 5, 1, 1));
        this.av.add(new aii(wr.class, 10, 4, 4));
        this.aw.add(new aii(wd.class, 10, 8, 8));
    }

    protected ail a() {
        return new ail();
    }

    protected aif a(float var1, float var2) {
        if (var1 > 0.1F && var1 < 0.2F) {
            throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
        }

        this.ap = var1;
        this.aq = var2;
        return this;
    }

    protected final aif a(aig var1) {
        this.an = var1.a;
        this.ao = var1.b;
        return this;
    }

    protected aif b() {
        this.ay = false;
        return this;
    }

    public asf a(Random var1) {
        return var1.nextInt(10) == 0 ? this.aB : this.aA;
    }

    public asr b(Random var1) {
        return new ats(ajz.H, 1);
    }

    public String a(Random var1, cw var2) {
        return var1.nextInt(3) > 0 ? alt.b[0] : alt.a[0];
    }

    protected aif c() {
        this.ax = true;
        return this;
    }

    protected aif a(String var1) {
        this.ag = var1;
        return this;
    }

    protected aif a(int var1) {
        this.am = var1;
        return this;
    }

    protected aif b(int var1) {
        this.a(var1, false);
        return this;
    }

    protected aif c(int var1) {
        this.ai = var1;
        return this;
    }

    protected aif a(int var1, boolean var2) {
        this.ah = var1;
        if (var2) {
            this.ai = (var1 & 16711422) >> 1;
        } else {
            this.ai = var1;
        }

        return this;
    }

    @Environment(EnvType.CLIENT)
    public int a(float var1) {
        var1 /= 3.0F;
        if (var1 < -1.0F) {
            var1 = -1.0F;
        }

        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        return Color.getHSBColor(0.62222224F - var1 * 0.05F, 0.5F + var1 * 0.1F, 1.0F).getRGB();
    }

    public List a(st var1) {
        if (var1 == st.a) {
            return this.at;
        } else if (var1 == st.b) {
            return this.au;
        } else if (var1 == st.d) {
            return this.av;
        } else {
            return var1 == st.c ? this.aw : null;
        }
    }

    public boolean d() {
        return this.j();
    }

    public boolean e() {
        return this.j() ? false : this.ay;
    }

    public boolean f() {
        return this.aq > 0.85F;
    }

    public float g() {
        return 0.1F;
    }

    public final int h() {
        return (int)(this.aq * 65536.0F);
    }

    @Environment(EnvType.CLIENT)
    public final float i() {
        return this.aq;
    }

    public final float a(cw var1) {
        if (var1.o() > 64) {
            float var2 = (float)(ad.a(var1.n() * 1.0 / 8.0, var1.p() * 1.0 / 8.0) * 4.0);
            return this.ap - (var2 + var1.o() - 64.0F) * 0.05F / 30.0F;
        } else {
            return this.ap;
        }
    }

    public void a(ahn var1, Random var2, cw var3) {
        this.as.a(var1, var2, this, var3);
    }

    @Environment(EnvType.CLIENT)
    public int b(cw var1) {
        double var2 = py.a(this.a(var1), 0.0F, 1.0F);
        double var4 = py.a(this.i(), 0.0F, 1.0F);
        return ahm.a(var2, var4);
    }

    @Environment(EnvType.CLIENT)
    public int c(cw var1) {
        double var2 = py.a(this.a(var1), 0.0F, 1.0F);
        double var4 = py.a(this.i(), 0.0F, 1.0F);
        return ahj.a(var2, var4);
    }

    public boolean j() {
        return this.ax;
    }

    public void a(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        this.b(var1, var2, var3, var4, var5, var6, var7);
    }

    public final void b(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        byte var9 = 63;
        aju var10 = this.aj;
        byte var11 = (byte)(this.ak & 0xFF);
        aju var12 = this.al;
        int var13 = -1;
        int var14 = (int)(var7 / 3.0 + 3.0 + var2.nextDouble() * 0.25);
        int var15 = var5 & 15;
        int var16 = var6 & 15;
        int var17 = var3.length / 256;

        for (int var18 = 255; var18 >= 0; var18--) {
            int var19 = (var16 * 16 + var15) * var17 + var18;
            if (var18 <= 0 + var2.nextInt(5)) {
                var3[var19] = ajz.h;
            } else {
                aju var20 = var3[var19];
                if (var20 == null || var20.o() == ayc.a) {
                    var13 = -1;
                } else if (var20 == ajz.b) {
                    if (var13 == -1) {
                        if (var14 <= 0) {
                            var10 = null;
                            var11 = 0;
                            var12 = ajz.b;
                        } else if (var18 >= 59 && var18 <= 64) {
                            var10 = this.aj;
                            var11 = (byte)(this.ak & 0xFF);
                            var12 = this.al;
                        }

                        if (var18 < 63 && (var10 == null || var10.o() == ayc.a)) {
                            if (this.a(new cw(var5, var18, var6)) < 0.15F) {
                                var10 = ajz.aD;
                                var11 = 0;
                            } else {
                                var10 = ajz.j;
                                var11 = 0;
                            }
                        }

                        var13 = var14;
                        if (var18 >= 62) {
                            var3[var19] = var10;
                            var4[var19] = var11;
                        } else if (var18 < 56 - var14) {
                            var10 = null;
                            var12 = ajz.b;
                            var3[var19] = ajz.n;
                        } else {
                            var3[var19] = var12;
                        }
                    } else if (var13 > 0) {
                        var13--;
                        var3[var19] = var12;
                        if (var13 == 0 && var12 == ajz.m) {
                            var13 = var2.nextInt(4) + Math.max(0, var18 - 63);
                            var12 = ajz.A;
                        }
                    }
                }
            }
        }
    }

    protected aif k() {
        return new aiy(this.az + 128, this);
    }

    public Class l() {
        return this.getClass();
    }

    public boolean a(aif var1) {
        if (var1 == this) {
            return true;
        } else {
            return var1 == null ? false : this.l() == var1.l();
        }
    }

    public aih m() {
        if (this.ap < 0.2) {
            return aih.b;
        } else {
            return this.ap < 1.0 ? aih.c : aih.d;
        }
    }

    public static aif[] n() {
        return aE;
    }

    public static aif d(int var0) {
        return a(var0, null);
    }

    public static aif a(int var0, aif var1) {
        if (var0 >= 0 && var0 <= aE.length) {
            aif var2 = aE[var0];
            return var2 == null ? var1 : var2;
        } else {
            aD.warn("Biome ID is out of bounds: " + var0 + ", defaulting to 0 (Ocean)");
            return o;
        }
    }

    static {
        p.k();
        q.k();
        s.k();
        t.k();
        u.k();
        A.k();
        J.k();
        L.k();
        S.k();
        X.k();
        Y.k();
        Z.k();
        aa.k();
        ab.k();
        P.k();
        Q.k();
        R.k();
        U.k();
        r.k();
        W.k();
        aE[V.az + 128] = aE[U.az + 128];

        for (aif var3 : aE) {
            if (var3 != null && var3.az < 128) {
                n.add(var3);
            }
        }

        n.remove(w);
        n.remove(x);
        n.remove(y);
        n.remove(I);
        ad = new axu(new Random(1234L), 1);
        ae = new axu(new Random(2345L), 1);
        af = new asq();
    }
}

