import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class bfn extends bfc {
    private static final AtomicInteger f = new AtomicInteger(0);
    private static final Logger g = LogManager.getLogger();
    private static final Random h = new Random();
    private float i;
    private String r;
    private bdj s;
    private int t;
    private bvi u;
    private boolean v = true;
    private static boolean w;
    private static boolean x;
    private final Object y = new Object();
    private String z;
    private String A;
    private String B;
    private static final bwp C = new bwp("texts/splashes.txt");
    private static final bwp D = new bwp("textures/gui/title/minecraft.png");
    private static final bwp[] E = new bwp[]{
        new bwp("textures/gui/title/background/panorama_0.png"),
        new bwp("textures/gui/title/background/panorama_1.png"),
        new bwp("textures/gui/title/background/panorama_2.png"),
        new bwp("textures/gui/title/background/panorama_3.png"),
        new bwp("textures/gui/title/background/panorama_4.png"),
        new bwp("textures/gui/title/background/panorama_5.png")
    };
    public static final String a = "Please click " + a.t + "here" + a.v + " for more information.";
    private int F;
    private int G;
    private int H;
    private int I;
    private int J;
    private int K;
    private bwp L;
    private bdj M;

    public bfn() {
        this.A = a;
        this.r = "missingno";
        BufferedReader var1 = null;

        try {
            ArrayList var2 = Lists.newArrayList();
            var1 = new BufferedReader(new InputStreamReader(bby.B().Q().a(C).b(), Charsets.UTF_8));

            String var3;
            while ((var3 = var1.readLine()) != null) {
                var3 = var3.trim();
                if (!var3.isEmpty()) {
                    var2.add(var3);
                }
            }

            if (!var2.isEmpty()) {
                do {
                    this.r = (String)var2.get(h.nextInt(var2.size()));
                } while (this.r.hashCode() == 125780783);
            }
        } catch (IOException var12) {
        } finally {
            if (var1 != null) {
                try {
                    var1.close();
                } catch (IOException var11) {
                }
            }
        }

        this.i = h.nextFloat();
        this.z = "";
        if (!GLContext.getCapabilities().OpenGL20 && !cbj.b()) {
            this.z = bxe.a("title.oldgl1");
            this.A = bxe.a("title.oldgl2");
            this.B = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
        }
    }

    @Override
    public void c() {
        this.t++;
    }

    @Override
    public boolean f() {
        return false;
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    public void t_() {
        this.u = new bvi(256, 256);
        this.L = this.k.P().a("background", this.u);
        Calendar var1 = Calendar.getInstance();
        var1.setTime(new Date());
        if (var1.get(2) + 1 == 11 && var1.get(5) == 9) {
            this.r = "Happy birthday, ez!";
        } else if (var1.get(2) + 1 == 6 && var1.get(5) == 1) {
            this.r = "Happy birthday, Notch!";
        } else if (var1.get(2) + 1 == 12 && var1.get(5) == 24) {
            this.r = "Merry X-mas!";
        } else if (var1.get(2) + 1 == 1 && var1.get(5) == 1) {
            this.r = "Happy new year!";
        } else if (var1.get(2) + 1 == 10 && var1.get(5) == 31) {
            this.r = "OOoooOOOoooo! Spooky!";
        }

        byte var2 = 24;
        int var3 = this.m / 4 + 48;
        if (this.k.u()) {
            this.c(var3, 24);
        } else {
            this.b(var3, 24);
        }

        this.h();
        this.n.add(new bdj(0, this.l / 2 - 100, var3 + 72 + 12, 98, 20, bxe.a("menu.options")));
        this.n.add(new bdj(4, this.l / 2 + 2, var3 + 72 + 12, 98, 20, bxe.a("menu.quit")));
        this.n.add(new bdn(5, this.l / 2 - 124, var3 + 72 + 12));
        synchronized (this.y) {
            this.G = this.q.a(this.z);
            this.F = this.q.a(this.A);
            int var5 = Math.max(this.G, this.F);
            this.H = (this.l - var5) / 2;
            this.I = ((bdj)this.n.get(0)).i - 24;
            this.J = this.H + var5;
            this.K = this.I + 24;
        }
    }

    private void h() {
        if (this.v) {
            if (!w) {
                w = true;
                new bfo(this, "MCO Availability Checker #" + f.incrementAndGet()).start();
            } else if (x) {
                this.i();
            }
        }
    }

    private void i() {
        this.M.m = true;
    }

    private void b(int var1, int var2) {
        this.n.add(new bdj(1, this.l / 2 - 100, var1, bxe.a("menu.singleplayer")));
        this.n.add(new bdj(2, this.l / 2 - 100, var1 + var2 * 1, bxe.a("menu.multiplayer")));
        this.n.add(this.M = new bdj(14, this.l / 2 - 100, var1 + var2 * 2, bxe.a("menu.online")));
        this.M.m = false;
    }

    private void c(int var1, int var2) {
        this.n.add(new bdj(11, this.l / 2 - 100, var1, bxe.a("menu.playdemo")));
        this.n.add(this.s = new bdj(12, this.l / 2 - 100, var1 + var2 * 1, bxe.a("menu.resetdemo")));
        ban var3 = this.k.d();
        bab var4 = var3.c("Demo_World");
        if (var4 == null) {
            this.s.l = false;
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 0) {
            this.k.a(new bes(this, this.k.u));
        }

        if (var1.k == 5) {
            this.k.a(new bep(this, this.k.u, this.k.S()));
        }

        if (var1.k == 1) {
            this.k.a(new bfd(this));
        }

        if (var1.k == 2) {
            this.k.a(new bjn(this));
        }

        if (var1.k == 14 && this.M.m) {
            this.p();
        }

        if (var1.k == 4) {
            this.k.k();
        }

        if (var1.k == 11) {
            this.k.a("Demo_World", "Demo_World", nd.a);
        }

        if (var1.k == 12) {
            ban var2 = this.k.d();
            bab var3 = var2.c("Demo_World");
            if (var3 != null) {
                bec var4 = bfd.a(this, var3.k(), 12);
                this.k.a(var4);
            }
        }
    }

    private void p() {
        bda var1 = this.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            if (var2.c()) {
                this.k.a(new bhp(this));
            } else {
                this.k.a(new bik(this));
            }
        } catch (cbd var4) {
            g.error("Couldn't connect to realms");
        } catch (IOException var5) {
            g.error("Couldn't connect to realms");
        }
    }

    @Override
    public void a(boolean var1, int var2) {
        if (var1 && var2 == 12) {
            ban var6 = this.k.d();
            var6.d();
            var6.e("Demo_World");
            this.k.a(this);
        } else if (var2 == 13) {
            if (var1) {
                try {
                    Class var3 = Class.forName("java.awt.Desktop");
                    Object var4 = var3.getMethod("getDesktop").invoke(null);
                    var3.getMethod("browse", URI.class).invoke(var4, new URI(this.B));
                } catch (Throwable var5) {
                    g.error("Couldn't open link", var5);
                }
            }

            this.k.a(this);
        }
    }

    private void b(int var1, int var2, float var3) {
        bpw var4 = bpw.a;
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
        GL11.glMatrixMode(5888);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glDisable(2884);
        GL11.glDepthMask(false);
        cbj.c(770, 771, 1, 0);
        byte var5 = 8;

        for (int var6 = 0; var6 < var5 * var5; var6++) {
            GL11.glPushMatrix();
            float var7 = ((float)(var6 % var5) / var5 - 0.5F) / 64.0F;
            float var8 = ((float)(var6 / var5) / var5 - 0.5F) / 64.0F;
            float var9 = 0.0F;
            GL11.glTranslatef(var7, var8, var9);
            GL11.glRotatef(py.a((this.t + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-(this.t + var3) * 0.1F, 0.0F, 1.0F, 0.0F);

            for (int var10 = 0; var10 < 6; var10++) {
                GL11.glPushMatrix();
                if (var10 == 1) {
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var10 == 2) {
                    GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var10 == 3) {
                    GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var10 == 4) {
                    GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var10 == 5) {
                    GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                }

                this.k.P().a(E[var10]);
                var4.b();
                var4.a(16777215, 255 / (var6 + 1));
                float var11 = 0.0F;
                var4.a(-1.0, -1.0, 1.0, 0.0F + var11, 0.0F + var11);
                var4.a(1.0, -1.0, 1.0, 1.0F - var11, 0.0F + var11);
                var4.a(1.0, 1.0, 1.0, 1.0F - var11, 1.0F - var11);
                var4.a(-1.0, 1.0, 1.0, 0.0F + var11, 1.0F - var11);
                var4.a();
                GL11.glPopMatrix();
            }

            GL11.glPopMatrix();
            GL11.glColorMask(true, true, true, false);
        }

        var4.b(0.0, 0.0, 0.0);
        GL11.glColorMask(true, true, true, true);
        GL11.glMatrixMode(5889);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        GL11.glDepthMask(true);
        GL11.glEnable(2884);
        GL11.glEnable(2929);
    }

    private void a(float var1) {
        this.k.P().a(this.L);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
        GL11.glEnable(3042);
        cbj.c(770, 771, 1, 0);
        GL11.glColorMask(true, true, true, false);
        bpw var2 = bpw.a;
        var2.b();
        GL11.glDisable(3008);
        byte var3 = 3;

        for (int var4 = 0; var4 < var3; var4++) {
            var2.a(1.0F, 1.0F, 1.0F, 1.0F / (var4 + 1));
            int var5 = this.l;
            int var6 = this.m;
            float var7 = (var4 - var3 / 2) / 256.0F;
            var2.a(var5, var6, this.e, 0.0F + var7, 1.0);
            var2.a(var5, 0.0, this.e, 1.0F + var7, 1.0);
            var2.a(0.0, 0.0, this.e, 1.0F + var7, 0.0);
            var2.a(0.0, var6, this.e, 0.0F + var7, 0.0);
        }

        var2.a();
        GL11.glEnable(3008);
        GL11.glColorMask(true, true, true, true);
    }

    private void c(int var1, int var2, float var3) {
        this.k.a().e();
        GL11.glViewport(0, 0, 256, 256);
        this.b(var1, var2, var3);
        this.a(var3);
        this.a(var3);
        this.a(var3);
        this.a(var3);
        this.a(var3);
        this.a(var3);
        this.a(var3);
        this.k.a().a(true);
        GL11.glViewport(0, 0, this.k.d, this.k.e);
        bpw var4 = bpw.a;
        var4.b();
        float var5 = this.l > this.m ? 120.0F / this.l : 120.0F / this.m;
        float var6 = this.m * var5 / 256.0F;
        float var7 = this.l * var5 / 256.0F;
        var4.a(1.0F, 1.0F, 1.0F, 1.0F);
        int var8 = this.l;
        int var9 = this.m;
        var4.a(0.0, var9, this.e, 0.5F - var6, 0.5F + var7);
        var4.a(var8, var9, this.e, 0.5F - var6, 0.5F - var7);
        var4.a(var8, 0.0, this.e, 0.5F + var6, 0.5F - var7);
        var4.a(0.0, 0.0, this.e, 0.5F + var6, 0.5F + var7);
        var4.a();
    }

    @Override
    public void a(int var1, int var2, float var3) {
        GL11.glDisable(3008);
        this.c(var1, var2, var3);
        GL11.glEnable(3008);
        bpw var4 = bpw.a;
        short var5 = 274;
        int var6 = this.l / 2 - var5 / 2;
        byte var7 = 30;
        this.a(0, 0, this.l, this.m, -2130706433, 16777215);
        this.a(0, 0, this.l, this.m, 0, Integer.MIN_VALUE);
        this.k.P().a(D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.i < 1.0E-4) {
            this.b(var6 + 0, var7 + 0, 0, 0, 99, 44);
            this.b(var6 + 99, var7 + 0, 129, 0, 27, 44);
            this.b(var6 + 99 + 26, var7 + 0, 126, 0, 3, 44);
            this.b(var6 + 99 + 26 + 3, var7 + 0, 99, 0, 26, 44);
            this.b(var6 + 155, var7 + 0, 0, 45, 155, 44);
        } else {
            this.b(var6 + 0, var7 + 0, 0, 0, 155, 44);
            this.b(var6 + 155, var7 + 0, 0, 45, 155, 44);
        }

        var4.c(-1);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.l / 2 + 90, 70.0F, 0.0F);
        GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        float var8 = 1.8F - py.e(py.a((float)(bby.K() % 1000L) / 1000.0F * (float) Math.PI * 2.0F) * 0.1F);
        var8 = var8 * 100.0F / (this.q.a(this.r) + 32);
        GL11.glScalef(var8, var8, var8);
        this.a(this.q, this.r, 0, -8, -256);
        GL11.glPopMatrix();
        String var9 = "Minecraft 14w04a";
        if (this.k.u()) {
            var9 = var9 + " Demo";
        }

        this.b(this.q, var9, 2, this.m - 10, -1);
        String var10 = "Copyright Mojang AB. Do not distribute!";
        this.b(this.q, var10, this.l - this.q.a(var10) - 2, this.m - 10, -1);
        if (this.z != null && this.z.length() > 0) {
            a(this.H - 2, this.I - 2, this.J + 2, this.K - 1, 1428160512);
            this.b(this.q, this.z, this.H, this.I, -1);
            this.b(this.q, this.A, (this.l - this.F) / 2, ((bdj)this.n.get(0)).i - 12, -1);
        }

        super.a(var1, var2, var3);
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        synchronized (this.y) {
            if (this.z.length() > 0 && var1 >= this.H && var1 <= this.J && var2 >= this.I && var2 <= this.K) {
                beb var5 = new beb(this, this.B, 13, true);
                var5.g();
                this.k.a(var5);
            }
        }
    }
}

