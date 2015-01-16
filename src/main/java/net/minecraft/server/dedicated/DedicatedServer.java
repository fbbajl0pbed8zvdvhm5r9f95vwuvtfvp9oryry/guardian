package net.minecraft.server.dedicated;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.Console;
import net.minecraft.server.Eula;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.UserConverter;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;
import net.minecraft.server.rcon.QueryResponseHandler;
import net.minecraft.server.rcon.RconServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class DedicatedServer extends MinecraftServer implements DedicatedServerAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List pendingCommands = Collections.synchronizedList(Lists.newArrayList());
    private QueryResponseHandler queryResponseHandler;
    private RconServer rconServer;
    private ServerProperties properties;
    private Eula eula;
    private boolean generateStructures;
    private WorldSettings__GameMode defaultGameMode;
    private boolean hasGui;

    public DedicatedServer(File var1) {
        super(var1, Proxy.NO_PROXY, USER_CACHE_FILE);
        new DedicatedServer__05307018(this, "Server Infinisleeper");
    }

    @Override
    protected boolean init() {
        DedicatedServer__97965498 var1 = new DedicatedServer__97965498(this, "Server console handler");
        var1.setDaemon(true);
        var1.start();
        LOGGER.info("Starting minecraft server version 1.8.2-pre4");
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        LOGGER.info("Loading properties");
        this.properties = new ServerProperties(new File("server.properties"));
        this.eula = new Eula(new File("eula.txt"));
        if (!this.eula.isAccepted()) {
            LOGGER.info("You need to agree to the EULA in order to run the server. Go to eula.txt for more info.");
            this.eula.write();
            return false;
        }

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
        this.setResourcePack(this.properties.getString("resource-pack", ""), this.properties.getString("resource-pack-hash", ""));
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
        LOGGER.info("Default game type: " + this.defaultGameMode);
        InetAddress var3 = null;
        if (this.getServerIp().length() > 0) {
            var3 = InetAddress.getByName(this.getServerIp());
        }

        if (this.getServerPort() < 0) {
            this.setServerPort(this.properties.getInt("server-port", 25565));
        }

        LOGGER.info("Generating keypair");
        this.setKeyPair(EncryptionUtils.generateKeyPair());
        LOGGER.info("Starting Minecraft server on " + (this.getServerIp().length() == 0 ? "*" : this.getServerIp()) + ":" + this.getServerPort());

        try {
            this.getConnection().bind(var3, this.getServerPort());
        } catch (IOException var17) {
            LOGGER.warn("**** FAILED TO BIND TO PORT!");
            LOGGER.warn("The exception was: {}", new Object[]{var17.toString()});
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

        if (this.convertUsers()) {
            this.getGameProfileCache().save();
        }

        if (!UserConverter.areUsersConverted(this.properties)) {
            return false;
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
            } catch (NumberFormatException var16) {
                var9 = var6.hashCode();
            }
        }

        WorldGeneratorType var18 = WorldGeneratorType.byKey(var7);
        if (var18 == null) {
            var18 = WorldGeneratorType.DEFAULT;
        }

        this.shouldAnnouncePlayerAchievements();
        this.areCommandBlocksEnabled();
        this.getOpPermissionLevel();
        this.isSnooperEnabled();
        this.getNetworkCompressionThreshold();
        this.setWorldHeight(this.properties.getInt("max-build-height", 256));
        this.setWorldHeight((this.getWorldHeight() + 8) / 16 * 16);
        this.setWorldHeight(MathHelper.clamp(this.getWorldHeight(), 64, 256));
        this.properties.set("max-build-height", this.getWorldHeight());
        LOGGER.info("Preparing level \"" + this.getWorldSaveName() + "\"");
        this.loadWorld(this.getWorldSaveName(), this.getWorldSaveName(), var9, var18, var8);
        long var12 = System.nanoTime() - var4;
        String var14 = String.format("%.3fs", var12 / 1.0E9);
        LOGGER.info("Done (" + var14 + ")! For help, type \"help\" or \"?\"");
        if (this.properties.getBoolean("enable-query", false)) {
            LOGGER.info("Starting GS4 status listener");
            this.queryResponseHandler = new QueryResponseHandler(this);
            this.queryResponseHandler.start();
        }

        if (this.properties.getBoolean("enable-rcon", false)) {
            LOGGER.info("Starting remote control listener");
            this.rconServer = new RconServer(this);
            this.rconServer.start();
        }

        if (this.getMaxTickTime() > 0L) {
            Thread var15 = new Thread(new ServerWatchdog(this));
            var15.setName("Server Watchdog");
            var15.setDaemon(true);
            var15.start();
        }

        return true;
    }

    @Override
    public void setDefaultGameMode(WorldSettings__GameMode var1) {
        super.setDefaultGameMode(var1);
        this.defaultGameMode = var1;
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
    public Difficulty getDefaultDifficulty() {
        return Difficulty.byId(this.properties.getInt("difficulty", 1));
    }

    @Override
    public boolean isHardcore() {
        return this.properties.getBoolean("hardcore", false);
    }

    @Override
    protected void onServerCrashed(CrashReport var1) {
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
        var1.putDynamic("whitelist_enabled", this.getPlayerManager().isWhitelistEnforced());
        var1.putDynamic("whitelist_count", this.getPlayerManager().getWhitelistNames().length);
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

    @Override
    public boolean useNativeTransport() {
        return this.properties.getBoolean("use-native-transport", true);
    }

    public DedicatedPlayerManager getPlayerManager() {
        return (DedicatedPlayerManager)super.getPlayerManager();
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

    public void createGui() {
        DedicatedServerGui.create(this);
        this.hasGui = true;
    }

    @Override
    public boolean hasGui() {
        return this.hasGui;
    }

    @Override
    public String publish(WorldSettings__GameMode var1, boolean var2) {
        return "";
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return this.properties.getBoolean("enable-command-block", false);
    }

    @Override
    public int getSpawnProtectionRadius() {
        return this.properties.getInt("spawn-protection", super.getSpawnProtectionRadius());
    }

    @Override
    public boolean isSpawnProtected(World var1, BlockPos var2, PlayerEntity var3) {
        if (var1.dimension.getId() != 0) {
            return false;
        }

        if (this.getPlayerManager().getOps().isEmpty()) {
            return false;
        }

        if (this.getPlayerManager().isOp(var3.getGameProfile())) {
            return false;
        }

        if (this.getSpawnProtectionRadius() <= 0) {
            return false;
        }

        BlockPos var4 = var1.getSpawnPoint();
        int var5 = MathHelper.abs(var2.getX() - var4.getX());
        int var6 = MathHelper.abs(var2.getZ() - var4.getZ());
        int var7 = Math.max(var5, var6);
        return var7 <= this.getSpawnProtectionRadius();
    }

    @Override
    public int getOpPermissionLevel() {
        return this.properties.getInt("op-permission-level", 4);
    }

    @Override
    public void setPlayerIdleTimeout(int var1) {
        super.setPlayerIdleTimeout(var1);
        this.properties.set("player-idle-timeout", var1);
        this.saveProperties();
    }

    @Override
    public boolean broadcastRconToOps() {
        return this.properties.getBoolean("broadcast-rcon-to-ops", true);
    }

    @Override
    public boolean shouldAnnouncePlayerAchievements() {
        return this.properties.getBoolean("announce-player-achievements", true);
    }

    @Override
    public int getMaxWorldSize() {
        int var1 = this.properties.getInt("max-world-size", super.getMaxWorldSize());
        if (var1 < 1) {
            var1 = 1;
        } else if (var1 > super.getMaxWorldSize()) {
            var1 = super.getMaxWorldSize();
        }

        return var1;
    }

    @Override
    public int getNetworkCompressionThreshold() {
        return this.properties.getInt("network-compression-threshold", super.getNetworkCompressionThreshold());
    }

    protected boolean convertUsers() {
        boolean var2 = false;

        for (int var1 = 0; !var2 && var1 <= 2; var1++) {
            if (var1 > 0) {
                LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
                this.sleep();
            }

            var2 = UserConverter.convertPlayerBans(this);
        }

        boolean var3 = false;

        for (int var7 = 0; !var3 && var7 <= 2; var7++) {
            if (var7 > 0) {
                LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
                this.sleep();
            }

            var3 = UserConverter.convertIpBans(this);
        }

        boolean var4 = false;

        for (int var8 = 0; !var4 && var8 <= 2; var8++) {
            if (var8 > 0) {
                LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
                this.sleep();
            }

            var4 = UserConverter.convertOps(this);
        }

        boolean var5 = false;

        for (int var9 = 0; !var5 && var9 <= 2; var9++) {
            if (var9 > 0) {
                LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
                this.sleep();
            }

            var5 = UserConverter.convertWhitelist(this);
        }

        boolean var6 = false;

        for (int var10 = 0; !var6 && var10 <= 2; var10++) {
            if (var10 > 0) {
                LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
                this.sleep();
            }

            var6 = UserConverter.convertPlayers(this, this.properties);
        }

        return var2 || var3 || var4 || var5 || var6;
    }

    private void sleep() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException var2) {
        }
    }

    public long getMaxTickTime() {
        return this.properties.getOrDefault("max-tick-time", TimeUnit.MINUTES.toMillis(1L));
    }

    @Override
    public String getPlugins() {
        return "";
    }

    @Override
    public String runRconCommand(String var1) {
        Console.getInstance().destroy();
        this.commandHandler.run(Console.getInstance(), var1);
        return Console.getInstance().getTextAsString();
    }
}

