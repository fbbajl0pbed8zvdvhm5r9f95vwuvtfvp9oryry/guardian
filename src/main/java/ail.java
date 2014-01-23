import java.util.Random;

public class ail {
    protected ahn a;
    protected Random b;
    protected cw c;
    protected asr d = new asn(4);
    protected asr e = new atm(ajz.m, 7);
    protected asr f = new atm(ajz.n, 6);
    protected asr g = new ath(ajz.d, 32);
    protected asr h = new ath(ajz.n, 32);
    protected asr i = new ath(ajz.b, 1, 32);
    protected asr j = new ath(ajz.b, 3, 32);
    protected asr k = new ath(ajz.b, 5, 32);
    protected asr l = new ath(ajz.q, 16);
    protected asr m = new ath(ajz.p, 8);
    protected asr n = new ath(ajz.o, 8);
    protected asr o = new ath(ajz.ax, 7);
    protected asr p = new ath(ajz.ag, 7);
    protected asr q = new ath(ajz.x, 6);
    protected ass r = new ass(ajz.N);
    protected asr s = new ass(ajz.P);
    protected asr t = new ass(ajz.Q);
    protected asr u = new asx();
    protected asr v = new atk();
    protected asr w = new asl();
    protected asr x = new ajk();
    protected int y;
    protected int z;
    protected int A = 2;
    protected int B = 1;
    protected int C;
    protected int D;
    protected int E;
    protected int F;
    protected int G = 1;
    protected int H = 3;
    protected int I = 1;
    protected int J;
    public boolean K = true;

    public void a(ahn var1, Random var2, aif var3, cw var4) {
        if (this.a != null) {
            throw new RuntimeException("Already decorating");
        }

        this.a = var1;
        this.b = var2;
        this.c = var4;
        this.a(var3);
        this.a = null;
        this.b = null;
    }

    protected void a(aif var1) {
        this.a();

        for (int var2 = 0; var2 < this.H; var2++) {
            int var3 = this.b.nextInt(16) + 8;
            int var4 = this.b.nextInt(16) + 8;
            this.e.a(this.a, this.b, this.a.q(this.c.a(var3, 0, var4)));
        }

        for (int var10 = 0; var10 < this.I; var10++) {
            int var13 = this.b.nextInt(16) + 8;
            int var30 = this.b.nextInt(16) + 8;
            this.d.a(this.a, this.b, this.a.q(this.c.a(var13, 0, var30)));
        }

        for (int var11 = 0; var11 < this.G; var11++) {
            int var14 = this.b.nextInt(16) + 8;
            int var31 = this.b.nextInt(16) + 8;
            this.f.a(this.a, this.b, this.a.q(this.c.a(var14, 0, var31)));
        }

        int var12 = this.z;
        if (this.b.nextInt(10) == 0) {
            var12++;
        }

        for (int var15 = 0; var15 < var12; var15++) {
            int var32 = this.b.nextInt(16) + 8;
            int var5 = this.b.nextInt(16) + 8;
            asf var6 = var1.a(this.b);
            var6.e();
            cw var7 = this.a.m(this.c.a(var32, 0, var5));
            if (var6.a(this.a, this.b, var7)) {
                var6.b(this.a, this.b, var7);
            }
        }

        for (int var16 = 0; var16 < this.J; var16++) {
            int var33 = this.b.nextInt(16) + 8;
            int var48 = this.b.nextInt(16) + 8;
            this.u.a(this.a, this.b, this.a.m(this.c.a(var33, 0, var48)));
        }

        for (int var17 = 0; var17 < this.A; var17++) {
            int var34 = this.b.nextInt(16) + 8;
            int var49 = this.b.nextInt(16) + 8;
            int var61 = this.b.nextInt(this.a.m(this.c.a(var34, 0, var49)).o() + 32);
            cw var70 = this.c.a(var34, var61, var49);
            String var8 = var1.a(this.b, var70);
            alt var9 = alt.e(var8);
            if (var9.o() != ayc.a) {
                this.r.a(var9, alt.f(var8));
                this.r.a(this.a, this.b, var70);
            }
        }

        for (int var18 = 0; var18 < this.B; var18++) {
            int var35 = this.b.nextInt(16) + 8;
            int var50 = this.b.nextInt(16) + 8;
            int var62 = this.b.nextInt(this.a.m(this.c.a(var35, 0, var50)).o() * 2);
            var1.b(this.b).a(this.a, this.b, this.c.a(var35, var62, var50));
        }

        for (int var19 = 0; var19 < this.C; var19++) {
            int var36 = this.b.nextInt(16) + 8;
            int var51 = this.b.nextInt(16) + 8;
            int var63 = this.b.nextInt(this.a.m(this.c.a(var36, 0, var51)).o() * 2);
            new aso(ajz.I).a(this.a, this.b, this.c.a(var36, var63, var51));
        }

        for (int var20 = 0; var20 < this.y; var20++) {
            int var37 = this.b.nextInt(16) + 8;
            int var52 = this.b.nextInt(16) + 8;
            int var64 = this.b.nextInt(this.a.m(this.c.a(var37, 0, var52)).o() * 2);
            cw var71 = this.c.a(var37, var64, var52);

            while (var71.o() > 0) {
                cw var73 = var71.b();
                if (!this.a.d(var73)) {
                    break;
                }

                var71 = var73;
            }

            this.x.a(this.a, this.b, var71);
        }

        for (int var21 = 0; var21 < this.D; var21++) {
            if (this.b.nextInt(4) == 0) {
                int var38 = this.b.nextInt(16) + 8;
                int var53 = this.b.nextInt(16) + 8;
                cw var65 = this.a.m(this.c.a(var38, 0, var53));
                this.s.a(this.a, this.b, var65);
            }

            if (this.b.nextInt(8) == 0) {
                int var39 = this.b.nextInt(16) + 8;
                int var54 = this.b.nextInt(16) + 8;
                int var66 = this.b.nextInt(this.a.m(this.c.a(var39, 0, var54)).o() * 2);
                cw var72 = this.c.a(var39, var66, var54);
                this.t.a(this.a, this.b, var72);
            }
        }

        if (this.b.nextInt(4) == 0) {
            int var22 = this.b.nextInt(16) + 8;
            int var40 = this.b.nextInt(16) + 8;
            int var55 = this.b.nextInt(this.a.m(this.c.a(var22, 0, var40)).o() * 2);
            this.s.a(this.a, this.b, this.c.a(var22, var55, var40));
        }

        if (this.b.nextInt(8) == 0) {
            int var23 = this.b.nextInt(16) + 8;
            int var41 = this.b.nextInt(16) + 8;
            int var56 = this.b.nextInt(this.a.m(this.c.a(var23, 0, var41)).o() * 2);
            this.t.a(this.a, this.b, this.c.a(var23, var56, var41));
        }

        for (int var24 = 0; var24 < this.E; var24++) {
            int var42 = this.b.nextInt(16) + 8;
            int var57 = this.b.nextInt(16) + 8;
            int var67 = this.b.nextInt(this.a.m(this.c.a(var42, 0, var57)).o() * 2);
            this.v.a(this.a, this.b, this.c.a(var42, var67, var57));
        }

        for (int var25 = 0; var25 < 10; var25++) {
            int var43 = this.b.nextInt(16) + 8;
            int var58 = this.b.nextInt(16) + 8;
            int var68 = this.b.nextInt(this.a.m(this.c.a(var43, 0, var58)).o() * 2);
            this.v.a(this.a, this.b, this.c.a(var43, var68, var58));
        }

        if (this.b.nextInt(32) == 0) {
            int var26 = this.b.nextInt(16) + 8;
            int var44 = this.b.nextInt(16) + 8;
            int var59 = this.b.nextInt(this.a.m(this.c.a(var26, 0, var44)).o() * 2);
            new atj().a(this.a, this.b, this.c.a(var26, var59, var44));
        }

        for (int var27 = 0; var27 < this.F; var27++) {
            int var45 = this.b.nextInt(16) + 8;
            int var60 = this.b.nextInt(16) + 8;
            int var69 = this.b.nextInt(this.a.m(this.c.a(var45, 0, var60)).o() * 2);
            this.w.a(this.a, this.b, this.c.a(var45, var69, var60));
        }

        if (this.K) {
            for (int var28 = 0; var28 < 50; var28++) {
                cw var46 = this.c.a(this.b.nextInt(16) + 8, this.b.nextInt(this.b.nextInt(248) + 8), this.b.nextInt(16) + 8);
                new atp(ajz.i).a(this.a, this.b, var46);
            }

            for (int var29 = 0; var29 < 20; var29++) {
                cw var47 = this.c.a(this.b.nextInt(16) + 8, this.b.nextInt(this.b.nextInt(this.b.nextInt(240) + 8) + 8), this.b.nextInt(16) + 8);
                new atp(ajz.k).a(this.a, this.b, var47);
            }
        }
    }

    protected void a(int var1, asr var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            cw var6 = this.c.a(this.b.nextInt(16), this.b.nextInt(var4 - var3) + var3, this.b.nextInt(16));
            var2.a(this.a, this.b, var6);
        }
    }

    protected void b(int var1, asr var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            cw var6 = this.c.a(this.b.nextInt(16), this.b.nextInt(var4) + this.b.nextInt(var4) + var3 - var4, this.b.nextInt(16));
            var2.a(this.a, this.b, var6);
        }
    }

    protected void a() {
        this.a(10, this.g, 0, 256);
        this.a(8, this.h, 0, 256);
        this.a(10, this.j, 0, 80);
        this.a(10, this.i, 0, 80);
        this.a(10, this.k, 0, 80);
        this.a(20, this.l, 0, 128);
        this.a(20, this.m, 0, 64);
        this.a(2, this.n, 0, 32);
        this.a(8, this.o, 0, 16);
        this.a(1, this.p, 0, 16);
        this.b(1, this.q, 16, 16);
    }
}

