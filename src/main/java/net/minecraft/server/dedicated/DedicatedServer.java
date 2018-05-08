package net.minecraft.server.dedicated;

import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Items;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.Console;
import net.minecraft.server.Eula;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.UserConverter;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;
import net.minecraft.server.rcon.QueryResponseHandler;
import net.minecraft.server.rcon.RconServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.WorldGeneratorType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DedicatedServer extends MinecraftServer implements DedicatedServerAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
    private final List<PendingCommand> pendingCommands = Collections.synchronizedList(Lists.newArrayList());
    private QueryResponseHandler queryResponseHandler;
    private final Console console = new Console(this);
    private RconServer rconServer;
    private ServerProperties properties;
    private Eula eula;
    private boolean generateStructures;
    private GameMode defaultGameMode;
    private boolean hasGui;

    public DedicatedServer(
        File file,
        DataFixerUpper dataFixerUpper,
        YggdrasilAuthenticationService yggdrasilAuthenticationService,
        MinecraftSessionService minecraftSessionService,
        GameProfileRepository gameProfileRepository,
        GameProfileCache gameProfileCache
    ) {
        super(
            file,
            Proxy.NO_PROXY,
            dataFixerUpper,
            new CommandManager(true),
            yggdrasilAuthenticationService,
            minecraftSessionService,
            gameProfileRepository,
            gameProfileCache
        );
        new Thread("Server Infinisleeper") {
            {
                this.setDaemon(true);
                this.setUncaughtExceptionHandler(new UncaughtExceptionLogger(DedicatedServer.LOGGER));
                this.start();
            }

            @Override
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(2147483647L);
                    } catch (InterruptedException var2) {
                    }
                }
            }
        };
    }

    @Override
    protected boolean init() throws IOException {
        Thread thread = new Thread("Server console handler") {
            @Override
            public void run() {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

                String string;
                try {
                    while (!DedicatedServer.this.hasStopped() && DedicatedServer.this.isRunning() && (string = bufferedReader.readLine()) != null) {
                        DedicatedServer.this.queueCommand(string, DedicatedServer.this.createCommandSourceStack());
                    }
                } catch (IOException iOException) {
                    DedicatedServer.LOGGER.error("Exception handling console input", iOException);
                }
            }
        };
        thread.setDaemon(true);
        thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
        thread.start();
        LOGGER.info("Starting minecraft server version 18w19a");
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
            this.setPreventProxyConnections(this.properties.getBoolean("prevent-proxy-connections", false));
            this.setServerIp(this.properties.getString("server-ip", ""));
        }

        this.setSpawnAnimals(this.properties.getBoolean("spawn-animals", true));
        this.setSpawnNpcs(this.properties.getBoolean("spawn-npcs", true));
        this.setPvpEnabled(this.properties.getBoolean("pvp", true));
        this.setFlightEnabled(this.properties.getBoolean("allow-flight", false));
        this.setResourcePack(this.properties.getString("resource-pack", ""), this.getResourcePackHashFromProperties());
        this.setMotd(this.properties.getString("motd", "A Minecraft Server"));
        this.setForceGameMode(this.properties.getBoolean("force-gamemode", false));
        this.setPlayerIdleTimeout(this.properties.getInt("player-idle-timeout", 0));
        this.setEnforceWhitelist(this.properties.getBoolean("enforce-whitelist", false));
        if (this.properties.getInt("difficulty", 1) < 0) {
            this.properties.set("difficulty", 0);
        } else if (this.properties.getInt("difficulty", 1) > 3) {
            this.properties.set("difficulty", 3);
        }

        this.generateStructures = this.properties.getBoolean("generate-structures", true);
        int i = this.properties.getInt("gamemode", GameMode.SURVIVAL.getId());
        this.defaultGameMode = WorldSettings.getGameMode(i);
        LOGGER.info("Default game type: {}", this.defaultGameMode);
        InetAddress inetAddress = null;
        if (!this.getServerIp().isEmpty()) {
            inetAddress = InetAddress.getByName(this.getServerIp());
        }

        if (this.getServerPort() < 0) {
            this.setServerPort(this.properties.getInt("server-port", 25565));
        }

        LOGGER.info("Generating keypair");
        this.setKeyPair(EncryptionUtils.generateKeyPair());
        LOGGER.info("Starting Minecraft server on {}:{}", this.getServerIp().isEmpty() ? "*" : this.getServerIp(), this.getServerPort());

        try {
            this.getConnection().bind(inetAddress, this.getServerPort());
        } catch (IOException iOException) {
            LOGGER.warn("**** FAILED TO BIND TO PORT!");
            LOGGER.warn("The exception was: {}", iOException.toString());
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
        long l = System.nanoTime();
        if (this.getWorldSaveName() == null) {
            this.setWorldSaveName(this.properties.getString("level-name", "world"));
        }

        String string = this.properties.getString("level-seed", "");
        String string2 = this.properties.getString("level-type", "DEFAULT");
        String string3 = this.properties.getString("generator-settings", "");
        long m = new Random().nextLong();
        if (!string.isEmpty()) {
            try {
                long n = Long.parseLong(string);
                if (n != 0L) {
                    m = n;
                }
            } catch (NumberFormatException numberFormatException) {
                m = string.hashCode();
            }
        }

        WorldGeneratorType worldGeneratorType = WorldGeneratorType.byKey(string2);
        if (worldGeneratorType == null) {
            worldGeneratorType = WorldGeneratorType.DEFAULT;
        }

        this.areCommandBlocksEnabled();
        this.getOpPermissionLevel();
        this.isSnooperEnabled();
        this.getNetworkCompressionThreshold();
        this.setWorldHeight(this.properties.getInt("max-build-height", 256));
        this.setWorldHeight((this.getWorldHeight() + 8) / 16 * 16);
        this.setWorldHeight(MathHelper.clamp(this.getWorldHeight(), 64, 256));
        this.properties.set("max-build-height", this.getWorldHeight());
        SkullBlockEntity.setPlayerCache(this.getGameProfileCache());
        SkullBlockEntity.setSessionService(this.getSessionService());
        GameProfileCache.setOnlineMode(this.isOnlineMode());
        LOGGER.info("Preparing level \"{}\"", this.getWorldSaveName());
        JsonObject jsonObject = new JsonObject();
        if (worldGeneratorType == WorldGeneratorType.FLAT) {
            jsonObject.addProperty("flat_world_options", string3);
        } else if (!string3.isEmpty()) {
            jsonObject = new JsonParser().parse(string3).getAsJsonObject();
        }

        this.loadWorld(this.getWorldSaveName(), this.getWorldSaveName(), m, worldGeneratorType, jsonObject);
        long o = System.nanoTime() - l;
        String string4 = String.format("%.3fs", o / 1.0E9);
        LOGGER.info("Done ({})! For help, type \"help\"", string4);
        if (this.properties.has("announce-player-achievements")) {
            this.getGameRules().set("announceAdvancements", this.properties.getBoolean("announce-player-achievements", true) ? "true" : "false", this);
            this.properties.remove("announce-player-achievements");
            this.properties.save();
        }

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
            Thread thread2 = new Thread(new ServerWatchdog(this));
            thread2.setUncaughtExceptionHandler(new net.minecraft.util.UncaughtExceptionLogger(LOGGER));
            thread2.setName("Server Watchdog");
            thread2.setDaemon(true);
            thread2.start();
        }

        Items.AIR.addToCreativeMenu(CreativeModeTab.SEARCH, DefaultedList.ofNull());
        return true;
    }

    public String getResourcePackHashFromProperties() {
        if (this.properties.has("resource-pack-hash")) {
            if (this.properties.has("resource-pack-sha1")) {
                LOGGER.warn("resource-pack-hash is deprecated and found along side resource-pack-sha1. resource-pack-hash will be ignored.");
            } else {
                LOGGER.warn("resource-pack-hash is deprecated. Please use resource-pack-sha1 instead.");
                this.properties.getString("resource-pack-sha1", this.properties.getString("resource-pack-hash", ""));
                this.properties.remove("resource-pack-hash");
            }
        }

        String string = this.properties.getString("resource-pack-sha1", "");
        if (!string.isEmpty() && !SHA1.matcher(string).matches()) {
            LOGGER.warn("Invalid sha1 for ressource-pack-sha1");
        }

        if (!this.properties.getString("resource-pack", "").isEmpty() && string.isEmpty()) {
            LOGGER.warn(
                "You specified a resource pack without providing a sha1 hash. Pack will be updated on the client only if you change the name of the pack."
            );
        }

        return string;
    }

    @Override
    public void setDefaultGameMode(GameMode gameMode) {
        super.setDefaultGameMode(gameMode);
        this.defaultGameMode = gameMode;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return this.generateStructures;
    }

    @Override
    public GameMode getDefaultGameMode() {
        return this.defaultGameMode;
    }

    @Override
    public Difficulty getDefaultDifficulty() {
        return Difficulty.byId(this.properties.getInt("difficulty", Difficulty.NORMAL.getId()));
    }

    @Override
    public boolean isHardcore() {
        return this.properties.getBoolean("hardcore", false);
    }

    @Override
    public CrashReport populateCrashReport(CrashReport crashReport) {
        crashReport = super.populateCrashReport(crashReport);
        crashReport.getSystemDetails().add("Is Modded", new CrashReportDetail<String>() {
            public String call() throws Exception {
                String string = DedicatedServer.this.getServerModName();
                return !"vanilla".equals(string) ? "Definitely; Server brand changed to '" + string + "'" : "Unknown (can't tell)";
            }
        });
        crashReport.getSystemDetails().add("Type", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return "Dedicated Server (map_server.txt)";
            }
        });
        return crashReport;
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
    public void populateSnooper(Snooper snooper) {
        snooper.putDynamic("whitelist_enabled", this.getPlayerManager().isWhitelistEnforced());
        snooper.putDynamic("whitelist_count", this.getPlayerManager().getWhitelistNames().length);
        super.populateSnooper(snooper);
    }

    @Override
    public boolean isSnooperEnabled() {
        return this.properties.getBoolean("snooper-enabled", true);
    }

    public void queueCommand(String string, CommandSourceStack commandSourceStack) {
        this.pendingCommands.add(new PendingCommand(string, commandSourceStack));
    }

    public void runPendingCommands() {
        while (!this.pendingCommands.isEmpty()) {
            PendingCommand pendingCommand = this.pendingCommands.remove(0);
            this.getCommandHandler().run(pendingCommand.source, pendingCommand.command);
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
    public boolean isPublished() {
        return true;
    }

    @Override
    public int getIntProperty(String string, int i) {
        return this.properties.getInt(string, i);
    }

    @Override
    public String getStringProperty(String string, String string2) {
        return this.properties.getString(string, string2);
    }

    public boolean getBooleanProperty(String string, boolean bl) {
        return this.properties.getBoolean(string, bl);
    }

    @Override
    public void setProperty(String string, Object object) {
        this.properties.set(string, object);
    }

    @Override
    public void saveProperties() {
        this.properties.save();
    }

    @Override
    public String getPropertiesFilePath() {
        File file = this.properties.getFile();
        return file != null ? file.getAbsolutePath() : "No settings file";
    }

    @Override
    public String getIp() {
        return this.getServerIp();
    }

    @Override
    public int getPort() {
        return this.getServerPort();
    }

    @Override
    public String getMotd() {
        return this.getServerMotd();
    }

    @Environment(EnvType.SERVER)
    public void createGui() {
        DedicatedServerGui.create(this);
        this.hasGui = true;
    }

    @Override
    public boolean publish(GameMode gameMode, boolean bl, int i) {
        return false;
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
    public int getOpPermissionLevel() {
        return this.properties.getInt("op-permission-level", 4);
    }

    @Override
    public boolean isSpawnProtected(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        if (world.dimension.getType().getId() != 0) {
            return false;
        }

        if (this.getPlayerManager().getOps().isEmpty()) {
            return false;
        }

        if (this.getPlayerManager().isOp(playerEntity.getGameProfile())) {
            return false;
        }

        if (this.getSpawnProtectionRadius() <= 0) {
            return false;
        }

        BlockPos blockPos2 = world.getSpawnPoint();
        int i = MathHelper.abs(blockPos.getX() - blockPos2.getX());
        int j = MathHelper.abs(blockPos.getZ() - blockPos2.getZ());
        int k = Math.max(i, j);
        return k <= this.getSpawnProtectionRadius();
    }

    @Override
    public boolean broadcastRconToOps() {
        return this.properties.getBoolean("broadcast-rcon-to-ops", true);
    }

    @Override
    public void setPlayerIdleTimeout(int i) {
        super.setPlayerIdleTimeout(i);
        this.properties.set("player-idle-timeout", i);
        this.saveProperties();
    }

    @Override
    public int getMaxWorldSize() {
        int i = this.properties.getInt("max-world-size", super.getMaxWorldSize());
        if (i < 1) {
            i = 1;
        } else if (i > super.getMaxWorldSize()) {
            i = super.getMaxWorldSize();
        }

        return i;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return this.properties.getBoolean("broadcast-console-to-ops", true);
    }

    protected boolean convertUsers() {
        boolean bl = false;

        for (int i = 0; !bl && i <= 2; i++) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
                this.sleep();
            }

            bl = UserConverter.convertPlayerBans(this);
        }

        boolean bl2 = false;

        for (int var7 = 0; !bl2 && var7 <= 2; var7++) {
            if (var7 > 0) {
                LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
                this.sleep();
            }

            bl2 = UserConverter.convertIpBans(this);
        }

        boolean bl3 = false;

        for (int var8 = 0; !bl3 && var8 <= 2; var8++) {
            if (var8 > 0) {
                LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
                this.sleep();
            }

            bl3 = UserConverter.convertOps(this);
        }

        boolean bl4 = false;

        for (int var9 = 0; !bl4 && var9 <= 2; var9++) {
            if (var9 > 0) {
                LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
                this.sleep();
            }

            bl4 = UserConverter.convertWhitelist(this);
        }

        boolean bl5 = false;

        for (int var10 = 0; !bl5 && var10 <= 2; var10++) {
            if (var10 > 0) {
                LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
                this.sleep();
            }

            bl5 = UserConverter.convertPlayers(this, this.properties);
        }

        return bl || bl2 || bl3 || bl4 || bl5;
    }

    @Override
    public int getNetworkCompressionThreshold() {
        return this.properties.getInt("network-compression-threshold", super.getNetworkCompressionThreshold());
    }

    public long getMaxTickTime() {
        return this.properties.getOrDefault("max-tick-time", TimeUnit.MINUTES.toMillis(1L));
    }

    private void sleep() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException interruptedException) {
        }
    }

    @Override
    public String runRconCommand(String string) {
        this.console.destroy();
        this.getCommandHandler().run(this.console.createCommandSourceStack(), string);
        return this.console.getTextAsString();
    }

    @Override
    public String getPlugins() {
        return "";
    }
}

