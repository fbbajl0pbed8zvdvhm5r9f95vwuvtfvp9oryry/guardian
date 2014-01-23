package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.Proxy;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MinecraftServer implements aa, Runnable, re {
    private static final Logger h = LogManager.getLogger();
    private static MinecraftServer i;
    private final ban j;
    private final rc k = new rc("server", this, aq());
    private final File l;
    private final List m = Lists.newArrayList();
    private final z n;
    public final pz a = new pz();
    private final nv o;
    private final kr p = new kr();
    private final Random q = new Random();
    @Environment(EnvType.SERVER)
    private String r;
    public nm[] b;
    private int s = -1;
    private boolean u = true;
    private mg t;
    private int w;
    private boolean v;
    public String d;
    protected final Proxy c;
    private boolean x;
    public int e;
    private boolean z;
    private boolean y;
    private boolean B;
    private boolean A;
    private int D;
    private String C;
    public final long[] f;
    private int E = 0;
    private KeyPair F;
    public long[][] g;
    private String H;
    private String G;
    @Environment(EnvType.CLIENT)
    private String I;
    private boolean J;
    private boolean K;
    private boolean L;
    private String M;
    private boolean N;
    private long O;
    private String P;
    private boolean Q;
    private boolean R;
    private final MinecraftSessionService S;
    private long T;

    public MinecraftServer(File var1, Proxy var2) {
        this.f = new long[100];
        this.M = "";
        this.T = 0L;
        i = this;
        this.c = var2;
        this.l = var1;
        this.o = new nv(this);
        this.n = new bw();
        this.j = new azw(var1);
        this.S = new YggdrasilAuthenticationService(var2, UUID.randomUUID().toString()).createMinecraftSessionService();
    }

    protected abstract boolean f();

    protected void a(String var1) {
        if (this.R().b(var1)) {
            h.info("Converting map!");
            this.b("menu.convertingLevel");
            this.R().a(var1, new ma(this));
        }
    }

    protected synchronized void b(String var1) {
        this.P = var1;
    }

    @Environment(EnvType.CLIENT)
    public synchronized String g() {
        return this.P;
    }

    protected void a(String var1, String var2, long var3, ahx var5, String var6) {
        this.a(var1);
        this.b("menu.loadingLevel");
        this.b = new nm[3];
        this.g = new long[this.b.length][100];
        bal var7 = this.j.a(var1, true);
        bab var9 = var7.d();
        ahu var8;
        if (var9 == null) {
            if (this.Q()) {
                var8 = nd.a;
            } else {
                var8 = new ahu(var3, this.j(), this.i(), this.l(), var5);
                var8.a(var6);
                if (this.K) {
                    var8.a();
                }
            }

            var9 = new bab(var8, var2);
        } else {
            var9.a(var2);
            var8 = new ahu(var9);
        }

        for (int var10 = 0; var10 < this.b.length; var10++) {
            byte var11 = 0;
            if (var10 == 1) {
                var11 = -1;
            }

            if (var10 == 2) {
                var11 = 1;
            }

            if (var10 == 0) {
                if (this.Q()) {
                    this.b[var10] = (nm)new nd(this, var7, var9, var11, this.a).b();
                } else {
                    this.b[var10] = (nm)new nm(this, var7, var9, var11, this.a).b();
                }

                this.b[var10].a(var8);
            } else {
                this.b[var10] = (nm)new nf(this, var7, var11, this.b[0], this.a).b();
            }

            this.b[var10].a(new ni(this, this.b[var10]));
            if (!this.M()) {
                this.b[var10].O().a(this.j());
            }

            this.t.a(this.b);
        }

        this.a(this.k());
        this.h();
    }

    protected void h() {
        byte var1 = 16;
        byte var2 = 4;
        short var3 = 192;
        short var4 = 625;
        int var5 = 0;
        this.b("menu.generatingTerrain");
        byte var6 = 0;
        h.info("Preparing start region for level " + var6);
        nm var7 = this.b[var6];
        cw var8 = var7.L();
        long var9 = aq();

        for (short var11 = -192; var11 <= 192 && this.q(); var11 += 16) {
            for (short var12 = -192; var12 <= 192 && this.q(); var12 += 16) {
                long var13 = aq();
                if (var13 - var9 > 1000L) {
                    this.a_("Preparing spawn area", var5 * 100 / 625);
                    var9 = var13;
                }

                var5++;
                var7.b.c(var8.n() + var11 >> 4, var8.p() + var12 >> 4);
            }
        }

        this.n();
    }

    public abstract boolean i();

    public abstract ahv j();

    public abstract qs k();

    public abstract boolean l();

    public abstract int m();

    protected void a_(String var1, int var2) {
        this.d = var1;
        this.e = var2;
        h.info(var1 + ": " + var2 + "%");
    }

    protected void n() {
        this.d = null;
        this.e = 0;
    }

    protected void a(boolean var1) {
        if (!this.L) {
            for (nm var5 : this.b) {
                if (var5 != null) {
                    if (!var1) {
                        h.info("Saving chunks for level '" + var5.O().k() + "'/" + var5.s.l());
                    }

                    try {
                        var5.a(true, null);
                    } catch (ahs var7) {
                        h.warn(var7.getMessage());
                    }
                }
            }
        }
    }

    public void o() {
        if (!this.L) {
            h.info("Stopping server");
            if (this.ah() != null) {
                this.ah().b();
            }

            if (this.t != null) {
                h.info("Saving players");
                this.t.g();
                this.t.r();
            }

            h.info("Saving worlds");
            this.a(false);

            for (int var1 = 0; var1 < this.b.length; var1++) {
                nm var2 = this.b[var1];
                var2.o();
            }

            if (this.k.d()) {
                this.k.e();
            }
        }
    }

    @Environment(EnvType.SERVER)
    public String p() {
        return this.r;
    }

    @Environment(EnvType.SERVER)
    public void c(String var1) {
        this.r = var1;
    }

    public boolean q() {
        return this.u;
    }

    public void r() {
        this.u = false;
    }

    @Override
    public void run() {
        try {
            if (this.f()) {
                long var1 = aq();
                long var51 = 0L;
                this.p.a(new gc(this.C));
                this.p.a(new kv("14w04a", 7));
                this.a(this.p);

                while (this.u) {
                    long var5 = aq();
                    long var7 = var5 - var1;
                    if (var7 > 2000L && var1 - this.O >= 15000L) {
                        h.warn(
                            "Can't keep up! Did the system time change, or is the server overloaded? Running {}ms behind, skipping {} tick(s)",
                            var7,
                            var7 / 50L
                        );
                        var7 = 2000L;
                        this.O = var1;
                    }

                    if (var7 < 0L) {
                        h.warn("Time ran backwards! Did the system time change?");
                        var7 = 0L;
                    }

                    var51 += var7;
                    var1 = var5;
                    if (this.b[0].f()) {
                        this.u();
                        var51 = 0L;
                    } else {
                        while (var51 > 50L) {
                            var51 -= 50L;
                            this.u();
                        }
                    }

                    Thread.sleep(Math.max(1L, 50L - var51));
                    this.N = true;
                }
            } else {
                this.a((b)null);
            }
        } catch (Throwable var48) {
            h.error("Encountered an unexpected exception", var48);
            b var2 = null;
            if (var48 instanceof q) {
                var2 = this.b(((q)var48).a());
            } else {
                var2 = this.b(new b("Exception in server tick loop", var48));
            }

            File var3 = new File(new File(this.s(), "crash-reports"), "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt");
            if (var2.a(var3)) {
                h.error("This crash report has been saved to: " + var3.getAbsolutePath());
            } else {
                h.error("We were unable to save this crash report to disk.");
            }

            this.a(var2);
        } finally {
            try {
                this.o();
                this.v = true;
            } catch (Throwable var46) {
                h.error("Exception stopping the server", var46);
            } finally {
                this.t();
            }
        }
    }

    private void a(kr var1) {
        File var2 = this.d("server-icon.png");
        if (var2.isFile()) {
            ByteBuf var3 = Unpooled.buffer();

            try {
                BufferedImage var4 = ImageIO.read(var2);
                Validate.validState(var4.getWidth() == 64, "Must be 64 pixels wide");
                Validate.validState(var4.getHeight() == 64, "Must be 64 pixels high");
                ImageIO.write(var4, "PNG", new ByteBufOutputStream(var3));
                ByteBuf var5 = Base64.encode(var3);
                var1.a("data:image/png;base64," + var5.toString(Charsets.UTF_8));
            } catch (Exception var9) {
                h.error("Couldn't load server icon", var9);
            } finally {
                var3.release();
            }
        }
    }

    protected File s() {
        return new File(".");
    }

    protected void a(b var1) {
    }

    protected void t() {
    }

    public void u() {
        long var1 = System.nanoTime();
        this.w++;
        if (this.Q) {
            this.Q = false;
            this.a.a = true;
            this.a.a();
        }

        this.a.a("root");
        this.v();
        if (var1 - this.T >= 5000000000L) {
            this.T = var1;
            this.p.a(new ks(this.D(), this.C()));
            GameProfile[] var3 = new GameProfile[Math.min(this.C(), 12)];
            int var4 = py.a(this.q, 0, this.C() - var3.length);

            for (int var5 = 0; var5 < var3.length; var5++) {
                var3[var5] = ((np)this.t.a.get(var4 + var5)).bK();
            }

            Collections.shuffle(Arrays.asList(var3));
            this.p.b().a(var3);
        }

        if (this.w % 900 == 0) {
            this.a.a("save");
            this.t.g();
            this.a(true);
            this.a.b();
        }

        this.a.a("tallying");
        this.f[this.w % 100] = System.nanoTime() - var1;
        this.a.b();
        this.a.a("snooper");
        if (!this.k.d() && this.w > 100) {
            this.k.a();
        }

        if (this.w % 6000 == 0) {
            this.k.b();
        }

        this.a.b();
        this.a.b();
    }

    public void v() {
        this.a.a("levels");

        for (int var1 = 0; var1 < this.b.length; var1++) {
            long var2 = System.nanoTime();
            if (var1 == 0 || this.w()) {
                nm var4 = this.b[var1];
                this.a.a(var4.O().k());
                if (this.w % 20 == 0) {
                    this.a.a("timeSync");
                    this.t.a(new iv(var4.J(), var4.K(), var4.P().b("doDaylightCycle")), var4.s.r());
                    this.a.b();
                }

                this.a.a("tick");

                try {
                    var4.c();
                } catch (Throwable var8) {
                    b var6 = b.a(var8, "Exception ticking world");
                    var4.a(var6);
                    throw new q(var6);
                }

                try {
                    var4.i();
                } catch (Throwable var7) {
                    b var10 = b.a(var7, "Exception ticking world entities");
                    var4.a(var10);
                    throw new q(var10);
                }

                this.a.b();
                this.a.a("tracker");
                var4.s().a();
                this.a.b();
                this.a.b();
            }

            this.g[var1][this.w % 100] = System.nanoTime() - var2;
        }

        this.a.c("connection");
        this.ah().c();
        this.a.c("players");
        this.t.b();
        this.a.c("tickables");

        for (int var9 = 0; var9 < this.m.size(); var9++) {
            ((mk)this.m.get(var9)).a();
        }

        this.a.b();
    }

    public boolean w() {
        return true;
    }

    @Environment(EnvType.SERVER)
    public void a(mk var1) {
        this.m.add(var1);
    }

    @Environment(EnvType.SERVER)
    public static void main(String[] var0) {
        ld.c();

        try {
            boolean var1 = !GraphicsEnvironment.isHeadless();
            String var2 = null;
            String var3 = ".";
            String var4 = null;
            boolean var5 = false;
            boolean var6 = false;
            int var7 = -1;

            for (int var8 = 0; var8 < var0.length; var8++) {
                String var9 = var0[var8];
                String var10 = var8 == var0.length - 1 ? null : var0[var8 + 1];
                boolean var11 = false;
                if (var9.equals("nogui") || var9.equals("--nogui")) {
                    var1 = false;
                } else if (var9.equals("--port") && var10 != null) {
                    var11 = true;

                    try {
                        var7 = Integer.parseInt(var10);
                    } catch (NumberFormatException var13) {
                    }
                } else if (var9.equals("--singleplayer") && var10 != null) {
                    var11 = true;
                    var2 = var10;
                } else if (var9.equals("--universe") && var10 != null) {
                    var11 = true;
                    var3 = var10;
                } else if (var9.equals("--world") && var10 != null) {
                    var11 = true;
                    var4 = var10;
                } else if (var9.equals("--demo")) {
                    var5 = true;
                } else if (var9.equals("--bonusChest")) {
                    var6 = true;
                }

                if (var11) {
                    var8++;
                }
            }

            mm var15 = new mm(new File(var3));
            if (var2 != null) {
                var15.j(var2);
            }

            if (var4 != null) {
                var15.k(var4);
            }

            if (var7 >= 0) {
                var15.b(var7);
            }

            if (var5) {
                var15.b(true);
            }

            if (var6) {
                var15.c(true);
            }

            if (var1) {
                var15.az();
            }

            var15.x();
            Runtime.getRuntime().addShutdownHook(new mb("Server Shutdown Thread", var15));
        } catch (Exception var14) {
            h.fatal("Failed to start the minecraft server", var14);
        }
    }

    public void x() {
        new mc(this, "Server thread").start();
    }

    public File d(String var1) {
        return new File(this.s(), var1);
    }

    @Environment(EnvType.SERVER)
    public void e(String var1) {
        h.info(var1);
    }

    public void f(String var1) {
        h.warn(var1);
    }

    public nm a(int var1) {
        if (var1 == -1) {
            return this.b[1];
        } else {
            return var1 == 1 ? this.b[2] : this.b[0];
        }
    }

    @Environment(EnvType.SERVER)
    public String y() {
        return this.r;
    }

    @Environment(EnvType.SERVER)
    public int z() {
        return this.s;
    }

    @Environment(EnvType.SERVER)
    public String A() {
        return this.C;
    }

    public String B() {
        return "14w04a";
    }

    public int C() {
        return this.t.k();
    }

    public int D() {
        return this.t.l();
    }

    public String[] E() {
        return this.t.d();
    }

    @Environment(EnvType.SERVER)
    public String F() {
        return "";
    }

    @Environment(EnvType.SERVER)
    public String g(String var1) {
        om.a.f();
        this.n.a(om.a, var1);
        return om.a.g();
    }

    @Environment(EnvType.SERVER)
    public boolean G() {
        return false;
    }

    @Environment(EnvType.SERVER)
    public void h(String var1) {
        h.error(var1);
    }

    @Environment(EnvType.SERVER)
    public void i(String var1) {
        if (this.G()) {
            h.info(var1);
        }
    }

    public String getServerModName() {
        return "vanilla";
    }

    public b b(b var1) {
        var1.g().a("Profiler Position", new md(this));
        if (this.t != null) {
            var1.g().a("Player Count", new me(this));
        }

        return var1;
    }

    public List a(aa var1, String var2) {
        ArrayList var3 = Lists.newArrayList();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
            boolean var11 = !var2.contains(" ");
            List var12 = this.n.b(var1, var2);
            if (var12 != null) {
                for (String var14 : var12) {
                    if (var11) {
                        var3.add("/" + var14);
                    } else {
                        var3.add(var14);
                    }
                }
            }

            return var3;
        } else {
            String[] var4 = var2.split(" ", -1);
            String var5 = var4[var4.length - 1];

            for (String var9 : this.t.d()) {
                if (v.a(var5, var9)) {
                    var3.add(var9);
                }
            }

            return var3;
        }
    }

    public static MinecraftServer H() {
        return i;
    }

    @Override
    public String b_() {
        return "Server";
    }

    @Override
    public void a(fv var1) {
        h.info(var1.c());
    }

    @Override
    public boolean a(int var1, String var2) {
        return true;
    }

    public z I() {
        return this.n;
    }

    public KeyPair J() {
        return this.F;
    }

    @Environment(EnvType.SERVER)
    public int K() {
        return this.s;
    }

    public String L() {
        return this.G;
    }

    @Environment(EnvType.SERVER)
    public void b(int var1) {
        this.s = var1;
    }

    public void j(String var1) {
        this.G = var1;
    }

    public boolean M() {
        return this.G != null;
    }

    public String N() {
        return this.H;
    }

    public void k(String var1) {
        this.H = var1;
    }

    public void a(KeyPair var1) {
        this.F = var1;
    }

    @Environment(EnvType.CLIENT)
    public void l(String var1) {
        this.I = var1;
    }

    @Environment(EnvType.CLIENT)
    public String O() {
        return this.I;
    }

    public void a(qs var1) {
        for (int var2 = 0; var2 < this.b.length; var2++) {
            nm var3 = this.b[var2];
            if (var3 != null) {
                if (var3.O().t()) {
                    var3.O().a(qs.d);
                    var3.a(true, true);
                } else if (this.M()) {
                    var3.O().a(var1);
                    var3.a(var3.aa() != qs.a, true);
                } else {
                    var3.O().a(var1);
                    var3.a(this.P(), this.y);
                }
            }
        }
    }

    protected boolean P() {
        return true;
    }

    public boolean Q() {
        return this.J;
    }

    public void b(boolean var1) {
        this.J = var1;
    }

    public void c(boolean var1) {
        this.K = var1;
    }

    public ban R() {
        return this.j;
    }

    public void T() {
        this.L = true;
        this.R().d();

        for (int var1 = 0; var1 < this.b.length; var1++) {
            nm var2 = this.b[var1];
            if (var2 != null) {
                var2.o();
            }
        }

        this.R().e(this.b[0].N().g());
        this.r();
    }

    public String U() {
        return this.M;
    }

    @Environment(EnvType.SERVER)
    public void m(String var1) {
        this.M = var1;
    }

    @Override
    public void a(rc var1) {
        var1.a("whitelist_enabled", false);
        var1.a("whitelist_count", 0);
        var1.a("players_current", this.C());
        var1.a("players_max", this.D());
        var1.a("players_seen", this.t.m().length);
        var1.a("uses_auth", this.x);
        var1.a("gui_state", this.aj() ? "enabled" : "disabled");
        var1.a("run_time", (aq() - var1.g()) / 60L * 1000L);
        var1.a("avg_tick_ms", (int)(py.a(this.f) * 1.0E-6));
        int var2 = 0;

        for (int var3 = 0; var3 < this.b.length; var3++) {
            if (this.b[var3] != null) {
                nm var4 = this.b[var3];
                bab var5 = var4.O();
                var1.a("world[" + var2 + "][dimension]", var4.s.r());
                var1.a("world[" + var2 + "][mode]", var5.r());
                var1.a("world[" + var2 + "][difficulty]", var4.aa());
                var1.a("world[" + var2 + "][hardcore]", var5.t());
                var1.a("world[" + var2 + "][generator_name]", var5.u().a());
                var1.a("world[" + var2 + "][generator_version]", var5.u().d());
                var1.a("world[" + var2 + "][height]", this.D);
                var1.a("world[" + var2 + "][chunks_loaded]", var4.M().g());
                var2++;
            }
        }

        var1.a("worlds", var2);
    }

    @Override
    public void b(rc var1) {
        var1.b("singleplayer", this.M());
        var1.b("server_brand", this.getServerModName());
        var1.b("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
        var1.b("dedicated", this.W());
    }

    @Override
    public boolean V() {
        return true;
    }

    public abstract boolean W();

    public boolean X() {
        return this.x;
    }

    public void d(boolean var1) {
        this.x = var1;
    }

    public boolean Y() {
        return this.y;
    }

    public void e(boolean var1) {
        this.y = var1;
    }

    public boolean Z() {
        return this.z;
    }

    public void f(boolean var1) {
        this.z = var1;
    }

    public boolean aa() {
        return this.A;
    }

    public void g(boolean var1) {
        this.A = var1;
    }

    public boolean ab() {
        return this.B;
    }

    public void h(boolean var1) {
        this.B = var1;
    }

    public abstract boolean ac();

    public String ad() {
        return this.C;
    }

    public void n(String var1) {
        this.C = var1;
    }

    public int ae() {
        return this.D;
    }

    public void c(int var1) {
        this.D = var1;
    }

    @Environment(EnvType.SERVER)
    public boolean af() {
        return this.v;
    }

    public mg ag() {
        return this.t;
    }

    public void a(mg var1) {
        this.t = var1;
    }

    public void a(ahv var1) {
        for (int var2 = 0; var2 < this.b.length; var2++) {
            H().b[var2].O().a(var1);
        }
    }

    public nv ah() {
        return this.o;
    }

    public boolean aj() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public boolean ai() {
        return this.N;
    }

    public abstract String a(ahv enum_, boolean bl);

    public int ak() {
        return this.w;
    }

    public void al() {
        this.Q = true;
    }

    @Override
    public cw e_() {
        return cw.a;
    }

    @Environment(EnvType.CLIENT)
    public rc am() {
        return this.k;
    }

    @Override
    public ahn d() {
        return this.b[0];
    }

    @Override
    public ru g_() {
        return null;
    }

    public int an() {
        return 16;
    }

    public boolean a(ahn var1, cw var2, zh var3) {
        return false;
    }

    @Environment(EnvType.SERVER)
    public void i(boolean var1) {
        this.R = var1;
    }

    public boolean ao() {
        return this.R;
    }

    public Proxy ap() {
        return this.c;
    }

    public static long aq() {
        return System.currentTimeMillis();
    }

    public int ar() {
        return this.E;
    }

    public void d(int var1) {
        this.E = var1;
    }

    @Override
    public fv c_() {
        return new gc(this.b_());
    }

    public boolean as() {
        return true;
    }

    public MinecraftSessionService at() {
        return this.S;
    }

    public kr au() {
        return this.p;
    }

    public void av() {
        this.T = 0L;
    }

    public ru a(UUID var1) {
        for (nm var5 : this.b) {
            if (var5 != null) {
                ru var6 = var5.a(var1);
                if (var6 != null) {
                    return var6;
                }
            }
        }

        return null;
    }
}

