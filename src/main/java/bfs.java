import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bfs extends bfc implements bgb {
    private static final int y = ot.a * 24 - 112;
    private static final int z = ot.b * 24 - 112;
    private static final int A = ot.c * 24 - 77;
    private static final int B = ot.d * 24 - 77;
    private static final bwp C = new bwp("textures/gui/achievement/achievement_background.png");
    protected bfc a;
    protected int f = 256;
    protected int g = 202;
    protected int h;
    protected int i;
    protected float r = 1.0F;
    protected double s;
    protected double t;
    protected double u;
    protected double v;
    protected double w;
    protected double x;
    private int D;
    private ph E;
    private boolean F = true;

    public bfs(bfc var1, ph var2) {
        this.a = var1;
        this.E = var2;
        short var3 = 141;
        short var4 = 141;
        this.s = this.u = this.w = ot.f.a * 24 - var3 / 2 - 12;
        this.t = this.v = this.x = ot.f.b * 24 - var4 / 2;
    }

    @Override
    public void t_() {
        this.k.v().a(new jf(jg.b));
        this.n.clear();
        this.n.add(new bdt(1, this.l / 2 + 24, this.m / 2 + 74, 80, 20, bxe.a("gui.done")));
    }

    @Override
    protected void a(bdj var1) {
        if (!this.F) {
            if (var1.k == 1) {
                this.k.a(this.a);
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
        if (var2 == this.k.u.aa.i()) {
            this.k.a((bfc)null);
            this.k.l();
        } else {
            super.a(var1, var2);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        if (this.F) {
            this.s_();
            this.a(this.q, bxe.a("multiplayer.downloadingStats"), this.l / 2, this.m / 2, 16777215);
            this.a(this.q, b_[(int)(bby.K() / 150L % b_.length)], this.l / 2, this.m / 2 + this.q.a * 2, 16777215);
        } else {
            if (Mouse.isButtonDown(0)) {
                int var4 = (this.l - this.f) / 2;
                int var5 = (this.m - this.g) / 2;
                int var6 = var4 + 8;
                int var7 = var5 + 17;
                if ((this.D == 0 || this.D == 1) && var1 >= var6 && var1 < var6 + 224 && var2 >= var7 && var2 < var7 + 155) {
                    if (this.D == 0) {
                        this.D = 1;
                    } else {
                        this.u = this.u - (var1 - this.h) * this.r;
                        this.v = this.v - (var2 - this.i) * this.r;
                        this.w = this.s = this.u;
                        this.x = this.t = this.v;
                    }

                    this.h = var1;
                    this.i = var2;
                }
            } else {
                this.D = 0;
            }

            int var11 = Mouse.getDWheel();
            float var12 = this.r;
            if (var11 < 0) {
                this.r += 0.25F;
            } else if (var11 > 0) {
                this.r -= 0.25F;
            }

            this.r = py.a(this.r, 1.0F, 2.0F);
            if (this.r != var12) {
                float var13 = var12 - this.r;
                float var14 = var12 * this.f;
                float var8 = var12 * this.g;
                float var9 = this.r * this.f;
                float var10 = this.r * this.g;
                this.u -= (var9 - var14) * 0.5F;
                this.v -= (var10 - var8) * 0.5F;
                this.w = this.s = this.u;
                this.x = this.t = this.v;
            }

            if (this.w < y) {
                this.w = y;
            }

            if (this.x < z) {
                this.x = z;
            }

            if (this.w >= A) {
                this.w = A - 1;
            }

            if (this.x >= B) {
                this.x = B - 1;
            }

            this.s_();
            this.b(var1, var2, var3);
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            this.h();
            GL11.glEnable(2896);
            GL11.glEnable(2929);
        }
    }

    @Override
    public void g() {
        if (this.F) {
            this.F = false;
        }
    }

    @Override
    public void c() {
        if (!this.F) {
            this.s = this.u;
            this.t = this.v;
            double var1 = this.w - this.u;
            double var3 = this.x - this.v;
            if (var1 * var1 + var3 * var3 < 4.0) {
                this.u += var1;
                this.v += var3;
            } else {
                this.u += var1 * 0.85;
                this.v += var3 * 0.85;
            }
        }
    }

    protected void h() {
        int var1 = (this.l - this.f) / 2;
        int var2 = (this.m - this.g) / 2;
        this.q.b(bxe.a("gui.achievements"), var1 + 15, var2 + 5, 4210752);
    }

    protected void b(int var1, int var2, float var3) {
        int var4 = py.c(this.s + (this.u - this.s) * var3);
        int var5 = py.c(this.t + (this.v - this.t) * var3);
        if (var4 < y) {
            var4 = y;
        }

        if (var5 < z) {
            var5 = z;
        }

        if (var4 >= A) {
            var4 = A - 1;
        }

        if (var5 >= B) {
            var5 = B - 1;
        }

        int var6 = (this.l - this.f) / 2;
        int var7 = (this.m - this.g) / 2;
        int var8 = var6 + 16;
        int var9 = var7 + 17;
        this.e = 0.0F;
        GL11.glDepthFunc(518);
        GL11.glPushMatrix();
        GL11.glTranslatef(var8, var9, -200.0F);
        GL11.glScalef(1.0F / this.r, 1.0F / this.r, 0.0F);
        GL11.glEnable(3553);
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);
        int var10 = var4 + 288 >> 4;
        int var11 = var5 + 288 >> 4;
        int var12 = (var4 + 288) % 16;
        int var13 = (var5 + 288) % 16;
        byte var14 = 4;
        byte var15 = 8;
        byte var16 = 10;
        byte var17 = 22;
        byte var18 = 37;
        Random var19 = new Random();
        float var20 = 16.0F / this.r;
        float var21 = 16.0F / this.r;

        for (int var22 = 0; var22 * var20 - var13 < 155.0F; var22++) {
            float var23 = 0.6F - (var11 + var22) / 25.0F * 0.3F;
            GL11.glColor4f(var23, var23, var23, 1.0F);

            for (int var24 = 0; var24 * var21 - var12 < 224.0F; var24++) {
                var19.setSeed(this.k.M().b().hashCode() + var10 + var24 + (var11 + var22) * 16);
                int var25 = var19.nextInt(1 + var11 + var22) + (var11 + var22) / 2;
                qu var26 = ajz.m.a(de.a, 0);
                if (var25 > 37 || var11 + var22 == 35) {
                    var26 = ajz.h.a(de.a, 0);
                } else if (var25 == 22) {
                    if (var19.nextInt(2) == 0) {
                        var26 = ajz.ag.a(de.a, 0);
                    } else {
                        var26 = ajz.ax.a(de.a, 0);
                    }
                } else if (var25 == 10) {
                    var26 = ajz.p.a(de.a, 0);
                } else if (var25 == 8) {
                    var26 = ajz.q.a(de.a, 0);
                } else if (var25 > 4) {
                    var26 = ajz.b.a(de.a, 0);
                } else if (var25 > 0) {
                    var26 = ajz.d.a(de.a, 0);
                }

                this.k.P().a(bvr.b);
                this.a(var24 * 16 - var12, var22 * 16 - var13, var26, 16, 16);
            }
        }

        GL11.glEnable(2929);
        GL11.glDepthFunc(515);
        this.k.P().a(C);

        for (int var34 = 0; var34 < ot.e.size(); var34++) {
            os var36 = (os)ot.e.get(var34);
            if (var36.c != null) {
                int var38 = var36.a * 24 - var4 + 11;
                int var40 = var36.b * 24 - var5 + 11;
                int var42 = var36.c.a * 24 - var4 + 11;
                int var27 = var36.c.b * 24 - var5 + 11;
                boolean var28 = this.E.a(var36);
                boolean var29 = this.E.b(var36);
                int var30 = this.E.c(var36);
                if (var30 <= 4) {
                    int var31 = -16777216;
                    if (var28) {
                        var31 = -6250336;
                    } else if (var29) {
                        var31 = -16711936;
                    }

                    this.a(var38, var42, var40, var31);
                    this.b(var42, var40, var27, var31);
                    if (var38 > var42) {
                        this.b(var38 - 11 - 7, var40 - 5, 114, 234, 7, 11);
                    } else if (var38 < var42) {
                        this.b(var38 + 11, var40 - 5, 107, 234, 7, 11);
                    } else if (var40 > var27) {
                        this.b(var38 - 5, var40 - 11 - 7, 96, 234, 11, 7);
                    } else if (var40 < var27) {
                        this.b(var38 - 5, var40 + 11, 96, 241, 11, 7);
                    }
                }
            }
        }

        os var35 = null;
        btp var37 = new btp();
        float var39 = (var1 - var8) * this.r;
        float var41 = (var2 - var9) * this.r;
        bbw.c();
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);

        for (int var43 = 0; var43 < ot.e.size(); var43++) {
            os var45 = (os)ot.e.get(var43);
            int var47 = var45.a * 24 - var4;
            int var49 = var45.b * 24 - var5;
            if (var47 >= -24 && var49 >= -24 && var47 <= 224.0F * this.r && var49 <= 155.0F * this.r) {
                int var51 = this.E.c(var45);
                if (this.E.a(var45)) {
                    float var53 = 0.75F;
                    GL11.glColor4f(var53, var53, var53, 1.0F);
                } else if (this.E.b(var45)) {
                    float var54 = 1.0F;
                    GL11.glColor4f(var54, var54, var54, 1.0F);
                } else if (var51 < 3) {
                    float var55 = 0.3F;
                    GL11.glColor4f(var55, var55, var55, 1.0F);
                } else if (var51 == 3) {
                    float var56 = 0.2F;
                    GL11.glColor4f(var56, var56, var56, 1.0F);
                } else {
                    if (var51 != 4) {
                        continue;
                    }

                    float var57 = 0.1F;
                    GL11.glColor4f(var57, var57, var57, 1.0F);
                }

                this.k.P().a(C);
                if (var45.g()) {
                    this.b(var47 - 2, var49 - 2, 26, 202, 26, 26);
                } else {
                    this.b(var47 - 2, var49 - 2, 0, 202, 26, 26);
                }

                if (!this.E.b(var45)) {
                    float var58 = 0.1F;
                    GL11.glColor4f(var58, var58, var58, 1.0F);
                    var37.a = false;
                }

                GL11.glEnable(2896);
                GL11.glEnable(2884);
                var37.b(this.k.l, this.k.P(), var45.d, var47 + 3, var49 + 3);
                GL11.glBlendFunc(770, 771);
                GL11.glDisable(2896);
                if (!this.E.b(var45)) {
                    var37.a = true;
                }

                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                if (var39 >= var47 && var39 <= var47 + 22 && var41 >= var49 && var41 <= var49 + 22) {
                    var35 = var45;
                }
            }
        }

        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(C);
        this.b(var6, var7, 0, 0, this.f, this.g);
        this.e = 0.0F;
        GL11.glDepthFunc(515);
        GL11.glDisable(2929);
        GL11.glEnable(3553);
        super.a(var1, var2, var3);
        if (var35 != null) {
            String var44 = var35.e().c();
            String var46 = var35.f();
            int var48 = var1 + 12;
            int var50 = var2 - 4;
            int var52 = this.E.c(var35);
            if (!this.E.b(var35)) {
                if (var52 == 3) {
                    var44 = bxe.a("achievement.unknown");
                    int var59 = Math.max(this.q.a(var44), 120);
                    String var32 = new gd("achievement.requires", var35.c.e()).c();
                    int var33 = this.q.b(var32, var59);
                    this.a(var48 - 3, var50 - 3, var48 + var59 + 3, var50 + var33 + 12 + 3, -1073741824, -1073741824);
                    this.q.a(var32, var48, var50 + 12, var59, -9416624);
                } else if (var52 < 3) {
                    int var60 = Math.max(this.q.a(var44), 120);
                    String var62 = new gd("achievement.requires", var35.c.e()).c();
                    int var64 = this.q.b(var62, var60);
                    this.a(var48 - 3, var50 - 3, var48 + var60 + 3, var50 + var64 + 12 + 3, -1073741824, -1073741824);
                    this.q.a(var62, var48, var50 + 12, var60, -9416624);
                } else {
                    var44 = null;
                }
            } else {
                int var61 = Math.max(this.q.a(var44), 120);
                int var63 = this.q.b(var46, var61);
                if (this.E.a(var35)) {
                    var63 += 12;
                }

                this.a(var48 - 3, var50 - 3, var48 + var61 + 3, var50 + var63 + 3 + 12, -1073741824, -1073741824);
                this.q.a(var46, var48, var50 + 12, var61, -6250336);
                if (this.E.a(var35)) {
                    this.q.a(bxe.a("achievement.taken"), var48, var50 + var63 + 4, -7302913);
                }
            }

            if (var44 != null) {
                this.q.a(var44, var48, var50, this.E.b(var35) ? (var35.g() ? -128 : -1) : (var35.g() ? -8355776 : -8355712));
            }
        }

        GL11.glEnable(2929);
        GL11.glEnable(2896);
        bbw.a();
    }

    @Override
    public boolean f() {
        return !this.F;
    }
}

