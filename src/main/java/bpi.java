import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class bpi implements bwr {
    private static final Logger q = LogManager.getLogger();
    private static final bwp r = new bwp("textures/environment/rain.png");
    private static final bwp s = new bwp("textures/environment/snow.png");
    public static boolean a;
    public static int b;
    private bby t;
    private float u;
    public final bpn c;
    private final bdf v;
    private int w;
    private ru x;
    private qd y = new qd();
    private qd z = new qd();
    private qd A = new qd();
    private qd B = new qd();
    private qd C = new qd();
    private qd D = new qd();
    private float E = 4.0F;
    private float F = 4.0F;
    private float G;
    private float H;
    private float I;
    private float J;
    private float K;
    private float L;
    private float M;
    private float N;
    private float O;
    private float P;
    private float Q;
    private float R;
    private float S;
    private final bvi T;
    private final int[] U;
    private final bwp V;
    private float W;
    private float X;
    private float Y;
    private float Z;
    private float aa;
    private boolean ab;
    private final bwq ac;
    public bvb d;
    private static final bwp[] ad = new bwp[]{
        new bwp("shaders/post/notch.json"),
        new bwp("shaders/post/fxaa.json"),
        new bwp("shaders/post/art.json"),
        new bwp("shaders/post/bumpy.json"),
        new bwp("shaders/post/blobs2.json"),
        new bwp("shaders/post/pencil.json"),
        new bwp("shaders/post/color_convolve.json"),
        new bwp("shaders/post/deconverge.json"),
        new bwp("shaders/post/flip.json"),
        new bwp("shaders/post/invert.json"),
        new bwp("shaders/post/ntsc.json"),
        new bwp("shaders/post/outline.json"),
        new bwp("shaders/post/phosphor.json"),
        new bwp("shaders/post/scan_pincushion.json"),
        new bwp("shaders/post/sobel.json"),
        new bwp("shaders/post/bits.json"),
        new bwp("shaders/post/desaturate.json"),
        new bwp("shaders/post/green.json"),
        new bwp("shaders/post/blur.json"),
        new bwp("shaders/post/wobble.json"),
        new bwp("shaders/post/blobs.json"),
        new bwp("shaders/post/antialias.json")
    };
    public static final int e = ad.length;
    private int ae = e;
    private double af = 1.0;
    private double ag;
    private double ah;
    private long ai = bby.K();
    private long aj;
    private boolean ak;
    float f;
    float g;
    float h;
    float i;
    private Random al = new Random();
    private int am;
    float[] j;
    float[] k;
    FloatBuffer l = bbx.h(16);
    float m;
    float n;
    float o;
    private float an;
    private float ao;
    public int p;

    public bpi(bby var1, bwq var2) {
        this.t = var1;
        this.ac = var2;
        this.v = new bdf(var1.P());
        this.c = new bpn(var1);
        this.T = new bvi(16, 16);
        this.V = var1.P().a("lightMap", this.T);
        this.U = this.T.d();
        this.d = null;
    }

    public boolean a() {
        return cbj.v && this.d != null;
    }

    public void b() {
        if (this.d != null) {
            this.d.a();
        }

        this.d = null;
        this.ae = e;
    }

    public void c() {
        if (cbj.v) {
            if (this.d != null) {
                this.d.a();
            }

            this.ae = (this.ae + 1) % (ad.length + 1);
            if (this.ae != e) {
                try {
                    q.info("Selecting effect " + ad[this.ae]);
                    this.d = new bvb(this.t.P(), this.ac, this.t.a(), ad[this.ae]);
                    this.d.a(this.t.d, this.t.e);
                } catch (IOException var2) {
                    q.warn("Failed to load shader: " + ad[this.ae], var2);
                    this.ae = e;
                } catch (JsonSyntaxException var3) {
                    q.warn("Failed to load shader: " + ad[this.ae], var3);
                    this.ae = e;
                }
            } else {
                this.d = null;
                q.info("No effect selected");
            }
        }
    }

    @Override
    public void a(bwq var1) {
        if (this.d != null) {
            this.d.a();
        }

        if (this.ae != e) {
            try {
                this.d = new bvb(this.t.P(), var1, this.t.a(), ad[this.ae]);
                this.d.a(this.t.d, this.t.e);
            } catch (IOException var3) {
                q.warn("Failed to load shader: " + ad[this.ae], var3);
                this.ae = e;
            }
        }
    }

    public void d() {
        if (cbj.v && bvf.b() == null) {
            bvf.a();
        }

        this.j();
        this.k();
        this.an = this.ao;
        this.F = this.E;
        this.H = this.G;
        this.J = this.I;
        this.Q = this.P;
        this.S = this.R;
        if (this.t.u.aB) {
            float var1 = this.t.u.a * 0.6F + 0.2F;
            float var2 = var1 * var1 * var1 * 8.0F;
            this.M = this.y.a(this.K, 0.05F * var2);
            this.N = this.z.a(this.L, 0.05F * var2);
            this.O = 0.0F;
            this.K = 0.0F;
            this.L = 0.0F;
        }

        if (this.t.i == null) {
            this.t.i = this.t.h;
        }

        float var4 = this.t.f.o(new cw(this.t.i));
        float var5 = this.t.u.c / 16.0F;
        float var3 = var4 * (1.0F - var5) + var5;
        this.ao = this.ao + (var3 - this.ao) * 0.1F;
        this.w++;
        this.c.a();
        this.l();
        this.aa = this.Z;
        if (bpc.d) {
            this.Z += 0.05F;
            if (this.Z > 1.0F) {
                this.Z = 1.0F;
            }

            bpc.d = false;
        } else if (this.Z > 0.0F) {
            this.Z -= 0.0125F;
        }
    }

    public bvb e() {
        return this.d;
    }

    public void a(int var1, int var2) {
        if (cbj.v) {
            if (this.d != null) {
                this.d.a(var1, var2);
            }
        }
    }

    public void a(float var1) {
        if (this.t.i != null) {
            if (this.t.f != null) {
                this.t.j = null;
                double var2 = this.t.c.d();
                this.t.t = this.t.i.a(var2, var1);
                double var4 = var2;
                bbg var6 = this.t.i.k(var1);
                if (this.t.c.i()) {
                    var2 = 6.0;
                    var4 = 6.0;
                } else {
                    if (var4 > 3.0) {
                        var4 = 3.0;
                    }

                    var2 = var4;
                }

                if (this.t.t != null) {
                    var4 = this.t.t.c.f(var6);
                }

                bbg var7 = this.t.i.i(var1);
                bbg var8 = var6.b(var7.a * var2, var7.b * var2, var7.c * var2);
                this.x = null;
                bbg var9 = null;
                float var10 = 1.0F;
                List var11 = this.t.f.b(this.t.i, this.t.i.C.a(var7.a * var2, var7.b * var2, var7.c * var2).b(var10, var10, var10));
                double var12 = var4;

                for (int var14 = 0; var14 < var11.size(); var14++) {
                    ru var15 = (ru)var11.get(var14);
                    if (var15.U()) {
                        float var16 = var15.ag();
                        bbd var17 = var15.C.b(var16, var16, var16);
                        bbe var18 = var17.a(var6, var8);
                        if (var17.a(var6)) {
                            if (0.0 < var12 || var12 == 0.0) {
                                this.x = var15;
                                var9 = var18 == null ? var6 : var18.c;
                                var12 = 0.0;
                            }
                        } else if (var18 != null) {
                            double var19 = var6.f(var18.c);
                            if (var19 < var12 || var12 == 0.0) {
                                if (var15 == this.t.i.m) {
                                    if (var12 == 0.0) {
                                        this.x = var15;
                                        var9 = var18.c;
                                    }
                                } else {
                                    this.x = var15;
                                    var9 = var18.c;
                                    var12 = var19;
                                }
                            }
                        }
                    }
                }

                if (this.x != null && (var12 < var4 || this.t.t == null)) {
                    this.t.t = new bbe(this.x, var9);
                    if (this.x instanceof sr || this.x instanceof sp) {
                        this.t.j = this.x;
                    }
                }
            }
        }
    }

    private void j() {
        boy var1 = (boy)this.t.i;
        this.Y = var1.w();
        this.X = this.W;
        this.W = this.W + (this.Y - this.W) * 0.5F;
        if (this.W > 1.5F) {
            this.W = 1.5F;
        }

        if (this.W < 0.1F) {
            this.W = 0.1F;
        }
    }

    private float a(float var1, boolean var2) {
        if (this.p > 0) {
            return 90.0F;
        }

        zh var3 = (zh)this.t.i;
        float var4 = 70.0F;
        if (var2) {
            var4 += this.t.u.aF * 40.0F;
            var4 *= this.X + (this.W - this.X) * var1;
        }

        if (var3.aU() <= 0.0F) {
            float var5 = var3.aA + var1;
            var4 /= (1.0F - 500.0F / (var5 + 500.0F)) * 2.0F + 1.0F;
        }

        aju var7 = bbt.a(this.t.f, var3, var1);
        if (var7.o() == ayc.h) {
            var4 = var4 * 60.0F / 70.0F;
        }

        return var4 + this.Q + (this.P - this.Q) * var1;
    }

    private void f(float var1) {
        sr var2 = this.t.i;
        float var3 = var2.ax - var1;
        if (var2.aU() <= 0.0F) {
            float var4 = var2.aA + var1;
            GL11.glRotatef(40.0F - 8000.0F / (var4 + 200.0F), 0.0F, 0.0F, 1.0F);
        }

        if (!(var3 < 0.0F)) {
            var3 /= var2.ay;
            var3 = py.a(var3 * var3 * var3 * var3 * (float) Math.PI);
            float var7 = var2.az;
            GL11.glRotatef(-var7, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var3 * 14.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(var7, 0.0F, 1.0F, 0.0F);
        }
    }

    private void g(float var1) {
        if (this.t.i instanceof zh) {
            zh var2 = (zh)this.t.i;
            float var3 = var2.P - var2.O;
            float var4 = -(var2.P + var3 * var1);
            float var5 = var2.br + (var2.bs - var2.br) * var1;
            float var6 = var2.aI + (var2.aJ - var2.aI) * var1;
            GL11.glTranslatef(py.a(var4 * (float) Math.PI) * var5 * 0.5F, -Math.abs(py.b(var4 * (float) Math.PI) * var5), 0.0F);
            GL11.glRotatef(py.a(var4 * (float) Math.PI) * var5 * 3.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(Math.abs(py.b(var4 * (float) Math.PI - 0.2F) * var5) * 5.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var6, 1.0F, 0.0F, 0.0F);
        }
    }

    private void h(float var1) {
        sr var2 = this.t.i;
        float var3 = var2.L - 1.62F;
        double var4 = var2.p + (var2.s - var2.p) * var1;
        double var6 = var2.q + (var2.t - var2.q) * var1 - var3;
        double var8 = var2.r + (var2.u - var2.r) * var1;
        GL11.glRotatef(this.S + (this.R - this.S) * var1, 0.0F, 0.0F, 1.0F);
        if (var2.bp()) {
            var3 = (float)(var3 + 1.0);
            GL11.glTranslatef(0.0F, 0.3F, 0.0F);
            if (!this.t.u.aC) {
                cw var10 = new cw(var2);
                aju var11 = this.t.f.c(var10);
                if (var11 == ajz.C) {
                    int var12 = this.t.f.g(var10);
                    int var13 = var12 & 3;
                    GL11.glRotatef(var13 * 90, 0.0F, 1.0F, 0.0F);
                }

                GL11.glRotatef(var2.A + (var2.y - var2.A) * var1 + 180.0F, 0.0F, -1.0F, 0.0F);
                GL11.glRotatef(var2.B + (var2.z - var2.B) * var1, -1.0F, 0.0F, 0.0F);
            }
        } else if (this.t.u.aw > 0) {
            double var30 = this.F + (this.E - this.F) * var1;
            if (this.t.u.aC) {
                float var31 = this.H + (this.G - this.H) * var1;
                float var33 = this.J + (this.I - this.J) * var1;
                GL11.glTranslatef(0.0F, 0.0F, (float)(-var30));
                GL11.glRotatef(var33, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var31, 0.0F, 1.0F, 0.0F);
            } else {
                float var32 = var2.y;
                float var34 = var2.z;
                if (this.t.u.aw == 2) {
                    var34 += 180.0F;
                }

                double var14 = -py.a(var32 / 180.0F * (float) Math.PI) * py.b(var34 / 180.0F * (float) Math.PI) * var30;
                double var16 = py.b(var32 / 180.0F * (float) Math.PI) * py.b(var34 / 180.0F * (float) Math.PI) * var30;
                double var18 = -py.a(var34 / 180.0F * (float) Math.PI) * var30;

                for (int var20 = 0; var20 < 8; var20++) {
                    float var21 = (var20 & 1) * 2 - 1;
                    float var22 = (var20 >> 1 & 1) * 2 - 1;
                    float var23 = (var20 >> 2 & 1) * 2 - 1;
                    var21 *= 0.1F;
                    var22 *= 0.1F;
                    var23 *= 0.1F;
                    bbe var24 = this.t
                        .f
                        .a(new bbg(var4 + var21, var6 + var22, var8 + var23), new bbg(var4 - var14 + var21 + var23, var6 - var18 + var22, var8 - var16 + var23));
                    if (var24 != null) {
                        double var25 = var24.c.f(new bbg(var4, var6, var8));
                        if (var25 < var30) {
                            var30 = var25;
                        }
                    }
                }

                if (this.t.u.aw == 2) {
                    GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GL11.glRotatef(var2.z - var34, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var2.y - var32, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.0F, (float)(-var30));
                GL11.glRotatef(var32 - var2.y, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var34 - var2.z, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GL11.glTranslatef(0.0F, 0.0F, -0.1F);
        }

        if (!this.t.u.aC) {
            GL11.glRotatef(var2.B + (var2.z - var2.B) * var1, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var2.A + (var2.y - var2.A) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
        }

        GL11.glTranslatef(0.0F, var3, 0.0F);
        var4 = var2.p + (var2.s - var2.p) * var1;
        var6 = var2.q + (var2.t - var2.q) * var1 - var3;
        var8 = var2.r + (var2.u - var2.r) * var1;
        this.ab = this.t.g.a(var4, var6, var8, var1);
    }

    private void a(float var1, int var2) {
        this.u = this.t.u.c * 16;
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        float var3 = 0.07F;
        if (this.t.u.e) {
            GL11.glTranslatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
        }

        if (this.af != 1.0) {
            GL11.glTranslatef((float)this.ag, (float)(-this.ah), 0.0F);
            GL11.glScaled(this.af, this.af, 1.0);
        }

        Project.gluPerspective(this.a(var1, true), (float)this.t.d / this.t.e, 0.05F, this.u * 2.0F);
        if (this.t.c.a()) {
            float var4 = 0.6666667F;
            GL11.glScalef(1.0F, var4, 1.0F);
        }

        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        if (this.t.u.e) {
            GL11.glTranslatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
        }

        this.f(var1);
        if (this.t.u.d) {
            this.g(var1);
        }

        float var7 = this.t.h.bN + (this.t.h.bM - this.t.h.bN) * var1;
        if (var7 > 0.0F) {
            byte var5 = 20;
            if (this.t.h.a(rp.k)) {
                var5 = 7;
            }

            float var6 = 5.0F / (var7 * var7 + 5.0F) - var7 * 0.04F;
            var6 *= var6;
            GL11.glRotatef((this.w + var1) * var5, 0.0F, 1.0F, 1.0F);
            GL11.glScalef(1.0F / var6, 1.0F, 1.0F);
            GL11.glRotatef(-(this.w + var1) * var5, 0.0F, 1.0F, 1.0F);
        }

        this.h(var1);
        if (this.p > 0) {
            int var8 = this.p - 1;
            if (var8 == 1) {
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8 == 2) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8 == 3) {
                GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8 == 4) {
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var8 == 5) {
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }
        }
    }

    private void b(float var1, int var2) {
        if (this.p <= 0) {
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            float var3 = 0.07F;
            if (this.t.u.e) {
                GL11.glTranslatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
            }

            if (this.af != 1.0) {
                GL11.glTranslatef((float)this.ag, (float)(-this.ah), 0.0F);
                GL11.glScaled(this.af, this.af, 1.0);
            }

            Project.gluPerspective(this.a(var1, false), (float)this.t.d / this.t.e, 0.05F, this.u * 2.0F);
            if (this.t.c.a()) {
                float var4 = 0.6666667F;
                GL11.glScalef(1.0F, var4, 1.0F);
            }

            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            if (this.t.u.e) {
                GL11.glTranslatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
            }

            GL11.glPushMatrix();
            this.f(var1);
            if (this.t.u.d) {
                this.g(var1);
            }

            if (this.t.u.aw == 0 && !this.t.i.bp() && !this.t.u.av && !this.t.c.a()) {
                this.b((double)var1);
                this.c.a(var1);
                this.a((double)var1);
            }

            GL11.glPopMatrix();
            if (this.t.u.aw == 0 && !this.t.i.bp()) {
                this.c.b(var1);
                this.f(var1);
            }

            if (this.t.u.d) {
                this.g(var1);
            }
        }
    }

    public void a(double var1) {
        cbj.j(cbj.c);
        GL11.glDisable(3553);
        cbj.j(cbj.b);
    }

    public void b(double var1) {
        cbj.j(cbj.c);
        GL11.glMatrixMode(5890);
        GL11.glLoadIdentity();
        float var3 = 0.00390625F;
        GL11.glScalef(var3, var3, var3);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        GL11.glMatrixMode(5888);
        this.t.P().a(this.V);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 10496);
        GL11.glTexParameteri(3553, 10243, 10496);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(3553);
        cbj.j(cbj.b);
    }

    private void k() {
        this.g = (float)(this.g + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.i = (float)(this.i + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.g = (float)(this.g * 0.9);
        this.i = (float)(this.i * 0.9);
        this.f = this.f + (this.g - this.f) * 1.0F;
        this.h = this.h + (this.i - this.h) * 1.0F;
        this.ak = true;
    }

    private void i(float var1) {
        bmw var2 = this.t.f;
        if (var2 != null) {
            for (int var3 = 0; var3 < 256; var3++) {
                float var4 = var2.b(1.0F) * 0.95F + 0.05F;
                float var5 = var2.s.q()[var3 / 16] * var4;
                float var6 = var2.s.q()[var3 % 16] * (this.f * 0.1F + 1.5F);
                if (var2.ac() > 0) {
                    var5 = var2.s.q()[var3 / 16];
                }

                float var7 = var5 * (var2.b(1.0F) * 0.65F + 0.35F);
                float var8 = var5 * (var2.b(1.0F) * 0.65F + 0.35F);
                float var9 = var5;
                float var10 = var6;
                float var11 = var6 * ((var6 * 0.6F + 0.4F) * 0.6F + 0.4F);
                float var12 = var6 * (var6 * var6 * 0.6F + 0.4F);
                float var13 = var7 + var10;
                float var14 = var8 + var11;
                float var15 = var9 + var12;
                var13 = var13 * 0.96F + 0.03F;
                var14 = var14 * 0.96F + 0.03F;
                var15 = var15 * 0.96F + 0.03F;
                if (this.Z > 0.0F) {
                    float var16 = this.aa + (this.Z - this.aa) * var1;
                    var13 = var13 * (1.0F - var16) + var13 * 0.7F * var16;
                    var14 = var14 * (1.0F - var16) + var14 * 0.6F * var16;
                    var15 = var15 * (1.0F - var16) + var15 * 0.6F * var16;
                }

                if (var2.s.r() == 1) {
                    var13 = 0.22F + var10 * 0.75F;
                    var14 = 0.28F + var11 * 0.75F;
                    var15 = 0.25F + var12 * 0.75F;
                }

                if (this.t.h.a(rp.r)) {
                    float var33 = this.a(this.t.h, var1);
                    float var17 = 1.0F / var13;
                    if (var17 > 1.0F / var14) {
                        var17 = 1.0F / var14;
                    }

                    if (var17 > 1.0F / var15) {
                        var17 = 1.0F / var15;
                    }

                    var13 = var13 * (1.0F - var33) + var13 * var17 * var33;
                    var14 = var14 * (1.0F - var33) + var14 * var17 * var33;
                    var15 = var15 * (1.0F - var33) + var15 * var17 * var33;
                }

                if (var13 > 1.0F) {
                    var13 = 1.0F;
                }

                if (var14 > 1.0F) {
                    var14 = 1.0F;
                }

                if (var15 > 1.0F) {
                    var15 = 1.0F;
                }

                float var34 = this.t.u.aG;
                float var35 = 1.0F - var13;
                float var18 = 1.0F - var14;
                float var19 = 1.0F - var15;
                var35 = 1.0F - var35 * var35 * var35 * var35;
                var18 = 1.0F - var18 * var18 * var18 * var18;
                var19 = 1.0F - var19 * var19 * var19 * var19;
                var13 = var13 * (1.0F - var34) + var35 * var34;
                var14 = var14 * (1.0F - var34) + var18 * var34;
                var15 = var15 * (1.0F - var34) + var19 * var34;
                var13 = var13 * 0.96F + 0.03F;
                var14 = var14 * 0.96F + 0.03F;
                var15 = var15 * 0.96F + 0.03F;
                if (var13 > 1.0F) {
                    var13 = 1.0F;
                }

                if (var14 > 1.0F) {
                    var14 = 1.0F;
                }

                if (var15 > 1.0F) {
                    var15 = 1.0F;
                }

                if (var13 < 0.0F) {
                    var13 = 0.0F;
                }

                if (var14 < 0.0F) {
                    var14 = 0.0F;
                }

                if (var15 < 0.0F) {
                    var15 = 0.0F;
                }

                short var20 = 255;
                int var21 = (int)(var13 * 255.0F);
                int var22 = (int)(var14 * 255.0F);
                int var23 = (int)(var15 * 255.0F);
                this.U[var3] = var20 << 24 | var21 << 16 | var22 << 8 | var23;
            }

            this.T.a();
            this.ak = false;
        }
    }

    private float a(zh var1, float var2) {
        int var3 = var1.b(rp.r).b();
        return var3 > 200 ? 1.0F : 0.7F + py.a((var3 - var2) * (float) Math.PI * 0.2F) * 0.3F;
    }

    public void b(float var1) {
        this.t.z.a("lightTex");
        if (this.ak) {
            this.i(var1);
        }

        this.t.z.b();
        boolean var2 = Display.isActive();
        if (!var2 && this.t.u.x && (!this.t.u.y || !Mouse.isButtonDown(1))) {
            if (bby.K() - this.ai > 500L) {
                this.t.n();
            }
        } else {
            this.ai = bby.K();
        }

        this.t.z.a("mouse");
        if (this.t.x && var2) {
            this.t.v.c();
            float var3 = this.t.u.a * 0.6F + 0.2F;
            float var4 = var3 * var3 * var3 * 8.0F;
            float var5 = this.t.v.a * var4;
            float var6 = this.t.v.b * var4;
            byte var7 = 1;
            if (this.t.u.b) {
                var7 = -1;
            }

            if (this.t.u.aB) {
                this.K += var5;
                this.L += var6;
                float var8 = var1 - this.O;
                this.O = var1;
                var5 = this.M * var8;
                var6 = this.N * var8;
                this.t.h.c(var5, var6 * var7);
            } else {
                this.t.h.c(var5, var6 * var7);
            }
        }

        this.t.z.b();
        if (!this.t.s) {
            a = this.t.u.e;
            bdi var13 = new bdi(this.t, this.t.d, this.t.e);
            int var14 = var13.a();
            int var16 = var13.b();
            int var18 = Mouse.getX() * var14 / this.t.d;
            int var19 = var16 - Mouse.getY() * var16 / this.t.e - 1;
            int var20 = Math.min(this.t.u.h, 30);
            if (this.t.f != null) {
                this.t.z.a("level");
                this.a(var1, this.aj + 1000000000 / var20);
                if (cbj.v) {
                    if (this.d != null) {
                        GL11.glMatrixMode(5890);
                        GL11.glPushMatrix();
                        GL11.glLoadIdentity();
                        this.d.a(var1);
                        GL11.glPopMatrix();
                    }

                    this.t.a().a(true);
                }

                this.aj = System.nanoTime();
                this.t.z.c("gui");
                if (!this.t.u.av || this.t.n != null) {
                    GL11.glAlphaFunc(516, 0.1F);
                    this.t.r.a(var1, this.t.n != null, var18, var19);
                }

                this.t.z.b();
            } else {
                GL11.glViewport(0, 0, this.t.d, this.t.e);
                GL11.glMatrixMode(5889);
                GL11.glLoadIdentity();
                GL11.glMatrixMode(5888);
                GL11.glLoadIdentity();
                this.g();
                this.aj = System.nanoTime();
            }

            if (this.t.n != null) {
                GL11.glClear(256);

                try {
                    this.t.n.a(var18, var19, var1);
                } catch (Throwable var12) {
                    b var10 = b.a(var12, "Rendering screen");
                    j var11 = var10.a("Screen render details");
                    var11.a("Screen name", new bpj(this));
                    var11.a("Mouse location", new bpk(this, var18, var19));
                    var11.a("Screen size", new bpl(this, var13));
                    throw new q(var10);
                }
            }
        }
    }

    public void c(float var1) {
        this.g();
        bdi var2 = new bdi(this.t, this.t.d, this.t.e);
        int var3 = var2.a();
        int var4 = var2.b();
        this.t.r.a(var3, var4);
    }

    public void a(float var1, long var2) {
        this.t.z.a("lightTex");
        if (this.ak) {
            this.i(var1);
        }

        GL11.glEnable(2884);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.5F);
        if (this.t.i == null) {
            this.t.i = this.t.h;
        }

        this.t.z.c("pick");
        this.a(var1);
        sr var4 = this.t.i;
        bpp var5 = this.t.g;
        boc var6 = this.t.k;
        double var7 = var4.S + (var4.s - var4.S) * var1;
        double var9 = var4.T + (var4.t - var4.T) * var1;
        double var11 = var4.U + (var4.u - var4.U) * var1;
        boolean var13 = var4 instanceof zh && !this.t.u.av;
        if (var13 && !((zh)var4).bE.e) {
            ado var14 = ((zh)var4).bG();
            if (this.t.t != null && this.t.t.a == bbf.b && var14 != null) {
                cw var15 = this.t.t.a();
                aju var16 = this.t.f.c(var15);
                if (!var14.c(var16)) {
                    var13 = false;
                }
            }
        }

        this.t.z.c("center");

        for (int var18 = 0; var18 < 2; var18++) {
            if (this.t.u.e) {
                b = var18;
                if (b == 0) {
                    GL11.glColorMask(false, true, true, false);
                } else {
                    GL11.glColorMask(true, false, false, false);
                }
            }

            this.t.z.c("clear");
            GL11.glViewport(0, 0, this.t.d, this.t.e);
            this.j(var1);
            GL11.glClear(16640);
            GL11.glEnable(2884);
            this.t.z.c("camera");
            this.a(var1, var18);
            bbt.a(this.t.h, this.t.u.aw == 2);
            this.t.z.c("frustrum");
            bsn.a();
            if (this.t.u.c >= 4) {
                this.a(-1, var1);
                this.t.z.c("sky");
                var5.a(var1);
            }

            GL11.glEnable(2912);
            this.a(1, var1);
            if (this.t.u.j != 0) {
                GL11.glShadeModel(7425);
            }

            this.t.z.c("culling");
            bso var19 = new bso();
            var19.a(var7, var9, var11);
            this.t.g.a(var19, var1);
            if (var18 == 0) {
                this.t.z.c("updatechunks");

                while (!this.t.g.a(var4, false) && var2 != 0L) {
                    long var20 = var2 - System.nanoTime();
                    if (var20 < 0L || var20 > 1000000000L) {
                        break;
                    }
                }
            }

            if (var4.t < 128.0) {
                this.a(var5, var1);
            }

            this.t.z.c("prepareterrain");
            this.a(0, var1);
            GL11.glEnable(2912);
            this.t.P().a(bvr.b);
            bbw.a();
            this.t.z.c("terrain");
            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glDisable(3008);
            var5.a(var4, ahf.a, var1);
            GL11.glEnable(3008);
            var5.a(var4, ahf.b, var1);
            this.t.P().a(bvr.b);
            bwa.a(false, false, 1.0F);
            var5.a(var4, ahf.c, var1);
            this.t.P().a(bvr.b);
            bwa.b();
            GL11.glShadeModel(7424);
            GL11.glAlphaFunc(516, 0.1F);
            if (this.p == 0) {
                GL11.glMatrixMode(5888);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                bbw.b();
                this.t.z.c("entities");
                var5.a(var4, var19, var1);
                bbw.a();
                this.a((double)var1);
                GL11.glMatrixMode(5888);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                if (this.t.t != null && var4.a(ayc.h) && var13) {
                    zh var21 = (zh)var4;
                    GL11.glDisable(3008);
                    this.t.z.c("outline");
                    var5.a(var21, this.t.t, 0, var1);
                    GL11.glEnable(3008);
                }
            }

            GL11.glMatrixMode(5888);
            GL11.glPopMatrix();
            if (this.af == 1.0 && var13 && this.t.t != null && !var4.a(ayc.h)) {
                zh var22 = (zh)var4;
                GL11.glDisable(3008);
                this.t.z.c("outline");
                var5.a(var22, this.t.t, 0, var1);
                GL11.glEnable(3008);
            }

            this.t.z.c("destroyProgress");
            GL11.glEnable(3042);
            cbj.c(770, 1, 1, 0);
            var5.a(bpw.a, (zh)var4, var1);
            GL11.glDisable(3042);
            if (this.p == 0) {
                this.b((double)var1);
                this.t.z.c("litParticles");
                var6.b(var4, var1);
                bbw.a();
                this.a(0, var1);
                this.t.z.c("particles");
                var6.a(var4, var1);
                this.a((double)var1);
            }

            GL11.glDepthMask(false);
            GL11.glEnable(2884);
            this.t.z.c("weather");
            this.e(var1);
            GL11.glDepthMask(true);
            GL11.glDisable(3042);
            GL11.glEnable(2884);
            cbj.c(770, 771, 1, 0);
            GL11.glAlphaFunc(516, 0.1F);
            this.a(0, var1);
            GL11.glEnable(3042);
            GL11.glDepthMask(false);
            this.t.P().a(bvr.b);
            if (this.t.u.i) {
                this.t.z.c("water");
                if (this.t.u.j != 0) {
                    GL11.glShadeModel(7425);
                }

                GL11.glEnable(3042);
                cbj.c(770, 771, 1, 0);
                if (this.t.u.e) {
                    if (b == 0) {
                        GL11.glColorMask(false, true, true, true);
                    } else {
                        GL11.glColorMask(true, false, false, true);
                    }

                    var5.a(var4, ahf.d, var1);
                } else {
                    var5.a(var4, ahf.d, var1);
                }

                GL11.glDisable(3042);
                GL11.glShadeModel(7424);
            } else {
                this.t.z.c("water");
                var5.a(var4, ahf.d, var1);
            }

            GL11.glDepthMask(true);
            GL11.glEnable(2884);
            GL11.glDisable(3042);
            GL11.glDisable(2912);
            if (var4.t >= 128.0) {
                this.t.z.c("aboveClouds");
                this.a(var5, var1);
            }

            this.t.z.c("hand");
            if (this.af == 1.0) {
                GL11.glClear(256);
                this.b(var1, var18);
                if (this.t.u.ax && !this.t.u.av) {
                    GL11.glEnable(3042);
                    cbj.c(770, 771, 1, 0);
                    GL11.glLineWidth(1.0F);
                    GL11.glDisable(3553);
                    GL11.glDepthMask(false);
                    GL11.glPushMatrix();
                    GL11.glMatrixMode(5888);
                    GL11.glLoadIdentity();
                    this.h(var1);
                    bpp.a(new bbd(0.0, 0.0, 0.0, 0.005, 1.0E-4, 1.0E-4), -65536);
                    bpp.a(new bbd(0.0, 0.0, 0.0, 1.0E-4, 0.0033, 1.0E-4), -16711936);
                    bpp.a(new bbd(0.0, 0.0, 0.0, 1.0E-4, 1.0E-4, 0.005), -16776961);
                    GL11.glPopMatrix();
                    GL11.glDepthMask(true);
                    GL11.glEnable(3553);
                    GL11.glDisable(3042);
                }
            }

            if (!this.t.u.e) {
                this.t.z.b();
                return;
            }
        }

        GL11.glColorMask(true, true, true, false);
        this.t.z.b();
    }

    private void a(bpp var1, float var2) {
        if (this.t.u.e()) {
            this.t.z.c("clouds");
            GL11.glPushMatrix();
            this.a(0, var2);
            GL11.glEnable(2912);
            var1.b(var2);
            GL11.glDisable(2912);
            this.a(1, var2);
            GL11.glPopMatrix();
        }
    }

    private void l() {
        float var1 = this.t.f.j(1.0F);
        if (!this.t.u.i) {
            var1 /= 2.0F;
        }

        if (var1 != 0.0F) {
            this.al.setSeed(this.w * 312987231L);
            sr var2 = this.t.i;
            bmw var3 = this.t.f;
            cw var4 = new cw(var2);
            byte var5 = 10;
            double var6 = 0.0;
            double var8 = 0.0;
            double var10 = 0.0;
            int var12 = 0;
            int var13 = (int)(100.0F * var1 * var1);
            if (this.t.u.aJ == 1) {
                var13 >>= 1;
            } else if (this.t.u.aJ == 2) {
                var13 = 0;
            }

            for (int var14 = 0; var14 < var13; var14++) {
                cw var15 = var3.p(var4.a(this.al.nextInt(var5) - this.al.nextInt(var5), 0, this.al.nextInt(var5) - this.al.nextInt(var5)));
                aif var16 = var3.a(var15);
                aju var17 = var3.c(var15.b());
                if (var15.o() <= var4.o() + var5 && var15.o() >= var4.o() - var5 && var16.e() && var16.a(var15) >= 0.15F) {
                    float var18 = this.al.nextFloat();
                    float var19 = this.al.nextFloat();
                    if (var17.o() == ayc.i) {
                        this.t.k.a(new bok(var3, var15.n() + var18, var15.o() + 0.1F - var17.z(), var15.p() + var19, 0.0, 0.0, 0.0));
                    } else if (var17.o() != ayc.a) {
                        if (this.al.nextInt(++var12) == 0) {
                            var6 = var15.n() + var18;
                            var8 = var15.o() + 0.1F - var17.z();
                            var10 = var15.p() + var19;
                        }

                        this.t.k.a(new bou(var3, var15.n() + var18, var15.o() + 0.1F - var17.z(), var15.p() + var19));
                    }
                }
            }

            if (var12 > 0 && this.al.nextInt(3) < this.am++) {
                this.am = 0;
                if (var8 > var4.o() + 1 && var3.p(var4).o() > py.d(var4.o())) {
                    this.t.f.a(var6, var8, var10, "ambient.weather.rain", 0.1F, 0.5F, false);
                } else {
                    this.t.f.a(var6, var8, var10, "ambient.weather.rain", 0.2F, 1.0F, false);
                }
            }
        }
    }

    protected void e(float var1) {
        float var2 = this.t.f.j(var1);
        if (!(var2 <= 0.0F)) {
            this.b((double)var1);
            if (this.j == null) {
                this.j = new float[1024];
                this.k = new float[1024];

                for (int var3 = 0; var3 < 32; var3++) {
                    for (int var4 = 0; var4 < 32; var4++) {
                        float var5 = var4 - 16;
                        float var6 = var3 - 16;
                        float var7 = py.c(var5 * var5 + var6 * var6);
                        this.j[var3 << 5 | var4] = -var6 / var7;
                        this.k[var3 << 5 | var4] = var5 / var7;
                    }
                }
            }

            sr var42 = this.t.i;
            bmw var43 = this.t.f;
            int var44 = py.c(var42.s);
            int var45 = py.c(var42.t);
            int var46 = py.c(var42.u);
            bpw var8 = bpw.a;
            GL11.glDisable(2884);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
            GL11.glAlphaFunc(516, 0.1F);
            double var9 = var42.S + (var42.s - var42.S) * var1;
            double var11 = var42.T + (var42.t - var42.T) * var1;
            double var13 = var42.U + (var42.u - var42.U) * var1;
            int var15 = py.c(var11);
            byte var16 = 5;
            if (this.t.u.i) {
                var16 = 10;
            }

            boolean var17 = false;
            byte var18 = -1;
            float var19 = this.w + var1;
            if (this.t.u.i) {
                var16 = 10;
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            var17 = false;

            for (int var20 = var46 - var16; var20 <= var46 + var16; var20++) {
                for (int var21 = var44 - var16; var21 <= var44 + var16; var21++) {
                    int var22 = (var20 - var46 + 16) * 32 + var21 - var44 + 16;
                    float var23 = this.j[var22] * 0.5F;
                    float var24 = this.k[var22] * 0.5F;
                    cw var25 = new cw(var21, 0, var20);
                    aif var26 = var43.a(var25);
                    if (var26.e() || var26.d()) {
                        int var27 = var43.p(var25).o();
                        int var28 = var45 - var16;
                        int var29 = var45 + var16;
                        if (var28 < var27) {
                            var28 = var27;
                        }

                        if (var29 < var27) {
                            var29 = var27;
                        }

                        float var30 = 1.0F;
                        int var31 = var27;
                        if (var31 < var15) {
                            var31 = var15;
                        }

                        if (var28 != var29) {
                            this.al.setSeed(var21 * var21 * 3121 + var21 * 45238971 ^ var20 * var20 * 418711 + var20 * 13761);
                            float var32 = var26.a(new cw(var21, var28, var20));
                            if (var43.v().a(var32, var27) >= 0.15F) {
                                if (var18 != 0) {
                                    if (var18 >= 0) {
                                        var8.a();
                                    }

                                    var18 = 0;
                                    this.t.P().a(r);
                                    var8.b();
                                }

                                float var33 = ((this.w + var21 * var21 * 3121 + var21 * 45238971 + var20 * var20 * 418711 + var20 * 13761 & 31) + var1)
                                    / 32.0F
                                    * (3.0F + this.al.nextFloat());
                                double var34 = var21 + 0.5F - var42.s;
                                double var36 = var20 + 0.5F - var42.u;
                                float var38 = py.a(var34 * var34 + var36 * var36) / var16;
                                float var39 = 1.0F;
                                var8.b(var43.b(new cw(var21, var31, var20), 0));
                                var8.a(var39, var39, var39, ((1.0F - var38 * var38) * 0.5F + 0.5F) * var2);
                                var8.b(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                                var8.a(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var8.a(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var8.a(var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var8.a(var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var8.b(0.0, 0.0, 0.0);
                            } else {
                                if (var18 != 1) {
                                    if (var18 >= 0) {
                                        var8.a();
                                    }

                                    var18 = 1;
                                    this.t.P().a(s);
                                    var8.b();
                                }

                                float var48 = ((this.w & 511) + var1) / 512.0F;
                                float var49 = this.al.nextFloat() + var19 * 0.01F * (float)this.al.nextGaussian();
                                float var35 = this.al.nextFloat() + var19 * (float)this.al.nextGaussian() * 0.001F;
                                double var50 = var21 + 0.5F - var42.s;
                                double var51 = var20 + 0.5F - var42.u;
                                float var40 = py.a(var50 * var50 + var51 * var51) / var16;
                                float var41 = 1.0F;
                                var8.b((var43.b(new cw(var21, var31, var20), 0) * 3 + 15728880) / 4);
                                var8.a(var41, var41, var41, ((1.0F - var40 * var40) * 0.3F + 0.5F) * var2);
                                var8.b(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                                var8.a(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30 + var49, var28 * var30 / 4.0F + var48 * var30 + var35);
                                var8.a(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30 + var49, var28 * var30 / 4.0F + var48 * var30 + var35);
                                var8.a(var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30 + var49, var29 * var30 / 4.0F + var48 * var30 + var35);
                                var8.a(var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30 + var49, var29 * var30 / 4.0F + var48 * var30 + var35);
                                var8.b(0.0, 0.0, 0.0);
                            }
                        }
                    }
                }
            }

            if (var18 >= 0) {
                var8.a();
            }

            GL11.glEnable(2884);
            GL11.glDisable(3042);
            GL11.glAlphaFunc(516, 0.1F);
            this.a((double)var1);
        }
    }

    public void g() {
        bdi var1 = new bdi(this.t, this.t.d, this.t.e);
        GL11.glClear(256);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, var1.c(), var1.d(), 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
    }

    private void j(float var1) {
        bmw var2 = this.t.f;
        sr var3 = this.t.i;
        float var4 = 0.25F + 0.75F * this.t.u.c / 16.0F;
        var4 = 1.0F - (float)Math.pow(var4, 0.25);
        bbg var5 = var2.a(this.t.i, var1);
        float var6 = (float)var5.a;
        float var7 = (float)var5.b;
        float var8 = (float)var5.c;
        bbg var9 = var2.f(var1);
        this.m = (float)var9.a;
        this.n = (float)var9.b;
        this.o = (float)var9.c;
        if (this.t.u.c >= 4) {
            double var10 = -1.0;
            bbg var12 = py.a(var2.d(var1)) > 0.0F ? new bbg(var10, 0.0, 0.0) : new bbg(1.0, 0.0, 0.0);
            float var13 = (float)var3.i(var1).b(var12);
            if (var13 < 0.0F) {
                var13 = 0.0F;
            }

            if (var13 > 0.0F) {
                float[] var14 = var2.s.a(var2.c(var1), var1);
                if (var14 != null) {
                    var13 *= var14[3];
                    this.m = this.m * (1.0F - var13) + var14[0] * var13;
                    this.n = this.n * (1.0F - var13) + var14[1] * var13;
                    this.o = this.o * (1.0F - var13) + var14[2] * var13;
                }
            }
        }

        this.m = this.m + (var6 - this.m) * var4;
        this.n = this.n + (var7 - this.n) * var4;
        this.o = this.o + (var8 - this.o) * var4;
        float var20 = var2.j(var1);
        if (var20 > 0.0F) {
            float var11 = 1.0F - var20 * 0.5F;
            float var22 = 1.0F - var20 * 0.4F;
            this.m *= var11;
            this.n *= var11;
            this.o *= var22;
        }

        float var21 = var2.h(var1);
        if (var21 > 0.0F) {
            float var23 = 1.0F - var21 * 0.5F;
            this.m *= var23;
            this.n *= var23;
            this.o *= var23;
        }

        aju var24 = bbt.a(this.t.f, var3, var1);
        if (this.ab) {
            bbg var26 = var2.e(var1);
            this.m = (float)var26.a;
            this.n = (float)var26.b;
            this.o = (float)var26.c;
        } else if (var24.o() == ayc.h) {
            float var27 = agf.b(var3) * 0.2F;
            this.m = 0.02F + var27;
            this.n = 0.02F + var27;
            this.o = 0.2F + var27;
        } else if (var24.o() == ayc.i) {
            this.m = 0.6F;
            this.n = 0.1F;
            this.o = 0.0F;
        }

        float var28 = this.an + (this.ao - this.an) * var1;
        this.m *= var28;
        this.n *= var28;
        this.o *= var28;
        double var29 = (var3.T + (var3.t - var3.T) * var1) * var2.s.k();
        if (var3.a(rp.q)) {
            int var16 = var3.b(rp.q).b();
            if (var16 < 20) {
                var29 *= 1.0F - var16 / 20.0F;
            } else {
                var29 = 0.0;
            }
        }

        if (var29 < 1.0) {
            if (var29 < 0.0) {
                var29 = 0.0;
            }

            var29 *= var29;
            this.m = (float)(this.m * var29);
            this.n = (float)(this.n * var29);
            this.o = (float)(this.o * var29);
        }

        if (this.Z > 0.0F) {
            float var31 = this.aa + (this.Z - this.aa) * var1;
            this.m = this.m * (1.0F - var31) + this.m * 0.7F * var31;
            this.n = this.n * (1.0F - var31) + this.n * 0.6F * var31;
            this.o = this.o * (1.0F - var31) + this.o * 0.6F * var31;
        }

        if (var3.a(rp.r)) {
            float var32 = this.a(this.t.h, var1);
            float var17 = 1.0F / this.m;
            if (var17 > 1.0F / this.n) {
                var17 = 1.0F / this.n;
            }

            if (var17 > 1.0F / this.o) {
                var17 = 1.0F / this.o;
            }

            this.m = this.m * (1.0F - var32) + this.m * var17 * var32;
            this.n = this.n * (1.0F - var32) + this.n * var17 * var32;
            this.o = this.o * (1.0F - var32) + this.o * var17 * var32;
        }

        if (this.t.u.e) {
            float var33 = (this.m * 30.0F + this.n * 59.0F + this.o * 11.0F) / 100.0F;
            float var34 = (this.m * 30.0F + this.n * 70.0F) / 100.0F;
            float var18 = (this.m * 30.0F + this.o * 70.0F) / 100.0F;
            this.m = var33;
            this.n = var34;
            this.o = var18;
        }

        GL11.glClearColor(this.m, this.n, this.o, 0.0F);
    }

    private void a(int var1, float var2) {
        sr var3 = this.t.i;
        boolean var4 = false;
        if (var3 instanceof zh) {
            var4 = ((zh)var3).bE.d;
        }

        if (var1 == 999) {
            GL11.glFog(2918, this.a(0.0F, 0.0F, 0.0F, 1.0F));
            GL11.glFogi(2917, 9729);
            GL11.glFogf(2915, 0.0F);
            GL11.glFogf(2916, 8.0F);
            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GL11.glFogi(34138, 34139);
            }

            GL11.glFogf(2915, 0.0F);
        } else {
            GL11.glFog(2918, this.a(this.m, this.n, this.o, 1.0F));
            GL11.glNormal3f(0.0F, -1.0F, 0.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            aju var5 = bbt.a(this.t.f, var3, var2);
            if (var3.a(rp.q)) {
                float var6 = 5.0F;
                int var7 = var3.b(rp.q).b();
                if (var7 < 20) {
                    var6 = 5.0F + (this.u - 5.0F) * (1.0F - var7 / 20.0F);
                }

                GL11.glFogi(2917, 9729);
                if (var1 < 0) {
                    GL11.glFogf(2915, 0.0F);
                    GL11.glFogf(2916, var6 * 0.8F);
                } else {
                    GL11.glFogf(2915, var6 * 0.25F);
                    GL11.glFogf(2916, var6);
                }

                if (GLContext.getCapabilities().GL_NV_fog_distance) {
                    GL11.glFogi(34138, 34139);
                }
            } else if (this.ab) {
                GL11.glFogi(2917, 2048);
                GL11.glFogf(2914, 0.1F);
            } else if (var5.o() == ayc.h) {
                GL11.glFogi(2917, 2048);
                if (var3.a(rp.o)) {
                    GL11.glFogf(2914, 0.05F);
                } else {
                    GL11.glFogf(2914, 0.1F - agf.b(var3) * 0.03F);
                }
            } else if (var5.o() == ayc.i) {
                GL11.glFogi(2917, 2048);
                GL11.glFogf(2914, 2.0F);
            } else {
                float var10 = this.u;
                if (this.t.f.s.j() && !var4) {
                    double var11 = ((var3.b(var2) & 15728640) >> 20) / 16.0 + (var3.T + (var3.t - var3.T) * var2 + 4.0) / 32.0;
                    if (var11 < 1.0) {
                        if (var11 < 0.0) {
                            var11 = 0.0;
                        }

                        var11 *= var11;
                        float var9 = 100.0F * (float)var11;
                        if (var9 < 5.0F) {
                            var9 = 5.0F;
                        }

                        if (var10 > var9) {
                            var10 = var9;
                        }
                    }
                }

                GL11.glFogi(2917, 9729);
                if (var1 < 0) {
                    GL11.glFogf(2915, 0.0F);
                    GL11.glFogf(2916, var10);
                } else {
                    GL11.glFogf(2915, var10 * 0.75F);
                    GL11.glFogf(2916, var10);
                }

                if (GLContext.getCapabilities().GL_NV_fog_distance) {
                    GL11.glFogi(34138, 34139);
                }

                if (this.t.f.s.b((int)var3.s, (int)var3.u)) {
                    GL11.glFogf(2915, var10 * 0.05F);
                    GL11.glFogf(2916, Math.min(var10, 192.0F) * 0.5F);
                }
            }

            GL11.glEnable(2903);
            GL11.glColorMaterial(1028, 4608);
        }
    }

    private FloatBuffer a(float var1, float var2, float var3, float var4) {
        ((Buffer)this.l).clear();
        this.l.put(var1).put(var2).put(var3).put(var4);
        ((Buffer)this.l).flip();
        return this.l;
    }

    public bdf i() {
        return this.v;
    }
}

