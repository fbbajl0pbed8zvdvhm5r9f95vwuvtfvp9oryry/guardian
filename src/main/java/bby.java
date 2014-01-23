import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class bby implements re {
    private static final Logger F = LogManager.getLogger();
    private static final bwp G = new bwp("textures/gui/title/mojang.png");
    public static final boolean a = s.a() == t.d;
    public static byte[] b = new byte[10485760];
    private static final List H = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
    private final File I;
    private final Multimap J;
    private bnd K;
    private bvx L;
    private static bby M;
    public bmv c;
    private boolean N;
    private boolean O;
    private b P;
    public int d;
    public int e;
    private bcz Q = new bcz(20.0F);
    private rc R = new rc("client", this, MinecraftServer.aq());
    public bmw f;
    public bpp g;
    public boy h;
    public sr i;
    public ru j;
    public boc k;
    private final bda S;
    private boolean T;
    public bdc l;
    public bdc m;
    public bfc n;
    public bcw o;
    public bpi p;
    private int U;
    private int V;
    private int W;
    private byn X;
    public bfr q;
    public bdd r;
    public boolean s;
    public bbe t;
    public bcr u;
    public bco v;
    public final File w;
    private final File Y;
    private final String Z;
    private final Proxy aa;
    private ban ab;
    private static int ac;
    private int ad;
    private boolean ae;
    private String af;
    private int ag;
    public boolean x;
    long y = K();
    private int ah;
    private final boolean ai;
    private final boolean aj;
    private fa ak;
    private boolean al;
    public final pz z = new pz();
    private long am = -1L;
    private bwn an;
    private final bxl ao = new bxl();
    private List ap = Lists.newArrayList();
    private bwh aq;
    private bwu ar;
    private bxg as;
    private cac at;
    private bpv au;
    private bvr av;
    private bzf aw;
    private byw ax;
    private bwp ay;
    private MinecraftSessionService az;
    private bxb aA;
    volatile boolean A = true;
    public String B = "";
    long C = K();
    int D;
    long E = -1L;
    private String aB = "root";

    public bby(
        bda var1, int var2, int var3, boolean var4, boolean var5, File var6, File var7, File var8, Proxy var9, String var10, Multimap var11, String var12
    ) {
        M = this;
        this.w = var6;
        this.Y = var7;
        this.I = var8;
        this.Z = var10;
        this.J = var11;
        this.aq = new bwh(new bwg(var7, var12).a());
        this.aa = var9 == null ? Proxy.NO_PROXY : var9;
        this.az = new YggdrasilAuthenticationService(var9, UUID.randomUUID().toString()).createMinecraftSessionService();
        this.ag();
        this.ae();
        this.S = var1;
        F.info("Setting user: " + var1.c());
        F.info("(Session ID is " + var1.a() + ")");
        this.aj = var5;
        this.d = var2 > 0 ? var2 : 1;
        this.e = var3 > 0 ? var3 : 1;
        this.V = var2;
        this.W = var3;
        this.N = var4;
        this.ai = ad();
        ImageIO.setUseCache(false);
        ld.c();
    }

    private static boolean ad() {
        String[] var0 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

        for (String var4 : var0) {
            String var5 = System.getProperty(var4);
            if (var5 != null && var5.contains("64")) {
                return true;
            }
        }

        return false;
    }

    public bpv a() {
        return this.au;
    }

    private void ae() {
        bbz var1 = new bbz(this, "Timer hack thread");
        var1.setDaemon(true);
        var1.start();
    }

    public void a(b var1) {
        this.O = true;
        this.P = var1;
    }

    public void c(b var1) {
        File var2 = new File(B().w, "crash-reports");
        File var3 = new File(var2, "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-client.txt");
        System.out.println(var1.e());
        if (var1.f() != null) {
            System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var1.f());
            System.exit(-1);
        } else if (var1.a(var3)) {
            System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var3.getAbsolutePath());
            System.exit(-1);
        } else {
            System.out.println("#@?@# Game crashed! Crash report could not be saved. #@?@#");
            System.exit(-2);
        }
    }

    public void a(String var1, int var2) {
        this.af = var1;
        this.ag = var2;
    }

    private void af() {
        this.u = new bcr(this, this.w);
        if (this.u.A > 0 && this.u.z > 0) {
            this.d = this.u.z;
            this.e = this.u.A;
        }

        if (this.N) {
            Display.setFullscreen(true);
            this.d = Display.getDisplayMode().getWidth();
            this.e = Display.getDisplayMode().getHeight();
            if (this.d <= 0) {
                this.d = 1;
            }

            if (this.e <= 0) {
                this.e = 1;
            }
        } else {
            Display.setDisplayMode(new DisplayMode(this.d, this.e));
        }

        Display.setResizable(true);
        Display.setTitle("Minecraft 14w04a");
        F.info("LWJGL Version: " + Sys.getVersion());
        t var1 = s.a();
        if (var1 != t.d) {
            try {
                InputStream var2 = this.aq.c(new bwp("icons/icon_16x16.png"));
                InputStream var3 = this.aq.c(new bwp("icons/icon_32x32.png"));
                if (var2 != null && var3 != null) {
                    Display.setIcon(new ByteBuffer[]{this.a(var2), this.a(var3)});
                }
            } catch (IOException var8) {
                F.error("Couldn't set icon", var8);
            }
        }

        try {
            Display.create(new PixelFormat().withDepthBits(24));
        } catch (LWJGLException var7) {
            F.error("Couldn't set pixel format", var7);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var6) {
            }

            if (this.N) {
                this.ah();
            }

            Display.create();
        }

        cbj.a();

        try {
            this.at = new cae(this, Iterables.getFirst(this.J.get("twitch_access_token"), null));
        } catch (Throwable var5) {
            this.at = new cah(var5);
            F.error("Couldn't initialize twitch stream");
        }

        this.au = new bpv(this.d, this.e, true);
        this.au.a(0.0F, 0.0F, 0.0F, 0.0F);
        this.q = new bfr(this);
        this.ao.a(new bxy(), bxx.class);
        this.ao.a(new bxs(), bxr.class);
        this.ao.a(new bxq(), bxp.class);
        this.ao.a(new bxw(), bxv.class);
        this.ao.a(new bxu(), bxt.class);
        this.ab = new azw(new File(this.w, "saves"));
        this.ar = new bwu(this.I, new File(this.w, "server-resource-packs"), this.aq, this.ao, this.u);
        this.an = new bwy(this.ao);
        this.as = new bxg(this.ao, this.u.aK);
        this.an.a(this.as);
        this.c();
        this.L = new bvx(this.an);
        this.an.a(this.L);
        this.aA = new bxb(this.L, new File(this.Y, "skins"), this.az);
        this.ai();
        this.aw = new bzf(this.an, this.u);
        this.an.a(this.aw);
        this.ax = new byw(this);
        this.l = new bdc(this.u, new bwp("textures/font/ascii.png"), this.L, false);
        if (this.u.aK != null) {
            this.l.a(this.b());
            this.l.b(this.as.b());
        }

        this.m = new bdc(this.u, new bwp("textures/font/ascii_sga.png"), this.L, false);
        this.an.a(this.l);
        this.an.a(this.m);
        this.an.a(new bwm());
        this.an.a(new bwl());
        bte.a.f = new bpn(this);
        this.p = new bpi(this, this.an);
        this.an.a(this.p);
        ot.f.a(new bcg(this));
        this.v = new bco();
        this.b("Pre startup");
        GL11.glEnable(3553);
        GL11.glShadeModel(7425);
        GL11.glClearDepth(1.0);
        GL11.glEnable(2929);
        GL11.glDepthFunc(515);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.1F);
        GL11.glCullFace(1029);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        this.b("Startup");
        this.g = new bpp(this);
        this.av = new bvr(0, "textures/blocks");
        this.av.b(this.u.I);
        this.av.a(this.u.H);
        this.L.a(bvr.b, this.av);
        this.L.a(bvr.c, new bvr(1, "textures/items"));
        GL11.glViewport(0, 0, this.d, this.e);
        this.k = new boc(this.f, this.L);
        this.b("Post startup");
        this.r = new bdd(this);
        if (this.af != null) {
            this.a(new bed(new bfn(), this, this.af, this.ag));
        } else {
            this.a(new bfn());
        }

        this.L.c(this.ay);
        this.ay = null;
        this.o = new bcw(this);
        if (this.u.t && !this.N) {
            this.o();
        }

        try {
            Display.setVSyncEnabled(this.u.u);
        } catch (OpenGLException var4) {
            this.u.u = false;
            this.u.b();
        }
    }

    public boolean b() {
        return this.as.a() || this.u.aL;
    }

    public void c() {
        ArrayList var1 = Lists.newArrayList(this.ap);

        for (bwx var3 : this.ar.c()) {
            var1.add(var3.c());
        }

        if (this.ar.e() != null) {
            var1.add(this.ar.e());
        }

        try {
            this.an.a(var1);
        } catch (RuntimeException var4) {
            F.info("Caught error stitching, removing all assigned resourcepacks", var4);
            var1.clear();
            var1.addAll(this.ap);
            this.ar.a(Collections.emptyList());
            this.an.a(var1);
            this.u.l.clear();
            this.u.b();
        }

        this.as.a(var1);
        if (this.g != null) {
            this.g.a();
        }
    }

    private void ag() {
        this.ap.add(this.aq);
    }

    private ByteBuffer a(InputStream var1) {
        BufferedImage var2 = ImageIO.read(var1);
        int[] var3 = var2.getRGB(0, 0, var2.getWidth(), var2.getHeight(), null, 0, var2.getWidth());
        ByteBuffer var4 = ByteBuffer.allocate(4 * var3.length);

        for (int var8 : var3) {
            var4.putInt(var8 << 8 | var8 >> 24 & 0xFF);
        }

        ((Buffer)var4).flip();
        return var4;
    }

    private void ah() {
        HashSet var1 = Sets.newHashSet();
        Collections.addAll(var1, Display.getAvailableDisplayModes());
        DisplayMode var2 = Display.getDesktopDisplayMode();
        if (!var1.contains(var2) && s.a() == t.d) {
            for (DisplayMode var4 : H) {
                boolean var5 = true;

                for (DisplayMode var7 : var1) {
                    if (var7.getBitsPerPixel() == 32 && var7.getWidth() == var4.getWidth() && var7.getHeight() == var4.getHeight()) {
                        var5 = false;
                        break;
                    }
                }

                if (!var5) {
                    for (DisplayMode var9 : var1) {
                        if (var9.getBitsPerPixel() == 32 && var9.getWidth() == var4.getWidth() / 2 && var9.getHeight() == var4.getHeight() / 2) {
                            var2 = var9;
                            break;
                        }
                    }
                }
            }
        }

        Display.setDisplayMode(var2);
        this.d = var2.getWidth();
        this.e = var2.getHeight();
    }

    private void ai() {
        bdi var1 = new bdi(this, this.d, this.e);
        int var2 = var1.e();
        bpv var3 = new bpv(var1.a() * var2, var1.b() * var2, true);
        var3.a(false);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, var1.a(), var1.b(), 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        GL11.glDisable(2929);
        GL11.glEnable(3553);

        try {
            this.ay = this.L.a("logo", new bvi(ImageIO.read(this.aq.a(G))));
            this.L.a(this.ay);
        } catch (IOException var7) {
            F.error("Unable to load logo: " + G, var7);
        }

        bpw var4 = bpw.a;
        var4.b();
        var4.c(16777215);
        var4.a(0.0, this.e, 0.0, 0.0, 0.0);
        var4.a(this.d, this.e, 0.0, 0.0, 0.0);
        var4.a(this.d, 0.0, 0.0, 0.0, 0.0);
        var4.a(0.0, 0.0, 0.0, 0.0, 0.0);
        var4.a();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var4.c(16777215);
        short var5 = 256;
        short var6 = 256;
        this.a((var1.a() - var5) / 2, (var1.b() - var6) / 2, 0, 0, var5, var6);
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        var3.e();
        var3.c(var1.a() * var2, var1.b() * var2);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.1F);
        this.g();
    }

    public void a(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        bpw var9 = bpw.a;
        var9.b();
        var9.a(var1 + 0, var2 + var6, 0.0, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.a(var1 + var5, var2 + var6, 0.0, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.a(var1 + var5, var2 + 0, 0.0, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.a(var1 + 0, var2 + 0, 0.0, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.a();
    }

    public ban d() {
        return this.ab;
    }

    public void a(bfc var1) {
        if (this.n != null) {
            this.n.b();
        }

        if (var1 == null && this.f == null) {
            var1 = new bfn();
        } else if (var1 == null && this.h.aU() <= 0.0F) {
            var1 = new bei();
        }

        if (var1 instanceof bfn) {
            this.u.ax = false;
            this.r.b().a();
        }

        this.n = var1;
        if (var1 != null) {
            this.m();
            bdi var2 = new bdi(this, this.d, this.e);
            int var3 = var2.a();
            int var4 = var2.b();
            var1.a(this, var3, var4);
            this.s = false;
        } else {
            this.aw.e();
            this.l();
        }
    }

    private void b(String var1) {
        int var2 = GL11.glGetError();
        if (var2 != 0) {
            String var3 = GLU.gluErrorString(var2);
            F.error("########## GL ERROR ##########");
            F.error("@ " + var1);
            F.error(var2 + ": " + var3);
        }
    }

    public void e() {
        try {
            this.at.i();
            F.info("Stopping!");

            try {
                this.a((bmw)null);
            } catch (Throwable var7) {
            }

            try {
                bbx.a();
            } catch (Throwable var6) {
            }

            this.aw.d();
        } finally {
            Display.destroy();
            if (!this.O) {
                System.exit(0);
            }
        }

        System.gc();
    }

    public void f() {
        this.A = true;

        try {
            this.af();
        } catch (Throwable var11) {
            b var2 = b.a(var11, "Initializing game");
            var2.a("Initialization");
            this.c(this.b(var2));
            return;
        }

        try {
            try {
                while (this.A) {
                    if (this.O && this.P != null) {
                        this.c(this.P);
                        return;
                    }

                    try {
                        this.aj();
                    } catch (OutOfMemoryError var10) {
                        this.j();
                        this.a(new beu());
                        System.gc();
                    }
                }

                return;
            } catch (bcy var12) {
            } catch (q var13) {
                this.b(var13.a());
                this.j();
                F.fatal("Reported exception thrown!", var13);
                this.c(var13.a());
            } catch (Throwable var14) {
                b var16 = this.b(new b("Unexpected error", var14));
                this.j();
                F.fatal("Unreported exception thrown!", var14);
                this.c(var16);
            }
        } finally {
            this.e();
        }
    }

    private void aj() {
        this.z.a("root");
        if (Display.isCreated() && Display.isCloseRequested()) {
            this.k();
        }

        if (this.T && this.f != null) {
            float var1 = this.Q.c;
            this.Q.a();
            this.Q.c = var1;
        } else {
            this.Q.a();
        }

        if ((this.f == null || this.n == null) && this.ae) {
            this.ae = false;
            this.c();
        }

        long var5 = System.nanoTime();
        this.z.a("tick");

        for (int var3 = 0; var3 < this.Q.b; var3++) {
            this.p();
        }

        this.z.c("preRenderErrors");
        long var6 = System.nanoTime() - var5;
        this.b("Pre render");
        bqf.f = this.u.i;
        this.z.c("sound");
        this.aw.a(this.h, this.Q.c);
        this.z.b();
        this.z.a("render");
        GL11.glPushMatrix();
        GL11.glClear(16640);
        this.au.a(true);
        this.z.a("display");
        GL11.glEnable(3553);
        if (this.h != null && this.h.ab()) {
            this.u.aw = 0;
        }

        this.z.b();
        if (!this.s) {
            this.z.c("gameRenderer");
            this.p.b(this.Q.c);
            this.z.b();
        }

        this.z.b();
        if (!Display.isActive() && this.N) {
            this.o();
        }

        if (this.u.ax && this.u.ay) {
            if (!this.z.a) {
                this.z.a();
            }

            this.z.a = true;
            this.a(var6);
        } else {
            this.z.a = false;
            this.E = System.nanoTime();
        }

        this.q.a();
        this.au.e();
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.au.c(this.d, this.e);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.p.c(this.Q.c);
        GL11.glPopMatrix();
        this.z.a("root");
        this.g();
        Thread.yield();
        this.z.a("stream");
        this.z.a("update");
        this.at.j();
        this.z.c("submit");
        this.at.k();
        this.z.b();
        this.z.b();
        this.b("Post render");
        this.D++;
        this.T = this.G() && this.n != null && this.n.f() && !this.X.a();

        while (K() >= this.C + 1000L) {
            ac = this.D;
            this.B = ac + " fps, " + bpd.b + " chunk updates";
            bpd.b = 0;
            this.C += 1000L;
            this.D = 0;
            this.R.b();
            if (!this.R.d()) {
                this.R.a();
            }
        }

        this.z.b();
        if (this.i()) {
            Display.sync(this.h());
        }
    }

    public void g() {
        Display.update();
        if (!this.N && Display.wasResized()) {
            int var1 = this.d;
            int var2 = this.e;
            this.d = Display.getWidth();
            this.e = Display.getHeight();
            if (this.d != var1 || this.e != var2) {
                if (this.d <= 0) {
                    this.d = 1;
                }

                if (this.e <= 0) {
                    this.e = 1;
                }

                this.a(this.d, this.e);
            }
        }
    }

    public int h() {
        return this.f == null && this.n != null ? 30 : this.u.h;
    }

    public boolean i() {
        return this.h() < bcu.j.f();
    }

    public void j() {
        try {
            b = new byte[0];
            this.g.f();
        } catch (Throwable var3) {
        }

        try {
            System.gc();
            this.a((bmw)null);
        } catch (Throwable var2) {
        }

        System.gc();
    }

    private void b(int var1) {
        List var2 = this.z.b(this.aB);
        if (var2 != null && !var2.isEmpty()) {
            qa var3 = (qa)var2.remove(0);
            if (var1 == 0) {
                if (var3.c.length() > 0) {
                    int var4 = this.aB.lastIndexOf(".");
                    if (var4 >= 0) {
                        this.aB = this.aB.substring(0, var4);
                    }
                }
            } else if (--var1 < var2.size() && !((qa)var2.get(var1)).c.equals("unspecified")) {
                if (this.aB.length() > 0) {
                    this.aB = this.aB + ".";
                }

                this.aB = this.aB + ((qa)var2.get(var1)).c;
            }
        }
    }

    private void a(long var1) {
        if (this.z.a) {
            List var3 = this.z.b(this.aB);
            qa var4 = (qa)var3.remove(0);
            GL11.glClear(256);
            GL11.glMatrixMode(5889);
            GL11.glEnable(2903);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, this.d, this.e, 0.0, 1000.0, 3000.0);
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
            GL11.glLineWidth(1.0F);
            GL11.glDisable(3553);
            bpw var5 = bpw.a;
            short var6 = 160;
            int var7 = this.d - var6 - 10;
            int var8 = this.e - var6 * 2;
            GL11.glEnable(3042);
            var5.b();
            var5.a(0, 200);
            var5.a(var7 - var6 * 1.1F, var8 - var6 * 0.6F - 16.0F, 0.0);
            var5.a(var7 - var6 * 1.1F, var8 + var6 * 2, 0.0);
            var5.a(var7 + var6 * 1.1F, var8 + var6 * 2, 0.0);
            var5.a(var7 + var6 * 1.1F, var8 - var6 * 0.6F - 16.0F, 0.0);
            var5.a();
            GL11.glDisable(3042);
            double var9 = 0.0;

            for (int var11 = 0; var11 < var3.size(); var11++) {
                qa var12 = (qa)var3.get(var11);
                int var13 = py.c(var12.a / 4.0) + 1;
                var5.a(6);
                var5.c(var12.a());
                var5.a(var7, var8, 0.0);

                for (int var14 = var13; var14 >= 0; var14--) {
                    float var15 = (float)((var9 + var12.a * var14 / var13) * (float) Math.PI * 2.0 / 100.0);
                    float var16 = py.a(var15) * var6;
                    float var17 = py.b(var15) * var6 * 0.5F;
                    var5.a(var7 + var16, var8 - var17, 0.0);
                }

                var5.a();
                var5.a(5);
                var5.c((var12.a() & 16711422) >> 1);

                for (int var25 = var13; var25 >= 0; var25--) {
                    float var31 = (float)((var9 + var12.a * var25 / var13) * (float) Math.PI * 2.0 / 100.0);
                    float var32 = py.a(var31) * var6;
                    float var33 = py.b(var31) * var6 * 0.5F;
                    var5.a(var7 + var32, var8 - var33, 0.0);
                    var5.a(var7 + var32, var8 - var33 + 10.0F, 0.0);
                }

                var5.a();
                var9 += var12.a;
            }

            DecimalFormat var18 = new DecimalFormat("##0.00");
            GL11.glEnable(3553);
            String var19 = "";
            if (!var4.c.equals("unspecified")) {
                var19 = var19 + "[0] ";
            }

            if (var4.c.length() == 0) {
                var19 = var19 + "ROOT ";
            } else {
                var19 = var19 + var4.c + " ";
            }

            int var23 = 16777215;
            this.l.a(var19, var7 - var6, var8 - var6 / 2 - 16, var23);
            this.l.a(var19 = var18.format(var4.b) + "%", var7 + var6 - this.l.a(var19), var8 - var6 / 2 - 16, var23);

            for (int var22 = 0; var22 < var3.size(); var22++) {
                qa var24 = (qa)var3.get(var22);
                String var26 = "";
                if (var24.c.equals("unspecified")) {
                    var26 = var26 + "[?] ";
                } else {
                    var26 = var26 + "[" + (var22 + 1) + "] ";
                }

                var26 = var26 + var24.c;
                this.l.a(var26, var7 - var6, var8 + var6 / 2 + var22 * 8 + 20, var24.a());
                this.l.a(var26 = var18.format(var24.a) + "%", var7 + var6 - 50 - this.l.a(var26), var8 + var6 / 2 + var22 * 8 + 20, var24.a());
                this.l.a(var26 = var18.format(var24.b) + "%", var7 + var6 - this.l.a(var26), var8 + var6 / 2 + var22 * 8 + 20, var24.a());
            }
        }
    }

    public void k() {
        this.A = false;
    }

    public void l() {
        if (Display.isActive()) {
            if (!this.x) {
                this.x = true;
                this.v.a();
                this.a((bfc)null);
                this.U = 10000;
            }
        }
    }

    public void m() {
        if (this.x) {
            bbv.a();
            this.x = false;
            this.v.b();
        }
    }

    public void n() {
        if (this.n == null) {
            this.a(new bev());
            if (this.G() && !this.X.a()) {
                this.aw.b();
            }
        }
    }

    private void a(boolean var1) {
        if (!var1) {
            this.U = 0;
        }

        if (this.U <= 0) {
            if (var1 && this.t != null && this.t.a == bbf.b) {
                cw var2 = this.t.a();
                if (this.f.c(var2).o() != ayc.a && this.c.c(var2, this.t.b)) {
                    this.k.a(var2, this.t.b);
                    this.h.bd();
                }
            } else {
                this.c.c();
            }
        }
    }

    private void ak() {
        if (this.U <= 0) {
            this.h.bd();
            if (this.t == null) {
                F.error("Null returned as 'hitResult', this shouldn't happen!");
                if (this.c.g()) {
                    this.U = 10;
                }
            } else {
                switch (this.t.a) {
                    case c:
                        this.c.a(this.h, this.t.d);
                        break;
                    case b:
                        cw var1 = this.t.a();
                        if (this.f.c(var1).o() != ayc.a) {
                            this.c.b(var1, this.t.b);
                            break;
                        }
                    case a:
                    default:
                        if (this.c.g()) {
                            this.U = 10;
                        }
                }
            }
        }
    }

    private void al() {
        this.ad = 4;
        boolean var1 = true;
        ado var2 = this.h.bm.j();
        if (this.t == null) {
            F.warn("Null returned as 'hitResult', this shouldn't happen!");
        } else {
            switch (this.t.a) {
                case c:
                    if (this.c.b(this.h, this.t.d)) {
                        var1 = false;
                    }
                    break;
                case b:
                    cw var3 = this.t.a();
                    if (this.f.c(var3).o() != ayc.a) {
                        int var4 = var2 != null ? var2.b : 0;
                        if (this.c.a(this.h, this.f, var2, var3, this.t.b, this.t.c)) {
                            var1 = false;
                            this.h.bd();
                        }

                        if (var2 == null) {
                            return;
                        }

                        if (var2.b == 0) {
                            this.h.bm.a[this.h.bm.c] = null;
                        } else if (var2.b != var4 || this.c.h()) {
                            this.p.c.b();
                        }
                    }
            }
        }

        if (var1) {
            ado var5 = this.h.bm.j();
            if (var5 != null && this.c.a(this.h, this.f, var5)) {
                this.p.c.c();
            }
        }
    }

    public void o() {
        try {
            this.N = !this.N;
            if (this.N) {
                this.ah();
                this.d = Display.getDisplayMode().getWidth();
                this.e = Display.getDisplayMode().getHeight();
                if (this.d <= 0) {
                    this.d = 1;
                }

                if (this.e <= 0) {
                    this.e = 1;
                }
            } else {
                Display.setDisplayMode(new DisplayMode(this.V, this.W));
                this.d = this.V;
                this.e = this.W;
                if (this.d <= 0) {
                    this.d = 1;
                }

                if (this.e <= 0) {
                    this.e = 1;
                }
            }

            if (this.n != null) {
                this.a(this.d, this.e);
            } else {
                this.am();
            }

            Display.setFullscreen(this.N);
            Display.setVSyncEnabled(this.u.u);
            this.g();
        } catch (Exception var2) {
            F.error("Couldn't toggle fullscreen", var2);
        }
    }

    private void a(int var1, int var2) {
        this.d = var1 <= 0 ? 1 : var1;
        this.e = var2 <= 0 ? 1 : var2;
        if (this.n != null) {
            bdi var3 = new bdi(this, var1, var2);
            int var4 = var3.a();
            int var5 = var3.b();
            this.n.a(this, var4, var5);
        }

        this.o = new bcw(this);
        this.am();
    }

    private void am() {
        this.au.a(this.d, this.e);
        if (this.p != null) {
            this.p.a(this.d, this.e);
        }
    }

    public void p() {
        if (this.ad > 0) {
            this.ad--;
        }

        this.z.a("gui");
        if (!this.T) {
            this.r.a();
        }

        this.z.c("pick");
        this.p.a(1.0F);
        this.z.c("gameMode");
        if (!this.T && this.f != null) {
            this.c.e();
        }

        this.z.c("textures");
        if (!this.T) {
            this.L.e();
        }

        if (this.n == null && this.h != null) {
            if (this.h.aU() <= 0.0F) {
                this.a((bfc)null);
            } else if (this.h.bp() && this.f != null) {
                this.a(new beo());
            }
        } else if (this.n != null && this.n instanceof beo && !this.h.bp()) {
            this.a((bfc)null);
        }

        if (this.n != null) {
            this.U = 10000;
        }

        if (this.n != null) {
            try {
                this.n.k();
            } catch (Throwable var6) {
                b var2 = b.a(var6, "Updating screen events");
                j var3 = var2.a("Affected screen");
                var3.a("Screen name", new bch(this));
                throw new q(var2);
            }

            if (this.n != null) {
                try {
                    this.n.c();
                } catch (Throwable var5) {
                    b var12 = b.a(var5, "Ticking screen");
                    j var15 = var12.a("Affected screen");
                    var15.a("Screen name", new bci(this));
                    throw new q(var12);
                }
            }
        }

        if (this.n == null || this.n.p) {
            this.z.c("mouse");

            while (Mouse.next()) {
                int var1 = Mouse.getEventButton();
                bbv.a(var1 - 100, Mouse.getEventButtonState());
                if (Mouse.getEventButtonState()) {
                    bbv.a(var1 - 100);
                }

                long var13 = K() - this.y;
                if (var13 <= 200L) {
                    int var4 = Mouse.getEventDWheel();
                    if (var4 != 0) {
                        this.h.bm.d(var4);
                        if (this.u.aA) {
                            if (var4 > 0) {
                                var4 = 1;
                            }

                            if (var4 < 0) {
                                var4 = -1;
                            }

                            this.u.aD += var4 * 0.25F;
                        }
                    }

                    if (this.n == null) {
                        if (!this.x && Mouse.getEventButtonState()) {
                            this.l();
                        }
                    } else if (this.n != null) {
                        this.n.d();
                    }
                }
            }

            if (this.U > 0) {
                this.U--;
            }

            this.z.c("keyboard");

            while (Keyboard.next()) {
                bbv.a(Keyboard.getEventKey(), Keyboard.getEventKeyState());
                if (Keyboard.getEventKeyState()) {
                    bbv.a(Keyboard.getEventKey());
                }

                if (this.am > 0L) {
                    if (K() - this.am >= 6000L) {
                        throw new q(new b("Manually triggered debug crash", new Throwable()));
                    }

                    if (!Keyboard.isKeyDown(46) || !Keyboard.isKeyDown(61)) {
                        this.am = -1L;
                    }
                } else if (Keyboard.isKeyDown(46) && Keyboard.isKeyDown(61)) {
                    this.am = K();
                }

                this.aa();
                if (Keyboard.getEventKeyState()) {
                    if (Keyboard.getEventKey() == 62 && this.p != null) {
                        this.p.b();
                    }

                    if (this.n != null) {
                        this.n.l();
                    } else {
                        if (Keyboard.getEventKey() == 1) {
                            this.n();
                        }

                        if (Keyboard.getEventKey() == 32 && Keyboard.isKeyDown(61) && this.r != null) {
                            this.r.b().a();
                        }

                        if (Keyboard.getEventKey() == 31 && Keyboard.isKeyDown(61)) {
                            this.c();
                        }

                        if (Keyboard.getEventKey() == 20 && Keyboard.isKeyDown(61)) {
                            this.c();
                        }

                        if (Keyboard.getEventKey() == 33 && Keyboard.isKeyDown(61)) {
                            boolean var8 = Keyboard.isKeyDown(42) | Keyboard.isKeyDown(54);
                            this.u.a(bcu.f, var8 ? -1 : 1);
                        }

                        if (Keyboard.getEventKey() == 30 && Keyboard.isKeyDown(61)) {
                            this.g.a();
                        }

                        if (Keyboard.getEventKey() == 35 && Keyboard.isKeyDown(61)) {
                            this.u.w = !this.u.w;
                            this.u.b();
                        }

                        if (Keyboard.getEventKey() == 48 && Keyboard.isKeyDown(61)) {
                            bte.p = !bte.p;
                        }

                        if (Keyboard.getEventKey() == 25 && Keyboard.isKeyDown(61)) {
                            this.u.x = !this.u.x;
                            this.u.b();
                        }

                        if (Keyboard.getEventKey() == 59) {
                            this.u.av = !this.u.av;
                        }

                        if (Keyboard.getEventKey() == 61) {
                            this.u.ax = !this.u.ax;
                            this.u.ay = bfc.n();
                        }

                        if (this.u.ak.f()) {
                            this.u.aw++;
                            if (this.u.aw > 2) {
                                this.u.aw = 0;
                            }
                        }

                        if (this.u.al.f()) {
                            this.u.aB = !this.u.aB;
                        }
                    }

                    if (this.u.ax && this.u.ay) {
                        if (Keyboard.getEventKey() == 11) {
                            this.b(0);
                        }

                        for (int var9 = 0; var9 < 9; var9++) {
                            if (Keyboard.getEventKey() == 2 + var9) {
                                this.b(var9 + 1);
                            }
                        }
                    }
                }
            }

            for (int var10 = 0; var10 < 9; var10++) {
                if (this.u.ar[var10].f()) {
                    this.h.bm.c = var10;
                }
            }

            boolean var11 = this.u.m != zk.c;

            while (this.u.aa.f()) {
                if (this.c.j()) {
                    this.h.p();
                } else {
                    this.v().a(new jf(jg.c));
                    this.a(new bhf(this.h));
                }
            }

            while (this.u.ac.f()) {
                this.h.a(bfc.m());
            }

            while (this.u.ag.f() && var11) {
                this.a(new bea());
            }

            if (this.n == null && this.u.ai.f() && var11) {
                this.a(new bea("/"));
            }

            if (this.h.bz()) {
                if (!this.u.ab.d()) {
                    this.c.c(this.h);
                }

                while (this.u.ad.f()) {
                }

                while (this.u.ab.f()) {
                }

                while (this.u.ae.f()) {
                }
            } else {
                while (this.u.ad.f()) {
                    this.ak();
                }

                while (this.u.ab.f()) {
                    this.al();
                }

                while (this.u.ae.f()) {
                    this.an();
                }
            }

            if (this.u.ab.d() && this.ad == 0 && !this.h.bz()) {
                this.al();
            }

            this.a(this.n == null && this.u.ad.d() && this.x);
        }

        if (this.f != null) {
            if (this.h != null) {
                this.ah++;
                if (this.ah == 30) {
                    this.ah = 0;
                    this.f.h(this.h);
                }
            }

            this.z.c("gameRenderer");
            if (!this.T) {
                this.p.d();
            }

            this.z.c("levelRenderer");
            if (!this.T) {
                this.g.e();
            }

            this.z.c("level");
            if (!this.T) {
                if (this.f.ac() > 0) {
                    this.f.c(this.f.ac() - 1);
                }

                this.f.i();
            }
        }

        if (!this.T) {
            this.ax.a();
            this.aw.a();
        }

        if (this.f != null) {
            if (!this.T) {
                this.f.a(this.f.aa() != qs.a, true);

                try {
                    this.f.c();
                } catch (Throwable var7) {
                    b var14 = b.a(var7, "Exception in world tick");
                    if (this.f == null) {
                        j var16 = var14.a("Affected level");
                        var16.a("Problem", "Level is null!");
                    } else {
                        this.f.a(var14);
                    }

                    throw new q(var14);
                }
            }

            this.z.c("animateTick");
            if (!this.T && this.f != null) {
                this.f.b(py.c(this.h.s), py.c(this.h.t), py.c(this.h.u));
            }

            this.z.c("particles");
            if (!this.T) {
                this.k.a();
            }
        } else if (this.ak != null) {
            this.z.c("pendingConnection");
            this.ak.a();
        }

        this.z.b();
        this.y = K();
    }

    public void a(String var1, String var2, ahu var3) {
        this.a((bmw)null);
        System.gc();
        bal var4 = this.ab.a(var1, false);
        bab var5 = var4.d();
        if (var5 == null && var3 != null) {
            var5 = new bab(var3, var1);
            var4.a(var5);
        }

        if (var3 == null) {
            var3 = new ahu(var5);
        }

        try {
            this.X = new byn(this, var1, var2, var3);
            this.X.x();
            this.al = true;
        } catch (Throwable var10) {
            b var7 = b.a(var10, "Starting integrated server");
            j var8 = var7.a("Starting integrated server");
            var8.a("Level ID", var1);
            var8.a("Level Name", var2);
            throw new q(var7);
        }

        this.o.a(bxe.a("menu.loadingLevel"));

        while (!this.X.ai()) {
            String var6 = this.X.g();
            if (var6 != null) {
                this.o.c(bxe.a(var6));
            } else {
                this.o.c("");
            }

            try {
                Thread.sleep(200L);
            } catch (InterruptedException var9) {
            }
        }

        this.a((bfc)null);
        SocketAddress var11 = this.X.ah().a();
        fa var12 = fa.a(var11);
        var12.a(new bmq(var12, this, null));
        var12.a(new kf(7, var11.toString(), 0, ff.d));
        var12.a(new km(this.M().e()));
        this.ak = var12;
    }

    public void a(bmw var1) {
        this.a(var1, "");
    }

    public void a(bmw var1, String var2) {
        if (var1 == null) {
            bms var3 = this.v();
            if (var3 != null) {
                var3.c();
            }

            if (this.X != null) {
                this.X.r();
            }

            this.X = null;
            this.q.b();
            this.p.i().a();
        }

        this.i = null;
        this.ak = null;
        if (this.o != null) {
            this.o.b(var2);
            this.o.c("");
        }

        if (var1 == null && this.f != null) {
            if (this.ar.e() != null) {
                this.C();
            }

            this.ar.f();
            this.a((bnd)null);
            this.al = false;
        }

        this.aw.c();
        this.f = var1;
        if (var1 != null) {
            if (this.g != null) {
                this.g.a(var1);
            }

            if (this.k != null) {
                this.k.a(var1);
            }

            if (this.h == null) {
                this.h = this.c.a(var1, new ph());
                this.c.b(this.h);
            }

            this.h.D();
            var1.d(this.h);
            this.h.c = new box(this.u);
            this.c.a(this.h);
            this.i = this.h;
        } else {
            this.ab.d();
            this.h = null;
        }

        System.gc();
        this.y = 0L;
    }

    public String q() {
        return this.g.c();
    }

    public String r() {
        return this.g.d();
    }

    public String s() {
        return this.f.A();
    }

    public String t() {
        return "P: " + this.k.b() + ". T: " + this.f.z();
    }

    public void a(int var1) {
        this.f.g();
        this.f.a();
        int var2 = 0;
        String var3 = null;
        if (this.h != null) {
            var2 = this.h.A();
            this.f.e(this.h);
            var3 = this.h.q();
        }

        this.i = null;
        this.h = this.c.a(this.f, this.h == null ? new ph() : this.h.r());
        this.h.ap = var1;
        this.i = this.h;
        this.h.D();
        this.h.f(var3);
        this.f.d(this.h);
        this.c.b(this.h);
        this.h.c = new box(this.u);
        this.h.d(var2);
        this.c.a(this.h);
        if (this.n instanceof bei) {
            this.a((bfc)null);
        }
    }

    public final boolean u() {
        return this.aj;
    }

    public bms v() {
        return this.h != null ? this.h.b : null;
    }

    public static boolean w() {
        return M == null || !M.u.av;
    }

    public static boolean x() {
        return M != null && M.u.i;
    }

    public static boolean y() {
        return M != null && M.u.j != 0;
    }

    private void an() {
        if (this.t != null) {
            boolean var1 = this.h.bE.d;
            int var3 = 0;
            boolean var4 = false;
            adm var2;
            if (this.t.a == bbf.b) {
                cw var5 = this.t.a();
                aju var6 = this.f.c(var5);
                if (var6.o() == ayc.a) {
                    return;
                }

                var2 = var6.c(this.f, var5);
                if (var2 == null) {
                    return;
                }

                var4 = var2.n();
                aju var7 = var2 instanceof abs && !var6.K() ? aju.a(var2) : var6;
                var3 = var7.j(this.f, var5);
            } else {
                if (this.t.a != bbf.c || this.t.d == null || !var1) {
                    return;
                }

                if (this.t.d instanceof sx) {
                    var2 = adp.an;
                } else if (this.t.d instanceof sq) {
                    var2 = adp.ca;
                } else if (this.t.d instanceof sp) {
                    sp var8 = (sp)this.t.d;
                    ado var11 = var8.i();
                    if (var11 == null) {
                        var2 = adp.bD;
                    } else {
                        var2 = var11.b();
                        var3 = var11.k();
                        var4 = true;
                    }
                } else if (this.t.d instanceof xk) {
                    xk var9 = (xk)this.t.d;
                    switch (var9.r()) {
                        case c:
                            var2 = adp.aJ;
                            break;
                        case b:
                            var2 = adp.aI;
                            break;
                        case d:
                            var2 = adp.bV;
                            break;
                        case f:
                            var2 = adp.bW;
                            break;
                        case g:
                            var2 = adp.cc;
                            break;
                        default:
                            var2 = adp.au;
                    }
                } else if (this.t.d instanceof xh) {
                    var2 = adp.az;
                } else {
                    var2 = adp.bx;
                    var3 = sc.a(this.t.d);
                    var4 = true;
                    if (var3 <= 0 || !sc.a.containsKey(var3)) {
                        return;
                    }
                }
            }

            this.h.bm.a(var2, var3, var4, var1);
            if (var1) {
                int var10 = this.h.bn.c.size() - 9 + this.h.bm.c;
                this.c.a(this.h.bm.a(this.h.bm.c), var10);
            }
        }
    }

    public b b(b var1) {
        var1.g().a("Launched Version", new bcj(this));
        var1.g().a("LWJGL", new bck(this));
        var1.g().a("OpenGL", new bcl(this));
        var1.g().a("GL Caps", new bcm(this));
        var1.g().a("Is Modded", new bcn(this));
        var1.g().a("Type", new bca(this));
        var1.g().a("Resource Packs", new bcb(this));
        var1.g().a("Current Language", new bcc(this));
        var1.g().a("Profiler Position", new bcd(this));
        var1.g().a("Anisotropic Filtering", new bce(this));
        if (this.f != null) {
            this.f.a(var1);
        }

        return var1;
    }

    public static bby B() {
        return M;
    }

    public void C() {
        this.ae = true;
    }

    @Override
    public void a(rc var1) {
        var1.a("fps", ac);
        var1.a("vsync_enabled", this.u.u);
        var1.a("display_frequency", Display.getDisplayMode().getFrequency());
        var1.a("display_type", this.N ? "fullscreen" : "windowed");
        var1.a("run_time", (MinecraftServer.aq() - var1.g()) / 60L * 1000L);
        var1.a("resource_packs", this.ar.c().size());
        int var2 = 0;

        for (bwx var4 : this.ar.c()) {
            var1.a("resource_pack[" + var2++ + "]", var4.d());
        }

        if (this.X != null && this.X.am() != null) {
            var1.a("snooper_partner", this.X.am().f());
        }
    }

    @Override
    public void b(rc var1) {
        var1.b("opengl_version", GL11.glGetString(7938));
        var1.b("opengl_vendor", GL11.glGetString(7936));
        var1.b("client_brand", ClientBrandRetriever.getClientModName());
        var1.b("launched_version", this.Z);
        ContextCapabilities var2 = GLContext.getCapabilities();
        var1.b("gl_caps[ARB_arrays_of_arrays]", var2.GL_ARB_arrays_of_arrays);
        var1.b("gl_caps[ARB_base_instance]", var2.GL_ARB_base_instance);
        var1.b("gl_caps[ARB_blend_func_extended]", var2.GL_ARB_blend_func_extended);
        var1.b("gl_caps[ARB_clear_buffer_object]", var2.GL_ARB_clear_buffer_object);
        var1.b("gl_caps[ARB_color_buffer_float]", var2.GL_ARB_color_buffer_float);
        var1.b("gl_caps[ARB_compatibility]", var2.GL_ARB_compatibility);
        var1.b("gl_caps[ARB_compressed_texture_pixel_storage]", var2.GL_ARB_compressed_texture_pixel_storage);
        var1.b("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
        var1.b("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
        var1.b("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
        var1.b("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
        var1.b("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
        var1.b("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
        var1.b("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
        var1.b("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
        var1.b("gl_caps[ARB_depth_clamp]", var2.GL_ARB_depth_clamp);
        var1.b("gl_caps[ARB_depth_texture]", var2.GL_ARB_depth_texture);
        var1.b("gl_caps[ARB_draw_buffers]", var2.GL_ARB_draw_buffers);
        var1.b("gl_caps[ARB_draw_buffers_blend]", var2.GL_ARB_draw_buffers_blend);
        var1.b("gl_caps[ARB_draw_elements_base_vertex]", var2.GL_ARB_draw_elements_base_vertex);
        var1.b("gl_caps[ARB_draw_indirect]", var2.GL_ARB_draw_indirect);
        var1.b("gl_caps[ARB_draw_instanced]", var2.GL_ARB_draw_instanced);
        var1.b("gl_caps[ARB_explicit_attrib_location]", var2.GL_ARB_explicit_attrib_location);
        var1.b("gl_caps[ARB_explicit_uniform_location]", var2.GL_ARB_explicit_uniform_location);
        var1.b("gl_caps[ARB_fragment_layer_viewport]", var2.GL_ARB_fragment_layer_viewport);
        var1.b("gl_caps[ARB_fragment_program]", var2.GL_ARB_fragment_program);
        var1.b("gl_caps[ARB_fragment_shader]", var2.GL_ARB_fragment_shader);
        var1.b("gl_caps[ARB_fragment_program_shadow]", var2.GL_ARB_fragment_program_shadow);
        var1.b("gl_caps[ARB_framebuffer_object]", var2.GL_ARB_framebuffer_object);
        var1.b("gl_caps[ARB_framebuffer_sRGB]", var2.GL_ARB_framebuffer_sRGB);
        var1.b("gl_caps[ARB_geometry_shader4]", var2.GL_ARB_geometry_shader4);
        var1.b("gl_caps[ARB_gpu_shader5]", var2.GL_ARB_gpu_shader5);
        var1.b("gl_caps[ARB_half_float_pixel]", var2.GL_ARB_half_float_pixel);
        var1.b("gl_caps[ARB_half_float_vertex]", var2.GL_ARB_half_float_vertex);
        var1.b("gl_caps[ARB_instanced_arrays]", var2.GL_ARB_instanced_arrays);
        var1.b("gl_caps[ARB_map_buffer_alignment]", var2.GL_ARB_map_buffer_alignment);
        var1.b("gl_caps[ARB_map_buffer_range]", var2.GL_ARB_map_buffer_range);
        var1.b("gl_caps[ARB_multisample]", var2.GL_ARB_multisample);
        var1.b("gl_caps[ARB_multitexture]", var2.GL_ARB_multitexture);
        var1.b("gl_caps[ARB_occlusion_query2]", var2.GL_ARB_occlusion_query2);
        var1.b("gl_caps[ARB_pixel_buffer_object]", var2.GL_ARB_pixel_buffer_object);
        var1.b("gl_caps[ARB_seamless_cube_map]", var2.GL_ARB_seamless_cube_map);
        var1.b("gl_caps[ARB_shader_objects]", var2.GL_ARB_shader_objects);
        var1.b("gl_caps[ARB_shader_stencil_export]", var2.GL_ARB_shader_stencil_export);
        var1.b("gl_caps[ARB_shader_texture_lod]", var2.GL_ARB_shader_texture_lod);
        var1.b("gl_caps[ARB_shadow]", var2.GL_ARB_shadow);
        var1.b("gl_caps[ARB_shadow_ambient]", var2.GL_ARB_shadow_ambient);
        var1.b("gl_caps[ARB_stencil_texturing]", var2.GL_ARB_stencil_texturing);
        var1.b("gl_caps[ARB_sync]", var2.GL_ARB_sync);
        var1.b("gl_caps[ARB_tessellation_shader]", var2.GL_ARB_tessellation_shader);
        var1.b("gl_caps[ARB_texture_border_clamp]", var2.GL_ARB_texture_border_clamp);
        var1.b("gl_caps[ARB_texture_buffer_object]", var2.GL_ARB_texture_buffer_object);
        var1.b("gl_caps[ARB_texture_cube_map]", var2.GL_ARB_texture_cube_map);
        var1.b("gl_caps[ARB_texture_cube_map_array]", var2.GL_ARB_texture_cube_map_array);
        var1.b("gl_caps[ARB_texture_non_power_of_two]", var2.GL_ARB_texture_non_power_of_two);
        var1.b("gl_caps[ARB_uniform_buffer_object]", var2.GL_ARB_uniform_buffer_object);
        var1.b("gl_caps[ARB_vertex_blend]", var2.GL_ARB_vertex_blend);
        var1.b("gl_caps[ARB_vertex_buffer_object]", var2.GL_ARB_vertex_buffer_object);
        var1.b("gl_caps[ARB_vertex_program]", var2.GL_ARB_vertex_program);
        var1.b("gl_caps[ARB_vertex_shader]", var2.GL_ARB_vertex_shader);
        var1.b("gl_caps[EXT_bindable_uniform]", var2.GL_EXT_bindable_uniform);
        var1.b("gl_caps[EXT_blend_equation_separate]", var2.GL_EXT_blend_equation_separate);
        var1.b("gl_caps[EXT_blend_func_separate]", var2.GL_EXT_blend_func_separate);
        var1.b("gl_caps[EXT_blend_minmax]", var2.GL_EXT_blend_minmax);
        var1.b("gl_caps[EXT_blend_subtract]", var2.GL_EXT_blend_subtract);
        var1.b("gl_caps[EXT_draw_instanced]", var2.GL_EXT_draw_instanced);
        var1.b("gl_caps[EXT_framebuffer_multisample]", var2.GL_EXT_framebuffer_multisample);
        var1.b("gl_caps[EXT_framebuffer_object]", var2.GL_EXT_framebuffer_object);
        var1.b("gl_caps[EXT_framebuffer_sRGB]", var2.GL_EXT_framebuffer_sRGB);
        var1.b("gl_caps[EXT_geometry_shader4]", var2.GL_EXT_geometry_shader4);
        var1.b("gl_caps[EXT_gpu_program_parameters]", var2.GL_EXT_gpu_program_parameters);
        var1.b("gl_caps[EXT_gpu_shader4]", var2.GL_EXT_gpu_shader4);
        var1.b("gl_caps[EXT_multi_draw_arrays]", var2.GL_EXT_multi_draw_arrays);
        var1.b("gl_caps[EXT_packed_depth_stencil]", var2.GL_EXT_packed_depth_stencil);
        var1.b("gl_caps[EXT_paletted_texture]", var2.GL_EXT_paletted_texture);
        var1.b("gl_caps[EXT_rescale_normal]", var2.GL_EXT_rescale_normal);
        var1.b("gl_caps[EXT_separate_shader_objects]", var2.GL_EXT_separate_shader_objects);
        var1.b("gl_caps[EXT_shader_image_load_store]", var2.GL_EXT_shader_image_load_store);
        var1.b("gl_caps[EXT_shadow_funcs]", var2.GL_EXT_shadow_funcs);
        var1.b("gl_caps[EXT_shared_texture_palette]", var2.GL_EXT_shared_texture_palette);
        var1.b("gl_caps[EXT_stencil_clear_tag]", var2.GL_EXT_stencil_clear_tag);
        var1.b("gl_caps[EXT_stencil_two_side]", var2.GL_EXT_stencil_two_side);
        var1.b("gl_caps[EXT_stencil_wrap]", var2.GL_EXT_stencil_wrap);
        var1.b("gl_caps[EXT_texture_3d]", var2.GL_EXT_texture_3d);
        var1.b("gl_caps[EXT_texture_array]", var2.GL_EXT_texture_array);
        var1.b("gl_caps[EXT_texture_buffer_object]", var2.GL_EXT_texture_buffer_object);
        var1.b("gl_caps[EXT_texture_filter_anisotropic]", var2.GL_EXT_texture_filter_anisotropic);
        var1.b("gl_caps[EXT_texture_integer]", var2.GL_EXT_texture_integer);
        var1.b("gl_caps[EXT_texture_lod_bias]", var2.GL_EXT_texture_lod_bias);
        var1.b("gl_caps[EXT_texture_sRGB]", var2.GL_EXT_texture_sRGB);
        var1.b("gl_caps[EXT_vertex_shader]", var2.GL_EXT_vertex_shader);
        var1.b("gl_caps[EXT_vertex_weighting]", var2.GL_EXT_vertex_weighting);
        var1.b("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
        GL11.glGetError();
        var1.b("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
        GL11.glGetError();
        var1.b("gl_caps[gl_max_vertex_attribs]", GL11.glGetInteger(34921));
        GL11.glGetError();
        var1.b("gl_caps[gl_max_vertex_texture_image_units]", GL11.glGetInteger(35660));
        GL11.glGetError();
        var1.b("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(34930));
        GL11.glGetError();
        var1.b("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(35071));
        GL11.glGetError();
        var1.b("gl_max_texture_size", D());
    }

    public static int D() {
        for (short var0 = 16384; var0 > 0; var0 >>= 1) {
            GL11.glTexImage2D(32868, 0, 6408, var0, var0, 0, 6408, 5121, (ByteBuffer)null);
            int var1 = GL11.glGetTexLevelParameteri(32868, 0, 4096);
            if (var1 != 0) {
                return var0;
            }
        }

        return -1;
    }

    @Override
    public boolean V() {
        return this.u.s;
    }

    public void a(bnd var1) {
        this.K = var1;
    }

    public bnd E() {
        return this.K;
    }

    public boolean F() {
        return this.al;
    }

    public boolean G() {
        return this.al && this.X != null;
    }

    public byn H() {
        return this.X;
    }

    public static void I() {
        if (M != null) {
            byn var0 = M.H();
            if (var0 != null) {
                var0.o();
            }
        }
    }

    public rc J() {
        return this.R;
    }

    public static long K() {
        return Sys.getTime() * 1000L / Sys.getTimerResolution();
    }

    public boolean L() {
        return this.N;
    }

    public bda M() {
        return this.S;
    }

    public Multimap N() {
        return this.J;
    }

    public Proxy O() {
        return this.aa;
    }

    public bvx P() {
        return this.L;
    }

    public bwq Q() {
        return this.an;
    }

    public bwu R() {
        return this.ar;
    }

    public bxg S() {
        return this.as;
    }

    public bvr T() {
        return this.av;
    }

    public boolean U() {
        return this.ai;
    }

    public boolean W() {
        return this.T;
    }

    public bzf X() {
        return this.aw;
    }

    public byx Y() {
        if (this.n instanceof bfq) {
            return byx.d;
        }

        if (this.h != null) {
            if (this.h.o.s instanceof ars) {
                return byx.e;
            } else if (this.h.o.s instanceof aru) {
                return bpc.c != null && bpc.b > 0 ? byx.f : byx.g;
            } else {
                return this.h.bE.d && this.h.bE.c ? byx.c : byx.b;
            }
        } else {
            return byx.a;
        }
    }

    public cac Z() {
        return this.at;
    }

    public void aa() {
        int var1 = Keyboard.getEventKey();
        if (var1 != 0 && !Keyboard.isRepeatEvent()) {
            if (!(this.n instanceof bgg) || ((bgg)this.n).g <= K() - 20L) {
                if (Keyboard.getEventKeyState()) {
                    if (var1 == this.u.an.i()) {
                        if (this.Z().n()) {
                            this.Z().u();
                        } else if (this.Z().m()) {
                            this.Z().t();
                        } else if (!this.Z().D() || !this.Z().l()) {
                            bkd.a(this.n);
                        } else if (this.f != null) {
                            this.r.b().a(new gc("Not ready to start streaming yet!"));
                        }
                    } else if (var1 == this.u.ao.i()) {
                        if (this.Z().n()) {
                            if (this.Z().o()) {
                                this.Z().r();
                            } else {
                                this.Z().q();
                            }
                        }
                    } else if (var1 == this.u.ap.i()) {
                        if (this.Z().n()) {
                            this.Z().p();
                        }
                    } else if (var1 == this.u.aq.i()) {
                        this.at.a(true);
                    } else if (var1 == this.u.am.i()) {
                        this.o();
                    } else if (var1 == this.u.aj.i()) {
                        this.r.b().a(bcx.a(this.w, this.d, this.e, this.au));
                    }
                } else if (var1 == this.u.aq.i()) {
                    this.at.a(false);
                }
            }
        }
    }

    public MinecraftSessionService ab() {
        return this.az;
    }

    public bxb ac() {
        return this.aA;
    }
}

