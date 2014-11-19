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
import net.minecraft.class_4929;
import net.minecraft.class_4930;
import net.minecraft.class_4931;
import net.minecraft.class_4932;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerConfigHandler;
import net.minecraft.server.command.Console;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;
import net.minecraft.server.rcon.QueryResponseHandler;
import net.minecraft.server.rcon.RconServer;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class MinecraftDedicatedServer extends MinecraftServer implements DedicatedServer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List commandQueue = Collections.synchronizedList(Lists.newArrayList());
    private QueryResponseHandler queryResponseHandler;
    private RconServer rconServer;
    private AbstractPropertiesHandler abstractPropertiesHandler;
    private EulaReader eulaReader;
    private boolean shouldGenerateStructures;
    private GameMode field_2736;
    private boolean hasGui;

    public MinecraftDedicatedServer(File var1) {
        super(var1, Proxy.NO_PROXY, USER_CACHE_FILE);
        new class_4929(this, "Server Infinisleeper");
    }

    @Override
    protected boolean setupServer() {
        class_4930 var1 = new class_4930(this, "Server console handler");
        var1.setDaemon(true);
        var1.start();
        LOGGER.info("Starting minecraft server version 1.8.1-pre5");
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        LOGGER.info("Loading properties");
        this.abstractPropertiesHandler = new AbstractPropertiesHandler(new File("server.properties"));
        this.eulaReader = new EulaReader(new File("eula.txt"));
        if (!this.eulaReader.isEulaAgreedTo()) {
            LOGGER.info("You need to agree to the EULA in order to run the server. Go to eula.txt for more info.");
            this.eulaReader.createEulaFile();
            return false;
        }

        if (this.isSinglePlayer()) {
            this.setServerIp("127.0.0.1");
        } else {
            this.setOnlineMode(this.abstractPropertiesHandler.getBooleanOrDefault("online-mode", true));
            this.setServerIp(this.abstractPropertiesHandler.getOrDefault("server-ip", ""));
        }

        this.setSpawnAnimals(this.abstractPropertiesHandler.getBooleanOrDefault("spawn-animals", true));
        this.setSpawnNpcs(this.abstractPropertiesHandler.getBooleanOrDefault("spawn-npcs", true));
        this.setPvpEnabled(this.abstractPropertiesHandler.getBooleanOrDefault("pvp", true));
        this.setFlightEnabled(this.abstractPropertiesHandler.getBooleanOrDefault("allow-flight", false));
        this.setResourcePack(
            this.abstractPropertiesHandler.getOrDefault("resource-pack", ""), this.abstractPropertiesHandler.getOrDefault("resource-pack-hash", "")
        );
        this.setMotd(this.abstractPropertiesHandler.getOrDefault("motd", "A Minecraft Server"));
        this.setForceGameMode(this.abstractPropertiesHandler.getBooleanOrDefault("force-gamemode", false));
        this.setPlayerIdleTimeout(this.abstractPropertiesHandler.getIntOrDefault("player-idle-timeout", 0));
        if (this.abstractPropertiesHandler.getIntOrDefault("difficulty", 1) < 0) {
            this.abstractPropertiesHandler.set("difficulty", 0);
        } else if (this.abstractPropertiesHandler.getIntOrDefault("difficulty", 1) > 3) {
            this.abstractPropertiesHandler.set("difficulty", 3);
        }

        this.shouldGenerateStructures = this.abstractPropertiesHandler.getBooleanOrDefault("generate-structures", true);
        int var2 = this.abstractPropertiesHandler.getIntOrDefault("gamemode", GameMode.SURVIVAL.getGameModeId());
        this.field_2736 = LevelInfo.method_3754(var2);
        LOGGER.info("Default game type: " + this.field_2736);
        InetAddress var3 = null;
        if (this.getServerIp().length() > 0) {
            var3 = InetAddress.getByName(this.getServerIp());
        }

        if (this.getServerPort() < 0) {
            this.setServerPort(this.abstractPropertiesHandler.getIntOrDefault("server-port", 25565));
        }

        LOGGER.info("Generating keypair");
        this.setKeyPair(NetworkEncryptionUtils.generateServerKeyPair());
        LOGGER.info("Starting Minecraft server on " + (this.getServerIp().length() == 0 ? "*" : this.getServerIp()) + ":" + this.getServerPort());

        try {
            this.getNetworkIo().bind(var3, this.getServerPort());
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

        if (this.convertData()) {
            this.getUserCache().save();
        }

        if (!ServerConfigHandler.checkSuccess(this.abstractPropertiesHandler)) {
            return false;
        }

        this.setPlayerManager(new DedicatedPlayerManager(this));
        long var4 = System.nanoTime();
        if (this.getLevelName() == null) {
            this.setLevelName(this.abstractPropertiesHandler.getOrDefault("level-name", "world"));
        }

        String var6 = this.abstractPropertiesHandler.getOrDefault("level-seed", "");
        String var7 = this.abstractPropertiesHandler.getOrDefault("level-type", "DEFAULT");
        String var8 = this.abstractPropertiesHandler.getOrDefault("generator-settings", "");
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

        LevelGeneratorType var18 = LevelGeneratorType.getTypeFromName(var7);
        if (var18 == null) {
            var18 = LevelGeneratorType.DEFAULT;
        }

        this.shouldAnnouncePlayerAchievements();
        this.areCommandBlocksEnabled();
        this.getOpPermissionLevel();
        this.isSnooperEnabled();
        this.getNetworkCompressionThreshold();
        this.setWorldHeight(this.abstractPropertiesHandler.getIntOrDefault("max-build-height", 256));
        this.setWorldHeight((this.getWorldHeight() + 8) / 16 * 16);
        this.setWorldHeight(MathHelper.clamp(this.getWorldHeight(), 64, 256));
        this.abstractPropertiesHandler.set("max-build-height", this.getWorldHeight());
        LOGGER.info("Preparing level \"" + this.getLevelName() + "\"");
        this.setupWorld(this.getLevelName(), this.getLevelName(), var9, var18, var8);
        long var12 = System.nanoTime() - var4;
        String var14 = String.format("%.3fs", var12 / 1.0E9);
        LOGGER.info("Done (" + var14 + ")! For help, type \"help\" or \"?\"");
        if (this.abstractPropertiesHandler.getBooleanOrDefault("enable-query", false)) {
            LOGGER.info("Starting GS4 status listener");
            this.queryResponseHandler = new QueryResponseHandler(this);
            this.queryResponseHandler.start();
        }

        if (this.abstractPropertiesHandler.getBooleanOrDefault("enable-rcon", false)) {
            LOGGER.info("Starting remote control listener");
            this.rconServer = new RconServer(this);
            this.rconServer.start();
        }

        if (this.getMaxTickTime() > 0L) {
            Thread var15 = new Thread(new DedicatedServerWatchdog(this));
            var15.setName("Server Watchdog");
            var15.setDaemon(true);
            var15.start();
        }

        return true;
    }

    @Override
    public void method_2999(GameMode var1) {
        super.method_2999(var1);
        this.field_2736 = var1;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return this.shouldGenerateStructures;
    }

    @Override
    public GameMode method_3026() {
        return this.field_2736;
    }

    @Override
    public Difficulty getDefaultDifficulty() {
        return Difficulty.byOrdinal(this.abstractPropertiesHandler.getIntOrDefault("difficulty", 1));
    }

    @Override
    public boolean isHardcore() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("hardcore", false);
    }

    @Override
    protected void setCrashReport(CrashReport var1) {
    }

    @Override
    public CrashReport populateCrashReport(CrashReport var1) {
        var1 = super.populateCrashReport(var1);
        var1.getSystemDetailsSection().add("Is Modded", new class_4931(this));
        var1.getSystemDetailsSection().add("Type", new class_4932(this));
        return var1;
    }

    @Override
    protected void exit() {
        System.exit(0);
    }

    @Override
    protected void tick() {
        super.tick();
        this.executeQueuedCommands();
    }

    @Override
    public boolean isNetherAllowed() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("allow-nether", true);
    }

    @Override
    public boolean isMonsterSpawningEnabled() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("spawn-monsters", true);
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addGameInfo("whitelist_enabled", this.getPlayerManager().isWhitelistEnabled());
        var1.addGameInfo("whitelist_count", this.getPlayerManager().getWhitelistedNames().length);
        super.addSnooperInfo(var1);
    }

    @Override
    public boolean isSnooperEnabled() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("snooper-enabled", true);
    }

    public void enqueueCommand(String var1, CommandSource var2) {
        this.commandQueue.add(new PendingServerCommand(var1, var2));
    }

    public void executeQueuedCommands() {
        while (!this.commandQueue.isEmpty()) {
            PendingServerCommand var1 = (PendingServerCommand)this.commandQueue.remove(0);
            this.getCommandManager().execute(var1.source, var1.command);
        }
    }

    @Override
    public boolean isDedicated() {
        return true;
    }

    @Override
    public boolean isUsingNativeTransport() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("use-native-transport", true);
    }

    public DedicatedPlayerManager getPlayerManager() {
        return (DedicatedPlayerManager)super.getPlayerManager();
    }

    @Override
    public int getIntOrDefault(String var1, int var2) {
        return this.abstractPropertiesHandler.getIntOrDefault(var1, var2);
    }

    @Override
    public String getOrDefault(String var1, String var2) {
        return this.abstractPropertiesHandler.getOrDefault(var1, var2);
    }

    public boolean getBooleanOrDefault(String var1, boolean var2) {
        return this.abstractPropertiesHandler.getBooleanOrDefault(var1, var2);
    }

    @Override
    public void setProperty(String var1, Object var2) {
        this.abstractPropertiesHandler.set(var1, var2);
    }

    @Override
    public void saveAbstractPropertiesHandler() {
        this.abstractPropertiesHandler.save();
    }

    @Override
    public String getPropertiesFilePath() {
        File var1 = this.abstractPropertiesHandler.getPropertiesFile();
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
    public String openToLAN(GameMode var1, boolean var2) {
        return "";
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("enable-command-block", false);
    }

    @Override
    public int getSpawnProtectionRadius() {
        return this.abstractPropertiesHandler.getIntOrDefault("spawn-protection", super.getSpawnProtectionRadius());
    }

    @Override
    public boolean isSpawnProtected(World var1, BlockPos var2, PlayerEntity var3) {
        if (var1.dimension.getType() != 0) {
            return false;
        }

        if (this.getPlayerManager().getOpList().isEmpty()) {
            return false;
        }

        if (this.getPlayerManager().isOperator(var3.getGameProfile())) {
            return false;
        }

        if (this.getSpawnProtectionRadius() <= 0) {
            return false;
        }

        BlockPos var4 = var1.getSpawnPos();
        int var5 = MathHelper.abs(var2.getX() - var4.getX());
        int var6 = MathHelper.abs(var2.getZ() - var4.getZ());
        int var7 = Math.max(var5, var6);
        return var7 <= this.getSpawnProtectionRadius();
    }

    @Override
    public int getOpPermissionLevel() {
        return this.abstractPropertiesHandler.getIntOrDefault("op-permission-level", 4);
    }

    @Override
    public void setPlayerIdleTimeout(int var1) {
        super.setPlayerIdleTimeout(var1);
        this.abstractPropertiesHandler.set("player-idle-timeout", var1);
        this.saveAbstractPropertiesHandler();
    }

    @Override
    public boolean shouldBroadcastRconToOps() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("broadcast-rcon-to-ops", true);
    }

    @Override
    public boolean shouldAnnouncePlayerAchievements() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("announce-player-achievements", true);
    }

    @Override
    public int getMaxWorldBorderRadius() {
        int var1 = this.abstractPropertiesHandler.getIntOrDefault("max-world-size", super.getMaxWorldBorderRadius());
        if (var1 < 1) {
            var1 = 1;
        } else if (var1 > super.getMaxWorldBorderRadius()) {
            var1 = super.getMaxWorldBorderRadius();
        }

        return var1;
    }

    @Override
    public int getNetworkCompressionThreshold() {
        return this.abstractPropertiesHandler.getIntOrDefault("network-compression-threshold", super.getNetworkCompressionThreshold());
    }

    protected boolean convertData() {
        boolean var2 = false;

        for (int var1 = 0; !var2 && var1 <= 2; var1++) {
            if (var1 > 0) {
                LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
                this.sleepFiveSeconds();
            }

            var2 = ServerConfigHandler.convertBannedPlayers(this);
        }

        boolean var3 = false;

        for (int var7 = 0; !var3 && var7 <= 2; var7++) {
            if (var7 > 0) {
                LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
                this.sleepFiveSeconds();
            }

            var3 = ServerConfigHandler.convertBannedIps(this);
        }

        boolean var4 = false;

        for (int var8 = 0; !var4 && var8 <= 2; var8++) {
            if (var8 > 0) {
                LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
                this.sleepFiveSeconds();
            }

            var4 = ServerConfigHandler.convertOperators(this);
        }

        boolean var5 = false;

        for (int var9 = 0; !var5 && var9 <= 2; var9++) {
            if (var9 > 0) {
                LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
                this.sleepFiveSeconds();
            }

            var5 = ServerConfigHandler.convertWhitelist(this);
        }

        boolean var6 = false;

        for (int var10 = 0; !var6 && var10 <= 2; var10++) {
            if (var10 > 0) {
                LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
                this.sleepFiveSeconds();
            }

            var6 = ServerConfigHandler.convertPlayerFiles(this, this.abstractPropertiesHandler);
        }

        return var2 || var3 || var4 || var5 || var6;
    }

    private void sleepFiveSeconds() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException var2) {
        }
    }

    public long getMaxTickTime() {
        return this.abstractPropertiesHandler.getLongOrDefault("max-tick-time", TimeUnit.MINUTES.toMillis(1L));
    }

    @Override
    public String getPlugins() {
        return "";
    }

    @Override
    public String executeRconCommand(String var1) {
        Console.getInstance().destroy();
        this.provider.execute(Console.getInstance(), var1);
        return Console.getInstance().getTextAsString();
    }
}

