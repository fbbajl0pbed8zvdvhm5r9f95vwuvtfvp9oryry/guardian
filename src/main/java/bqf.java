import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bqf {
    public ahw a;
    protected qu b;
    protected boolean c;
    protected boolean d;
    protected boolean e;
    public static boolean f = true;
    public boolean g = true;
    private boolean t = false;
    protected double h;
    protected double i;
    protected double j;
    protected double k;
    protected double l;
    protected double m;
    private boolean u;
    private boolean v;
    private final bby w;
    private boolean x;
    private int y;
    private int z;
    private int A;
    private int B;
    private float C;
    private float D;
    private float E;
    private float F;
    private float G;
    private float H;
    private float I;
    private float J;
    private float K;
    private float L;
    private float M;
    private float N;
    protected int n;
    protected int o;
    protected int p;
    protected int q;
    protected int r;
    protected int s;

    public bqf(ahw var1) {
        this.a = var1;
        this.d = false;
        this.c = false;
        this.w = bby.B();
    }

    public bqf() {
        this.w = bby.B();
    }

    public void a(ahw var1) {
        this.a = var1;
    }

    public void a(qu var1) {
        this.b = var1;
    }

    public void a() {
        this.b = null;
    }

    public boolean b() {
        return this.b != null;
    }

    public void a(double var1, double var3, double var5, double var7, double var9, double var11) {
        if (!this.u) {
            this.h = var1;
            this.i = var7;
            this.j = var3;
            this.k = var9;
            this.l = var5;
            this.m = var11;
            this.v = this.w.u.j >= 2 && (this.h > 0.0 || this.i < 1.0 || this.j > 0.0 || this.k < 1.0 || this.l > 0.0 || this.m < 1.0);
        }
    }

    public void a(aju var1) {
        if (!this.u) {
            this.h = var1.x();
            this.i = var1.y();
            this.j = var1.z();
            this.k = var1.A();
            this.l = var1.B();
            this.m = var1.C();
            this.v = this.w.u.j >= 2 && (this.h > 0.0 || this.i < 1.0 || this.j > 0.0 || this.k < 1.0 || this.l > 0.0 || this.m < 1.0);
        }
    }

    public void b(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.h = var1;
        this.i = var7;
        this.j = var3;
        this.k = var9;
        this.l = var5;
        this.m = var11;
        this.u = true;
        this.v = this.w.u.j >= 2 && (this.h > 0.0 || this.i < 1.0 || this.j > 0.0 || this.k < 1.0 || this.l > 0.0 || this.m < 1.0);
    }

    public void c() {
        this.u = false;
    }

    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.c(var1, var2);
    }

    public void a(aju var1, double var2, double var4, double var6, double var8, double var10, int var12) {
        bpw var13 = bpw.a;
        qu var14 = this.a(var1, de.a, var12);
        if (this.b()) {
            var14 = this.b;
        }

        double var15 = var14.c();
        double var17 = var14.e();
        double var19 = var14.d();
        double var21 = var14.f();
        double var23 = var14.a(7.0);
        double var25 = var14.b(6.0);
        double var27 = var14.a(9.0);
        double var29 = var14.b(8.0);
        double var31 = var14.a(7.0);
        double var33 = var14.b(13.0);
        double var35 = var14.a(9.0);
        double var37 = var14.b(15.0);
        var2 += 0.5;
        var6 += 0.5;
        double var39 = var2 - 0.5;
        double var41 = var2 + 0.5;
        double var43 = var6 - 0.5;
        double var45 = var6 + 0.5;
        double var47 = 0.0625;
        double var49 = 0.625;
        var13.a(var2 + var8 * (1.0 - var49) - var47, var4 + var49, var6 + var10 * (1.0 - var49) - var47, var23, var25);
        var13.a(var2 + var8 * (1.0 - var49) - var47, var4 + var49, var6 + var10 * (1.0 - var49) + var47, var23, var29);
        var13.a(var2 + var8 * (1.0 - var49) + var47, var4 + var49, var6 + var10 * (1.0 - var49) + var47, var27, var29);
        var13.a(var2 + var8 * (1.0 - var49) + var47, var4 + var49, var6 + var10 * (1.0 - var49) - var47, var27, var25);
        var13.a(var2 + var47 + var8, var4, var6 - var47 + var10, var35, var33);
        var13.a(var2 + var47 + var8, var4, var6 + var47 + var10, var35, var37);
        var13.a(var2 - var47 + var8, var4, var6 + var47 + var10, var31, var37);
        var13.a(var2 - var47 + var8, var4, var6 - var47 + var10, var31, var33);
        var13.a(var2 - var47, var4 + 1.0, var43, var15, var17);
        var13.a(var2 - var47 + var8, var4 + 0.0, var43 + var10, var15, var21);
        var13.a(var2 - var47 + var8, var4 + 0.0, var45 + var10, var19, var21);
        var13.a(var2 - var47, var4 + 1.0, var45, var19, var17);
        var13.a(var2 + var47, var4 + 1.0, var45, var15, var17);
        var13.a(var2 + var8 + var47, var4 + 0.0, var45 + var10, var15, var21);
        var13.a(var2 + var8 + var47, var4 + 0.0, var43 + var10, var19, var21);
        var13.a(var2 + var47, var4 + 1.0, var43, var19, var17);
        var13.a(var39, var4 + 1.0, var6 + var47, var15, var17);
        var13.a(var39 + var8, var4 + 0.0, var6 + var47 + var10, var15, var21);
        var13.a(var41 + var8, var4 + 0.0, var6 + var47 + var10, var19, var21);
        var13.a(var41, var4 + 1.0, var6 + var47, var19, var17);
        var13.a(var41, var4 + 1.0, var6 - var47, var15, var17);
        var13.a(var41 + var8, var4 + 0.0, var6 - var47 + var10, var15, var21);
        var13.a(var39 + var8, var4 + 0.0, var6 - var47 + var10, var19, var21);
        var13.a(var39, var4 + 1.0, var6 - var47, var19, var17);
    }

    public void a(qu var1, double var2, double var4, double var6, float var8) {
        bpw var9 = bpw.a;
        if (this.b()) {
            var1 = this.b;
        }

        double var10 = var1.c();
        double var12 = var1.e();
        double var14 = var1.d();
        double var16 = var1.f();
        double var18 = 0.45 * var8;
        double var20 = var2 + 0.5 - var18;
        double var22 = var2 + 0.5 + var18;
        double var24 = var6 + 0.5 - var18;
        double var26 = var6 + 0.5 + var18;
        var9.a(var20, var4 + var8, var24, var10, var12);
        var9.a(var20, var4 + 0.0, var24, var10, var16);
        var9.a(var22, var4 + 0.0, var26, var14, var16);
        var9.a(var22, var4 + var8, var26, var14, var12);
        var9.a(var22, var4 + var8, var26, var10, var12);
        var9.a(var22, var4 + 0.0, var26, var10, var16);
        var9.a(var20, var4 + 0.0, var24, var14, var16);
        var9.a(var20, var4 + var8, var24, var14, var12);
        var9.a(var20, var4 + var8, var26, var10, var12);
        var9.a(var20, var4 + 0.0, var26, var10, var16);
        var9.a(var22, var4 + 0.0, var24, var14, var16);
        var9.a(var22, var4 + var8, var24, var14, var12);
        var9.a(var22, var4 + var8, var24, var10, var12);
        var9.a(var22, var4 + 0.0, var24, var10, var16);
        var9.a(var20, var4 + 0.0, var26, var14, var16);
        var9.a(var20, var4 + var8, var26, var14, var12);
    }

    public void a(aju var1, ahn var2, cw var3, int var4) {
        float var5 = 0.5F;
        float var6 = 1.0F;
        float var7 = 0.8F;
        float var8 = 0.6F;
        bpw var9 = bpw.a;
        var9.b();
        var9.b(var1.c((ahw)var2, var3));
        var9.b(var5, var5, var5);
        this.a(var1, -0.5, -0.5, -0.5, this.a(var1, de.a, var4));
        var9.b(var6, var6, var6);
        this.b(var1, -0.5, -0.5, -0.5, this.a(var1, de.b, var4));
        var9.b(var7, var7, var7);
        this.c(var1, -0.5, -0.5, -0.5, this.a(var1, de.c, var4));
        var9.b(var7, var7, var7);
        this.d(var1, -0.5, -0.5, -0.5, this.a(var1, de.d, var4));
        var9.b(var8, var8, var8);
        this.e(var1, -0.5, -0.5, -0.5, this.a(var1, de.e, var4));
        var9.b(var8, var8, var8);
        this.f(var1, -0.5, -0.5, -0.5, this.a(var1, de.f, var4));
        var9.a();
    }

    public boolean c(aju var1, cw var2) {
        int var3 = var1.d(this.a, var2);
        float var4 = (var3 >> 16 & 0xFF) / 255.0F;
        float var5 = (var3 >> 8 & 0xFF) / 255.0F;
        float var6 = (var3 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var7 = (var4 * 30.0F + var5 * 59.0F + var6 * 11.0F) / 100.0F;
            float var8 = (var4 * 30.0F + var5 * 70.0F) / 100.0F;
            float var9 = (var4 * 30.0F + var6 * 70.0F) / 100.0F;
            var4 = var7;
            var5 = var8;
            var6 = var9;
        }

        if (!bby.y() || var1.m() != 0) {
            return this.c(var1, var2, var4, var5, var6);
        } else {
            return this.v ? this.b(var1, var2, var4, var5, var6) : this.a(var1, var2, var4, var5, var6);
        }
    }

    public boolean a(aju var1, cw var2, float var3, float var4, float var5) {
        this.x = true;
        boolean var6 = false;
        float var7 = 0.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        boolean var11 = true;
        int var12 = var1.c(this.a, var2);
        bpw var13 = bpw.a;
        var13.b(983055);
        if (this.b()) {
            var11 = false;
        }

        if (this.e || var1.a(this.a, var2.b(), de.a)) {
            cw var14 = var2;
            if (this.j <= 0.0) {
                var14 = var14.b();
            }

            cw var15 = var14.e();
            cw var16 = var14.f();
            cw var17 = var14.c();
            cw var18 = var14.d();
            int var19 = var1.c(this.a, var15);
            int var20 = var1.c(this.a, var16);
            int var21 = var1.c(this.a, var17);
            int var22 = var1.c(this.a, var18);
            float var23 = this.a.c(var15).I();
            float var24 = this.a.c(var16).I();
            float var25 = this.a.c(var17).I();
            float var26 = this.a.c(var18).I();
            boolean var27 = this.a.c(var15.b()).l();
            boolean var28 = this.a.c(var17.b()).l();
            boolean var29 = this.a.c(var18.b()).l();
            boolean var30 = this.a.c(var16.b()).l();
            float var31;
            int var35;
            if (!var28 && !var27) {
                var31 = var23;
                var35 = var19;
            } else {
                var31 = this.a.c(var15.c()).I();
                var35 = var1.c(this.a, var15.c());
            }

            float var32;
            int var36;
            if (!var29 && !var27) {
                var32 = var23;
                var36 = var19;
            } else {
                var32 = this.a.c(var15.d()).I();
                var36 = var1.c(this.a, var15.d());
            }

            float var33;
            int var37;
            if (!var28 && !var30) {
                var33 = var24;
                var37 = var20;
            } else {
                var33 = this.a.c(var16.c()).I();
                var37 = var1.c(this.a, var16.c());
            }

            float var34;
            int var38;
            if (!var29 && !var30) {
                var34 = var24;
                var38 = var20;
            } else {
                var34 = this.a.c(var16.d()).I();
                var38 = var1.c(this.a, var16.d());
            }

            int var39 = var12;
            if (this.j <= 0.0 || !this.a.c(var2.b()).c()) {
                var39 = var1.c(this.a, var2.b());
            }

            float var40 = this.a.c(var2.b()).I();
            var7 = (var26 + var23 + var32 + var40) / 4.0F;
            var8 = (var25 + var23 + var31 + var40) / 4.0F;
            var9 = (var25 + var24 + var33 + var40) / 4.0F;
            var10 = (var26 + var24 + var34 + var40) / 4.0F;
            this.y = this.a(var22, var19, var36, var39);
            this.z = this.a(var21, var19, var35, var39);
            this.A = this.a(var21, var20, var37, var39);
            this.B = this.a(var22, var20, var38, var39);
            if (var1.b(de.a) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.5F;
                this.G = this.H = this.I = this.J = var4 * 0.5F;
                this.K = this.L = this.M = this.N = var5 * 0.5F;
            } else {
                this.C = this.D = this.E = this.F = 0.5F;
                this.G = this.H = this.I = this.J = 0.5F;
                this.K = this.L = this.M = this.N = 0.5F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            this.a(var1, var2, this.a(var1, this.a, var2, de.a));
            qu var41 = var1.a(de.a);
            if (var41 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.a(var1, var2, var41);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.a(), de.b)) {
            cw var66 = var2;
            if (this.k >= 1.0) {
                var66 = var66.a();
            }

            cw var71 = var66.e();
            cw var76 = var66.f();
            cw var81 = var66.c();
            cw var86 = var66.d();
            int var91 = var1.c(this.a, var71);
            int var96 = var1.c(this.a, var76);
            int var101 = var1.c(this.a, var81);
            int var106 = var1.c(this.a, var86);
            float var111 = this.a.c(var71).I();
            float var116 = this.a.c(var76).I();
            float var121 = this.a.c(var81).I();
            float var126 = this.a.c(var86).I();
            boolean var131 = this.a.c(var76.a()).l();
            boolean var136 = this.a.c(var71.a()).l();
            boolean var141 = this.a.c(var86.a()).l();
            boolean var146 = this.a.c(var81.a()).l();
            float var151;
            int var171;
            if (!var146 && !var136) {
                var151 = var111;
                var171 = var91;
            } else {
                var151 = this.a.c(var71.c()).I();
                var171 = var1.c(this.a, var71.c());
            }

            float var161;
            int var181;
            if (!var146 && !var131) {
                var161 = var116;
                var181 = var96;
            } else {
                var161 = this.a.c(var76.c()).I();
                var181 = var1.c(this.a, var76.c());
            }

            float var156;
            int var176;
            if (!var141 && !var136) {
                var156 = var111;
                var176 = var91;
            } else {
                var156 = this.a.c(var71.d()).I();
                var176 = var1.c(this.a, var71.d());
            }

            float var166;
            int var186;
            if (!var141 && !var131) {
                var166 = var116;
                var186 = var96;
            } else {
                var166 = this.a.c(var76.d()).I();
                var186 = var1.c(this.a, var76.d());
            }

            int var191 = var12;
            if (this.k >= 1.0 || !this.a.c(var2.a()).c()) {
                var191 = var1.c(this.a, var2.a());
            }

            float var196 = this.a.c(var2.a()).I();
            var7 = (var126 + var116 + var166 + var196) / 4.0F;
            var8 = (var121 + var116 + var161 + var196) / 4.0F;
            var9 = (var121 + var111 + var151 + var196) / 4.0F;
            var10 = (var126 + var111 + var156 + var196) / 4.0F;
            this.y = this.a(var106, var96, var186, var191);
            this.z = this.a(var101, var96, var181, var191);
            this.A = this.a(var101, var91, var171, var191);
            this.B = this.a(var106, var91, var176, var191);
            if (var1.b(de.b) && var11) {
                this.C = this.D = this.E = this.F = var3;
                this.G = this.H = this.I = this.J = var4;
                this.K = this.L = this.M = this.N = var5;
            } else {
                this.C = this.D = this.E = this.F = 1.0F;
                this.G = this.H = this.I = this.J = 1.0F;
                this.K = this.L = this.M = this.N = 1.0F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            this.b(var1, var2, this.a(var1, this.a, var2, de.b));
            qu var201 = var1.a(de.b);
            if (var201 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.b(var1, var2, var201);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.c(), de.c)) {
            cw var67 = var2;
            if (this.l <= 0.0) {
                var67 = var67.c();
            }

            cw var72 = var67.e();
            cw var77 = var67.f();
            cw var82 = var67.b();
            cw var87 = var67.a();
            int var92 = var1.c(this.a, var72);
            int var97 = var1.c(this.a, var77);
            int var102 = var1.c(this.a, var82);
            int var107 = var1.c(this.a, var87);
            float var112 = this.a.c(var72).I();
            float var117 = this.a.c(var77).I();
            float var122 = this.a.c(var82).I();
            float var127 = this.a.c(var87).I();
            boolean var132 = this.a.c(var77.c()).l();
            boolean var137 = this.a.c(var72.c()).l();
            boolean var142 = this.a.c(var87.c()).l();
            boolean var147 = this.a.c(var82.c()).l();
            float var157;
            int var177;
            if (!var137 && !var147) {
                var157 = var112;
                var177 = var92;
            } else {
                var157 = this.a.c(var72.b()).I();
                var177 = var1.c(this.a, var72.b());
            }

            float var152;
            int var172;
            if (!var137 && !var142) {
                var152 = var112;
                var172 = var92;
            } else {
                var152 = this.a.c(var72.a()).I();
                var172 = var1.c(this.a, var72.a());
            }

            float var167;
            int var187;
            if (!var132 && !var147) {
                var167 = var117;
                var187 = var97;
            } else {
                var167 = this.a.c(var77.b()).I();
                var187 = var1.c(this.a, var77.b());
            }

            float var162;
            int var182;
            if (!var132 && !var142) {
                var162 = var117;
                var182 = var97;
            } else {
                var162 = this.a.c(var77.a()).I();
                var182 = var1.c(this.a, var77.a());
            }

            int var192 = var12;
            if (this.l <= 0.0 || !this.a.c(var2.c()).c()) {
                var192 = var1.c(this.a, var2.c());
            }

            float var197 = this.a.c(var2.c()).I();
            var7 = (var112 + var127 + var152 + var197) / 4.0F;
            var8 = (var117 + var127 + var162 + var197) / 4.0F;
            var9 = (var117 + var122 + var167 + var197) / 4.0F;
            var10 = (var112 + var122 + var157 + var197) / 4.0F;
            this.y = this.a(var92, var107, var172, var192);
            this.z = this.a(var97, var107, var182, var192);
            this.A = this.a(var97, var102, var187, var192);
            this.B = this.a(var92, var102, var177, var192);
            if (var1.b(de.c) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.8F;
                this.G = this.H = this.I = this.J = var4 * 0.8F;
                this.K = this.L = this.M = this.N = var5 * 0.8F;
            } else {
                this.C = this.D = this.E = this.F = 0.8F;
                this.G = this.H = this.I = this.J = 0.8F;
                this.K = this.L = this.M = this.N = 0.8F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var202 = this.a(var1, this.a, var2, de.c);
            this.c(var1, var2, var202);
            var202 = var1.a(de.c);
            if (var202 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.c(var1, var2, var202);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.d(), de.d)) {
            cw var68 = var2;
            if (this.m >= 1.0) {
                var68 = var68.d();
            }

            cw var73 = var68.e();
            cw var78 = var68.f();
            cw var83 = var68.b();
            cw var88 = var68.a();
            int var93 = var1.c(this.a, var73);
            int var98 = var1.c(this.a, var78);
            int var103 = var1.c(this.a, var83);
            int var108 = var1.c(this.a, var88);
            float var113 = this.a.c(var73).I();
            float var118 = this.a.c(var78).I();
            float var123 = this.a.c(var83).I();
            float var128 = this.a.c(var88).I();
            boolean var133 = this.a.c(var78.d()).l();
            boolean var138 = this.a.c(var73.d()).l();
            boolean var143 = this.a.c(var88.d()).l();
            boolean var148 = this.a.c(var83.d()).l();
            float var153;
            int var173;
            if (!var138 && !var148) {
                var153 = var113;
                var173 = var93;
            } else {
                var153 = this.a.c(var73.b()).I();
                var173 = var1.c(this.a, var73.b());
            }

            float var163;
            int var183;
            if (!var138 && !var143) {
                var163 = var113;
                var183 = var93;
            } else {
                var163 = this.a.c(var73.a()).I();
                var183 = var1.c(this.a, var73.a());
            }

            float var158;
            int var178;
            if (!var133 && !var148) {
                var158 = var118;
                var178 = var98;
            } else {
                var158 = this.a.c(var78.b()).I();
                var178 = var1.c(this.a, var78.b());
            }

            float var168;
            int var188;
            if (!var133 && !var143) {
                var168 = var118;
                var188 = var98;
            } else {
                var168 = this.a.c(var78.a()).I();
                var188 = var1.c(this.a, var78.a());
            }

            int var193 = var12;
            if (this.m >= 1.0 || !this.a.c(var2.d()).c()) {
                var193 = var1.c(this.a, var2.d());
            }

            float var198 = this.a.c(var2.d()).I();
            var7 = (var113 + var128 + var163 + var198) / 4.0F;
            var8 = (var113 + var123 + var153 + var198) / 4.0F;
            var9 = (var118 + var123 + var158 + var198) / 4.0F;
            var10 = (var118 + var128 + var168 + var198) / 4.0F;
            this.y = this.a(var93, var108, var183, var193);
            this.z = this.a(var93, var103, var173, var193);
            this.A = this.a(var98, var103, var178, var193);
            this.B = this.a(var98, var108, var188, var193);
            if (var1.b(de.d) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.8F;
                this.G = this.H = this.I = this.J = var4 * 0.8F;
                this.K = this.L = this.M = this.N = var5 * 0.8F;
            } else {
                this.C = this.D = this.E = this.F = 0.8F;
                this.G = this.H = this.I = this.J = 0.8F;
                this.K = this.L = this.M = this.N = 0.8F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var204 = this.a(var1, this.a, var2, de.d);
            this.d(var1, var2, var204);
            var204 = var1.a(de.d);
            if (var204 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.d(var1, var2, var204);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.e(), de.e)) {
            cw var69 = var2;
            if (this.h <= 0.0) {
                var69 = var69.e();
            }

            cw var74 = var69.c();
            cw var79 = var69.d();
            cw var84 = var69.b();
            cw var89 = var69.a();
            int var94 = var1.c(this.a, var74);
            int var99 = var1.c(this.a, var79);
            int var104 = var1.c(this.a, var84);
            int var109 = var1.c(this.a, var89);
            float var114 = this.a.c(var74).I();
            float var119 = this.a.c(var79).I();
            float var124 = this.a.c(var84).I();
            float var129 = this.a.c(var89).I();
            boolean var134 = this.a.c(var89.e()).l();
            boolean var139 = this.a.c(var84.e()).l();
            boolean var144 = this.a.c(var74.e()).l();
            boolean var149 = this.a.c(var79.e()).l();
            float var154;
            int var174;
            if (!var144 && !var139) {
                var154 = var114;
                var174 = var94;
            } else {
                var154 = this.a.c(var74.b()).I();
                var174 = var1.c(this.a, var74.b());
            }

            float var159;
            int var179;
            if (!var149 && !var139) {
                var159 = var119;
                var179 = var99;
            } else {
                var159 = this.a.c(var79.b()).I();
                var179 = var1.c(this.a, var79.b());
            }

            float var164;
            int var184;
            if (!var144 && !var134) {
                var164 = var114;
                var184 = var94;
            } else {
                var164 = this.a.c(var74.a()).I();
                var184 = var1.c(this.a, var74.a());
            }

            float var169;
            int var189;
            if (!var149 && !var134) {
                var169 = var119;
                var189 = var99;
            } else {
                var169 = this.a.c(var79.a()).I();
                var189 = var1.c(this.a, var79.a());
            }

            int var194 = var12;
            if (this.h <= 0.0 || !this.a.c(var2.e()).c()) {
                var194 = var1.c(this.a, var2.e());
            }

            float var199 = this.a.c(var2.e()).I();
            var7 = (var119 + var129 + var169 + var199) / 4.0F;
            var8 = (var114 + var129 + var164 + var199) / 4.0F;
            var9 = (var114 + var124 + var154 + var199) / 4.0F;
            var10 = (var119 + var124 + var159 + var199) / 4.0F;
            this.y = this.a(var99, var109, var189, var194);
            this.z = this.a(var94, var109, var184, var194);
            this.A = this.a(var94, var104, var174, var194);
            this.B = this.a(var99, var104, var179, var194);
            if (var1.b(de.e) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.6F;
                this.G = this.H = this.I = this.J = var4 * 0.6F;
                this.K = this.L = this.M = this.N = var5 * 0.6F;
            } else {
                this.C = this.D = this.E = this.F = 0.6F;
                this.G = this.H = this.I = this.J = 0.6F;
                this.K = this.L = this.M = this.N = 0.6F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var206 = this.a(var1, this.a, var2, de.e);
            this.e(var1, var2, var206);
            var206 = var1.a(de.e);
            if (var206 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.e(var1, var2, var206);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.f(), de.f)) {
            cw var70 = var2;
            if (this.i >= 1.0) {
                var70 = var70.f();
            }

            cw var75 = var70.c();
            cw var80 = var70.d();
            cw var85 = var70.b();
            cw var90 = var70.a();
            int var95 = var1.c(this.a, var75);
            int var100 = var1.c(this.a, var80);
            int var105 = var1.c(this.a, var85);
            int var110 = var1.c(this.a, var90);
            float var115 = this.a.c(var75).I();
            float var120 = this.a.c(var80).I();
            float var125 = this.a.c(var85).I();
            float var130 = this.a.c(var90).I();
            boolean var135 = this.a.c(var75.f()).l();
            boolean var140 = this.a.c(var80.f()).l();
            boolean var145 = this.a.c(var85.f()).l();
            boolean var150 = this.a.c(var90.f()).l();
            float var155;
            int var175;
            if (!var145 && !var135) {
                var155 = var115;
                var175 = var95;
            } else {
                var155 = this.a.c(var75.b()).I();
                var175 = var1.c(this.a, var75.b());
            }

            float var160;
            int var180;
            if (!var145 && !var140) {
                var160 = var120;
                var180 = var100;
            } else {
                var160 = this.a.c(var80.b()).I();
                var180 = var1.c(this.a, var80.b());
            }

            float var165;
            int var185;
            if (!var150 && !var135) {
                var165 = var115;
                var185 = var95;
            } else {
                var165 = this.a.c(var75.a()).I();
                var185 = var1.c(this.a, var75.a());
            }

            float var170;
            int var190;
            if (!var150 && !var140) {
                var170 = var120;
                var190 = var100;
            } else {
                var170 = this.a.c(var80.a()).I();
                var190 = var1.c(this.a, var80.a());
            }

            int var195 = var12;
            if (this.i >= 1.0 || !this.a.c(var2.f()).c()) {
                var195 = var1.c(this.a, var2.f());
            }

            float var200 = this.a.c(var2.f()).I();
            var7 = (var120 + var125 + var160 + var200) / 4.0F;
            var8 = (var115 + var125 + var155 + var200) / 4.0F;
            var9 = (var115 + var130 + var165 + var200) / 4.0F;
            var10 = (var120 + var130 + var170 + var200) / 4.0F;
            this.y = this.a(var100, var105, var180, var195);
            this.B = this.a(var100, var110, var190, var195);
            this.A = this.a(var95, var110, var185, var195);
            this.z = this.a(var95, var105, var175, var195);
            if (var1.b(de.f) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.6F;
                this.G = this.H = this.I = this.J = var4 * 0.6F;
                this.K = this.L = this.M = this.N = var5 * 0.6F;
            } else {
                this.C = this.D = this.E = this.F = 0.6F;
                this.G = this.H = this.I = this.J = 0.6F;
                this.K = this.L = this.M = this.N = 0.6F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var208 = this.a(var1, this.a, var2, de.f);
            this.f(var1, var2, var208);
            var208 = var1.a(de.f);
            if (var208 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.f(var1, var2, var208);
            }

            var6 = true;
        }

        this.x = false;
        return var6;
    }

    public boolean b(aju var1, cw var2, float var3, float var4, float var5) {
        this.x = true;
        boolean var6 = false;
        float var7 = 0.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        boolean var11 = true;
        int var12 = var1.c(this.a, var2);
        bpw var13 = bpw.a;
        var13.b(983055);
        if (this.b()) {
            var11 = false;
        }

        if (this.e || var1.a(this.a, var2.b(), de.a)) {
            cw var14 = var2;
            if (this.j <= 0.0) {
                var14 = var14.b();
            }

            cw var15 = var14.e();
            cw var16 = var14.f();
            cw var17 = var14.c();
            cw var18 = var14.d();
            int var19 = var1.c(this.a, var15);
            int var20 = var1.c(this.a, var16);
            int var21 = var1.c(this.a, var17);
            int var22 = var1.c(this.a, var18);
            float var23 = this.a.c(var15).I();
            float var24 = this.a.c(var16).I();
            float var25 = this.a.c(var17).I();
            float var26 = this.a.c(var18).I();
            boolean var27 = this.a.c(var15.b()).l();
            boolean var28 = this.a.c(var16.b()).l();
            boolean var29 = this.a.c(var17.b()).l();
            boolean var30 = this.a.c(var18.b()).l();
            float var31;
            int var35;
            if (!var29 && !var27) {
                var31 = var23;
                var35 = var19;
            } else {
                var31 = this.a.c(var15.c()).I();
                var35 = var1.c(this.a, var15.c());
            }

            float var32;
            int var36;
            if (!var30 && !var27) {
                var32 = var23;
                var36 = var19;
            } else {
                var32 = this.a.c(var15.d()).I();
                var36 = var1.c(this.a, var15.d());
            }

            float var33;
            int var37;
            if (!var29 && !var28) {
                var33 = var24;
                var37 = var20;
            } else {
                var33 = this.a.c(var16.c()).I();
                var37 = var1.c(this.a, var16.c());
            }

            float var34;
            int var38;
            if (!var30 && !var28) {
                var34 = var24;
                var38 = var20;
            } else {
                var34 = this.a.c(var16.d()).I();
                var38 = var1.c(this.a, var16.d());
            }

            int var39 = var12;
            if (this.j <= 0.0 || !this.a.c(var2.b()).c()) {
                var39 = var1.c(this.a, var2.b());
            }

            float var40 = this.a.c(var2.b()).I();
            var7 = (var26 + var23 + var32 + var40) / 4.0F;
            var8 = (var25 + var23 + var31 + var40) / 4.0F;
            var9 = (var25 + var24 + var33 + var40) / 4.0F;
            var10 = (var26 + var24 + var34 + var40) / 4.0F;
            this.y = this.a(var22, var19, var36, var39);
            this.z = this.a(var21, var19, var35, var39);
            this.A = this.a(var21, var20, var37, var39);
            this.B = this.a(var22, var20, var38, var39);
            if (var1.b(de.a) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.5F;
                this.G = this.H = this.I = this.J = var4 * 0.5F;
                this.K = this.L = this.M = this.N = var5 * 0.5F;
            } else {
                this.C = this.D = this.E = this.F = 0.5F;
                this.G = this.H = this.I = this.J = 0.5F;
                this.K = this.L = this.M = this.N = 0.5F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            this.a(var1, var2, this.a(var1, this.a, var2, de.a));
            qu var41 = var1.a(de.a);
            if (var41 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.a(var1, var2, var41);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.a(), de.b)) {
            cw var74 = var2;
            if (this.k >= 1.0) {
                var74 = var74.a();
            }

            cw var79 = var74.e();
            cw var84 = var74.f();
            cw var89 = var74.c();
            cw var94 = var74.d();
            int var99 = var1.c(this.a, var79);
            int var104 = var1.c(this.a, var84);
            int var109 = var1.c(this.a, var89);
            int var114 = var1.c(this.a, var94);
            float var119 = this.a.c(var79).I();
            float var124 = this.a.c(var84).I();
            float var129 = this.a.c(var89).I();
            float var134 = this.a.c(var94).I();
            boolean var139 = this.a.c(var79.a()).l();
            boolean var144 = this.a.c(var84.a()).l();
            boolean var149 = this.a.c(var89.a()).l();
            boolean var154 = this.a.c(var94.a()).l();
            float var159;
            int var179;
            if (!var149 && !var139) {
                var159 = var119;
                var179 = var99;
            } else {
                var159 = this.a.c(var79.c()).I();
                var179 = var1.c(this.a, var79.c());
            }

            float var169;
            int var189;
            if (!var149 && !var144) {
                var169 = var124;
                var189 = var104;
            } else {
                var169 = this.a.c(var84.c()).I();
                var189 = var1.c(this.a, var84.c());
            }

            float var164;
            int var184;
            if (!var154 && !var139) {
                var164 = var119;
                var184 = var99;
            } else {
                var164 = this.a.c(var79.d()).I();
                var184 = var1.c(this.a, var79.d());
            }

            float var174;
            int var194;
            if (!var154 && !var144) {
                var174 = var124;
                var194 = var104;
            } else {
                var174 = this.a.c(var84.d()).I();
                var194 = var1.c(this.a, var84.d());
            }

            int var199 = var12;
            if (this.k >= 1.0 || !this.a.c(var2.a()).c()) {
                var199 = var1.c(this.a, var2.a());
            }

            float var204 = this.a.c(var2.a()).I();
            var7 = (var134 + var124 + var174 + var204) / 4.0F;
            var8 = (var129 + var124 + var169 + var204) / 4.0F;
            var9 = (var129 + var119 + var159 + var204) / 4.0F;
            var10 = (var134 + var119 + var164 + var204) / 4.0F;
            this.y = this.a(var114, var104, var194, var199);
            this.z = this.a(var109, var104, var189, var199);
            this.A = this.a(var109, var99, var179, var199);
            this.B = this.a(var114, var99, var184, var199);
            if (var1.b(de.b) && var11) {
                this.C = this.D = this.E = this.F = var3;
                this.G = this.H = this.I = this.J = var4;
                this.K = this.L = this.M = this.N = var5;
            } else {
                this.C = this.D = this.E = this.F = 1.0F;
                this.G = this.H = this.I = this.J = 1.0F;
                this.K = this.L = this.M = this.N = 1.0F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            this.b(var1, var2, this.a(var1, this.a, var2, de.b));
            qu var209 = var1.a(de.b);
            if (var209 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.b(var1, var2, var209);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.c(), de.c)) {
            cw var75 = var2;
            if (this.l <= 0.0) {
                var75 = var75.c();
            }

            cw var80 = var75.e();
            cw var85 = var75.f();
            cw var90 = var75.b();
            cw var95 = var75.a();
            int var100 = var1.c(this.a, var80);
            int var105 = var1.c(this.a, var85);
            int var110 = var1.c(this.a, var90);
            int var115 = var1.c(this.a, var95);
            float var120 = this.a.c(var80).I();
            float var125 = this.a.c(var85).I();
            float var130 = this.a.c(var90).I();
            float var135 = this.a.c(var95).I();
            boolean var140 = this.a.c(var80.c()).l();
            boolean var145 = this.a.c(var85.c()).l();
            boolean var150 = this.a.c(var90.c()).l();
            boolean var155 = this.a.c(var95.c()).l();
            float var160;
            int var180;
            if (!var140 && !var150) {
                var160 = var120;
                var180 = var100;
            } else {
                var160 = this.a.c(var80.b()).I();
                var180 = var1.c(this.a, var80.b());
            }

            float var170;
            int var190;
            if (!var140 && !var155) {
                var170 = var120;
                var190 = var100;
            } else {
                var170 = this.a.c(var80.a()).I();
                var190 = var1.c(this.a, var80.a());
            }

            float var165;
            int var185;
            if (!var145 && !var150) {
                var165 = var125;
                var185 = var105;
            } else {
                var165 = this.a.c(var85.b()).I();
                var185 = var1.c(this.a, var85.b());
            }

            float var175;
            int var195;
            if (!var145 && !var155) {
                var175 = var125;
                var195 = var105;
            } else {
                var175 = this.a.c(var85.a()).I();
                var195 = var1.c(this.a, var85.a());
            }

            int var200 = var12;
            if (this.l <= 0.0 || !this.a.c(var2.c()).c()) {
                var200 = var1.c(this.a, var2.c());
            }

            float var205 = this.a.c(var2.c()).I();
            float var210 = (var120 + var135 + var170 + var205) / 4.0F;
            float var42 = (var125 + var135 + var175 + var205) / 4.0F;
            float var43 = (var125 + var130 + var165 + var205) / 4.0F;
            float var44 = (var120 + var130 + var160 + var205) / 4.0F;
            var7 = (float)(
                var210 * this.k * (1.0 - this.h) + var42 * this.k * this.h + var43 * (1.0 - this.k) * this.h + var44 * (1.0 - this.k) * (1.0 - this.h)
            );
            var8 = (float)(
                var210 * this.k * (1.0 - this.i) + var42 * this.k * this.i + var43 * (1.0 - this.k) * this.i + var44 * (1.0 - this.k) * (1.0 - this.i)
            );
            var9 = (float)(
                var210 * this.j * (1.0 - this.i) + var42 * this.j * this.i + var43 * (1.0 - this.j) * this.i + var44 * (1.0 - this.j) * (1.0 - this.i)
            );
            var10 = (float)(
                var210 * this.j * (1.0 - this.h) + var42 * this.j * this.h + var43 * (1.0 - this.j) * this.h + var44 * (1.0 - this.j) * (1.0 - this.h)
            );
            int var45 = this.a(var100, var115, var190, var200);
            int var46 = this.a(var105, var115, var195, var200);
            int var47 = this.a(var105, var110, var185, var200);
            int var48 = this.a(var100, var110, var180, var200);
            this.y = this.a(var45, var46, var47, var48, this.k * (1.0 - this.h), this.k * this.h, (1.0 - this.k) * this.h, (1.0 - this.k) * (1.0 - this.h));
            this.z = this.a(var45, var46, var47, var48, this.k * (1.0 - this.i), this.k * this.i, (1.0 - this.k) * this.i, (1.0 - this.k) * (1.0 - this.i));
            this.A = this.a(var45, var46, var47, var48, this.j * (1.0 - this.i), this.j * this.i, (1.0 - this.j) * this.i, (1.0 - this.j) * (1.0 - this.i));
            this.B = this.a(var45, var46, var47, var48, this.j * (1.0 - this.h), this.j * this.h, (1.0 - this.j) * this.h, (1.0 - this.j) * (1.0 - this.h));
            if (var1.b(de.c) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.8F;
                this.G = this.H = this.I = this.J = var4 * 0.8F;
                this.K = this.L = this.M = this.N = var5 * 0.8F;
            } else {
                this.C = this.D = this.E = this.F = 0.8F;
                this.G = this.H = this.I = this.J = 0.8F;
                this.K = this.L = this.M = this.N = 0.8F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var49 = this.a(var1, this.a, var2, de.c);
            this.c(var1, var2, var49);
            var49 = var1.a(de.c);
            if (var49 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.c(var1, var2, var49);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.d(), de.d)) {
            cw var76 = var2;
            if (this.m >= 1.0) {
                var76 = var76.d();
            }

            cw var81 = var76.e();
            cw var86 = var76.f();
            cw var91 = var76.b();
            cw var96 = var76.a();
            float var101 = this.a.c(var81).I();
            float var106 = this.a.c(var86).I();
            float var111 = this.a.c(var91).I();
            float var116 = this.a.c(var96).I();
            int var121 = var1.c(this.a, var81);
            int var126 = var1.c(this.a, var86);
            int var131 = var1.c(this.a, var91);
            int var136 = var1.c(this.a, var96);
            boolean var141 = this.a.c(var86.d()).l();
            boolean var146 = this.a.c(var81.d()).l();
            boolean var151 = this.a.c(var96.d()).l();
            boolean var156 = this.a.c(var91.d()).l();
            float var161;
            int var181;
            if (!var146 && !var156) {
                var161 = var101;
                var181 = var121;
            } else {
                var161 = this.a.c(var81.b()).I();
                var181 = var1.c(this.a, var81.b());
            }

            float var171;
            int var191;
            if (!var146 && !var151) {
                var171 = var101;
                var191 = var121;
            } else {
                var171 = this.a.c(var81.a()).I();
                var191 = var1.c(this.a, var81.a());
            }

            float var166;
            int var186;
            if (!var141 && !var156) {
                var166 = var106;
                var186 = var126;
            } else {
                var166 = this.a.c(var86.b()).I();
                var186 = var1.c(this.a, var86.b());
            }

            float var176;
            int var196;
            if (!var141 && !var151) {
                var176 = var106;
                var196 = var126;
            } else {
                var176 = this.a.c(var86.a()).I();
                var196 = var1.c(this.a, var86.a());
            }

            int var201 = var12;
            if (this.m >= 1.0 || !this.a.c(var2.d()).c()) {
                var201 = var1.c(this.a, var2.d());
            }

            float var206 = this.a.c(var2.d()).I();
            float var211 = (var101 + var116 + var171 + var206) / 4.0F;
            float var214 = (var106 + var116 + var176 + var206) / 4.0F;
            float var217 = (var106 + var111 + var166 + var206) / 4.0F;
            float var220 = (var101 + var111 + var161 + var206) / 4.0F;
            var7 = (float)(
                var211 * this.k * (1.0 - this.h) + var214 * this.k * this.h + var217 * (1.0 - this.k) * this.h + var220 * (1.0 - this.k) * (1.0 - this.h)
            );
            var8 = (float)(
                var211 * this.j * (1.0 - this.h) + var214 * this.j * this.h + var217 * (1.0 - this.j) * this.h + var220 * (1.0 - this.j) * (1.0 - this.h)
            );
            var9 = (float)(
                var211 * this.j * (1.0 - this.i) + var214 * this.j * this.i + var217 * (1.0 - this.j) * this.i + var220 * (1.0 - this.j) * (1.0 - this.i)
            );
            var10 = (float)(
                var211 * this.k * (1.0 - this.i) + var214 * this.k * this.i + var217 * (1.0 - this.k) * this.i + var220 * (1.0 - this.k) * (1.0 - this.i)
            );
            int var223 = this.a(var121, var136, var191, var201);
            int var226 = this.a(var126, var136, var196, var201);
            int var229 = this.a(var126, var131, var186, var201);
            int var232 = this.a(var121, var131, var181, var201);
            this.y = this.a(var223, var232, var229, var226, this.k * (1.0 - this.h), (1.0 - this.k) * (1.0 - this.h), (1.0 - this.k) * this.h, this.k * this.h);
            this.z = this.a(var223, var232, var229, var226, this.j * (1.0 - this.h), (1.0 - this.j) * (1.0 - this.h), (1.0 - this.j) * this.h, this.j * this.h);
            this.A = this.a(var223, var232, var229, var226, this.j * (1.0 - this.i), (1.0 - this.j) * (1.0 - this.i), (1.0 - this.j) * this.i, this.j * this.i);
            this.B = this.a(var223, var232, var229, var226, this.k * (1.0 - this.i), (1.0 - this.k) * (1.0 - this.i), (1.0 - this.k) * this.i, this.k * this.i);
            if (var1.b(de.d) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.8F;
                this.G = this.H = this.I = this.J = var4 * 0.8F;
                this.K = this.L = this.M = this.N = var5 * 0.8F;
            } else {
                this.C = this.D = this.E = this.F = 0.8F;
                this.G = this.H = this.I = this.J = 0.8F;
                this.K = this.L = this.M = this.N = 0.8F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var236 = this.a(var1, this.a, var2, de.d);
            this.d(var1, var2, var236);
            var236 = var1.a(de.d);
            if (var236 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.d(var1, var2, var236);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.e(), de.e)) {
            cw var77 = var2;
            if (this.h <= 0.0) {
                var77 = var77.e();
            }

            cw var82 = var77.c();
            cw var87 = var77.d();
            cw var92 = var77.b();
            cw var97 = var77.a();
            int var102 = var1.c(this.a, var82);
            int var107 = var1.c(this.a, var87);
            int var112 = var1.c(this.a, var92);
            int var117 = var1.c(this.a, var97);
            float var122 = this.a.c(var82).I();
            float var127 = this.a.c(var87).I();
            float var132 = this.a.c(var92).I();
            float var137 = this.a.c(var97).I();
            boolean var142 = this.a.c(var77.e().c()).l();
            boolean var147 = this.a.c(var77.e().d()).l();
            boolean var152 = this.a.c(var77.e().b()).l();
            boolean var157 = this.a.c(var77.e().a()).l();
            float var162;
            int var182;
            if (!var142 && !var152) {
                var162 = var122;
                var182 = var102;
            } else {
                var162 = this.a.c(var82.b()).I();
                var182 = var1.c(this.a, var82.b());
            }

            float var167;
            int var187;
            if (!var147 && !var152) {
                var167 = var127;
                var187 = var107;
            } else {
                var167 = this.a.c(var87.b()).I();
                var187 = var1.c(this.a, var87.b());
            }

            float var172;
            int var192;
            if (!var142 && !var157) {
                var172 = var122;
                var192 = var102;
            } else {
                var172 = this.a.c(var82.a()).I();
                var192 = var1.c(this.a, var82.a());
            }

            float var177;
            int var197;
            if (!var147 && !var157) {
                var177 = var127;
                var197 = var107;
            } else {
                var177 = this.a.c(var87.a()).I();
                var197 = var1.c(this.a, var87.a());
            }

            int var202 = var12;
            if (this.h <= 0.0 || !this.a.c(var2.e()).c()) {
                var202 = var1.c(this.a, var2.e());
            }

            float var207 = this.a.c(var2.e()).I();
            float var212 = (var127 + var137 + var177 + var207) / 4.0F;
            float var215 = (var122 + var137 + var172 + var207) / 4.0F;
            float var218 = (var122 + var132 + var162 + var207) / 4.0F;
            float var221 = (var127 + var132 + var167 + var207) / 4.0F;
            var7 = (float)(
                var212 * this.k * this.m + var215 * this.k * (1.0 - this.m) + var218 * (1.0 - this.k) * (1.0 - this.m) + var221 * (1.0 - this.k) * this.m
            );
            var8 = (float)(
                var212 * this.k * this.l + var215 * this.k * (1.0 - this.l) + var218 * (1.0 - this.k) * (1.0 - this.l) + var221 * (1.0 - this.k) * this.l
            );
            var9 = (float)(
                var212 * this.j * this.l + var215 * this.j * (1.0 - this.l) + var218 * (1.0 - this.j) * (1.0 - this.l) + var221 * (1.0 - this.j) * this.l
            );
            var10 = (float)(
                var212 * this.j * this.m + var215 * this.j * (1.0 - this.m) + var218 * (1.0 - this.j) * (1.0 - this.m) + var221 * (1.0 - this.j) * this.m
            );
            int var224 = this.a(var107, var117, var197, var202);
            int var227 = this.a(var102, var117, var192, var202);
            int var230 = this.a(var102, var112, var182, var202);
            int var233 = this.a(var107, var112, var187, var202);
            this.y = this.a(var224, var227, var230, var233, this.k * this.m, this.k * (1.0 - this.m), (1.0 - this.k) * (1.0 - this.m), (1.0 - this.k) * this.m);
            this.z = this.a(var224, var227, var230, var233, this.k * this.l, this.k * (1.0 - this.l), (1.0 - this.k) * (1.0 - this.l), (1.0 - this.k) * this.l);
            this.A = this.a(var224, var227, var230, var233, this.j * this.l, this.j * (1.0 - this.l), (1.0 - this.j) * (1.0 - this.l), (1.0 - this.j) * this.l);
            this.B = this.a(var224, var227, var230, var233, this.j * this.m, this.j * (1.0 - this.m), (1.0 - this.j) * (1.0 - this.m), (1.0 - this.j) * this.m);
            if (var1.b(de.e) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.6F;
                this.G = this.H = this.I = this.J = var4 * 0.6F;
                this.K = this.L = this.M = this.N = var5 * 0.6F;
            } else {
                this.C = this.D = this.E = this.F = 0.6F;
                this.G = this.H = this.I = this.J = 0.6F;
                this.K = this.L = this.M = this.N = 0.6F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var238 = this.a(var1, this.a, var2, de.e);
            this.e(var1, var2, var238);
            var238 = var1.a(de.e);
            if (var238 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.e(var1, var2, var238);
            }

            var6 = true;
        }

        if (this.e || var1.a(this.a, var2.f(), de.f)) {
            cw var78 = var2;
            if (this.i >= 1.0) {
                var78 = var78.f();
            }

            cw var83 = var78.c();
            cw var88 = var78.d();
            cw var93 = var78.b();
            cw var98 = var78.a();
            int var103 = var1.c(this.a, var83);
            int var108 = var1.c(this.a, var88);
            int var113 = var1.c(this.a, var93);
            int var118 = var1.c(this.a, var98);
            float var123 = this.a.c(var93).I();
            float var128 = this.a.c(var83).I();
            float var133 = this.a.c(var88).I();
            float var138 = this.a.c(var98).I();
            boolean var143 = this.a.c(var78.f().a()).l();
            boolean var148 = this.a.c(var78.f().b()).l();
            boolean var153 = this.a.c(var78.f().d()).l();
            boolean var158 = this.a.c(var78.f().c()).l();
            float var163;
            int var183;
            if (!var148 && !var158) {
                var163 = var128;
                var183 = var103;
            } else {
                var163 = this.a.c(var83.b()).I();
                var183 = var1.c(this.a, var83.b());
            }

            float var168;
            int var188;
            if (!var148 && !var153) {
                var168 = var133;
                var188 = var108;
            } else {
                var168 = this.a.c(var88.b()).I();
                var188 = var1.c(this.a, var88.b());
            }

            float var173;
            int var193;
            if (!var143 && !var158) {
                var173 = var128;
                var193 = var103;
            } else {
                var173 = this.a.c(var83.a()).I();
                var193 = var1.c(this.a, var83.a());
            }

            float var178;
            int var198;
            if (!var143 && !var153) {
                var178 = var133;
                var198 = var108;
            } else {
                var178 = this.a.c(var88.a()).I();
                var198 = var1.c(this.a, var88.a());
            }

            int var203 = var12;
            if (this.i >= 1.0 || !this.a.c(var2.f()).c()) {
                var203 = var1.c(this.a, var2.f());
            }

            float var208 = this.a.c(var2.f()).I();
            float var213 = (var133 + var123 + var168 + var208) / 4.0F;
            float var216 = (var128 + var123 + var163 + var208) / 4.0F;
            float var219 = (var128 + var138 + var173 + var208) / 4.0F;
            float var222 = (var133 + var138 + var178 + var208) / 4.0F;
            var7 = (float)(
                var213 * (1.0 - this.j) * this.m + var216 * (1.0 - this.j) * (1.0 - this.m) + var219 * this.j * (1.0 - this.m) + var222 * this.j * this.m
            );
            var8 = (float)(
                var213 * (1.0 - this.j) * this.l + var216 * (1.0 - this.j) * (1.0 - this.l) + var219 * this.j * (1.0 - this.l) + var222 * this.j * this.l
            );
            var9 = (float)(
                var213 * (1.0 - this.k) * this.l + var216 * (1.0 - this.k) * (1.0 - this.l) + var219 * this.k * (1.0 - this.l) + var222 * this.k * this.l
            );
            var10 = (float)(
                var213 * (1.0 - this.k) * this.m + var216 * (1.0 - this.k) * (1.0 - this.m) + var219 * this.k * (1.0 - this.m) + var222 * this.k * this.m
            );
            int var225 = this.a(var108, var113, var188, var203);
            int var228 = this.a(var108, var118, var198, var203);
            int var231 = this.a(var103, var118, var193, var203);
            int var234 = this.a(var103, var113, var183, var203);
            this.y = this.a(var225, var234, var231, var228, (1.0 - this.j) * this.m, (1.0 - this.j) * (1.0 - this.m), this.j * (1.0 - this.m), this.j * this.m);
            this.z = this.a(var225, var234, var231, var228, (1.0 - this.j) * this.l, (1.0 - this.j) * (1.0 - this.l), this.j * (1.0 - this.l), this.j * this.l);
            this.A = this.a(var225, var234, var231, var228, (1.0 - this.k) * this.l, (1.0 - this.k) * (1.0 - this.l), this.k * (1.0 - this.l), this.k * this.l);
            this.B = this.a(var225, var234, var231, var228, (1.0 - this.k) * this.m, (1.0 - this.k) * (1.0 - this.m), this.k * (1.0 - this.m), this.k * this.m);
            if (var1.b(de.f) && var11) {
                this.C = this.D = this.E = this.F = var3 * 0.6F;
                this.G = this.H = this.I = this.J = var4 * 0.6F;
                this.K = this.L = this.M = this.N = var5 * 0.6F;
            } else {
                this.C = this.D = this.E = this.F = 0.6F;
                this.G = this.H = this.I = this.J = 0.6F;
                this.K = this.L = this.M = this.N = 0.6F;
            }

            this.C *= var7;
            this.G *= var7;
            this.K *= var7;
            this.D *= var8;
            this.H *= var8;
            this.L *= var8;
            this.E *= var9;
            this.I *= var9;
            this.M *= var9;
            this.F *= var10;
            this.J *= var10;
            this.N *= var10;
            qu var240 = this.a(var1, this.a, var2, de.f);
            this.f(var1, var2, var240);
            var240 = var1.a(de.f);
            if (var240 != null && f && !this.b()) {
                this.C *= var3;
                this.D *= var3;
                this.E *= var3;
                this.F *= var3;
                this.G *= var4;
                this.H *= var4;
                this.I *= var4;
                this.J *= var4;
                this.K *= var5;
                this.L *= var5;
                this.M *= var5;
                this.N *= var5;
                this.f(var1, var2, var240);
            }

            var6 = true;
        }

        this.x = false;
        return var6;
    }

    private int a(int var1, int var2, int var3, int var4) {
        if (var1 == 0) {
            var1 = var4;
        }

        if (var2 == 0) {
            var2 = var4;
        }

        if (var3 == 0) {
            var3 = var4;
        }

        return var1 + var2 + var3 + var4 >> 2 & 16711935;
    }

    private int a(int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11) {
        int var13 = (int)((var1 >> 16 & 0xFF) * var5 + (var2 >> 16 & 0xFF) * var7 + (var3 >> 16 & 0xFF) * var9 + (var4 >> 16 & 0xFF) * var11) & 0xFF;
        int var14 = (int)((var1 & 0xFF) * var5 + (var2 & 0xFF) * var7 + (var3 & 0xFF) * var9 + (var4 & 0xFF) * var11) & 0xFF;
        return var13 << 16 | var14;
    }

    public boolean c(aju var1, cw var2, float var3, float var4, float var5) {
        this.x = false;
        bpw var6 = bpw.a;
        boolean var7 = false;
        float var8 = 0.5F;
        float var9 = 1.0F;
        float var10 = 0.8F;
        float var11 = 0.6F;
        float var12 = var9 * var3;
        float var13 = var9 * var4;
        float var14 = var9 * var5;
        float var15 = var8;
        float var16 = var10;
        float var17 = var11;
        float var18 = var8;
        float var19 = var10;
        float var20 = var11;
        float var21 = var8;
        float var22 = var10;
        float var23 = var11;
        if (var1 != ajz.c) {
            var15 *= var3;
            var16 *= var3;
            var17 *= var3;
            var18 *= var4;
            var19 *= var4;
            var20 *= var4;
            var21 *= var5;
            var22 *= var5;
            var23 *= var5;
        }

        int var24 = var1.c(this.a, var2);
        if (this.e || var1.a(this.a, var2.b(), de.a)) {
            var6.b(this.j > 0.0 ? var24 : var1.c(this.a, var2.b()));
            var6.b(var15, var18, var21);
            this.a(var1, var2, this.a(var1, this.a, var2, de.a));
            qu var25 = var1.a(de.a);
            if (var25 != null && f && !this.b()) {
                var6.b(var15 * var3, var18 * var4, var21 * var5);
                this.a(var1, var2, var25);
            }

            var7 = true;
        }

        if (this.e || var1.a(this.a, var2.a(), de.b)) {
            var6.b(this.k < 1.0 ? var24 : var1.c(this.a, var2.a()));
            var6.b(var12, var13, var14);
            this.b(var1, var2, this.a(var1, this.a, var2, de.b));
            qu var26 = var1.a(de.b);
            if (var26 != null && f && !this.b()) {
                var6.b(var12 * var3, var13 * var4, var14 * var5);
                this.c(var1, var2, var26);
            }

            var7 = true;
        }

        if (this.e || var1.a(this.a, var2.c(), de.c)) {
            var6.b(this.l > 0.0 ? var24 : var1.c(this.a, var2.c()));
            var6.b(var16, var19, var22);
            qu var27 = this.a(var1, this.a, var2, de.c);
            this.c(var1, var2, var27);
            var27 = var1.a(de.c);
            if (var27 != null && f && !this.b()) {
                var6.b(var16 * var3, var19 * var4, var22 * var5);
                this.c(var1, var2, var27);
            }

            var7 = true;
        }

        if (this.e || var1.a(this.a, var2.d(), de.d)) {
            var6.b(this.m < 1.0 ? var24 : var1.c(this.a, var2.d()));
            var6.b(var16, var19, var22);
            qu var29 = this.a(var1, this.a, var2, de.d);
            this.d(var1, var2, var29);
            var29 = var1.a(de.d);
            if (var29 != null && f && !this.b()) {
                var6.b(var16 * var3, var19 * var4, var22 * var5);
                this.d(var1, var2, var29);
            }

            var7 = true;
        }

        if (this.e || var1.a(this.a, var2.e(), de.e)) {
            var6.b(this.h > 0.0 ? var24 : var1.c(this.a, var2.e()));
            var6.b(var17, var20, var23);
            qu var31 = this.a(var1, this.a, var2, de.e);
            this.e(var1, var2, var31);
            var31 = var1.a(de.e);
            if (var31 != null && f && !this.b()) {
                var6.b(var17 * var3, var20 * var4, var23 * var5);
                this.e(var1, var2, var31);
            }

            var7 = true;
        }

        if (this.e || var1.a(this.a, var2.f(), de.f)) {
            var6.b(this.i < 1.0 ? var24 : var1.c(this.a, var2.f()));
            var6.b(var17, var20, var23);
            qu var33 = this.a(var1, this.a, var2, de.f);
            this.f(var1, var2, var33);
            var33 = var1.a(de.f);
            if (var33 != null && f && !this.b()) {
                var6.b(var17 * var3, var20 * var4, var23 * var5);
                this.f(var1, var2, var33);
            }

            var7 = true;
        }

        return var7;
    }

    public void a(aju var1, cw var2, qu var3) {
        this.a(var1, var2.n(), var2.o(), var2.p(), var3);
    }

    public void a(aju var1, double var2, double var4, double var6, qu var8) {
        bpw var9 = bpw.a;
        if (this.b()) {
            var8 = this.b;
        }

        double var10 = var8.a(this.h * 16.0);
        double var12 = var8.a(this.i * 16.0);
        double var14 = var8.b(this.l * 16.0);
        double var16 = var8.b(this.m * 16.0);
        if (this.h < 0.0 || this.i > 1.0) {
            var10 = var8.c();
            var12 = var8.d();
        }

        if (this.l < 0.0 || this.m > 1.0) {
            var14 = var8.e();
            var16 = var8.f();
        }

        double var18 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.s == 2) {
            var10 = var8.a(this.l * 16.0);
            var14 = var8.b(16.0 - this.i * 16.0);
            var12 = var8.a(this.m * 16.0);
            var16 = var8.b(16.0 - this.h * 16.0);
            var22 = var14;
            var24 = var16;
            var18 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.s == 1) {
            var10 = var8.a(16.0 - this.m * 16.0);
            var14 = var8.b(this.h * 16.0);
            var12 = var8.a(16.0 - this.l * 16.0);
            var16 = var8.b(this.i * 16.0);
            var18 = var12;
            var20 = var10;
            var10 = var18;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.s == 3) {
            var10 = var8.a(16.0 - this.h * 16.0);
            var12 = var8.a(16.0 - this.i * 16.0);
            var14 = var8.b(16.0 - this.l * 16.0);
            var16 = var8.b(16.0 - this.m * 16.0);
            var18 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.h;
        double var28 = var2 + this.i;
        double var30 = var4 + this.j;
        double var32 = var6 + this.l;
        double var34 = var6 + this.m;
        if (this.t) {
            var26 = var2 + this.i;
            var28 = var2 + this.h;
        }

        if (this.x) {
            var9.b(this.C, this.G, this.K);
            var9.b(this.y);
            var9.a(var26, var30, var34, var20, var24);
            var9.b(this.D, this.H, this.L);
            var9.b(this.z);
            var9.a(var26, var30, var32, var10, var14);
            var9.b(this.E, this.I, this.M);
            var9.b(this.A);
            var9.a(var28, var30, var32, var18, var22);
            var9.b(this.F, this.J, this.N);
            var9.b(this.B);
            var9.a(var28, var30, var34, var12, var16);
        } else {
            var9.a(var26, var30, var34, var20, var24);
            var9.a(var26, var30, var32, var10, var14);
            var9.a(var28, var30, var32, var18, var22);
            var9.a(var28, var30, var34, var12, var16);
        }
    }

    public void b(aju var1, cw var2, qu var3) {
        this.b(var1, var2.n(), var2.o(), var2.p(), var3);
    }

    public void b(aju var1, double var2, double var4, double var6, qu var8) {
        bpw var9 = bpw.a;
        if (this.b()) {
            var8 = this.b;
        }

        double var10 = var8.a(this.h * 16.0);
        double var12 = var8.a(this.i * 16.0);
        double var14 = var8.b(this.l * 16.0);
        double var16 = var8.b(this.m * 16.0);
        if (this.h < 0.0 || this.i > 1.0) {
            var10 = var8.c();
            var12 = var8.d();
        }

        if (this.l < 0.0 || this.m > 1.0) {
            var14 = var8.e();
            var16 = var8.f();
        }

        double var18 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.r == 1) {
            var10 = var8.a(this.l * 16.0);
            var14 = var8.b(16.0 - this.i * 16.0);
            var12 = var8.a(this.m * 16.0);
            var16 = var8.b(16.0 - this.h * 16.0);
            var22 = var14;
            var24 = var16;
            var18 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.r == 2) {
            var10 = var8.a(16.0 - this.m * 16.0);
            var14 = var8.b(this.h * 16.0);
            var12 = var8.a(16.0 - this.l * 16.0);
            var16 = var8.b(this.i * 16.0);
            var18 = var12;
            var20 = var10;
            var10 = var18;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.r == 3) {
            var10 = var8.a(16.0 - this.h * 16.0);
            var12 = var8.a(16.0 - this.i * 16.0);
            var14 = var8.b(16.0 - this.l * 16.0);
            var16 = var8.b(16.0 - this.m * 16.0);
            var18 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.h;
        double var28 = var2 + this.i;
        double var30 = var4 + this.k;
        double var32 = var6 + this.l;
        double var34 = var6 + this.m;
        if (this.t) {
            var26 = var2 + this.i;
            var28 = var2 + this.h;
        }

        if (this.x) {
            var9.b(this.C, this.G, this.K);
            var9.b(this.y);
            var9.a(var28, var30, var34, var12, var16);
            var9.b(this.D, this.H, this.L);
            var9.b(this.z);
            var9.a(var28, var30, var32, var18, var22);
            var9.b(this.E, this.I, this.M);
            var9.b(this.A);
            var9.a(var26, var30, var32, var10, var14);
            var9.b(this.F, this.J, this.N);
            var9.b(this.B);
            var9.a(var26, var30, var34, var20, var24);
        } else {
            var9.a(var28, var30, var34, var12, var16);
            var9.a(var28, var30, var32, var18, var22);
            var9.a(var26, var30, var32, var10, var14);
            var9.a(var26, var30, var34, var20, var24);
        }
    }

    public void c(aju var1, cw var2, qu var3) {
        this.c(var1, var2.n(), var2.o(), var2.p(), var3);
    }

    public void c(aju var1, double var2, double var4, double var6, qu var8) {
        bpw var9 = bpw.a;
        if (this.b()) {
            var8 = this.b;
        }

        double var10 = var8.a(this.h * 16.0);
        double var12 = var8.a(this.i * 16.0);
        if (this.d) {
            var12 = var8.a((1.0 - this.h) * 16.0);
            var10 = var8.a((1.0 - this.i) * 16.0);
        }

        double var14 = var8.b(16.0 - this.k * 16.0);
        double var16 = var8.b(16.0 - this.j * 16.0);
        if (this.c) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.h < 0.0 || this.i > 1.0) {
            var10 = var8.c();
            var12 = var8.d();
        }

        if (this.j < 0.0 || this.k > 1.0) {
            var14 = var8.e();
            var16 = var8.f();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.n == 2) {
            var10 = var8.a(this.j * 16.0);
            var12 = var8.a(this.k * 16.0);
            var14 = var8.b(16.0 - this.h * 16.0);
            var16 = var8.b(16.0 - this.i * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.n == 1) {
            var10 = var8.a(16.0 - this.k * 16.0);
            var12 = var8.a(16.0 - this.j * 16.0);
            var14 = var8.b(this.i * 16.0);
            var16 = var8.b(this.h * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.n == 3) {
            var10 = var8.a(16.0 - this.h * 16.0);
            var12 = var8.a(16.0 - this.i * 16.0);
            var14 = var8.b(this.k * 16.0);
            var16 = var8.b(this.j * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.h;
        double var28 = var2 + this.i;
        double var30 = var4 + this.j;
        double var32 = var4 + this.k;
        double var34 = var6 + this.l;
        if (this.t) {
            var26 = var2 + this.i;
            var28 = var2 + this.h;
        }

        if (this.x) {
            var9.b(this.C, this.G, this.K);
            var9.b(this.y);
            var9.a(var26, var32, var34, var40, var22);
            var9.b(this.D, this.H, this.L);
            var9.b(this.z);
            var9.a(var28, var32, var34, var10, var14);
            var9.b(this.E, this.I, this.M);
            var9.b(this.A);
            var9.a(var28, var30, var34, var20, var24);
            var9.b(this.F, this.J, this.N);
            var9.b(this.B);
            var9.a(var26, var30, var34, var12, var16);
        } else {
            var9.a(var26, var32, var34, var40, var22);
            var9.a(var28, var32, var34, var10, var14);
            var9.a(var28, var30, var34, var20, var24);
            var9.a(var26, var30, var34, var12, var16);
        }
    }

    public void d(aju var1, cw var2, qu var3) {
        this.d(var1, var2.n(), var2.o(), var2.p(), var3);
    }

    public void d(aju var1, double var2, double var4, double var6, qu var8) {
        bpw var9 = bpw.a;
        if (this.b()) {
            var8 = this.b;
        }

        double var10 = var8.a(this.h * 16.0);
        double var12 = var8.a(this.i * 16.0);
        double var14 = var8.b(16.0 - this.k * 16.0);
        double var16 = var8.b(16.0 - this.j * 16.0);
        if (this.c) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.h < 0.0 || this.i > 1.0) {
            var10 = var8.c();
            var12 = var8.d();
        }

        if (this.j < 0.0 || this.k > 1.0) {
            var14 = var8.e();
            var16 = var8.f();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.o == 1) {
            var10 = var8.a(this.j * 16.0);
            var16 = var8.b(16.0 - this.h * 16.0);
            var12 = var8.a(this.k * 16.0);
            var14 = var8.b(16.0 - this.i * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.o == 2) {
            var10 = var8.a(16.0 - this.k * 16.0);
            var14 = var8.b(this.h * 16.0);
            var12 = var8.a(16.0 - this.j * 16.0);
            var16 = var8.b(this.i * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.o == 3) {
            var10 = var8.a(16.0 - this.h * 16.0);
            var12 = var8.a(16.0 - this.i * 16.0);
            var14 = var8.b(this.k * 16.0);
            var16 = var8.b(this.j * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.h;
        double var28 = var2 + this.i;
        double var30 = var4 + this.j;
        double var32 = var4 + this.k;
        double var34 = var6 + this.m;
        if (this.t) {
            var26 = var2 + this.i;
            var28 = var2 + this.h;
        }

        if (this.x) {
            var9.b(this.C, this.G, this.K);
            var9.b(this.y);
            var9.a(var26, var32, var34, var10, var14);
            var9.b(this.D, this.H, this.L);
            var9.b(this.z);
            var9.a(var26, var30, var34, var20, var24);
            var9.b(this.E, this.I, this.M);
            var9.b(this.A);
            var9.a(var28, var30, var34, var12, var16);
            var9.b(this.F, this.J, this.N);
            var9.b(this.B);
            var9.a(var28, var32, var34, var40, var22);
        } else {
            var9.a(var26, var32, var34, var10, var14);
            var9.a(var26, var30, var34, var20, var24);
            var9.a(var28, var30, var34, var12, var16);
            var9.a(var28, var32, var34, var40, var22);
        }
    }

    public void e(aju var1, cw var2, qu var3) {
        this.e(var1, var2.n(), var2.o(), var2.p(), var3);
    }

    public void e(aju var1, double var2, double var4, double var6, qu var8) {
        bpw var9 = bpw.a;
        if (this.b()) {
            var8 = this.b;
        }

        double var10 = var8.a(this.l * 16.0);
        double var12 = var8.a(this.m * 16.0);
        double var14 = var8.b(16.0 - this.k * 16.0);
        double var16 = var8.b(16.0 - this.j * 16.0);
        if (this.c) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.l < 0.0 || this.m > 1.0) {
            var10 = var8.c();
            var12 = var8.d();
        }

        if (this.j < 0.0 || this.k > 1.0) {
            var14 = var8.e();
            var16 = var8.f();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.q == 1) {
            var10 = var8.a(this.j * 16.0);
            var14 = var8.b(16.0 - this.m * 16.0);
            var12 = var8.a(this.k * 16.0);
            var16 = var8.b(16.0 - this.l * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.q == 2) {
            var10 = var8.a(16.0 - this.k * 16.0);
            var14 = var8.b(this.l * 16.0);
            var12 = var8.a(16.0 - this.j * 16.0);
            var16 = var8.b(this.m * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.q == 3) {
            var10 = var8.a(16.0 - this.l * 16.0);
            var12 = var8.a(16.0 - this.m * 16.0);
            var14 = var8.b(this.k * 16.0);
            var16 = var8.b(this.j * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.h;
        double var28 = var4 + this.j;
        double var30 = var4 + this.k;
        double var32 = var6 + this.l;
        double var34 = var6 + this.m;
        if (this.t) {
            var32 = var6 + this.m;
            var34 = var6 + this.l;
        }

        if (this.x) {
            var9.b(this.C, this.G, this.K);
            var9.b(this.y);
            var9.a(var26, var30, var34, var40, var22);
            var9.b(this.D, this.H, this.L);
            var9.b(this.z);
            var9.a(var26, var30, var32, var10, var14);
            var9.b(this.E, this.I, this.M);
            var9.b(this.A);
            var9.a(var26, var28, var32, var20, var24);
            var9.b(this.F, this.J, this.N);
            var9.b(this.B);
            var9.a(var26, var28, var34, var12, var16);
        } else {
            var9.a(var26, var30, var34, var40, var22);
            var9.a(var26, var30, var32, var10, var14);
            var9.a(var26, var28, var32, var20, var24);
            var9.a(var26, var28, var34, var12, var16);
        }
    }

    public void f(aju var1, cw var2, qu var3) {
        this.f(var1, var2.n(), var2.o(), var2.p(), var3);
    }

    public void f(aju var1, double var2, double var4, double var6, qu var8) {
        bpw var9 = bpw.a;
        if (this.b()) {
            var8 = this.b;
        }

        double var10 = var8.a(this.l * 16.0);
        double var12 = var8.a(this.m * 16.0);
        if (this.d) {
            var12 = var8.a((1.0 - this.l) * 16.0);
            var10 = var8.a((1.0 - this.m) * 16.0);
        }

        double var14 = var8.b(16.0 - this.k * 16.0);
        double var16 = var8.b(16.0 - this.j * 16.0);
        if (this.c) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.l < 0.0 || this.m > 1.0) {
            var10 = var8.c();
            var12 = var8.d();
        }

        if (this.j < 0.0 || this.k > 1.0) {
            var14 = var8.e();
            var16 = var8.f();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.p == 2) {
            var10 = var8.a(this.j * 16.0);
            var14 = var8.b(16.0 - this.l * 16.0);
            var12 = var8.a(this.k * 16.0);
            var16 = var8.b(16.0 - this.m * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.p == 1) {
            var10 = var8.a(16.0 - this.k * 16.0);
            var14 = var8.b(this.m * 16.0);
            var12 = var8.a(16.0 - this.j * 16.0);
            var16 = var8.b(this.l * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.p == 3) {
            var10 = var8.a(16.0 - this.l * 16.0);
            var12 = var8.a(16.0 - this.m * 16.0);
            var14 = var8.b(this.k * 16.0);
            var16 = var8.b(this.j * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.i;
        double var28 = var4 + this.j;
        double var30 = var4 + this.k;
        double var32 = var6 + this.l;
        double var34 = var6 + this.m;
        if (this.t) {
            var32 = var6 + this.m;
            var34 = var6 + this.l;
        }

        if (this.x) {
            var9.b(this.C, this.G, this.K);
            var9.b(this.y);
            var9.a(var26, var28, var34, var20, var24);
            var9.b(this.D, this.H, this.L);
            var9.b(this.z);
            var9.a(var26, var28, var32, var12, var16);
            var9.b(this.E, this.I, this.M);
            var9.b(this.A);
            var9.a(var26, var30, var32, var40, var22);
            var9.b(this.F, this.J, this.N);
            var9.b(this.B);
            var9.a(var26, var30, var34, var10, var14);
        } else {
            var9.a(var26, var28, var34, var20, var24);
            var9.a(var26, var28, var32, var12, var16);
            var9.a(var26, var30, var32, var40, var22);
            var9.a(var26, var30, var34, var10, var14);
        }
    }

    protected void b(aju var1, int var2, float var3) {
        if (this.g) {
            int var4 = var1.h(var2);
            if (var1 == ajz.c) {
                var4 = 16777215;
            }

            float var5 = (var4 >> 16 & 0xFF) / 255.0F;
            float var6 = (var4 >> 8 & 0xFF) / 255.0F;
            float var7 = (var4 & 0xFF) / 255.0F;
            GL11.glColor4f(var5 * var3, var6 * var3, var7 * var3, 1.0F);
        }
    }

    public void a(aju var1, int var2, float var3) {
        bpw var4 = bpw.a;
        boolean var5 = var1 == ajz.c;
        int var6 = var1.b();
        if (var1 == ajz.z || var1 == ajz.cd || var1 == ajz.al) {
            var2 = 3;
        } else if (var6 == 16) {
            var2 = de.b.a();
        }

        this.b(var1, var2, var3);
        this.a(var1);
        var1.f();
        this.a(var1);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        var4.b();
        var4.c(0.0F, -1.0F, 0.0F);
        this.a(var1, 0.0, 0.0, 0.0, this.a(var1, de.a, var2));
        var4.a();
        if (var5 && this.g) {
            int var7 = var1.h(var2);
            float var8 = (var7 >> 16 & 0xFF) / 255.0F;
            float var9 = (var7 >> 8 & 0xFF) / 255.0F;
            float var10 = (var7 & 0xFF) / 255.0F;
            GL11.glColor4f(var8 * var3, var9 * var3, var10 * var3, 1.0F);
        }

        var4.b();
        var4.c(0.0F, 1.0F, 0.0F);
        this.b(var1, 0.0, 0.0, 0.0, this.a(var1, de.b, var2));
        var4.a();
        if (var5 && this.g) {
            GL11.glColor4f(var3, var3, var3, 1.0F);
        }

        var4.b();
        var4.c(0.0F, 0.0F, -1.0F);
        this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c, var2));
        var4.a();
        var4.b();
        var4.c(0.0F, 0.0F, 1.0F);
        this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d, var2));
        var4.a();
        var4.b();
        var4.c(-1.0F, 0.0F, 0.0F);
        this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e, var2));
        var4.a();
        var4.b();
        var4.c(1.0F, 0.0F, 0.0F);
        this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f, var2));
        var4.a();
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }

    public qu a(aju var1, ahw var2, cw var3, de var4) {
        return this.b(var1.e(var2, var3, var4));
    }

    public qu a(aju var1, de var2, int var3) {
        return this.b(var1.a(var2, var3));
    }

    public qu a(aju var1, de var2) {
        return this.b(var1.c(var2));
    }

    public qu b(aju var1) {
        return this.b(var1.c(de.b));
    }

    public qu b(qu var1) {
        if (var1 == null) {
            var1 = ((bvr)bby.B().P().b(bvr.b)).b("missingno");
        }

        return var1;
    }
}

