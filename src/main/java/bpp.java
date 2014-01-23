import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.ARBOcclusionQuery;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bpp implements aht {
    private static final Logger l = LogManager.getLogger();
    private static final bwp m = new bwp("textures/environment/moon_phases.png");
    private static final bwp n = new bwp("textures/environment/sun.png");
    private static final bwp o = new bwp("textures/environment/clouds.png");
    private static final bwp p = new bwp("textures/environment/end_sky.png");
    private List q = Lists.newArrayList();
    private bmw r;
    private final bvx s;
    private List t = Lists.newArrayList();
    private bpd[] u;
    private bpd[] v;
    private int w;
    private int x;
    private int y;
    private int z;
    private bby A;
    private IntBuffer B;
    private boolean C;
    private int D;
    private int E;
    private int F;
    private int G;
    private int H;
    private int I;
    private int J;
    private int K;
    private int L;
    private int M;
    private final Map N = Maps.newHashMap();
    private final Map O = Maps.newHashMap();
    private qu[] P;
    private boolean Q;
    private int R;
    private int S = -1;
    private int T = 2;
    private int U;
    private int V;
    private int W;
    IntBuffer a = bbx.f(64);
    private int X;
    private int Y;
    private int Z;
    private int aa;
    private int ab;
    private int ac;
    private List ad = Lists.newArrayList();
    private bps[] ae = new bps[]{new bps(), new bps(), new bps(), new bps()};
    double b = -9999.0;
    double c = -9999.0;
    double d = -9999.0;
    double e = -9999.0;
    double f = -9999.0;
    double g = -9999.0;
    int h = -999;
    int i = -999;
    int j = -999;
    int k;

    public bpp(bby var1) {
        this.A = var1;
        this.s = var1.P();
        byte var2 = 34;
        byte var3 = 16;
        this.z = bbx.a(var2 * var2 * var3 * (ahf.d.ordinal() + 2));
        this.Q = false;
        this.R = bbx.a(1);
        this.C = bcp.a();
        if (this.C) {
            ((Buffer)this.a).clear();
            this.B = bbx.f(var2 * var2 * var3);
            ((Buffer)this.B).clear();
            ((Buffer)this.B).position(0);
            ((Buffer)this.B).limit(var2 * var2 * var3);
            ARBOcclusionQuery.glGenQueriesARB(this.B);
        }

        this.E = bbx.a(3);
        GL11.glPushMatrix();
        GL11.glNewList(this.E, 4864);
        this.g();
        GL11.glEndList();
        GL11.glPopMatrix();
        bpw var4 = bpw.a;
        this.F = this.E + 1;
        GL11.glNewList(this.F, 4864);
        byte var6 = 64;
        int var7 = 256 / var6 + 2;
        float var5 = 16.0F;

        for (int var8 = -var6 * var7; var8 <= var6 * var7; var8 += var6) {
            for (int var9 = -var6 * var7; var9 <= var6 * var7; var9 += var6) {
                var4.b();
                var4.a(var8 + 0, var5, var9 + 0);
                var4.a(var8 + var6, var5, var9 + 0);
                var4.a(var8 + var6, var5, var9 + var6);
                var4.a(var8 + 0, var5, var9 + var6);
                var4.a();
            }
        }

        GL11.glEndList();
        this.G = this.E + 2;
        GL11.glNewList(this.G, 4864);
        var5 = -16.0F;
        var4.b();

        for (int var11 = -var6 * var7; var11 <= var6 * var7; var11 += var6) {
            for (int var12 = -var6 * var7; var12 <= var6 * var7; var12 += var6) {
                var4.a(var11 + var6, var5, var12 + 0);
                var4.a(var11 + 0, var5, var12 + 0);
                var4.a(var11 + 0, var5, var12 + var6);
                var4.a(var11 + var6, var5, var12 + var6);
            }
        }

        var4.a();
        GL11.glEndList();
    }

    private void g() {
        Random var1 = new Random(10842L);
        bpw var2 = bpw.a;
        var2.b();

        for (int var3 = 0; var3 < 1500; var3++) {
            double var4 = var1.nextFloat() * 2.0F - 1.0F;
            double var6 = var1.nextFloat() * 2.0F - 1.0F;
            double var8 = var1.nextFloat() * 2.0F - 1.0F;
            double var10 = 0.15F + var1.nextFloat() * 0.1F;
            double var12 = var4 * var4 + var6 * var6 + var8 * var8;
            if (var12 < 1.0 && var12 > 0.01) {
                var12 = 1.0 / Math.sqrt(var12);
                var4 *= var12;
                var6 *= var12;
                var8 *= var12;
                double var14 = var4 * 100.0;
                double var16 = var6 * 100.0;
                double var18 = var8 * 100.0;
                double var20 = Math.atan2(var4, var8);
                double var22 = Math.sin(var20);
                double var24 = Math.cos(var20);
                double var26 = Math.atan2(Math.sqrt(var4 * var4 + var8 * var8), var6);
                double var28 = Math.sin(var26);
                double var30 = Math.cos(var26);
                double var32 = var1.nextDouble() * Math.PI * 2.0;
                double var34 = Math.sin(var32);
                double var36 = Math.cos(var32);

                for (int var38 = 0; var38 < 4; var38++) {
                    double var39 = 0.0;
                    double var41 = ((var38 & 2) - 1) * var10;
                    double var43 = ((var38 + 1 & 2) - 1) * var10;
                    double var45 = var39;
                    double var47 = var41 * var36 - var43 * var34;
                    double var49 = var43 * var36 + var41 * var34;
                    double var51 = var49;
                    double var53 = var47 * var28 + var45 * var30;
                    double var55 = var45 * var28 - var47 * var30;
                    double var57 = var55 * var22 - var51 * var24;
                    double var59 = var53;
                    double var61 = var51 * var22 + var55 * var24;
                    var2.a(var14 + var57, var16 + var59, var18 + var61);
                }
            }
        }

        var2.a();
    }

    public void a(bmw var1) {
        if (this.r != null) {
            this.r.b(this);
        }

        this.b = -9999.0;
        this.c = -9999.0;
        this.d = -9999.0;
        this.e = -9999.0;
        this.f = -9999.0;
        this.g = -9999.0;
        this.h = -9999;
        this.i = -9999;
        this.j = -9999;
        bte.a.a(var1);
        bqe.a.a(var1);
        this.r = var1;
        if (var1 != null) {
            var1.a(this);
            this.a();
        }
    }

    public void a() {
        if (this.r != null) {
            ajz.t.b(this.A.u.i);
            ajz.u.b(this.A.u.i);
            this.S = this.A.u.c;
            if (this.v != null) {
                for (int var1 = 0; var1 < this.v.length; var1++) {
                    this.v[var1].b();
                }
            }

            int var7 = this.S * 2 + 1;
            this.w = var7;
            this.x = 16;
            this.y = var7;
            this.v = new bpd[this.w * this.x * this.y];
            this.u = new bpd[this.w * this.x * this.y];
            int var2 = 0;
            int var3 = 0;
            this.H = 0;
            this.I = 0;
            this.J = 0;
            this.K = this.w;
            this.L = this.x;
            this.M = this.y;

            for (int var4 = 0; var4 < this.t.size(); var4++) {
                ((bpd)this.t.get(var4)).q = false;
            }

            this.t.clear();
            this.q.clear();
            this.b();

            for (int var8 = 0; var8 < this.w; var8++) {
                for (int var5 = 0; var5 < this.x; var5++) {
                    for (int var6 = 0; var6 < this.y; var6++) {
                        this.v[(var6 * this.x + var5) * this.w + var8] = new bpd(this.r, this.q, var8 * 16, var5 * 16, var6 * 16, this.z + var2);
                        if (this.C) {
                            this.v[(var6 * this.x + var5) * this.w + var8].v = this.B.get(var3);
                        }

                        this.v[(var6 * this.x + var5) * this.w + var8].u = false;
                        this.v[(var6 * this.x + var5) * this.w + var8].t = true;
                        this.v[(var6 * this.x + var5) * this.w + var8].l = true;
                        this.v[(var6 * this.x + var5) * this.w + var8].s = var3++;
                        this.v[(var6 * this.x + var5) * this.w + var8].e();
                        this.u[(var6 * this.x + var5) * this.w + var8] = this.v[(var6 * this.x + var5) * this.w + var8];
                        this.t.add(this.v[(var6 * this.x + var5) * this.w + var8]);
                        var2 += ahf.d.ordinal() + 2;
                    }
                }
            }

            if (this.r != null) {
                sr var9 = this.A.i;
                if (var9 != null) {
                    this.a(py.c(var9.s), py.c(var9.t), py.c(var9.u));
                    Arrays.sort(this.u, new bpf(var9));
                }
            }

            this.T = 2;
        }
    }

    public void a(sr var1, bsm var2, float var3) {
        if (this.T > 0) {
            this.T--;
        } else {
            double var4 = var1.p + (var1.s - var1.p) * var3;
            double var6 = var1.q + (var1.t - var1.q) * var3;
            double var8 = var1.r + (var1.u - var1.r) * var3;
            this.r.A.a("prepare");
            bsa.a.a(this.r, this.A.P(), this.A.l, this.A.i, var3);
            bte.a.a(this.r, this.A.P(), this.A.l, this.A.i, this.A.j, this.A.u, var3);
            this.U = 0;
            this.V = 0;
            this.W = 0;
            sr var10 = this.A.i;
            double var11 = var10.S + (var10.s - var10.S) * var3;
            double var13 = var10.T + (var10.t - var10.T) * var3;
            double var15 = var10.U + (var10.u - var10.U) * var3;
            bsa.b = var11;
            bsa.c = var13;
            bsa.d = var15;
            this.r.A.c("staticentities");
            if (this.Q) {
                bte.b = 0.0;
                bte.c = 0.0;
                bte.d = 0.0;
                this.h();
            }

            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glTranslated(-var11, -var13, -var15);
            GL11.glCallList(this.R);
            GL11.glPopMatrix();
            bte.b = var11;
            bte.c = var13;
            bte.d = var15;
            this.A.p.b((double)var3);
            this.r.A.c("global");
            List var17 = this.r.E();
            this.U = var17.size();

            for (int var18 = 0; var18 < this.r.j.size(); var18++) {
                ru var19 = (ru)this.r.j.get(var18);
                this.V++;
                if (var19.h(var4, var6, var8)) {
                    bte.a.a(var19, var3);
                }
            }

            this.r.A.c("entities");

            for (int var23 = 0; var23 < var17.size(); var23++) {
                ru var25 = (ru)var17.get(var23);
                boolean var20 = var25.h(var4, var6, var8) && (var25.ak || var2.a(var25.C) || var25.l == this.A.h);
                if (!var20 && var25 instanceof ss) {
                    ss var21 = (ss)var25;
                    if (var21.bO() && var21.bP() != null) {
                        ru var22 = var21.bP();
                        var20 = var2.a(var22.C);
                    }
                }

                if (var20 && (var25 != this.A.i || this.A.u.aw != 0 || this.A.i.bp()) && this.r.e(new cw(var25))) {
                    this.V++;
                    bte.a.a(var25, var3);
                }
            }

            this.r.A.c("blockentities");
            bbw.b();

            for (int var24 = 0; var24 < this.q.size(); var24++) {
                bsa.a.a((app)this.q.get(var24), var3);
            }

            this.A.p.a((double)var3);
            this.r.A.b();
        }
    }

    public String c() {
        return "C: " + this.aa + "/" + this.X + ". F: " + this.Y + ", O: " + this.Z + ", E: " + this.ab;
    }

    public String d() {
        return "E: " + this.V + "/" + this.U + ". B: " + this.W + ", I: " + (this.U - this.W - this.V);
    }

    @Override
    public void b() {
        this.Q = true;
    }

    private void h() {
        this.r.A.a("staticentityrebuild");
        GL11.glPushMatrix();
        GL11.glNewList(this.R, 4864);
        List var1 = this.r.E();
        this.Q = false;

        for (int var2 = 0; var2 < var1.size(); var2++) {
            ru var3 = (ru)var1.get(var2);
            if (bte.a.a(var3).a()) {
                this.Q = this.Q || !bte.a.a(var3, 0.0F, true);
            }
        }

        GL11.glEndList();
        GL11.glPopMatrix();
        this.r.A.b();
    }

    private void a(int var1, int var2, int var3) {
        var1 -= 8;
        var2 -= 8;
        var3 -= 8;
        this.H = Integer.MAX_VALUE;
        this.I = Integer.MAX_VALUE;
        this.J = Integer.MAX_VALUE;
        this.K = Integer.MIN_VALUE;
        this.L = Integer.MIN_VALUE;
        this.M = Integer.MIN_VALUE;
        int var4 = this.w * 16;
        int var5 = var4 / 2;

        for (int var6 = 0; var6 < this.w; var6++) {
            int var7 = var6 * 16;
            int var8 = var7 + var5 - var1;
            if (var8 < 0) {
                var8 -= var4 - 1;
            }

            var8 /= var4;
            var7 -= var8 * var4;
            if (var7 < this.H) {
                this.H = var7;
            }

            if (var7 > this.K) {
                this.K = var7;
            }

            for (int var9 = 0; var9 < this.y; var9++) {
                int var10 = var9 * 16;
                int var11 = var10 + var5 - var3;
                if (var11 < 0) {
                    var11 -= var4 - 1;
                }

                var11 /= var4;
                var10 -= var11 * var4;
                if (var10 < this.J) {
                    this.J = var10;
                }

                if (var10 > this.M) {
                    this.M = var10;
                }

                for (int var12 = 0; var12 < this.x; var12++) {
                    int var13 = var12 * 16;
                    if (var13 < this.I) {
                        this.I = var13;
                    }

                    if (var13 > this.L) {
                        this.L = var13;
                    }

                    bpd var14 = this.v[(var9 * this.x + var12) * this.w + var6];
                    boolean var15 = var14.q;
                    var14.a(var7, var13, var10);
                    if (!var15 && var14.q) {
                        this.t.add(var14);
                    }
                }
            }
        }
    }

    public int a(sr var1, ahf var2, double var3) {
        this.r.A.a("sortchunks");

        for (int var5 = 0; var5 < 10; var5++) {
            this.ac = (this.ac + 1) % this.v.length;
            bpd var6 = this.v[this.ac];
            if (var6.q && !this.t.contains(var6)) {
                this.t.add(var6);
            }
        }

        if (this.A.u.c != this.S) {
            this.a();
        }

        if (var2 == ahf.a) {
            this.X = 0;
            this.Y = 0;
            this.Z = 0;
            this.aa = 0;
            this.ab = 0;
        }

        double var39 = var1.S + (var1.s - var1.S) * var3;
        double var7 = var1.T + (var1.t - var1.T) * var3;
        double var9 = var1.U + (var1.u - var1.U) * var3;
        double var11 = var1.s - this.b;
        double var13 = var1.t - this.c;
        double var15 = var1.u - this.d;
        if (this.h != var1.ah || this.i != var1.ai || this.j != var1.aj || var11 * var11 + var13 * var13 + var15 * var15 > 16.0) {
            this.b = var1.s;
            this.c = var1.t;
            this.d = var1.u;
            this.h = var1.ah;
            this.i = var1.ai;
            this.j = var1.aj;
            this.a(py.c(var1.s), py.c(var1.t), py.c(var1.u));
            Arrays.sort(this.u, new bpf(var1));
        }

        double var17 = var1.s - this.e;
        double var19 = var1.t - this.f;
        double var21 = var1.u - this.g;
        if (var17 * var17 + var19 * var19 + var21 * var21 > 1.0) {
            this.e = var1.s;
            this.f = var1.t;
            this.g = var1.u;

            for (int var23 = 0; var23 < 27; var23++) {
                this.u[var23].b(var1);
            }
        }

        bbw.a();
        int var40 = 0;
        if (this.C && this.A.u.f && !this.A.u.e && var2 == ahf.a) {
            int var24 = 0;
            int var25 = 16;
            this.a(var24, var25);

            for (int var26 = var24; var26 < var25; var26++) {
                this.u[var26].t = true;
            }

            this.r.A.c("render");
            var40 += this.a(var24, var25, var2, var3);

            do {
                this.r.A.c("occ");
                var24 = var25;
                var25 *= 2;
                if (var25 > this.u.length) {
                    var25 = this.u.length;
                }

                GL11.glDisable(3553);
                GL11.glDisable(2896);
                GL11.glDisable(3008);
                GL11.glDisable(2912);
                GL11.glColorMask(false, false, false, false);
                GL11.glDepthMask(false);
                this.r.A.a("check");
                this.a(var24, var25);
                this.r.A.b();
                GL11.glPushMatrix();
                float var43 = 0.0F;
                float var27 = 0.0F;
                float var28 = 0.0F;

                for (int var29 = var24; var29 < var25; var29++) {
                    if (this.u[var29].d()) {
                        this.u[var29].l = false;
                    } else {
                        if (!this.u[var29].l) {
                            this.u[var29].t = true;
                        }

                        if (this.u[var29].l && !this.u[var29].u) {
                            float var30 = py.c(this.u[var29].a((ru)var1));
                            int var31 = (int)(1.0F + var30 / 128.0F);
                            if (this.D % var31 == var29 % var31) {
                                bpd var32 = this.u[var29];
                                float var33 = (float)(var32.f - var39);
                                float var34 = (float)(var32.g - var7);
                                float var35 = (float)(var32.h - var9);
                                float var36 = var33 - var43;
                                float var37 = var34 - var27;
                                float var38 = var35 - var28;
                                if (var36 != 0.0F || var37 != 0.0F || var38 != 0.0F) {
                                    GL11.glTranslatef(var36, var37, var38);
                                    var43 += var36;
                                    var27 += var37;
                                    var28 += var38;
                                }

                                this.r.A.a("bb");
                                ARBOcclusionQuery.glBeginQueryARB(35092, this.u[var29].v);
                                this.u[var29].c();
                                ARBOcclusionQuery.glEndQueryARB(35092);
                                this.r.A.b();
                                this.u[var29].u = true;
                            }
                        }
                    }
                }

                GL11.glPopMatrix();
                if (this.A.u.e) {
                    if (bpi.b == 0) {
                        GL11.glColorMask(false, true, true, true);
                    } else {
                        GL11.glColorMask(true, false, false, true);
                    }
                } else {
                    GL11.glColorMask(true, true, true, true);
                }

                GL11.glDepthMask(true);
                GL11.glEnable(3553);
                GL11.glEnable(3008);
                GL11.glEnable(2912);
                this.r.A.c("render");
                var40 += this.a(var24, var25, var2, var3);
            } while (var25 < this.u.length);
        } else {
            this.r.A.c("render");
            var40 += this.a(0, this.u.length, var2, var3);
        }

        this.r.A.b();
        return var40;
    }

    private void a(int var1, int var2) {
        for (int var3 = var1; var3 < var2; var3++) {
            if (this.u[var3].u) {
                ((Buffer)this.a).clear();
                ARBOcclusionQuery.glGetQueryObjectuARB(this.u[var3].v, 34919, this.a);
                if (this.a.get(0) != 0) {
                    this.u[var3].u = false;
                    ((Buffer)this.a).clear();
                    ARBOcclusionQuery.glGetQueryObjectuARB(this.u[var3].v, 34918, this.a);
                    this.u[var3].t = this.a.get(0) != 0;
                }
            }
        }
    }

    private int a(int var1, int var2, ahf var3, double var4) {
        this.ad.clear();
        int var6 = 0;
        int var7 = var1;
        int var8 = var2;
        byte var9 = 1;
        if (var3 == ahf.d) {
            var7 = this.u.length - 1 - var1;
            var8 = this.u.length - 1 - var2;
            var9 = -1;
        }

        for (int var10 = var7; var10 != var8; var10 += var9) {
            if (var3 == ahf.a) {
                this.X++;
                if (this.u[var10].m[var3.ordinal()]) {
                    this.ab++;
                } else if (!this.u[var10].l) {
                    this.Y++;
                } else if (this.C && !this.u[var10].t) {
                    this.Z++;
                } else {
                    this.aa++;
                }
            }

            if (!this.u[var10].m[var3.ordinal()] && this.u[var10].l && (!this.C || this.u[var10].t)) {
                int var11 = this.u[var10].a(var3.ordinal());
                if (var11 >= 0) {
                    this.ad.add(this.u[var10]);
                    var6++;
                }
            }
        }

        sr var22 = this.A.i;
        double var23 = var22.S + (var22.s - var22.S) * var4;
        double var13 = var22.T + (var22.t - var22.T) * var4;
        double var15 = var22.U + (var22.u - var22.U) * var4;
        int var17 = 0;

        for (int var18 = 0; var18 < this.ae.length; var18++) {
            this.ae[var18].b();
        }

        for (int var24 = 0; var24 < this.ad.size(); var24++) {
            bpd var19 = (bpd)this.ad.get(var24);
            int var20 = -1;

            for (int var21 = 0; var21 < var17; var21++) {
                if (this.ae[var21].a(var19.f, var19.g, var19.h)) {
                    var20 = var21;
                }
            }

            if (var20 < 0) {
                var20 = var17++;
                this.ae[var20].a(var19.f, var19.g, var19.h, var23, var13, var15);
            }

            this.ae[var20].a(var19.a(var3.ordinal()));
        }

        int var25 = py.c(var23);
        int var26 = py.c(var15);
        int var27 = var25 - (var25 & 1023);
        int var28 = var26 - (var26 & 1023);
        Arrays.sort(this.ae, new bpg(var27, var28));
        this.a(var4);
        return var6;
    }

    private void a(double var1) {
        this.A.p.b(var1);

        for (int var3 = 0; var3 < this.ae.length; var3++) {
            this.ae[var3].a();
        }

        this.A.p.a(var1);
    }

    public void e() {
        this.D++;
        if (this.D % 20 == 0) {
            Iterator var1 = this.N.values().iterator();

            while (var1.hasNext()) {
                nc var2 = (nc)var1.next();
                int var3 = var2.d();
                if (this.D - var3 > 400) {
                    var1.remove();
                }
            }
        }
    }

    public void a(float var1) {
        if (this.A.f.s.r() == 1) {
            GL11.glDisable(2912);
            GL11.glDisable(3008);
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
            bbw.a();
            GL11.glDepthMask(false);
            this.s.a(p);
            bpw var21 = bpw.a;

            for (int var22 = 0; var22 < 6; var22++) {
                GL11.glPushMatrix();
                if (var22 == 1) {
                    GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var22 == 2) {
                    GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var22 == 3) {
                    GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var22 == 4) {
                    GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
                }

                if (var22 == 5) {
                    GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                }

                var21.b();
                var21.c(2631720);
                var21.a(-100.0, -100.0, -100.0, 0.0, 0.0);
                var21.a(-100.0, -100.0, 100.0, 0.0, 16.0);
                var21.a(100.0, -100.0, 100.0, 16.0, 16.0);
                var21.a(100.0, -100.0, -100.0, 16.0, 0.0);
                var21.a();
                GL11.glPopMatrix();
            }

            GL11.glDepthMask(true);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
        } else if (this.A.f.s.d()) {
            GL11.glDisable(3553);
            bbg var2 = this.r.a(this.A.i, var1);
            float var3 = (float)var2.a;
            float var4 = (float)var2.b;
            float var5 = (float)var2.c;
            if (this.A.u.e) {
                float var6 = (var3 * 30.0F + var4 * 59.0F + var5 * 11.0F) / 100.0F;
                float var7 = (var3 * 30.0F + var4 * 70.0F) / 100.0F;
                float var8 = (var3 * 30.0F + var5 * 70.0F) / 100.0F;
                var3 = var6;
                var4 = var7;
                var5 = var8;
            }

            GL11.glColor3f(var3, var4, var5);
            bpw var23 = bpw.a;
            GL11.glDepthMask(false);
            GL11.glEnable(2912);
            GL11.glColor3f(var3, var4, var5);
            GL11.glCallList(this.F);
            GL11.glDisable(2912);
            GL11.glDisable(3008);
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
            bbw.a();
            float[] var24 = this.r.s.a(this.r.c(var1), var1);
            if (var24 != null) {
                GL11.glDisable(3553);
                GL11.glShadeModel(7425);
                GL11.glPushMatrix();
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(py.a(this.r.d(var1)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
                float var25 = var24[0];
                float var9 = var24[1];
                float var10 = var24[2];
                if (this.A.u.e) {
                    float var11 = (var25 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
                    float var12 = (var25 * 30.0F + var9 * 70.0F) / 100.0F;
                    float var13 = (var25 * 30.0F + var10 * 70.0F) / 100.0F;
                    var25 = var11;
                    var9 = var12;
                    var10 = var13;
                }

                var23.a(6);
                var23.a(var25, var9, var10, var24[3]);
                var23.a(0.0, 100.0, 0.0);
                byte var31 = 16;
                var23.a(var24[0], var24[1], var24[2], 0.0F);

                for (int var34 = 0; var34 <= var31; var34++) {
                    float var38 = var34 * (float) Math.PI * 2.0F / var31;
                    float var14 = py.a(var38);
                    float var15 = py.b(var38);
                    var23.a((double)(var14 * 120.0F), (double)(var15 * 120.0F), (double)(-var15 * 40.0F * var24[3]));
                }

                var23.a();
                GL11.glPopMatrix();
                GL11.glShadeModel(7424);
            }

            GL11.glEnable(3553);
            cbj.c(770, 1, 1, 0);
            GL11.glPushMatrix();
            float var26 = 1.0F - this.r.j(var1);
            float var28 = 0.0F;
            float var29 = 0.0F;
            float var32 = 0.0F;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var26);
            GL11.glTranslatef(var28, var29, var32);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.r.c(var1) * 360.0F, 1.0F, 0.0F, 0.0F);
            float var35 = 30.0F;
            this.s.a(n);
            var23.b();
            var23.a(-var35, 100.0, -var35, 0.0, 0.0);
            var23.a(var35, 100.0, -var35, 1.0, 0.0);
            var23.a(var35, 100.0, var35, 1.0, 1.0);
            var23.a(-var35, 100.0, var35, 0.0, 1.0);
            var23.a();
            var35 = 20.0F;
            this.s.a(m);
            int var39 = this.r.x();
            int var41 = var39 % 4;
            int var42 = var39 / 4 % 2;
            float var16 = (var41 + 0) / 4.0F;
            float var17 = (var42 + 0) / 2.0F;
            float var18 = (var41 + 1) / 4.0F;
            float var19 = (var42 + 1) / 2.0F;
            var23.b();
            var23.a(-var35, -100.0, var35, var18, var19);
            var23.a(var35, -100.0, var35, var16, var19);
            var23.a(var35, -100.0, -var35, var16, var17);
            var23.a(-var35, -100.0, -var35, var18, var17);
            var23.a();
            GL11.glDisable(3553);
            float var20 = this.r.g(var1) * var26;
            if (var20 > 0.0F) {
                GL11.glColor4f(var20, var20, var20, var20);
                GL11.glCallList(this.E);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(3008);
            GL11.glEnable(2912);
            GL11.glPopMatrix();
            GL11.glDisable(3553);
            GL11.glColor3f(0.0F, 0.0F, 0.0F);
            double var27 = this.A.h.k(var1).b - this.r.W();
            if (var27 < 0.0) {
                GL11.glPushMatrix();
                GL11.glTranslatef(0.0F, 12.0F, 0.0F);
                GL11.glCallList(this.G);
                GL11.glPopMatrix();
                var29 = 1.0F;
                var32 = -((float)(var27 + 65.0));
                var35 = -var29;
                float var40 = var32;
                var23.b();
                var23.a(0, 255);
                var23.a((double)(-var29), (double)var40, (double)var29);
                var23.a((double)var29, (double)var40, (double)var29);
                var23.a((double)var29, (double)var35, (double)var29);
                var23.a((double)(-var29), (double)var35, (double)var29);
                var23.a((double)(-var29), (double)var35, (double)(-var29));
                var23.a((double)var29, (double)var35, (double)(-var29));
                var23.a((double)var29, (double)var40, (double)(-var29));
                var23.a((double)(-var29), (double)var40, (double)(-var29));
                var23.a((double)var29, (double)var35, (double)(-var29));
                var23.a((double)var29, (double)var35, (double)var29);
                var23.a((double)var29, (double)var40, (double)var29);
                var23.a((double)var29, (double)var40, (double)(-var29));
                var23.a((double)(-var29), (double)var40, (double)(-var29));
                var23.a((double)(-var29), (double)var40, (double)var29);
                var23.a((double)(-var29), (double)var35, (double)var29);
                var23.a((double)(-var29), (double)var35, (double)(-var29));
                var23.a((double)(-var29), (double)var35, (double)(-var29));
                var23.a((double)(-var29), (double)var35, (double)var29);
                var23.a((double)var29, (double)var35, (double)var29);
                var23.a((double)var29, (double)var35, (double)(-var29));
                var23.a();
            }

            if (this.r.s.g()) {
                GL11.glColor3f(var3 * 0.2F + 0.04F, var4 * 0.2F + 0.04F, var5 * 0.6F + 0.1F);
            } else {
                GL11.glColor3f(var3, var4, var5);
            }

            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -((float)(var27 - 16.0)), 0.0F);
            GL11.glCallList(this.G);
            GL11.glPopMatrix();
            GL11.glEnable(3553);
            GL11.glDepthMask(true);
        }
    }

    public void b(float var1) {
        if (this.A.f.s.d()) {
            if (this.A.u.i) {
                this.c(var1);
            } else {
                GL11.glDisable(2884);
                float var2 = (float)(this.A.i.T + (this.A.i.t - this.A.i.T) * var1);
                byte var3 = 32;
                int var4 = 256 / var3;
                bpw var5 = bpw.a;
                this.s.a(o);
                GL11.glEnable(3042);
                cbj.c(770, 771, 1, 0);
                bbg var6 = this.r.e(var1);
                float var7 = (float)var6.a;
                float var8 = (float)var6.b;
                float var9 = (float)var6.c;
                if (this.A.u.e) {
                    float var10 = (var7 * 30.0F + var8 * 59.0F + var9 * 11.0F) / 100.0F;
                    float var11 = (var7 * 30.0F + var8 * 70.0F) / 100.0F;
                    float var12 = (var7 * 30.0F + var9 * 70.0F) / 100.0F;
                    var7 = var10;
                    var8 = var11;
                    var9 = var12;
                }

                float var24 = 4.8828125E-4F;
                double var25 = this.D + var1;
                double var13 = this.A.i.p + (this.A.i.s - this.A.i.p) * var1 + var25 * 0.03F;
                double var15 = this.A.i.r + (this.A.i.u - this.A.i.r) * var1;
                int var17 = py.c(var13 / 2048.0);
                int var18 = py.c(var15 / 2048.0);
                var13 -= var17 * 2048;
                var15 -= var18 * 2048;
                float var19 = this.r.s.f() - var2 + 0.33F;
                float var20 = (float)(var13 * var24);
                float var21 = (float)(var15 * var24);
                var5.b();
                var5.a(var7, var8, var9, 0.8F);

                for (int var22 = -var3 * var4; var22 < var3 * var4; var22 += var3) {
                    for (int var23 = -var3 * var4; var23 < var3 * var4; var23 += var3) {
                        var5.a(var22 + 0, var19, var23 + var3, (var22 + 0) * var24 + var20, (var23 + var3) * var24 + var21);
                        var5.a(var22 + var3, var19, var23 + var3, (var22 + var3) * var24 + var20, (var23 + var3) * var24 + var21);
                        var5.a(var22 + var3, var19, var23 + 0, (var22 + var3) * var24 + var20, (var23 + 0) * var24 + var21);
                        var5.a(var22 + 0, var19, var23 + 0, (var22 + 0) * var24 + var20, (var23 + 0) * var24 + var21);
                    }
                }

                var5.a();
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDisable(3042);
                GL11.glEnable(2884);
            }
        }
    }

    public boolean a(double var1, double var3, double var5, float var7) {
        return false;
    }

    private void c(float var1) {
        GL11.glDisable(2884);
        float var2 = (float)(this.A.i.T + (this.A.i.t - this.A.i.T) * var1);
        bpw var3 = bpw.a;
        float var4 = 12.0F;
        float var5 = 4.0F;
        double var6 = this.D + var1;
        double var8 = (this.A.i.p + (this.A.i.s - this.A.i.p) * var1 + var6 * 0.03F) / var4;
        double var10 = (this.A.i.r + (this.A.i.u - this.A.i.r) * var1) / var4 + 0.33F;
        float var12 = this.r.s.f() - var2 + 0.33F;
        int var13 = py.c(var8 / 2048.0);
        int var14 = py.c(var10 / 2048.0);
        var8 -= var13 * 2048;
        var10 -= var14 * 2048;
        this.s.a(o);
        GL11.glEnable(3042);
        cbj.c(770, 771, 1, 0);
        bbg var15 = this.r.e(var1);
        float var16 = (float)var15.a;
        float var17 = (float)var15.b;
        float var18 = (float)var15.c;
        if (this.A.u.e) {
            float var19 = (var16 * 30.0F + var17 * 59.0F + var18 * 11.0F) / 100.0F;
            float var20 = (var16 * 30.0F + var17 * 70.0F) / 100.0F;
            float var21 = (var16 * 30.0F + var18 * 70.0F) / 100.0F;
            var16 = var19;
            var17 = var20;
            var18 = var21;
        }

        float var37 = (float)(var8 * 0.0);
        float var39 = (float)(var10 * 0.0);
        float var41 = 0.00390625F;
        var37 = py.c(var8) * var41;
        var39 = py.c(var10) * var41;
        float var22 = (float)(var8 - py.c(var8));
        float var23 = (float)(var10 - py.c(var10));
        byte var24 = 8;
        byte var25 = 4;
        float var26 = 9.765625E-4F;
        GL11.glScalef(var4, 1.0F, var4);

        for (int var27 = 0; var27 < 2; var27++) {
            if (var27 == 0) {
                GL11.glColorMask(false, false, false, false);
            } else if (this.A.u.e) {
                if (bpi.b == 0) {
                    GL11.glColorMask(false, true, true, true);
                } else {
                    GL11.glColorMask(true, false, false, true);
                }
            } else {
                GL11.glColorMask(true, true, true, true);
            }

            for (int var28 = -var25 + 1; var28 <= var25; var28++) {
                for (int var29 = -var25 + 1; var29 <= var25; var29++) {
                    var3.b();
                    float var30 = var28 * var24;
                    float var31 = var29 * var24;
                    float var32 = var30 - var22;
                    float var33 = var31 - var23;
                    if (var12 > -var5 - 1.0F) {
                        var3.a(var16 * 0.7F, var17 * 0.7F, var18 * 0.7F, 0.8F);
                        var3.c(0.0F, -1.0F, 0.0F);
                        var3.a(var32 + 0.0F, var12 + 0.0F, var33 + var24, (var30 + 0.0F) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.a(var32 + var24, var12 + 0.0F, var33 + var24, (var30 + var24) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.a(var32 + var24, var12 + 0.0F, var33 + 0.0F, (var30 + var24) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                        var3.a(var32 + 0.0F, var12 + 0.0F, var33 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                    }

                    if (var12 <= var5 + 1.0F) {
                        var3.a(var16, var17, var18, 0.8F);
                        var3.c(0.0F, 1.0F, 0.0F);
                        var3.a(var32 + 0.0F, var12 + var5 - var26, var33 + var24, (var30 + 0.0F) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.a(var32 + var24, var12 + var5 - var26, var33 + var24, (var30 + var24) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.a(var32 + var24, var12 + var5 - var26, var33 + 0.0F, (var30 + var24) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                        var3.a(var32 + 0.0F, var12 + var5 - var26, var33 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                    }

                    var3.a(var16 * 0.9F, var17 * 0.9F, var18 * 0.9F, 0.8F);
                    if (var28 > -1) {
                        var3.c(-1.0F, 0.0F, 0.0F);

                        for (int var34 = 0; var34 < var24; var34++) {
                            var3.a(var32 + var34 + 0.0F, var12 + 0.0F, var33 + var24, (var30 + var34 + 0.5F) * var41 + var37, (var31 + var24) * var41 + var39);
                            var3.a(var32 + var34 + 0.0F, var12 + var5, var33 + var24, (var30 + var34 + 0.5F) * var41 + var37, (var31 + var24) * var41 + var39);
                            var3.a(var32 + var34 + 0.0F, var12 + var5, var33 + 0.0F, (var30 + var34 + 0.5F) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                            var3.a(var32 + var34 + 0.0F, var12 + 0.0F, var33 + 0.0F, (var30 + var34 + 0.5F) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                        }
                    }

                    if (var28 <= 1) {
                        var3.c(1.0F, 0.0F, 0.0F);

                        for (int var42 = 0; var42 < var24; var42++) {
                            var3.a(
                                var32 + var42 + 1.0F - var26,
                                var12 + 0.0F,
                                var33 + var24,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + var24) * var41 + var39
                            );
                            var3.a(
                                var32 + var42 + 1.0F - var26,
                                var12 + var5,
                                var33 + var24,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + var24) * var41 + var39
                            );
                            var3.a(
                                var32 + var42 + 1.0F - var26,
                                var12 + var5,
                                var33 + 0.0F,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + 0.0F) * var41 + var39
                            );
                            var3.a(
                                var32 + var42 + 1.0F - var26,
                                var12 + 0.0F,
                                var33 + 0.0F,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + 0.0F) * var41 + var39
                            );
                        }
                    }

                    var3.a(var16 * 0.8F, var17 * 0.8F, var18 * 0.8F, 0.8F);
                    if (var29 > -1) {
                        var3.c(0.0F, 0.0F, -1.0F);

                        for (int var43 = 0; var43 < var24; var43++) {
                            var3.a(var32 + 0.0F, var12 + var5, var33 + var43 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39);
                            var3.a(var32 + var24, var12 + var5, var33 + var43 + 0.0F, (var30 + var24) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39);
                            var3.a(var32 + var24, var12 + 0.0F, var33 + var43 + 0.0F, (var30 + var24) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39);
                            var3.a(var32 + 0.0F, var12 + 0.0F, var33 + var43 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39);
                        }
                    }

                    if (var29 <= 1) {
                        var3.c(0.0F, 0.0F, 1.0F);

                        for (int var44 = 0; var44 < var24; var44++) {
                            var3.a(
                                var32 + 0.0F,
                                var12 + var5,
                                var33 + var44 + 1.0F - var26,
                                (var30 + 0.0F) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                            var3.a(
                                var32 + var24,
                                var12 + var5,
                                var33 + var44 + 1.0F - var26,
                                (var30 + var24) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                            var3.a(
                                var32 + var24,
                                var12 + 0.0F,
                                var33 + var44 + 1.0F - var26,
                                (var30 + var24) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                            var3.a(
                                var32 + 0.0F,
                                var12 + 0.0F,
                                var33 + var44 + 1.0F - var26,
                                (var30 + 0.0F) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                        }
                    }

                    var3.a();
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glEnable(2884);
    }

    public boolean a(sr var1, boolean var2) {
        byte var3 = 2;
        bpe var4 = new bpe(var1);
        bpd[] var5 = new bpd[var3];
        ArrayList var6 = null;
        int var7 = this.t.size();
        int var8 = 0;
        this.r.A.a("nearChunksSearch");

        for (int var9 = 0; var9 < var7; var9++) {
            bpd var10 = (bpd)this.t.get(var9);
            if (var10 != null) {
                if (!var2) {
                    if (var10.a((ru)var1) > 272.0F) {
                        int var11 = 0;

                        while (var11 < var3 && (var5[var11] == null || var4.a(var5[var11], var10) <= 0)) {
                            var11++;
                        }

                        if (--var11 <= 0) {
                            continue;
                        }

                        int var12 = var11;

                        while (--var12 != 0) {
                            var5[var12 - 1] = var5[var12];
                        }

                        var5[var11] = var10;
                        continue;
                    }
                } else if (!var10.l) {
                    continue;
                }

                if (var6 == null) {
                    var6 = Lists.newArrayList();
                }

                var8++;
                var6.add(var10);
                this.t.set(var9, null);
            }
        }

        this.r.A.b();
        this.r.A.a("sort");
        if (var6 != null) {
            if (var6.size() > 1) {
                Collections.sort(var6, var4);
            }

            for (int var16 = var6.size() - 1; var16 >= 0; var16--) {
                bpd var18 = (bpd)var6.get(var16);
                var18.a(var1);
                var18.q = false;
            }
        }

        this.r.A.b();
        int var17 = 0;
        this.r.A.a("rebuild");

        for (int var19 = var3 - 1; var19 >= 0; var19--) {
            bpd var22 = var5[var19];
            if (var22 != null) {
                if (!var22.l && var19 != var3 - 1) {
                    var5[var19] = null;
                    var5[0] = null;
                    break;
                }

                var5[var19].a(var1);
                var5[var19].q = false;
                var17++;
            }
        }

        this.r.A.b();
        this.r.A.a("cleanup");
        int var20 = 0;
        int var23 = 0;

        for (int var24 = this.t.size(); var20 != var24; var20++) {
            bpd var13 = (bpd)this.t.get(var20);
            if (var13 != null) {
                boolean var14 = false;

                for (int var15 = 0; var15 < var3 && !var14; var15++) {
                    if (var13 == var5[var15]) {
                        var14 = true;
                    }
                }

                if (!var14) {
                    if (var23 != var20) {
                        this.t.set(var23, var13);
                    }

                    var23++;
                }
            }
        }

        this.r.A.b();
        this.r.A.a("trim");

        while (--var20 >= var23) {
            this.t.remove(var20);
        }

        this.r.A.b();
        return var7 == var8 + var17;
    }

    public void a(bpw var1, zh var2, float var3) {
        double var4 = var2.S + (var2.s - var2.S) * var3;
        double var6 = var2.T + (var2.t - var2.T) * var3;
        double var8 = var2.U + (var2.u - var2.U) * var3;
        if (!this.N.isEmpty()) {
            cbj.c(774, 768, 1, 0);
            this.s.a(bvr.b);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            GL11.glPushMatrix();
            GL11.glPolygonOffset(-3.0F, -3.0F);
            GL11.glEnable(32823);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(3008);
            var1.b();
            var1.b(-var4, -var6, -var8);
            var1.c();
            Iterator var10 = this.N.values().iterator();

            while (var10.hasNext()) {
                nc var11 = (nc)var10.next();
                cw var12 = var11.b();
                double var13 = var12.n() - var4;
                double var15 = var12.o() - var6;
                double var17 = var12.p() - var8;
                if (var13 * var13 + var15 * var15 + var17 * var17 > 1024.0) {
                    var10.remove();
                } else {
                    aju var19 = this.r.c(var12);
                    if (var19.o() != ayc.a) {
                        bqe.a.a(var19, var12, this.P[var11.c()]);
                    }
                }
            }

            var1.a();
            var1.b(0.0, 0.0, 0.0);
            GL11.glDisable(3008);
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glDisable(32823);
            GL11.glEnable(3008);
            GL11.glDepthMask(true);
            GL11.glPopMatrix();
        }
    }

    public void a(zh var1, bbe var2, int var3, float var4) {
        if (var3 == 0 && var2.a == bbf.b) {
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
            GL11.glLineWidth(2.0F);
            GL11.glDisable(3553);
            GL11.glDepthMask(false);
            float var5 = 0.002F;
            cw var6 = var2.a();
            aju var7 = this.r.c(var6);
            if (var7.o() != ayc.a) {
                var7.a(this.r, var6);
                double var8 = var1.S + (var1.s - var1.S) * var4;
                double var10 = var1.T + (var1.t - var1.T) * var4;
                double var12 = var1.U + (var1.u - var1.U) * var4;
                a(var7.f(this.r, var6).b(var5, var5, var5).c(-var8, -var10, -var12), -1);
            }

            GL11.glDepthMask(true);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
        }
    }

    public static void a(bbd var0, int var1) {
        bpw var2 = bpw.a;
        var2.a(3);
        if (var1 != -1) {
            var2.c(var1);
        }

        var2.a(var0.a, var0.b, var0.c);
        var2.a(var0.d, var0.b, var0.c);
        var2.a(var0.d, var0.b, var0.f);
        var2.a(var0.a, var0.b, var0.f);
        var2.a(var0.a, var0.b, var0.c);
        var2.a();
        var2.a(3);
        if (var1 != -1) {
            var2.c(var1);
        }

        var2.a(var0.a, var0.e, var0.c);
        var2.a(var0.d, var0.e, var0.c);
        var2.a(var0.d, var0.e, var0.f);
        var2.a(var0.a, var0.e, var0.f);
        var2.a(var0.a, var0.e, var0.c);
        var2.a();
        var2.a(1);
        if (var1 != -1) {
            var2.c(var1);
        }

        var2.a(var0.a, var0.b, var0.c);
        var2.a(var0.a, var0.e, var0.c);
        var2.a(var0.d, var0.b, var0.c);
        var2.a(var0.d, var0.e, var0.c);
        var2.a(var0.d, var0.b, var0.f);
        var2.a(var0.d, var0.e, var0.f);
        var2.a(var0.a, var0.b, var0.f);
        var2.a(var0.a, var0.e, var0.f);
        var2.a();
    }

    private void b(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = py.a(var1, 16);
        int var8 = py.a(var2, 16);
        int var9 = py.a(var3, 16);
        int var10 = py.a(var4, 16);
        int var11 = py.a(var5, 16);
        int var12 = py.a(var6, 16);

        for (int var13 = var7; var13 <= var10; var13++) {
            int var14 = var13 % this.w;
            if (var14 < 0) {
                var14 += this.w;
            }

            for (int var15 = var8; var15 <= var11; var15++) {
                int var16 = var15 % this.x;
                if (var16 < 0) {
                    var16 += this.x;
                }

                for (int var17 = var9; var17 <= var12; var17++) {
                    int var18 = var17 % this.y;
                    if (var18 < 0) {
                        var18 += this.y;
                    }

                    int var19 = (var18 * this.x + var16) * this.w + var14;
                    bpd var20 = this.v[var19];
                    if (var20 != null && !var20.q) {
                        this.t.add(var20);
                        var20.e();
                    }
                }
            }
        }
    }

    @Override
    public void a(cw var1) {
        int var2 = var1.n();
        int var3 = var1.o();
        int var4 = var1.p();
        this.b(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public void b(cw var1) {
        int var2 = var1.n();
        int var3 = var1.o();
        int var4 = var1.p();
        this.b(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.b(var1 - 1, var2 - 1, var3 - 1, var4 + 1, var5 + 1, var6 + 1);
    }

    public void a(bsm var1, float var2) {
        for (int var3 = 0; var3 < this.v.length; var3++) {
            if (!this.v[var3].d() && (!this.v[var3].l || (var3 + this.k & 15) == 0)) {
                this.v[var3].a(var1);
            }
        }

        this.k++;
    }

    @Override
    public void a(String var1, cw var2) {
        byj var3 = (byj)this.O.get(var2);
        if (var3 != null) {
            this.A.X().b(var3);
            this.O.remove(var2);
        }

        if (var1 != null) {
            aec var4 = aec.b(var1);
            if (var4 != null) {
                this.A.r.a(var4.i());
            }

            var3 = byd.a(new bwp(var1), var2.n(), var2.o(), var2.p());
            this.O.put(var2, var3);
            this.A.X().a(var3);
        }
    }

    @Override
    public void a(String var1, double var2, double var4, double var6, float var8, float var9) {
    }

    @Override
    public void a(zh var1, String var2, double var3, double var5, double var7, float var9, float var10) {
    }

    @Override
    public void a(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        try {
            this.b(var1, var2, var4, var6, var8, var10, var12);
        } catch (Throwable var17) {
            b var15 = b.a(var17, "Exception while adding particle");
            j var16 = var15.a("Particle being added");
            var16.a("Name", var1);
            var16.a("Position", new bpq(this, var2, var4, var6));
            throw new q(var15);
        }
    }

    private bob b(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        if (this.A != null && this.A.i != null && this.A.k != null) {
            int var14 = this.A.u.aJ;
            if (var14 == 1 && this.r.r.nextInt(3) == 0) {
                var14 = 2;
            }

            double var15 = this.A.i.s - var2;
            double var17 = this.A.i.t - var4;
            double var19 = this.A.i.u - var6;
            bob var21 = null;
            if (var1.equals("hugeexplosion")) {
                this.A.k.a(var21 = new bny(this.r, var2, var4, var6, var8, var10, var12));
            } else if (var1.equals("largeexplode")) {
                this.A.k.a(var21 = new bnx(this.s, this.r, var2, var4, var6, var8, var10, var12));
            } else if (var1.equals("fireworksSpark")) {
                this.A.k.a(var21 = new bns(this.r, var2, var4, var6, var8, var10, var12, this.A.k));
            }

            if (var21 != null) {
                return var21;
            }

            double var22 = 16.0;
            if (var15 * var15 + var17 * var17 + var19 * var19 > var22 * var22) {
                return null;
            }

            if (var14 > 1) {
                return null;
            }

            if (var1.equals("bubble")) {
                var21 = new bnk(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("suspended")) {
                var21 = new boo(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("depthsuspend")) {
                var21 = new bop(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("townaura")) {
                var21 = new bop(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("crit")) {
                var21 = new bnm(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("magicCrit")) {
                var21 = new bnm(this.r, var2, var4, var6, var8, var10, var12);
                var21.b(var21.b() * 0.3F, var21.d() * 0.8F, var21.e());
                var21.g();
            } else if (var1.equals("smoke")) {
                var21 = new bok(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("mobSpell")) {
                var21 = new bom(this.r, var2, var4, var6, 0.0, 0.0, 0.0);
                var21.b((float)var8, (float)var10, (float)var12);
            } else if (var1.equals("mobSpellAmbient")) {
                var21 = new bom(this.r, var2, var4, var6, 0.0, 0.0, 0.0);
                var21.f(0.15F);
                var21.b((float)var8, (float)var10, (float)var12);
            } else if (var1.equals("spell")) {
                var21 = new bom(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("instantSpell")) {
                var21 = new bom(this.r, var2, var4, var6, var8, var10, var12);
                ((bom)var21).a(144);
            } else if (var1.equals("witchMagic")) {
                var21 = new bom(this.r, var2, var4, var6, var8, var10, var12);
                ((bom)var21).a(144);
                float var24 = this.r.r.nextFloat() * 0.5F + 0.35F;
                var21.b(1.0F * var24, 0.0F * var24, 1.0F * var24);
            } else if (var1.equals("note")) {
                var21 = new boa(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("portal")) {
                var21 = new boi(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("enchantmenttable")) {
                var21 = new bno(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("explode")) {
                var21 = new bnp(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("flame")) {
                var21 = new bnu(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("lava")) {
                var21 = new bnz(this.r, var2, var4, var6);
            } else if (var1.equals("footstep")) {
                var21 = new bnv(this.s, this.r, var2, var4, var6);
            } else if (var1.equals("splash")) {
                var21 = new bon(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("wake")) {
                var21 = new bot(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("largesmoke")) {
                var21 = new bok(this.r, var2, var4, var6, var8, var10, var12, 2.5F);
            } else if (var1.equals("cloud")) {
                var21 = new boh(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("reddust")) {
                var21 = new boj(this.r, var2, var4, var6, (float)var8, (float)var10, (float)var12);
            } else if (var1.equals("snowballpoof")) {
                var21 = new bnj(this.r, var2, var4, var6, adp.ay);
            } else if (var1.equals("dripWater")) {
                var21 = new bnn(this.r, var2, var4, var6, ayc.h);
            } else if (var1.equals("dripLava")) {
                var21 = new bnn(this.r, var2, var4, var6, ayc.i);
            } else if (var1.equals("snowshovel")) {
                var21 = new bol(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("slime")) {
                var21 = new bnj(this.r, var2, var4, var6, adp.aH);
            } else if (var1.equals("heart")) {
                var21 = new bnw(this.r, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("angryVillager")) {
                var21 = new bnw(this.r, var2, var4 + 0.5, var6, var8, var10, var12);
                var21.k(81);
                var21.b(1.0F, 1.0F, 1.0F);
            } else if (var1.equals("happyVillager")) {
                var21 = new bop(this.r, var2, var4, var6, var8, var10, var12);
                var21.k(82);
                var21.b(1.0F, 1.0F, 1.0F);
            } else if (var1.startsWith("iconcrack_")) {
                String[] var27 = var1.split("_", 3);
                int var25 = Integer.parseInt(var27[1]);
                if (var27.length > 2) {
                    int var26 = Integer.parseInt(var27[2]);
                    var21 = new bnj(this.r, var2, var4, var6, var8, var10, var12, adm.d(var25), var26);
                } else {
                    var21 = new bnj(this.r, var2, var4, var6, var8, var10, var12, adm.d(var25), 0);
                }
            } else if (var1.startsWith("blockcrack_")) {
                String[] var28 = var1.split("_", 3);
                aju var30 = aju.e(Integer.parseInt(var28[1]));
                int var32 = Integer.parseInt(var28[2]);
                var21 = new bos(this.r, var2, var4, var6, var8, var10, var12, var30, var32).a(var32);
            } else if (var1.startsWith("blockdust_")) {
                String[] var29 = var1.split("_", 3);
                aju var31 = aju.e(Integer.parseInt(var29[1]));
                int var33 = Integer.parseInt(var29[2]);
                var21 = new bor(this.r, var2, var4, var6, var8, var10, var12, var31, var33).a(var33);
            }

            if (var21 != null) {
                this.A.k.a(var21);
            }

            return var21;
        } else {
            return null;
        }
    }

    @Override
    public void a(ru var1) {
    }

    @Override
    public void b(ru var1) {
    }

    public void f() {
        bbx.b(this.z);
    }

    @Override
    public void a(int var1, cw var2, int var3) {
        Random var4 = this.r.r;
        switch (var1) {
            case 1013:
            case 1018:
                if (this.A.i != null) {
                    double var5 = var2.n() - this.A.i.s;
                    double var7 = var2.o() - this.A.i.t;
                    double var9 = var2.p() - this.A.i.u;
                    double var11 = Math.sqrt(var5 * var5 + var7 * var7 + var9 * var9);
                    double var13 = this.A.i.s;
                    double var15 = this.A.i.t;
                    double var17 = this.A.i.u;
                    if (var11 > 0.0) {
                        var13 += var5 / var11 * 2.0;
                        var15 += var7 / var11 * 2.0;
                        var17 += var9 / var11 * 2.0;
                    }

                    if (var1 == 1013) {
                        this.r.a(var13, var15, var17, "mob.wither.spawn", 1.0F, 1.0F, false);
                    } else {
                        this.r.a(var13, var15, var17, "mob.enderdragon.end", 5.0F, 1.0F, false);
                    }
                }
        }
    }

    @Override
    public void a(zh var1, int var2, cw var3, int var4) {
        Random var5 = this.r.r;
        switch (var2) {
            case 1000:
                this.r.a(var3, "random.click", 1.0F, 1.0F, false);
                break;
            case 1001:
                this.r.a(var3, "random.click", 1.0F, 1.2F, false);
                break;
            case 1002:
                this.r.a(var3, "random.bow", 1.0F, 1.2F, false);
                break;
            case 1003:
                if (Math.random() < 0.5) {
                    this.r.a(var3, "random.door_open", 1.0F, this.r.r.nextFloat() * 0.1F + 0.9F, false);
                } else {
                    this.r.a(var3, "random.door_close", 1.0F, this.r.r.nextFloat() * 0.1F + 0.9F, false);
                }
                break;
            case 1004:
                this.r.a(var3, "random.fizz", 0.5F, 2.6F + (var5.nextFloat() - var5.nextFloat()) * 0.8F, false);
                break;
            case 1005:
                if (adm.d(var4) instanceof aec) {
                    this.r.a(var3, "records." + ((aec)adm.d(var4)).a);
                } else {
                    this.r.a(var3, (String)null);
                }
                break;
            case 1007:
                this.r.a(var3, "mob.ghast.charge", 10.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1008:
                this.r.a(var3, "mob.ghast.fireball", 10.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1009:
                this.r.a(var3, "mob.ghast.fireball", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1010:
                this.r.a(var3, "mob.zombie.wood", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1011:
                this.r.a(var3, "mob.zombie.metal", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1012:
                this.r.a(var3, "mob.zombie.woodbreak", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1014:
                this.r.a(var3, "mob.wither.shoot", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1015:
                this.r.a(var3, "mob.bat.takeoff", 0.05F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1016:
                this.r.a(var3, "mob.zombie.infect", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1017:
                this.r.a(var3, "mob.zombie.unfect", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1020:
                this.r.a(var3, "random.anvil_break", 1.0F, this.r.r.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1021:
                this.r.a(var3, "random.anvil_use", 1.0F, this.r.r.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1022:
                this.r.a(var3, "random.anvil_land", 0.3F, this.r.r.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2000:
                int var34 = var4 % 3 - 1;
                int var8 = var4 / 3 % 3 - 1;
                double var36 = var3.n() + var34 * 0.6 + 0.5;
                double var38 = var3.o() + 0.5;
                double var40 = var3.p() + var8 * 0.6 + 0.5;

                for (int var44 = 0; var44 < 10; var44++) {
                    double var45 = var5.nextDouble() * 0.2 + 0.01;
                    double var46 = var36 + var34 * 0.01 + (var5.nextDouble() - 0.5) * var8 * 0.5;
                    double var50 = var38 + (var5.nextDouble() - 0.5) * 0.5;
                    double var53 = var40 + var8 * 0.01 + (var5.nextDouble() - 0.5) * var34 * 0.5;
                    double var56 = var34 * var45 + var5.nextGaussian() * 0.01;
                    double var58 = -0.03 + var5.nextGaussian() * 0.01;
                    double var60 = var8 * var45 + var5.nextGaussian() * 0.01;
                    this.a("smoke", var46, var50, var53, var56, var58, var60);
                }
                break;
            case 2001:
                aju var32 = aju.e(var4 & 4095);
                if (var32.o() != ayc.a) {
                    this.A
                        .X()
                        .a(new byd(new bwp(var32.H.a()), (var32.H.c() + 1.0F) / 2.0F, var32.H.d() * 0.8F, var3.n() + 0.5F, var3.o() + 0.5F, var3.p() + 0.5F));
                }

                this.A.k.a(var3, var32, var4 >> 12 & 0xFF);
                break;
            case 2002:
                double var33 = var3.n();
                double var35 = var3.o();
                double var37 = var3.p();
                String var39 = "iconcrack_" + adm.b(adp.bn) + "_" + var4;

                for (int var42 = 0; var42 < 8; var42++) {
                    this.a(var39, var33, var35, var37, var5.nextGaussian() * 0.15, var5.nextDouble() * 0.2, var5.nextGaussian() * 0.15);
                }

                int var43 = adp.bn.h(var4);
                float var15 = (var43 >> 16 & 0xFF) / 255.0F;
                float var16 = (var43 >> 8 & 0xFF) / 255.0F;
                float var17 = (var43 >> 0 & 0xFF) / 255.0F;
                String var18 = "spell";
                if (adp.bn.i(var4)) {
                    var18 = "instantSpell";
                }

                for (int var48 = 0; var48 < 100; var48++) {
                    double var49 = var5.nextDouble() * 4.0;
                    double var52 = var5.nextDouble() * Math.PI * 2.0;
                    double var55 = Math.cos(var52) * var49;
                    double var57 = 0.01 + var5.nextDouble() * 0.5;
                    double var59 = Math.sin(var52) * var49;
                    bob var61 = this.b(var18, var33 + var55 * 0.1, var35 + 0.3, var37 + var59 * 0.1, var55, var57, var59);
                    if (var61 != null) {
                        float var31 = 0.75F + var5.nextFloat() * 0.25F;
                        var61.b(var15 * var31, var16 * var31, var17 * var31);
                        var61.a((float)var49);
                    }
                }

                this.r.a(var3, "game.potion.smash", 1.0F, this.r.r.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double var7 = var3.n() + 0.5;
                double var9 = var3.o();
                double var11 = var3.p() + 0.5;
                String var13 = "iconcrack_" + adm.b(adp.bv);

                for (int var14 = 0; var14 < 8; var14++) {
                    this.a(var13, var7, var9, var11, var5.nextGaussian() * 0.15, var5.nextDouble() * 0.2, var5.nextGaussian() * 0.15);
                }

                for (double var41 = 0.0; var41 < Math.PI * 2; var41 += Math.PI / 20) {
                    this.a(
                        "portal", var7 + Math.cos(var41) * 5.0, var9 - 0.4, var11 + Math.sin(var41) * 5.0, Math.cos(var41) * -5.0, 0.0, Math.sin(var41) * -5.0
                    );
                    this.a(
                        "portal", var7 + Math.cos(var41) * 5.0, var9 - 0.4, var11 + Math.sin(var41) * 5.0, Math.cos(var41) * -7.0, 0.0, Math.sin(var41) * -7.0
                    );
                }
                break;
            case 2004:
                for (int var47 = 0; var47 < 20; var47++) {
                    double var20 = var3.n() + 0.5 + (this.r.r.nextFloat() - 0.5) * 2.0;
                    double var51 = var3.o() + 0.5 + (this.r.r.nextFloat() - 0.5) * 2.0;
                    double var54 = var3.p() + 0.5 + (this.r.r.nextFloat() - 0.5) * 2.0;
                    this.r.a("smoke", var20, var51, var54, 0.0, 0.0, 0.0);
                    this.r.a("flame", var20, var51, var54, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                acu.a(this.r, var3, var4);
                break;
            case 2006:
                aju var6 = this.r.c(var3);
                if (var6.o() != ayc.a) {
                    double var19 = Math.min(0.2F + var4 / 15.0F, 10.0F);
                    if (var19 > 2.5) {
                        var19 = 2.5;
                    }

                    int var21 = (int)(150.0 * var19);

                    for (int var22 = 0; var22 < var21; var22++) {
                        float var23 = py.a(var5, 0.0F, (float) (Math.PI * 2));
                        double var24 = py.a(var5, 0.75F, 1.0F);
                        double var26 = 0.2F + var19 / 100.0;
                        double var28 = py.b(var23) * 0.2F * var24 * var24 * (var19 + 0.2);
                        double var30 = py.a(var23) * 0.2F * var24 * var24 * (var19 + 0.2);
                        this.r.a("blockdust_" + aju.b(var6) + "_" + this.r.g(var3), var3.n() + 0.5F, var3.o() + 1.0F, var3.p() + 0.5F, var28, var26, var30);
                    }
                }
        }
    }

    @Override
    public void b(int var1, cw var2, int var3) {
        if (var3 >= 0 && var3 < 10) {
            nc var4 = (nc)this.N.get(var1);
            if (var4 == null || var4.b().n() != var2.n() || var4.b().o() != var2.o() || var4.b().p() != var2.p()) {
                var4 = new nc(var1, var2);
                this.N.put(var1, var4);
            }

            var4.a(var3);
            var4.b(this.D);
        } else {
            this.N.remove(var1);
        }
    }

    public void a(qv var1) {
        this.P = new qu[10];

        for (int var2 = 0; var2 < this.P.length; var2++) {
            this.P[var2] = var1.a("destroy_stage_" + var2);
        }
    }
}

