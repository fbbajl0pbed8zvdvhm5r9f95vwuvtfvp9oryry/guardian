package net.minecraft.unmapped;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class C_75791876 extends MinecraftServer implements kz {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List i = Collections.synchronizedList(new ArrayList());
    private C_10270500 j;
    private nf k;
    private lb l;
    private boolean m;
    private WorldSettings__GameMode n;
    private boolean o;

    public C_75791876(File var1) {
        super(var1, Proxy.NO_PROXY);
        new lf(this, "Server Infinisleeper");
    }

    @Override
    protected boolean init() {
        lg var1 = new lg(this, "Server console handler");
        var1.setDaemon(true);
        var1.start();
        LOGGER.info("Starting minecraft server version 13w41b");
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        LOGGER.info("Loading properties");
        this.l = new lb(new File("server.properties"));
        if (this.isSingleplayer()) {
            this.c("127.0.0.1");
        } else {
            this.setOnlineMode(this.l.a("online-mode", true));
            this.c(this.l.a("server-ip", ""));
        }

        this.setSpawnAnimals(this.l.a("spawn-animals", true));
        this.setSpawnNpcs(this.l.a("spawn-npcs", true));
        this.setPvpEnabled(this.l.a("pvp", true));
        this.setFlightEnabled(this.l.a("allow-flight", false));
        this.m(this.l.a("resource-pack", ""));
        this.setMotd(this.l.a("motd", "A Minecraft Server"));
        this.i(this.l.a("force-gamemode", false));
        this.setPlayerIdleTimeout(this.l.a("player-idle-timeout", 0));
        if (this.l.a("difficulty", 1) < 0) {
            this.l.a("difficulty", Integer.valueOf(0));
        } else if (this.l.a("difficulty", 1) > 3) {
            this.l.a("difficulty", Integer.valueOf(3));
        }

        this.m = this.l.a("generate-structures", true);
        int var2 = this.l.a("gamemode", WorldSettings__GameMode.SURVIVAL.getId());
        this.n = WorldSettings.getGameModeById(var2);
        LOGGER.info("Default game type: " + this.n);
        InetAddress var3 = null;
        if (this.o().length() > 0) {
            var3 = InetAddress.getByName(this.o());
        }

        if (this.J() < 0) {
            this.b(this.l.a("server-port", 25565));
        }

        LOGGER.info("Generating keypair");
        this.setKeyPair(EncryptionUtils.generateKeyPair());
        LOGGER.info("Starting Minecraft server on " + (this.o().length() == 0 ? "*" : this.o()) + ":" + this.J());

        try {
            this.getConnection().bind(var3, this.J());
        } catch (IOException var16) {
            LOGGER.warn("**** FAILED TO BIND TO PORT!");
            LOGGER.warn("The exception was: {}", new Object[]{var16.toString()});
            LOGGER.warn("Perhaps a server is already running on that port?");
            return false;
        }

        if (!this.isOnlineMode()) {
            LOGGER.warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
            LOGGER.warn("The server will make no attempt to authenticate usernames. Beware.");
            LOGGER.warn(
                "While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose."
            );
            LOGGER.warn("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
        }

        this.setPlayerManager(new ld(this));
        long var4 = System.nanoTime();
        if (this.getWorldSaveName() == null) {
            this.setWorldSaveName(this.l.a("level-name", "world"));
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

        WorldGeneratorType var17 = WorldGeneratorType.byKey(var7);
        if (var17 == null) {
            var17 = WorldGeneratorType.DEFAULT;
        }

        this.setWorldHeight(this.l.a("max-build-height", 256));
        this.setWorldHeight((this.getWorldHeight() + 8) / 16 * 16);
        this.setWorldHeight(MathHelper.clamp(this.getWorldHeight(), 64, 256));
        this.l.a("max-build-height", Integer.valueOf(this.getWorldHeight()));
        LOGGER.info("Preparing level \"" + this.getWorldSaveName() + "\"");
        this.loadWorld(this.getWorldSaveName(), this.getWorldSaveName(), var9, var17, var8);
        long var12 = System.nanoTime() - var4;
        String var14 = String.format("%.3fs", var12 / 1.0E9);
        LOGGER.info("Done (" + var14 + ")! For help, type \"help\" or \"?\"");
        if (this.l.a("enable-query", false)) {
            LOGGER.info("Starting GS4 status listener");
            this.j = new C_10270500(this);
            this.j.a();
        }

        if (this.l.a("enable-rcon", false)) {
            LOGGER.info("Starting remote control listener");
            this.k = new nf(this);
            this.k.a();
        }

        return true;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return this.m;
    }

    @Override
    public WorldSettings__GameMode getDefaultGameMode() {
        return this.n;
    }

    @Override
    public Difficulty getDefaultDifficulty() {
        return Difficulty.byId(this.l.a("difficulty", 1));
    }

    @Override
    public boolean isHardcore() {
        return this.l.a("hardcore", false);
    }

    @Override
    protected void onServerCrashed(CrashReport var1) {
        while (this.isRunning()) {
            this.av();

            try {
                Thread.sleep(10L);
            } catch (InterruptedException var3) {
            }
        }
    }

    @Override
    public CrashReport populateCrashReport(CrashReport var1) {
        var1 = super.populateCrashReport(var1);
        var1.getSystemDetails().add("Is Modded", new lh(this));
        var1.getSystemDetails().add("Type", new li(this));
        return var1;
    }

    @Override
    protected void exit() {
        System.exit(0);
    }

    @Override
    protected void tickWorlds() {
        super.tickWorlds();
        this.av();
    }

    @Override
    public boolean isNetherAllowed() {
        return this.l.a("allow-nether", true);
    }

    @Override
    public boolean isMonsterSpawningEnabled() {
        return this.l.a("spawn-monsters", true);
    }

    @Override
    public void populateSnooper(Snooper var1) {
        var1.put("whitelist_enabled", this.aw().n());
        var1.put("whitelist_count", this.aw().getWhitelist().size());
        super.populateSnooper(var1);
    }

    @Override
    public boolean isSnooperEnabled() {
        return this.l.a("snooper-enabled", true);
    }

    public void a(String var1, CommandSource var2) {
        this.i.add(new kp(var1, var2));
    }

    public void av() {
        while (!this.i.isEmpty()) {
            kp var1 = (kp)this.i.remove(0);
            this.getCommandHandler().run(var1.b, var1.a);
        }
    }

    @Override
    public boolean isDedicated() {
        return true;
    }

    public ld aw() {
        return (ld)super.getPlayerManager();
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

    public void ax() {
        C_82617060.a(this);
        this.o = true;
    }

    @Override
    public boolean hasGui() {
        return this.o;
    }

    @Override
    public String publish(WorldSettings__GameMode var1, boolean var2) {
        return "";
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return this.l.a("enable-command-block", false);
    }

    @Override
    public int getSpawnProtectionRadius() {
        return this.l.a("spawn-protection", super.getSpawnProtectionRadius());
    }

    @Override
    public boolean isSpawnProtected(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        if (var1.dimension.id != 0) {
            return false;
        }

        if (this.aw().getOps().isEmpty()) {
            return false;
        }

        if (this.aw().isOp(var5.getName())) {
            return false;
        }

        if (this.getSpawnProtectionRadius() <= 0) {
            return false;
        }

        Vec3i var6 = var1.getSpawnPoint();
        int var7 = MathHelper.abs(var2 - var6.x);
        int var8 = MathHelper.abs(var4 - var6.z);
        int var9 = Math.max(var7, var8);
        return var9 <= this.getSpawnProtectionRadius();
    }

    @Override
    public int getOpPermissionLevel() {
        return this.l.a("op-permission-level", 4);
    }

    @Override
    public void setPlayerIdleTimeout(int var1) {
        super.setPlayerIdleTimeout(var1);
        this.l.a("player-idle-timeout", Integer.valueOf(var1));
        this.a();
    }
}

