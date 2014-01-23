import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class mm extends MinecraftServer implements mh {
    private static final Logger h = LogManager.getLogger();
    private final List i = Collections.synchronizedList(Lists.newArrayList());
    private oo j;
    private or k;
    private mj l;
    private boolean m;
    private ahv n;
    private boolean o;

    public mm(File var1) {
        super(var1, Proxy.NO_PROXY);
        new mn(this, "Server Infinisleeper");
    }

    @Override
    protected boolean f() {
        mo var1 = new mo(this, "Server console handler");
        var1.setDaemon(true);
        var1.start();
        h.info("Starting minecraft server version 14w04a");
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            h.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        h.info("Loading properties");
        this.l = new mj(new File("server.properties"));
        if (this.M()) {
            this.c("127.0.0.1");
        } else {
            this.d(this.l.a("online-mode", true));
            this.c(this.l.a("server-ip", ""));
        }

        this.e(this.l.a("spawn-animals", true));
        this.f(this.l.a("spawn-npcs", true));
        this.g(this.l.a("pvp", true));
        this.h(this.l.a("allow-flight", false));
        this.m(this.l.a("resource-pack", ""));
        this.n(this.l.a("motd", "A Minecraft Server"));
        this.i(this.l.a("force-gamemode", false));
        this.d(this.l.a("player-idle-timeout", 0));
        if (this.l.a("difficulty", 1) < 0) {
            this.l.a("difficulty", Integer.valueOf(0));
        } else if (this.l.a("difficulty", 1) > 3) {
            this.l.a("difficulty", Integer.valueOf(3));
        }

        this.m = this.l.a("generate-structures", true);
        int var2 = this.l.a("gamemode", ahv.b.a());
        this.n = ahu.a(var2);
        h.info("Default game type: " + this.n);
        InetAddress var3 = null;
        if (this.p().length() > 0) {
            var3 = InetAddress.getByName(this.p());
        }

        if (this.K() < 0) {
            this.b(this.l.a("server-port", 25565));
        }

        h.info("Generating keypair");
        this.a(pk.b());
        h.info("Starting Minecraft server on " + (this.p().length() == 0 ? "*" : this.p()) + ":" + this.K());

        try {
            this.ah().a(var3, this.K());
        } catch (IOException var16) {
            h.warn("**** FAILED TO BIND TO PORT!");
            h.warn("The exception was: {}", new Object[]{var16.toString()});
            h.warn("Perhaps a server is already running on that port?");
            return false;
        }

        if (!this.X()) {
            h.warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
            h.warn("The server will make no attempt to authenticate usernames. Beware.");
            h.warn(
                "While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose."
            );
            h.warn("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
        }

        this.a(new ml(this));
        long var4 = System.nanoTime();
        if (this.N() == null) {
            this.k(this.l.a("level-name", "world"));
        }

        String var6 = this.l.a("level-seed", "");
        String var7 = this.l.a("level-type", "DEFAULT");
        String var8 = this.l.a("generator-settings", "");
        long var9 = new Random().nextLong();
        if (var6.length() > 0) {
            try {
                long var11 = Long.parseLong(var6);
                if (var11 != 0L) {
                    var9 = var11;
                }
            } catch (NumberFormatException var15) {
                var9 = var6.hashCode();
            }
        }

        ahx var17 = ahx.a(var7);
        if (var17 == null) {
            var17 = ahx.b;
        }

        this.as();
        this.ac();
        this.m();
        this.V();
        this.c(this.l.a("max-build-height", 256));
        this.c((this.ae() + 8) / 16 * 16);
        this.c(py.a(this.ae(), 64, 256));
        this.l.a("max-build-height", Integer.valueOf(this.ae()));
        h.info("Preparing level \"" + this.N() + "\"");
        this.a(this.N(), this.N(), var9, var17, var8);
        long var12 = System.nanoTime() - var4;
        String var14 = String.format("%.3fs", var12 / 1.0E9);
        h.info("Done (" + var14 + ")! For help, type \"help\" or \"?\"");
        if (this.l.a("enable-query", false)) {
            h.info("Starting GS4 status listener");
            this.j = new oo(this);
            this.j.a();
        }

        if (this.l.a("enable-rcon", false)) {
            h.info("Starting remote control listener");
            this.k = new or(this);
            this.k.a();
        }

        return true;
    }

    @Override
    public boolean i() {
        return this.m;
    }

    @Override
    public ahv j() {
        return this.n;
    }

    @Override
    public qs k() {
        return qs.a(this.l.a("difficulty", 1));
    }

    @Override
    public boolean l() {
        return this.l.a("hardcore", false);
    }

    @Override
    protected void a(b var1) {
        while (this.q()) {
            this.ax();

            try {
                Thread.sleep(10L);
            } catch (InterruptedException var3) {
            }
        }
    }

    @Override
    public b b(b var1) {
        var1 = super.b(var1);
        var1.g().a("Is Modded", new mp(this));
        var1.g().a("Type", new mq(this));
        return var1;
    }

    @Override
    protected void t() {
        System.exit(0);
    }

    @Override
    protected void v() {
        super.v();
        this.ax();
    }

    @Override
    public boolean w() {
        return this.l.a("allow-nether", true);
    }

    @Override
    public boolean P() {
        return this.l.a("spawn-monsters", true);
    }

    @Override
    public void a(rc var1) {
        var1.a("whitelist_enabled", this.ay().n());
        var1.a("whitelist_count", this.ay().h().size());
        super.a(var1);
    }

    @Override
    public boolean V() {
        return this.l.a("snooper-enabled", true);
    }

    public void a(String var1, aa var2) {
        this.i.add(new ly(var1, var2));
    }

    public void ax() {
        while (!this.i.isEmpty()) {
            ly var1 = (ly)this.i.remove(0);
            this.I().a(var1.b, var1.a);
        }
    }

    @Override
    public boolean W() {
        return true;
    }

    public ml ay() {
        return (ml)super.ag();
    }

    @Override
    public int a(String var1, int var2) {
        return this.l.a(var1, var2);
    }

    @Override
    public String a(String var1, String var2) {
        return this.l.a(var1, var2);
    }

    public boolean a(String var1, boolean var2) {
        return this.l.a(var1, var2);
    }

    @Override
    public void a(String var1, Object var2) {
        this.l.a(var1, var2);
    }

    @Override
    public void a() {
        this.l.b();
    }

    @Override
    public String b() {
        File var1 = this.l.c();
        return var1 != null ? var1.getAbsolutePath() : "No settings file";
    }

    public void az() {
        mr.a(this);
        this.o = true;
    }

    @Override
    public boolean aj() {
        return this.o;
    }

    @Override
    public String a(ahv var1, boolean var2) {
        return "";
    }

    @Override
    public boolean ac() {
        return this.l.a("enable-command-block", false);
    }

    @Override
    public int an() {
        return this.l.a("spawn-protection", super.an());
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3) {
        if (var1.s.r() != 0) {
            return false;
        }

        if (this.ay().i().isEmpty()) {
            return false;
        }

        if (this.ay().d(var3.b_())) {
            return false;
        }

        if (this.an() <= 0) {
            return false;
        }

        cw var4 = var1.L();
        int var5 = py.a(var2.n() - var4.n());
        int var6 = py.a(var2.p() - var4.p());
        int var7 = Math.max(var5, var6);
        return var7 <= this.an();
    }

    @Override
    public int m() {
        return this.l.a("op-permission-level", 4);
    }

    @Override
    public void d(int var1) {
        super.d(var1);
        this.l.a("player-idle-timeout", Integer.valueOf(var1));
        this.a();
    }

    @Override
    public boolean as() {
        return this.l.a("announce-player-achievements", true);
    }
}

