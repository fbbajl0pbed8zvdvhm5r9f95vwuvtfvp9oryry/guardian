import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bdd extends bde {
    private static final bwp f = new bwp("textures/misc/vignette.png");
    private static final bwp g = new bwp("textures/gui/widgets.png");
    private static final bwp h = new bwp("textures/misc/pumpkinblur.png");
    private static final btp i = new btp();
    private final Random j = new Random();
    private final bby k;
    private final bdk l;
    private final bdy m;
    private int n;
    private String o = "";
    private int p;
    private boolean q;
    public float a = 1.0F;
    private int r;
    private ado s;

    public bdd(bby var1) {
        this.k = var1;
        this.l = new bdk(var1);
        this.m = new bdy(this.k);
    }

    public void a(float var1, boolean var2, int var3, int var4) {
        bdi var5 = new bdi(this.k, this.k.d, this.k.e);
        int var6 = var5.a();
        int var7 = var5.b();
        bdc var8 = this.k.l;
        this.k.p.g();
        GL11.glEnable(3042);
        if (bby.x()) {
            this.a(this.k.h.c(var1), var6, var7);
        } else {
            cbj.c(770, 771, 1, 0);
        }

        ado var9 = this.k.h.bm.e(3);
        if (this.k.u.aw == 0 && var9 != null && var9.b() == adm.a(ajz.aK)) {
            this.b(var6, var7);
        }

        if (!this.k.h.a(rp.k)) {
            float var10 = this.k.h.bN + (this.k.h.bM - this.k.h.bN) * var1;
            if (var10 > 0.0F) {
                this.b(var10, var6, var7);
            }
        }

        if (!this.k.c.a()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.k.P().a(g);
            zf var31 = this.k.h.bm;
            this.e = -90.0F;
            this.b(var6 / 2 - 91, var7 - 22, 0, 0, 182, 22);
            this.b(var6 / 2 - 91 - 1 + var31.c * 20, var7 - 22 - 1, 0, 22, 24, 22);
            this.k.P().a(d);
            GL11.glEnable(3042);
            if (!this.k.u.ax) {
                cbj.c(775, 769, 1, 0);
                this.b(var6 / 2 - 7, var7 / 2 - 7, 0, 0, 16, 16);
            }

            cbj.c(770, 771, 1, 0);
            this.k.z.a("bossHealth");
            this.d();
            this.k.z.b();
            if (this.k.c.b()) {
                this.a(var6, var7);
            }

            this.k.z.a("actionBar");
            GL11.glEnable(32826);
            bbw.c();

            for (int var11 = 0; var11 < 9; var11++) {
                int var12 = var6 / 2 - 90 + var11 * 20 + 2;
                int var13 = var7 - 16 - 3;
                this.a(var11, var12, var13, var1);
            }

            bbw.a();
            GL11.glDisable(32826);
            this.k.z.b();
            GL11.glDisable(3042);
        }

        if (this.k.h.bN() > 0) {
            this.k.z.a("sleep");
            GL11.glDisable(2929);
            GL11.glDisable(3008);
            int var32 = this.k.h.bN();
            float var34 = var32 / 100.0F;
            if (var34 > 1.0F) {
                var34 = 1.0F - (var32 - 100) / 10.0F;
            }

            int var36 = (int)(220.0F * var34) << 24 | 1052704;
            a(0, 0, var6, var7, var36);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.k.z.b();
        }

        int var33 = 16777215;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int var35 = var6 / 2 - 91;
        if (this.k.h.u()) {
            this.k.z.a("jumpBar");
            this.k.P().a(bde.d);
            float var37 = this.k.h.v();
            short var46 = 182;
            int var14 = (int)(var37 * (var46 + 1));
            int var15 = var7 - 32 + 3;
            this.b(var35, var15, 0, 84, var46, 5);
            if (var14 > 0) {
                this.b(var35, var15, 0, 89, var14, 5);
            }

            this.k.z.b();
        } else if (this.k.c.f()) {
            this.k.z.a("expBar");
            this.k.P().a(bde.d);
            int var38 = this.k.h.bR();
            if (var38 > 0) {
                short var47 = 182;
                int var53 = (int)(this.k.h.bH * (var47 + 1));
                int var59 = var7 - 32 + 3;
                this.b(var35, var59, 0, 64, var47, 5);
                if (var53 > 0) {
                    this.b(var35, var59, 0, 69, var53, 5);
                }
            }

            this.k.z.b();
            if (this.k.h.bF > 0) {
                this.k.z.a("expLevel");
                boolean var48 = false;
                int var54 = var48 ? 16777215 : 8453920;
                String var60 = "" + this.k.h.bF;
                int var16 = (var6 - var8.a(var60)) / 2;
                int var17 = var7 - 31 - 4;
                boolean var18 = false;
                var8.b(var60, var16 + 1, var17, 0);
                var8.b(var60, var16 - 1, var17, 0);
                var8.b(var60, var16, var17 + 1, 0);
                var8.b(var60, var16, var17 - 1, 0);
                var8.b(var60, var16, var17, var54);
                this.k.z.b();
            }
        }

        if (this.k.u.B) {
            this.k.z.a("toolHighlight");
            if (this.r > 0 && this.s != null) {
                String var39 = this.s.s();
                int var49 = (var6 - var8.a(var39)) / 2;
                int var55 = var7 - 59;
                if (!this.k.c.b()) {
                    var55 += 14;
                }

                int var61 = (int)(this.r * 256.0F / 10.0F);
                if (var61 > 255) {
                    var61 = 255;
                }

                if (var61 > 0) {
                    GL11.glPushMatrix();
                    GL11.glEnable(3042);
                    cbj.c(770, 771, 1, 0);
                    var8.a(var39, var49, var55, 16777215 + (var61 << 24));
                    GL11.glDisable(3042);
                    GL11.glPopMatrix();
                }
            }

            this.k.z.b();
        }

        if (this.k.u()) {
            this.k.z.a("demo");
            String var40 = "";
            if (this.k.f.J() >= 120500L) {
                var40 = bxe.a("demo.demoExpired");
            } else {
                var40 = bxe.a("demo.remainingTime", qe.a((int)(120500L - this.k.f.J())));
            }

            int var50 = var8.a(var40);
            var8.a(var40, var6 - var50 - 10, 5, 16777215);
            this.k.z.b();
        }

        if (this.k.u.ax) {
            this.k.z.a("debug");
            GL11.glPushMatrix();
            var8.a("Minecraft 14w04a (" + this.k.B + ")", 2, 2, 16777215);
            var8.a(this.k.q(), 2, 12, 16777215);
            var8.a(this.k.r(), 2, 22, 16777215);
            var8.a(this.k.t(), 2, 32, 16777215);
            var8.a(this.k.s(), 2, 42, 16777215);
            long var42 = Runtime.getRuntime().maxMemory();
            long var56 = Runtime.getRuntime().totalMemory();
            long var63 = Runtime.getRuntime().freeMemory();
            long var66 = var56 - var63;
            String var20 = "Used memory: " + var66 * 100L / var42 + "% (" + var66 / 1024L / 1024L + "MB) of " + var42 / 1024L / 1024L + "MB";
            int var21 = 14737632;
            this.b(var8, var20, var6 - var8.a(var20) - 2, 2, 14737632);
            var20 = "Allocated memory: " + var56 * 100L / var42 + "% (" + var56 / 1024L / 1024L + "MB)";
            this.b(var8, var20, var6 - var8.a(var20) - 2, 12, 14737632);
            cw var22 = new cw(this.k.h);
            int var23 = var22.n();
            int var24 = var22.p();
            de var25 = this.k.h.aD();
            this.b(
                var8, String.format("%sx: %.5f (%d) // c: %d (%d)", var25.j() == dg.a ? a.r : "", this.k.h.s, var23, var23 >> 4, var23 & 15), 2, 64, 14737632
            );
            this.b(var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.k.h.C.b, this.k.h.t), 2, 72, 14737632);
            this.b(
                var8, String.format("%sz: %.5f (%d) // c: %d (%d)", var25.j() == dg.c ? a.r : "", this.k.h.u, var24, var24 >> 4, var24 & 15), 2, 80, 14737632
            );
            this.b(var8, "f: " + var25 + " / " + py.g(this.k.h.y), 2, 88, 14737632);
            if (this.k.f != null && this.k.f.e(var22)) {
                aqz var26 = this.k.f.f(var22);
                this.b(
                    var8,
                    "lc: "
                        + (var26.g() + 15)
                        + " b: "
                        + var26.a(var22, this.k.f.v()).ag
                        + " bl: "
                        + var26.a(ahy.b, var22)
                        + " sl: "
                        + var26.a(ahy.a, var22)
                        + " rl: "
                        + var26.b(var22, 0),
                    2,
                    96,
                    14737632
                );
            }

            this.b(
                var8, String.format("ws: %.3f, fs: %.3f, g: %b, fl: %d", this.k.h.bE.b(), this.k.h.bE.a(), this.k.h.D, this.k.f.m(var22).o()), 2, 104, 14737632
            );
            if (this.k.p != null && this.k.p.a()) {
                this.b(var8, String.format("shader: %s", this.k.p.e().b()), 2, 112, 14737632);
            }

            GL11.glPopMatrix();
            this.k.z.b();
        }

        if (this.p > 0) {
            this.k.z.a("overlayMessage");
            float var43 = this.p - var1;
            int var51 = (int)(var43 * 255.0F / 20.0F);
            if (var51 > 255) {
                var51 = 255;
            }

            if (var51 > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var6 / 2, var7 - 68, 0.0F);
                GL11.glEnable(3042);
                cbj.c(770, 771, 1, 0);
                int var57 = 16777215;
                if (this.q) {
                    var57 = Color.HSBtoRGB(var43 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                var8.b(this.o, -var8.a(this.o) / 2, -4, var57 + (var51 << 24 & 0xFF000000));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.k.z.b();
        }

        bbh var44 = this.k.f.Y().a(1);
        if (var44 != null) {
            this.a(var44, var7, var6, var8);
        }

        GL11.glEnable(3042);
        cbj.c(770, 771, 1, 0);
        GL11.glDisable(3008);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var7 - 48, 0.0F);
        this.k.z.a("chat");
        this.l.a(this.n);
        this.k.z.b();
        GL11.glPopMatrix();
        var44 = this.k.f.Y().a(0);
        if (this.k.u.ah.d() && (!this.k.F() || this.k.h.b.a.size() > 1 || var44 != null)) {
            this.k.z.a("playerList");
            bms var52 = this.k.h.b;
            List var58 = var52.a;
            int var62 = var52.b;
            int var64 = var62;

            int var65;
            for (var65 = 1; var64 > 20; var64 = (var62 + var65 - 1) / var65) {
                var65++;
            }

            int var67 = 300 / var65;
            if (var67 > 150) {
                var67 = 150;
            }

            int var19 = (var6 - var65 * var67) / 2;
            byte var69 = 10;
            a(var19 - 1, var69 - 1, var19 + var67 * var65, var69 + 9 * var64, Integer.MIN_VALUE);

            for (int var70 = 0; var70 < var62; var70++) {
                int var71 = var19 + var70 % var65 * var67;
                int var72 = var69 + var70 / var65 * 9;
                a(var71, var72, var71 + var67 - 1, var72 + 8, 553648127);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3008);
                if (var70 < var58.size()) {
                    bnb var73 = (bnb)var58.get(var70);
                    bbi var74 = this.k.f.Y().i(var73.a);
                    String var75 = bbi.a(var74, var73.a);
                    var8.a(var75, var71, var72, 16777215);
                    if (var44 != null) {
                        int var27 = var71 + var8.a(var75) + 5;
                        int var28 = var71 + var67 - 12 - 5;
                        if (var28 - var27 > 5) {
                            bbj var29 = var44.a().a(var73.a, var44);
                            String var30 = a.o + "" + var29.c();
                            var8.a(var30, var28 - var8.a(var30), var72, 16777215);
                        }
                    }

                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    this.k.P().a(d);
                    byte var76 = 0;
                    byte var77 = 0;
                    if (var73.b < 0) {
                        var77 = 5;
                    } else if (var73.b < 150) {
                        var77 = 0;
                    } else if (var73.b < 300) {
                        var77 = 1;
                    } else if (var73.b < 600) {
                        var77 = 2;
                    } else if (var73.b < 1000) {
                        var77 = 3;
                    } else {
                        var77 = 4;
                    }

                    this.e += 100.0F;
                    this.b(var71 + var67 - 12, var72, 0 + var76 * 10, 176 + var77 * 8, 10, 8);
                    this.e -= 100.0F;
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3008);
    }

    public void a(float var1, float var2) {
        this.m.a((int)(var1 - 10.0F), 10);
    }

    private void a(bbh var1, int var2, int var3, bdc var4) {
        bbm var5 = var1.a();
        Collection var6 = var5.i(var1);
        if (var6.size() <= 15) {
            int var7 = var4.a(var1.d());

            for (bbj var9 : var6) {
                bbi var10 = var5.i(var9.e());
                String var11 = bbi.a(var10, var9.e()) + ": " + a.m + var9.c();
                var7 = Math.max(var7, var4.a(var11));
            }

            int var22 = var6.size() * var4.a;
            int var23 = var2 / 2 + var22 / 3;
            byte var24 = 3;
            int var25 = var3 - var7 - var24;
            int var12 = 0;

            for (bbj var14 : var6) {
                var12++;
                bbi var15 = var5.i(var14.e());
                String var16 = bbi.a(var15, var14.e());
                String var17 = a.m + "" + var14.c();
                int var18 = var25;
                int var19 = var23 - var12 * var4.a;
                int var20 = var3 - var24 + 2;
                a(var18 - 2, var19, var20, var19 + var4.a, 1342177280);
                var4.b(var16, var18, var19, 553648127);
                var4.b(var17, var20 - var4.a(var17), var19, 553648127);
                if (var12 == var6.size()) {
                    String var21 = var1.d();
                    a(var18 - 2, var19 - var4.a - 1, var20, var19 - 1, 1610612736);
                    a(var18 - 2, var19 - 1, var20, var19, 1342177280);
                    var4.b(var21, var18 + var7 / 2 - var4.a(var21) / 2, var19 - var4.a, 553648127);
                }
            }
        }
    }

    private void a(int var1, int var2) {
        boolean var3 = this.k.h.ad / 3 % 2 == 1;
        if (this.k.h.ad < 10) {
            var3 = false;
        }

        int var4 = py.f(this.k.h.aU());
        int var5 = py.f(this.k.h.aw);
        this.j.setSeed(this.n * 312871);
        boolean var6 = false;
        aab var7 = this.k.h.bS();
        int var8 = var7.a();
        int var9 = var7.b();
        te var10 = this.k.h.a(yk.a);
        int var11 = var1 / 2 - 91;
        int var12 = var1 / 2 + 91;
        int var13 = var2 - 39;
        float var14 = (float)var10.e();
        float var15 = this.k.h.bv();
        int var16 = py.f((var14 + var15) / 2.0F / 10.0F);
        int var17 = Math.max(10 - (var16 - 2), 3);
        int var18 = var13 - (var16 - 1) * var17 - 10;
        float var19 = var15;
        int var20 = this.k.h.aY();
        int var21 = -1;
        if (this.k.h.a(rp.l)) {
            var21 = this.n % py.f(var14 + 5.0F);
        }

        this.k.z.a("armor");

        for (int var22 = 0; var22 < 10; var22++) {
            if (var20 > 0) {
                int var23 = var11 + var22 * 8;
                if (var22 * 2 + 1 < var20) {
                    this.b(var23, var18, 34, 9, 9, 9);
                }

                if (var22 * 2 + 1 == var20) {
                    this.b(var23, var18, 25, 9, 9, 9);
                }

                if (var22 * 2 + 1 > var20) {
                    this.b(var23, var18, 16, 9, 9, 9);
                }
            }
        }

        this.k.z.c("health");

        for (int var34 = py.f((var14 + var15) / 2.0F) - 1; var34 >= 0; var34--) {
            byte var36 = 16;
            if (this.k.h.a(rp.u)) {
                var36 += 36;
            } else if (this.k.h.a(rp.v)) {
                var36 += 72;
            }

            byte var24 = 0;
            if (var3) {
                var24 = 1;
            }

            int var25 = py.f((var34 + 1) / 10.0F) - 1;
            int var26 = var11 + var34 % 10 * 8;
            int var27 = var13 - var25 * var17;
            if (var4 <= 4) {
                var27 += this.j.nextInt(2);
            }

            if (var34 == var21) {
                var27 -= 2;
            }

            byte var28 = 0;
            if (this.k.f.O().t()) {
                var28 = 5;
            }

            this.b(var26, var27, 16 + var24 * 9, 9 * var28, 9, 9);
            if (var3) {
                if (var34 * 2 + 1 < var5) {
                    this.b(var26, var27, var36 + 54, 9 * var28, 9, 9);
                }

                if (var34 * 2 + 1 == var5) {
                    this.b(var26, var27, var36 + 63, 9 * var28, 9, 9);
                }
            }

            if (var19 > 0.0F) {
                if (var19 == var15 && var15 % 2.0F == 1.0F) {
                    this.b(var26, var27, var36 + 153, 9 * var28, 9, 9);
                } else {
                    this.b(var26, var27, var36 + 144, 9 * var28, 9, 9);
                }

                var19 -= 2.0F;
            } else {
                if (var34 * 2 + 1 < var4) {
                    this.b(var26, var27, var36 + 36, 9 * var28, 9, 9);
                }

                if (var34 * 2 + 1 == var4) {
                    this.b(var26, var27, var36 + 45, 9 * var28, 9, 9);
                }
            }
        }

        ru var35 = this.k.h.m;
        if (var35 == null) {
            this.k.z.c("food");

            for (int var37 = 0; var37 < 10; var37++) {
                int var40 = var13;
                byte var43 = 16;
                byte var46 = 0;
                if (this.k.h.a(rp.s)) {
                    var43 += 36;
                    var46 = 13;
                }

                if (this.k.h.bS().e() <= 0.0F && this.n % (var8 * 3 + 1) == 0) {
                    var40 += this.j.nextInt(3) - 1;
                }

                if (var6) {
                    var46 = 1;
                }

                int var49 = var12 - var37 * 8 - 9;
                this.b(var49, var40, 16 + var46 * 9, 27, 9, 9);
                if (var6) {
                    if (var37 * 2 + 1 < var9) {
                        this.b(var49, var40, var43 + 54, 27, 9, 9);
                    }

                    if (var37 * 2 + 1 == var9) {
                        this.b(var49, var40, var43 + 63, 27, 9, 9);
                    }
                }

                if (var37 * 2 + 1 < var8) {
                    this.b(var49, var40, var43 + 36, 27, 9, 9);
                }

                if (var37 * 2 + 1 == var8) {
                    this.b(var49, var40, var43 + 45, 27, 9, 9);
                }
            }
        } else if (var35 instanceof sr) {
            this.k.z.c("mountHealth");
            sr var38 = (sr)var35;
            int var41 = (int)Math.ceil(var38.aU());
            float var44 = var38.bb();
            int var47 = (int)(var44 + 0.5F) / 2;
            if (var47 > 30) {
                var47 = 30;
            }

            int var50 = var13;

            for (byte var51 = 0; var47 > 0; var51 += 20) {
                int var29 = Math.min(var47, 10);
                var47 -= var29;

                for (int var30 = 0; var30 < var29; var30++) {
                    byte var31 = 52;
                    byte var32 = 0;
                    if (var6) {
                        var32 = 1;
                    }

                    int var33 = var12 - var30 * 8 - 9;
                    this.b(var33, var50, var31 + var32 * 9, 9, 9, 9);
                    if (var30 * 2 + 1 + var51 < var41) {
                        this.b(var33, var50, var31 + 36, 9, 9, 9);
                    }

                    if (var30 * 2 + 1 + var51 == var41) {
                        this.b(var33, var50, var31 + 45, 9, 9, 9);
                    }
                }

                var50 -= 10;
            }
        }

        this.k.z.c("air");
        if (this.k.h.a(ayc.h)) {
            int var39 = this.k.h.as();
            int var42 = py.f((var39 - 2) * 10.0 / 300.0);
            int var45 = py.f(var39 * 10.0 / 300.0) - var42;

            for (int var48 = 0; var48 < var42 + var45; var48++) {
                if (var48 < var42) {
                    this.b(var12 - var48 * 8 - 9, var18, 16, 18, 9, 9);
                } else {
                    this.b(var12 - var48 * 8 - 9, var18, 25, 18, 9, 9);
                }
            }
        }

        this.k.z.b();
    }

    private void d() {
        if (bpc.c != null && bpc.b > 0) {
            bpc.b--;
            bdc var1 = this.k.l;
            bdi var2 = new bdi(this.k, this.k.d, this.k.e);
            int var3 = var2.a();
            short var4 = 182;
            int var5 = var3 / 2 - var4 / 2;
            int var6 = (int)(bpc.a * (var4 + 1));
            byte var7 = 12;
            this.b(var5, var7, 0, 74, var4, 5);
            this.b(var5, var7, 0, 74, var4, 5);
            if (var6 > 0) {
                this.b(var5, var7, 0, 79, var6, 5);
            }

            String var8 = bpc.c;
            var1.a(var8, var3 / 2 - var1.a(var8) / 2, var7 - 10, 16777215);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.k.P().a(d);
        }
    }

    private void b(int var1, int var2) {
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        cbj.c(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3008);
        this.k.P().a(h);
        bpw var3 = bpw.a;
        var3.b();
        var3.a(0.0, var2, -90.0, 0.0, 1.0);
        var3.a(var1, var2, -90.0, 1.0, 1.0);
        var3.a(var1, 0.0, -90.0, 1.0, 0.0);
        var3.a(0.0, 0.0, -90.0, 0.0, 0.0);
        var3.a();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void a(float var1, int var2, int var3) {
        var1 = 1.0F - var1;
        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        this.a = (float)(this.a + (var1 - this.a) * 0.01);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        cbj.c(0, 769, 1, 0);
        GL11.glColor4f(this.a, this.a, this.a, 1.0F);
        this.k.P().a(f);
        bpw var4 = bpw.a;
        var4.b();
        var4.a(0.0, var3, -90.0, 0.0, 1.0);
        var4.a(var2, var3, -90.0, 1.0, 1.0);
        var4.a(var2, 0.0, -90.0, 1.0, 0.0);
        var4.a(0.0, 0.0, -90.0, 0.0, 0.0);
        var4.a();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        cbj.c(770, 771, 1, 0);
    }

    private void b(float var1, int var2, int var3) {
        if (var1 < 1.0F) {
            var1 *= var1;
            var1 *= var1;
            var1 = var1 * 0.8F + 0.2F;
        }

        GL11.glDisable(3008);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        cbj.c(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var1);
        qu var4 = ajz.aO.c(de.b);
        this.k.P().a(bvr.b);
        float var5 = var4.c();
        float var6 = var4.e();
        float var7 = var4.d();
        float var8 = var4.f();
        bpw var9 = bpw.a;
        var9.b();
        var9.a(0.0, var3, -90.0, var5, var8);
        var9.a(var2, var3, -90.0, var7, var8);
        var9.a(var2, 0.0, -90.0, var7, var6);
        var9.a(0.0, 0.0, -90.0, var5, var6);
        var9.a();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void a(int var1, int var2, int var3, float var4) {
        ado var5 = this.k.h.bm.a[var1];
        if (var5 != null) {
            float var6 = var5.c - var4;
            if (var6 > 0.0F) {
                GL11.glPushMatrix();
                float var7 = 1.0F + var6 / 5.0F;
                GL11.glTranslatef(var2 + 8, var3 + 12, 0.0F);
                GL11.glScalef(1.0F / var7, (var7 + 1.0F) / 2.0F, 1.0F);
                GL11.glTranslatef(-(var2 + 8), -(var3 + 12), 0.0F);
            }

            i.b(this.k.l, this.k.P(), var5, var2, var3);
            if (var6 > 0.0F) {
                GL11.glPopMatrix();
            }

            i.c(this.k.l, this.k.P(), var5, var2, var3);
        }
    }

    public void a() {
        if (this.p > 0) {
            this.p--;
        }

        this.n++;
        this.m.a();
        if (this.k.h != null) {
            ado var1 = this.k.h.bm.j();
            if (var1 == null) {
                this.r = 0;
            } else if (this.s != null && var1.b() == this.s.b() && ado.a(var1, this.s) && (var1.g() || var1.k() == this.s.k())) {
                if (this.r > 0) {
                    this.r--;
                }
            } else {
                this.r = 40;
            }

            this.s = var1;
        }
    }

    public void a(String var1) {
        this.a(bxe.a("record.nowPlaying", var1), true);
    }

    public void a(String var1, boolean var2) {
        this.o = var1;
        this.p = 60;
        this.q = var2;
    }

    public void a(fv var1, boolean var2) {
        this.a(var1.c(), var2);
    }

    public bdk b() {
        return this.l;
    }

    public int c() {
        return this.n;
    }
}

