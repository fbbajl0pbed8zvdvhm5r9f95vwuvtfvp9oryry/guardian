import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = wv.class))
public class wz extends ss implements wv, ww, yc {
    public double a;
    public double b;
    public double bm;
    public double[][] bn = new double[64][3];
    public int bo = -1;
    public wx[] bp;
    public wx bq;
    public wx br;
    public wx bs;
    public wx bt;
    public wx bu;
    public wx bv;
    public wx bw;
    public float bx;
    public float by;
    public boolean bz;
    public boolean bA;
    private ru bD;
    public int bB;
    public wy bC;

    public wz(ahn var1) {
        super(var1);
        this.bp = new wx[]{
            this.bq = new wx(this, "head", 6.0F, 6.0F),
            this.br = new wx(this, "body", 8.0F, 8.0F),
            this.bs = new wx(this, "tail", 4.0F, 4.0F),
            this.bt = new wx(this, "tail", 4.0F, 4.0F),
            this.bu = new wx(this, "tail", 4.0F, 4.0F),
            this.bv = new wx(this, "wing", 4.0F, 4.0F),
            this.bw = new wx(this, "wing", 4.0F, 4.0F)
        };
        this.f(this.bb());
        this.a((float)16.0F, 8.0F);
        this.X = true;
        this.ae = true;
        this.b = 100.0;
        this.ak = true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(200.0);
    }

    @Override
    protected void c() {
        super.c();
    }

    public double[] b(int var1, float var2) {
        if (this.aU() <= 0.0F) {
            var2 = 0.0F;
        }

        var2 = 1.0F - var2;
        int var3 = this.bo - var1 * 1 & 63;
        int var4 = this.bo - var1 * 1 - 1 & 63;
        double[] var5 = new double[3];
        double var6 = this.bn[var3][0];
        double var8 = py.g(this.bn[var4][0] - var6);
        var5[0] = var6 + var8 * var2;
        var6 = this.bn[var3][1];
        var8 = this.bn[var4][1] - var6;
        var5[1] = var6 + var8 * var2;
        var5[2] = this.bn[var3][2] + (this.bn[var4][2] - this.bn[var3][2]) * var2;
        return var5;
    }

    @Override
    public void e() {
        if (this.o.C) {
            float var1 = py.b(this.by * (float) Math.PI * 2.0F);
            float var2 = py.b(this.bx * (float) Math.PI * 2.0F);
            if (var2 <= -0.3F && var1 >= -0.3F) {
                this.o.a(this.s, this.t, this.u, "mob.enderdragon.wings", 5.0F, 0.8F + this.Z.nextFloat() * 0.3F, false);
            }
        }

        this.bx = this.by;
        if (this.aU() <= 0.0F) {
            float var29 = (this.Z.nextFloat() - 0.5F) * 8.0F;
            float var34 = (this.Z.nextFloat() - 0.5F) * 4.0F;
            float var35 = (this.Z.nextFloat() - 0.5F) * 8.0F;
            this.o.a("largeexplode", this.s + var29, this.t + 2.0 + var34, this.u + var35, 0.0, 0.0, 0.0);
        } else {
            this.bQ();
            float var27 = 0.2F / (py.a(this.v * this.v + this.x * this.x) * 10.0F + 1.0F);
            var27 *= (float)Math.pow(2.0, this.w);
            if (this.bA) {
                this.by += var27 * 0.5F;
            } else {
                this.by += var27;
            }

            this.y = py.g(this.y);
            if (this.bo < 0) {
                for (int var30 = 0; var30 < this.bn.length; var30++) {
                    this.bn[var30][0] = this.y;
                    this.bn[var30][1] = this.t;
                }
            }

            if (++this.bo == this.bn.length) {
                this.bo = 0;
            }

            this.bn[this.bo][0] = this.y;
            this.bn[this.bo][1] = this.t;
            if (this.o.C) {
                if (this.bg > 0) {
                    double var31 = this.s + (this.bh - this.s) / this.bg;
                    double var4 = this.t + (this.bi - this.t) / this.bg;
                    double var6 = this.u + (this.bj - this.u) / this.bg;
                    double var8 = py.g(this.bk - this.y);
                    this.y = (float)(this.y + var8 / this.bg);
                    this.z = (float)(this.z + (this.bl - this.z) / this.bg);
                    this.bg--;
                    this.b(var31, var4, var6);
                    this.b(this.y, this.z);
                }
            } else {
                double var32 = this.a - this.s;
                double var36 = this.b - this.t;
                double var39 = this.bm - this.u;
                double var41 = var32 * var32 + var36 * var36 + var39 * var39;
                if (this.bD != null) {
                    this.a = this.bD.s;
                    this.bm = this.bD.u;
                    double var10 = this.a - this.s;
                    double var12 = this.bm - this.u;
                    double var14 = Math.sqrt(var10 * var10 + var12 * var12);
                    double var16 = 0.4F + var14 / 80.0 - 1.0;
                    if (var16 > 10.0) {
                        var16 = 10.0;
                    }

                    this.b = this.bD.C.b + var16;
                } else {
                    this.a = this.a + this.Z.nextGaussian() * 2.0;
                    this.bm = this.bm + this.Z.nextGaussian() * 2.0;
                }

                if (this.bz || var41 < 100.0 || var41 > 22500.0 || this.E || this.F) {
                    this.bR();
                }

                var36 /= py.a(var32 * var32 + var39 * var39);
                float var44 = 0.6F;
                if (var36 < -var44) {
                    var36 = -var44;
                }

                if (var36 > var44) {
                    var36 = var44;
                }

                this.w += var36 * 0.1F;
                this.y = py.g(this.y);
                double var11 = 180.0 - Math.atan2(var32, var39) * 180.0 / (float) Math.PI;
                double var13 = py.g(var11 - this.y);
                if (var13 > 50.0) {
                    var13 = 50.0;
                }

                if (var13 < -50.0) {
                    var13 = -50.0;
                }

                bbg var15 = new bbg(this.a - this.s, this.b - this.t, this.bm - this.u).a();
                double var53 = -py.b(this.y * (float) Math.PI / 180.0F);
                bbg var18 = new bbg(py.a(this.y * (float) Math.PI / 180.0F), this.w, var53).a();
                float var19 = ((float)var18.b(var15) + 0.5F) / 1.5F;
                if (var19 < 0.0F) {
                    var19 = 0.0F;
                }

                this.bf *= 0.8F;
                float var20 = py.a(this.v * this.v + this.x * this.x) * 1.0F + 1.0F;
                double var21 = Math.sqrt(this.v * this.v + this.x * this.x) * 1.0 + 1.0;
                if (var21 > 40.0) {
                    var21 = 40.0;
                }

                this.bf = (float)(this.bf + var13 * (0.7F / var21 / var20));
                this.y = this.y + this.bf * 0.1F;
                float var23 = (float)(2.0 / (var21 + 1.0));
                float var24 = 0.06F;
                this.a(0.0F, -1.0F, var24 * (var19 * var23 + (1.0F - var23)));
                if (this.bA) {
                    this.d(this.v * 0.8F, this.w * 0.8F, this.x * 0.8F);
                } else {
                    this.d(this.v, this.w, this.x);
                }

                bbg var25 = new bbg(this.v, this.w, this.x).a();
                float var26 = ((float)var25.b(var18) + 1.0F) / 2.0F;
                var26 = 0.8F + 0.15F * var26;
                this.v *= var26;
                this.x *= var26;
                this.w *= 0.91F;
            }

            this.aM = this.y;
            this.bq.M = this.bq.N = 3.0F;
            this.bs.M = this.bs.N = 2.0F;
            this.bt.M = this.bt.N = 2.0F;
            this.bu.M = this.bu.N = 2.0F;
            this.br.N = 3.0F;
            this.br.M = 5.0F;
            this.bv.N = 2.0F;
            this.bv.M = 4.0F;
            this.bw.N = 3.0F;
            this.bw.M = 4.0F;
            float var33 = (float)(this.b(5, 1.0F)[1] - this.b(10, 1.0F)[1]) * 10.0F / 180.0F * (float) Math.PI;
            float var3 = py.b(var33);
            float var38 = -py.a(var33);
            float var5 = this.y * (float) Math.PI / 180.0F;
            float var40 = py.a(var5);
            float var7 = py.b(var5);
            this.br.m_();
            this.br.b(this.s + var40 * 0.5F, this.t, this.u - var7 * 0.5F, 0.0F, 0.0F);
            this.bv.m_();
            this.bv.b(this.s + var7 * 4.5F, this.t + 2.0, this.u + var40 * 4.5F, 0.0F, 0.0F);
            this.bw.m_();
            this.bw.b(this.s - var7 * 4.5F, this.t + 2.0, this.u - var40 * 4.5F, 0.0F, 0.0F);
            if (!this.o.C && this.ax == 0) {
                this.a(this.o.b(this, this.bv.C.b(4.0, 2.0, 4.0).c(0.0, -2.0, 0.0)));
                this.a(this.o.b(this, this.bw.C.b(4.0, 2.0, 4.0).c(0.0, -2.0, 0.0)));
                this.b(this.o.b(this, this.bq.C.b(1.0, 1.0, 1.0)));
            }

            double[] var42 = this.b(5, 1.0F);
            double[] var9 = this.b(0, 1.0F);
            float var45 = py.a(this.y * (float) Math.PI / 180.0F - this.bf * 0.01F);
            float var47 = py.b(this.y * (float) Math.PI / 180.0F - this.bf * 0.01F);
            this.bq.m_();
            this.bq.b(this.s + var45 * 5.5F * var3, this.t + (var9[1] - var42[1]) * 1.0 + var38 * 5.5F, this.u - var47 * 5.5F * var3, 0.0F, 0.0F);

            for (int var43 = 0; var43 < 3; var43++) {
                wx var46 = null;
                if (var43 == 0) {
                    var46 = this.bs;
                }

                if (var43 == 1) {
                    var46 = this.bt;
                }

                if (var43 == 2) {
                    var46 = this.bu;
                }

                double[] var48 = this.b(12 + var43 * 2, 1.0F);
                float var49 = this.y * (float) Math.PI / 180.0F + this.b(var48[0] - var42[0]) * (float) Math.PI / 180.0F * 1.0F;
                float var50 = py.a(var49);
                float var51 = py.b(var49);
                float var52 = 1.5F;
                float var54 = (var43 + 1) * 2.0F;
                var46.m_();
                var46.b(
                    this.s - (var40 * var52 + var50 * var54) * var3,
                    this.t + (var48[1] - var42[1]) * 1.0 - (var54 + var52) * var38 + 1.5,
                    this.u + (var7 * var52 + var51 * var54) * var3,
                    0.0F,
                    0.0F
                );
            }

            if (!this.o.C) {
                this.bA = this.a(this.bq.C) | this.a(this.br.C);
            }
        }
    }

    private void bQ() {
        if (this.bC != null) {
            if (this.bC.K) {
                if (!this.o.C) {
                    this.a(this.bq, ri.a((ahi)null), 10.0F);
                }

                this.bC = null;
            } else if (this.aa % 10 == 0 && this.aU() < this.bb()) {
                this.f(this.aU() + 1.0F);
            }
        }

        if (this.Z.nextInt(10) == 0) {
            float var1 = 32.0F;
            List var2 = this.o.a(wy.class, this.C.b(var1, var1, var1));
            wy var3 = null;
            double var4 = Double.MAX_VALUE;

            for (wy var7 : var2) {
                double var8 = var7.f(this);
                if (var8 < var4) {
                    var4 = var8;
                    var3 = var7;
                }
            }

            this.bC = var3;
        }
    }

    private void a(List var1) {
        double var2 = (this.br.C.a + this.br.C.d) / 2.0;
        double var4 = (this.br.C.c + this.br.C.f) / 2.0;

        for (ru var7 : var1) {
            if (var7 instanceof sr) {
                double var8 = var7.s - var2;
                double var10 = var7.u - var4;
                double var12 = var8 * var8 + var10 * var10;
                var7.g(var8 / var12 * 4.0, 0.2F, var10 / var12 * 4.0);
            }
        }
    }

    private void b(List var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            ru var3 = (ru)var1.get(var2);
            if (var3 instanceof sr) {
                var3.a(ri.a(this), 10.0F);
            }
        }
    }

    private void bR() {
        this.bz = false;
        if (this.Z.nextInt(2) == 0 && !this.o.i.isEmpty()) {
            this.bD = (ru)this.o.i.get(this.Z.nextInt(this.o.i.size()));
        } else {
            boolean var1;
            do {
                this.a = 0.0;
                this.b = 70.0F + this.Z.nextFloat() * 50.0F;
                this.bm = 0.0;
                this.a = this.a + (this.Z.nextFloat() * 120.0F - 60.0F);
                this.bm = this.bm + (this.Z.nextFloat() * 120.0F - 60.0F);
                double var2 = this.s - this.a;
                double var4 = this.t - this.b;
                double var6 = this.u - this.bm;
                var1 = var2 * var2 + var4 * var4 + var6 * var6 > 100.0;
            } while (!var1);

            this.bD = null;
        }
    }

    private float b(double var1) {
        return (float)py.g(var1);
    }

    private boolean a(bbd var1) {
        int var2 = py.c(var1.a);
        int var3 = py.c(var1.b);
        int var4 = py.c(var1.c);
        int var5 = py.c(var1.d);
        int var6 = py.c(var1.e);
        int var7 = py.c(var1.f);
        boolean var8 = false;
        boolean var9 = false;

        for (int var10 = var2; var10 <= var5; var10++) {
            for (int var11 = var3; var11 <= var6; var11++) {
                for (int var12 = var4; var12 <= var7; var12++) {
                    aju var13 = this.o.c(new cw(var10, var11, var12));
                    if (var13.o() != ayc.a) {
                        if (var13 != ajz.Z && var13 != ajz.bs && var13 != ajz.h && this.o.P().b("mobGriefing")) {
                            var9 = this.o.h(new cw(var10, var11, var12)) || var9;
                        } else {
                            var8 = true;
                        }
                    }
                }
            }
        }

        if (var9) {
            double var16 = var1.a + (var1.d - var1.a) * this.Z.nextFloat();
            double var17 = var1.b + (var1.e - var1.b) * this.Z.nextFloat();
            double var14 = var1.c + (var1.f - var1.c) * this.Z.nextFloat();
            this.o.a("largeexplode", var16, var17, var14, 0.0, 0.0, 0.0);
        }

        return var8;
    }

    @Override
    public boolean a(wx var1, ri var2, float var3) {
        if (var1 != this.bq) {
            var3 = var3 / 4.0F + 1.0F;
        }

        float var4 = this.y * (float) Math.PI / 180.0F;
        float var5 = py.a(var4);
        float var6 = py.b(var4);
        this.a = this.s + var5 * 5.0F + (this.Z.nextFloat() - 0.5F) * 2.0F;
        this.b = this.t + this.Z.nextFloat() * 3.0F + 1.0;
        this.bm = this.u - var6 * 5.0F + (this.Z.nextFloat() - 0.5F) * 2.0F;
        this.bD = null;
        if (var2.j() instanceof zh || var2.c()) {
            this.e(var2, var3);
        }

        return true;
    }

    @Override
    public boolean a(ri var1, float var2) {
        return false;
    }

    protected boolean e(ri var1, float var2) {
        return super.a(var1, var2);
    }

    @Override
    protected void aH() {
        this.bB++;
        if (this.bB >= 180 && this.bB <= 200) {
            float var1 = (this.Z.nextFloat() - 0.5F) * 8.0F;
            float var2 = (this.Z.nextFloat() - 0.5F) * 4.0F;
            float var3 = (this.Z.nextFloat() - 0.5F) * 8.0F;
            this.o.a("hugeexplosion", this.s + var1, this.t + 2.0 + var2, this.u + var3, 0.0, 0.0, 0.0);
        }

        if (!this.o.C) {
            if (this.bB > 150 && this.bB % 5 == 0) {
                int var4 = 1000;

                while (var4 > 0) {
                    int var6 = sm.a(var4);
                    var4 -= var6;
                    this.o.d(new sm(this.o, this.s, this.t, this.u, var6));
                }
            }

            if (this.bB == 1) {
                this.o.a(1018, new cw(this), 0);
            }
        }

        this.d(0.0, 0.1F, 0.0);
        this.aM = this.y += 20.0F;
        if (this.bB == 200 && !this.o.C) {
            int var5 = 2000;

            while (var5 > 0) {
                int var7 = sm.a(var5);
                var5 -= var7;
                this.o.d(new sm(this.o, this.s, this.t, this.u, var7));
            }

            this.a(new cw(this.s, 64.0, this.u));
            this.E();
        }
    }

    private void a(cw var1) {
        alk.a = true;
        byte var2 = 4;
        double var3 = 12.25;
        double var5 = 6.25;

        for (int var7 = -1; var7 <= 32; var7++) {
            for (int var8 = -4; var8 <= 4; var8++) {
                for (int var9 = -4; var9 <= 4; var9++) {
                    double var10 = var8 * var8 + var9 * var9;
                    if (!(var10 > 12.25)) {
                        cw var12 = var1.a(var8, var7, var9);
                        if (var7 < 0) {
                            if (var10 <= 6.25) {
                                this.o.b(var12, ajz.h);
                            }
                        } else if (var7 > 0) {
                            this.o.b(var12, ajz.a);
                        } else if (var10 > 6.25) {
                            this.o.b(var12, ajz.h);
                        } else {
                            this.o.b(var12, ajz.bq);
                        }
                    }
                }
            }
        }

        this.o.b(var1, ajz.h);
        this.o.b(var1.a(), ajz.h);
        cw var13 = var1.b(2);
        this.o.b(var13, ajz.h);
        this.o.b(var13.e(), ajz.aa);
        this.o.b(var13.f(), ajz.aa);
        this.o.b(var13.c(), ajz.aa);
        this.o.b(var13.d(), ajz.aa);
        this.o.b(var1.b(3), ajz.h);
        this.o.b(var1.b(4), ajz.bt);
        alk.a = false;
    }

    @Override
    protected void y() {
    }

    @Override
    public ru[] au() {
        return this.bp;
    }

    @Override
    public boolean U() {
        return false;
    }

    @Override
    public ahn a() {
        return this.o;
    }

    @Override
    protected String v() {
        return "mob.enderdragon.growl";
    }

    @Override
    protected String aV() {
        return "mob.enderdragon.hit";
    }

    @Override
    protected float bi() {
        return 5.0F;
    }
}

