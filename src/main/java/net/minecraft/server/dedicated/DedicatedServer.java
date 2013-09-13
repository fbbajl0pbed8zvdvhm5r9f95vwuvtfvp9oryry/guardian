package net.minecraft.server.dedicated;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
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
import net.minecraft.server.dedicated.gui.DedicatedServerGui;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.rcon.QueryResponseHandler;
import net.minecraft.server.rcon.RconServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.FileLogger;
import net.minecraft.util.Logger;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class DedicatedServer extends MinecraftServer implements DedicatedServerAccess {
    private final List pendingCommands = Collections.synchronizedList(new ArrayList());
    private final Logger logger;
    private QueryResponseHandler queryResponseHandler;
    private RconServer rconServer;
    private ServerProperties properties;
    private boolean generateStructures;
    private WorldSettings__GameMode defaultGameMode;
    private ConnectionListener connection;
    private boolean hasGui;

    public DedicatedServer(File var1) {
        super(var1);
        this.logger = new FileLogger("Minecraft-Server", null, new File(var1, "server.log").getAbsolutePath());
        new DedicatedServer__05307018(this);
    }

    @Override
    protected boolean init() {
        DedicatedServer__97965498 var1 = new DedicatedServer__97965498(this);
        var1.setDaemon(true);
        var1.start();
        this.getLogger().info("Starting minecraft server version 13w37b");
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            this.getLogger().warning("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        this.getLogger().info("Loading properties");
        this.properties = new ServerProperties(new File("server.properties"), this.getLogger());
        if (this.isSingleplayer()) {
            this.setServerIp("127.0.0.1");
        } else {
            this.setOnlineMode(this.properties.getBoolean("online-mode", true));
            this.setServerIp(this.properties.getString("server-ip", ""));
        }

        this.setSpawnAnimals(this.properties.getBoolean("spawn-animals", true));
        this.setSpawnNpcs(this.properties.getBoolean("spawn-npcs", true));
        this.setPvpEnabled(this.properties.getBoolean("pvp", true));
        this.setFlightEnabled(this.properties.getBoolean("allow-flight", false));
        this.setResourcePack(this.properties.getString("resource-pack", ""));
        this.setMotd(this.properties.getString("motd", "A Minecraft Server"));
        this.setForceGameMode(this.properties.getBoolean("force-gamemode", false));
        this.setPlayerIdleTimeout(this.properties.getInt("player-idle-timeout", 0));
        if (this.properties.getInt("difficulty", 1) < 0) {
            this.properties.set("difficulty", 0);
        } else if (this.properties.getInt("difficulty", 1) > 3) {
            this.properties.set("difficulty", 3);
        }

        this.generateStructures = this.properties.getBoolean("generate-structures", true);
        int var2 = this.properties.getInt("gamemode", WorldSettings__GameMode.SURVIVAL.getId());
        this.defaultGameMode = WorldSettings.getGameModeById(var2);
        this.getLogger().info("Default game type: " + this.defaultGameMode);
        InetAddress var3 = null;
        if (this.getServerIp().length() > 0) {
            var3 = InetAddress.getByName(this.getServerIp());
        }

        if (this.getServerPort() < 0) {
            this.setServerPort(this.properties.getInt("server-port", 25565));
        }

        this.getLogger().info("Generating keypair");
        this.setKeyPair(EncryptionUtils.generateKeyPair());
        this.getLogger().info("Starting Minecraft server on " + (this.getServerIp().length() == 0 ? "*" : this.getServerIp()) + ":" + this.getServerPort());

        try {
            this.connection = new DedicatedConnectionListener(this, var3, this.getServerPort());
        } catch (IOException var16) {
            this.getLogger().warning("**** FAILED TO BIND TO PORT!");
            this.getLogger().warning("The exception was: {0}", var16.toString());
            this.getLogger().warning("Perhaps a server is already running on that port?");
            return false;
        }

        if (!this.isOnlineMode()) {
            this.getLogger().warning("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
            this.getLogger().warning("The server will make no attempt to authenticate usernames. Beware.");
            this.getLogger()
                .warning(
                    "While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose."
                );
            this.getLogger().warning("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
        }

        this.setPlayerManager(new DedicatedPlayerManager(this));
        long var4 = System.nanoTime();
        if (this.getWorldSaveName() == null) {
            this.setWorldSaveName(this.properties.getString("level-name", "world"));
        }

        String var6 = this.properties.getString("level-seed", "");
        String var7 = this.properties.getString("level-type", "DEFAULT");
        String var8 = this.properties.getString("generator-settings", "");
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

        this.setWorldHeight(this.properties.getInt("max-build-height", 256));
        this.setWorldHeight((this.getWorldHeight() + 8) / 16 * 16);
        this.setWorldHeight(MathHelper.clamp(this.getWorldHeight(), 64, 256));
        this.properties.set("max-build-height", this.getWorldHeight());
        this.getLogger().info("Preparing level \"" + this.getWorldSaveName() + "\"");
        this.loadWorld(this.getWorldSaveName(), this.getWorldSaveName(), var9, var17, var8);
        long var12 = System.nanoTime() - var4;
        String var14 = String.format("%.3fs", var12 / 1.0E9);
        this.getLogger().info("Done (" + var14 + ")! For help, type \"help\" or \"?\"");
        if (this.properties.getBoolean("enable-query", false)) {
            this.getLogger().info("Starting GS4 status listener");
            this.queryResponseHandler = new QueryResponseHandler(this);
            this.queryResponseHandler.start();
        }

        if (this.properties.getBoolean("enable-rcon", false)) {
            this.getLogger().info("Starting remote control listener");
            this.rconServer = new RconServer(this);
            this.rconServer.start();
        }

        return true;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return this.generateStructures;
    }

    @Override
    public WorldSettings__GameMode getDefaultGameMode() {
        return this.defaultGameMode;
    }

    @Override
    public int getDefaultDifficulty() {
        return this.properties.getInt("difficulty", 1);
    }

    @Override
    public boolean isHardcore() {
        return this.properties.getBoolean("hardcore", false);
    }

    @Override
    protected void onServerCrashed(CrashReport var1) {
        while (this.isRunning()) {
            this.runPendingCommands();

            try {
                Thread.sleep(10L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }
    }

    @Override
    public CrashReport populateCrashReport(CrashReport var1) {
        var1 = super.populateCrashReport(var1);
        var1.getSystemDetails().add("Is Modded", new DedicatedServer__77014452(this));
        var1.getSystemDetails().add("Type", new DedicatedServer__38655539(this));
        return var1;
    }

    @Override
    protected void exit() {
        System.exit(0);
    }

    @Override
    protected void tickWorlds() {
        super.tickWorlds();
        this.runPendingCommands();
    }

    @Override
    public boolean isNetherAllowed() {
        return this.properties.getBoolean("allow-nether", true);
    }

    @Override
    public boolean isMonsterSpawningEnabled() {
        return this.properties.getBoolean("spawn-monsters", true);
    }

    @Override
    public void populateSnooper(Snooper var1) {
        var1.put("whitelist_enabled", this.getPlayerManager().isWhitelistEnforced());
        var1.put("whitelist_count", this.getPlayerManager().getWhitelist().size());
        super.populateSnooper(var1);
    }

    @Override
    public boolean isSnooperEnabled() {
        return this.properties.getBoolean("snooper-enabled", true);
    }

    public void queueCommand(String var1, CommandSource var2) {
        this.pendingCommands.add(new PendingCommand(var1, var2));
    }

    public void runPendingCommands() {
        while (!this.pendingCommands.isEmpty()) {
            PendingCommand var1 = (PendingCommand)this.pendingCommands.remove(0);
            this.getCommandHandler().run(var1.source, var1.command);
        }
    }

    @Override
    public boolean isDedicated() {
        return true;
    }

    public DedicatedPlayerManager getPlayerManager() {
        return (DedicatedPlayerManager)super.getPlayerManager();
    }

    @Override
    public ConnectionListener getConnection() {
        return this.connection;
    }

    @Override
    public int getIntProperty(String var1, int var2) {
        return this.properties.getInt(var1, var2);
    }

    @Override
    public String getStringProperty(String var1, String var2) {
        return this.properties.getString(var1, var2);
    }

    public boolean getBooleanProperty(String var1, boolean var2) {
        return this.properties.getBoolean(var1, var2);
    }

    @Override
    public void setProperty(String var1, Object var2) {
        this.properties.set(var1, var2);
    }

    @Override
    public void saveProperties() {
        this.properties.save();
    }

    @Override
    public String getPropertiesFilePath() {
        File var1 = this.properties.getFile();
        return var1 != null ? var1.getAbsolutePath() : "No settings file";
    }

    @Environment(EnvType.SERVER)
    public void createGui() {
        DedicatedServerGui.create(this);
        this.hasGui = true;
    }

    @Override
    public String publish(WorldSettings__GameMode var1, boolean var2) {
        return "";
    }

    @Override
    public boolean hasGui() {
        return this.hasGui;
    }

    @Override
    public int getSpawnProtectionRadius() {
        return this.properties.getInt("spawn-protection", super.getSpawnProtectionRadius());
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return this.properties.getBoolean("enable-command-block", false);
    }

    @Override
    public Logger getLogger() {
        return this.logger;
    }

    @Override
    public boolean isSpawnProtected(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        if (var1.dimension.id != 0) {
            return false;
        }

        if (this.getPlayerManager().getOps().isEmpty()) {
            return false;
        }

        if (this.getPlayerManager().isOp(var5.getName())) {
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
    public void setPlayerIdleTimeout(int var1) {
        super.setPlayerIdleTimeout(var1);
        this.properties.set("player-idle-timeout", var1);
        this.saveProperties();
    }

    @Override
    public int getOpPermissionLevel() {
        return this.properties.getInt("op-permission-level", 4);
    }
}

