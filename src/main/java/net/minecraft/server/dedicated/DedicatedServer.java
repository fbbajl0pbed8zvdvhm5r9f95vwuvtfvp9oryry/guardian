package net.minecraft.server.dedicated;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.ConsoleInput;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.gui.MinecraftServerGui;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.server.rcon.RconConsoleSource;
import net.minecraft.server.rcon.thread.QueryThreadGs4;
import net.minecraft.server.rcon.thread.RconThread;
import net.minecraft.util.Crypt;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.monitoring.jmx.MinecraftServerStatistics;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Snooper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelType;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.ChunkGeneratorProvider;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DedicatedServer extends MinecraftServer implements ServerInterface {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
    private final List<ConsoleInput> consoleInput = Collections.synchronizedList(Lists.newArrayList());
    private QueryThreadGs4 queryThreadGs4;
    private final RconConsoleSource rconConsoleSource;
    private RconThread rconThread;
    private final DedicatedServerSettings settings;
    private GameType gameType;
    @Nullable
    private MinecraftServerGui gui;

    public DedicatedServer(LevelStorageSource.LevelStorageAccess levelStorageAccess, DedicatedServerSettings dedicatedServerSettings, DataFixer dataFixer, MinecraftSessionService minecraftSessionService, GameProfileRepository gameProfileRepository, GameProfileCache gameProfileCache, ChunkProgressListenerFactory chunkProgressListenerFactory) {
        super(levelStorageAccess, Proxy.NO_PROXY, dataFixer, new Commands(true), minecraftSessionService, gameProfileRepository, gameProfileCache, chunkProgressListenerFactory);
        this.settings = dedicatedServerSettings;
        this.rconConsoleSource = new RconConsoleSource(this);
        Thread var10001 = new Thread("Server Infinisleeper") {
            {
                this.setDaemon(true);
                this.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(DedicatedServer.LOGGER));
                this.start();
            }

            public void run() {
                while(true) {
                    try {
                        Thread.sleep(2147483647L);
                    } catch (InterruptedException var2) {
                    }
                }
            }
        };
    }

    public boolean initServer() throws IOException {
        Thread thread = new Thread("Server console handler") {
            public void run() {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

                String string;
                try {
                    while(!DedicatedServer.this.isStopped() && DedicatedServer.this.isRunning() && (string = bufferedReader.readLine()) != null) {
                        DedicatedServer.this.handleConsoleInput(string, DedicatedServer.this.createCommandSourceStack());
                    }
                } catch (IOException var4) {
                    DedicatedServer.LOGGER.error((String)"Exception handling console input", (Throwable)var4);
                }

            }
        };
        thread.setDaemon(true);
        thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
        thread.start();
        LOGGER.info("Starting minecraft server version " + SharedConstants.getCurrentVersion().getName());
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        LOGGER.info("Loading properties");
        DedicatedServerProperties dedicatedServerProperties = this.settings.getProperties();
        if (this.isSingleplayer()) {
            this.setLocalIp("127.0.0.1");
        } else {
            this.setUsesAuthentication(dedicatedServerProperties.onlineMode);
            this.setPreventProxyConnections(dedicatedServerProperties.preventProxyConnections);
            this.setLocalIp(dedicatedServerProperties.serverIp);
        }

        this.setAnimals(dedicatedServerProperties.spawnAnimals);
        this.setNpcsEnabled(dedicatedServerProperties.spawnNpcs);
        this.setPvpAllowed(dedicatedServerProperties.pvp);
        this.setFlightAllowed(dedicatedServerProperties.allowFlight);
        this.setResourcePack(dedicatedServerProperties.resourcePack, this.getPackHash());
        this.setMotd(dedicatedServerProperties.motd);
        this.setForceGameType(dedicatedServerProperties.forceGameMode);
        super.setPlayerIdleTimeout((Integer)dedicatedServerProperties.playerIdleTimeout.get());
        this.setEnforceWhitelist(dedicatedServerProperties.enforceWhitelist);
        this.gameType = dedicatedServerProperties.gamemode;
        LOGGER.info((String)"Default game type: {}", (Object)this.gameType);
        InetAddress inetAddress = null;
        if (!this.getLocalIp().isEmpty()) {
            inetAddress = InetAddress.getByName(this.getLocalIp());
        }

        if (this.getPort() < 0) {
            this.setPort(dedicatedServerProperties.serverPort);
        }

        LOGGER.info("Generating keypair");
        this.setKeyPair(Crypt.generateKeyPair());
        LOGGER.info((String)"Starting Minecraft server on {}:{}", (Object)(this.getLocalIp().isEmpty() ? "*" : this.getLocalIp()), (Object)this.getPort());

        try {
            this.getConnection().startTcpServerListener(inetAddress, this.getPort());
        } catch (IOException var18) {
            LOGGER.warn("**** FAILED TO BIND TO PORT!");
            LOGGER.warn((String)"The exception was: {}", (Object)var18.toString());
            LOGGER.warn("Perhaps a server is already running on that port?");
            return false;
        }

        if (!this.usesAuthentication()) {
            LOGGER.warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
            LOGGER.warn("The server will make no attempt to authenticate usernames. Beware.");
            LOGGER.warn("While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose.");
            LOGGER.warn("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
        }

        if (this.convertOldUsers()) {
            this.getProfileCache().save();
        }

        if (!OldUsersConverter.serverReadyAfterUserconversion(this)) {
            return false;
        } else {
            this.setPlayerList(new DedicatedPlayerList(this));
            long l = Util.getNanos();
            String string = dedicatedServerProperties.levelSeed;
            String string2 = dedicatedServerProperties.generatorSettings;
            long m = (new Random()).nextLong();
            if (!string.isEmpty()) {
                try {
                    long n = Long.parseLong(string);
                    if (n != 0L) {
                        m = n;
                    }
                } catch (NumberFormatException var17) {
                    m = (long)string.hashCode();
                }
            }

            LevelType levelType = dedicatedServerProperties.levelType;
            this.setMaxBuildHeight(dedicatedServerProperties.maxBuildHeight);
            SkullBlockEntity.setProfileCache(this.getProfileCache());
            SkullBlockEntity.setSessionService(this.getSessionService());
            GameProfileCache.setUsesAuthentication(this.usesAuthentication());
            LOGGER.info((String)"Preparing level \"{}\"", (Object)this.getLevelIdName());
            JsonObject jsonObject = !string2.isEmpty() ? GsonHelper.parse(string2) : new JsonObject();
            ChunkGeneratorProvider chunkGeneratorProvider = levelType.createProvider(new Dynamic(JsonOps.INSTANCE, jsonObject));
            this.loadLevel(this.storageSource.getLevelId(), m, chunkGeneratorProvider);
            long o = Util.getNanos() - l;
            String string3 = String.format(Locale.ROOT, "%.3fs", (double)o / 1.0E9);
            LOGGER.info((String)"Done ({})! For help, type \"help\"", (Object)string3);
            if (dedicatedServerProperties.announcePlayerAchievements != null) {
                ((GameRules.BooleanValue)this.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)).set(dedicatedServerProperties.announcePlayerAchievements, this);
            }

            if (dedicatedServerProperties.enableQuery) {
                LOGGER.info("Starting GS4 status listener");
                this.queryThreadGs4 = new QueryThreadGs4(this);
                this.queryThreadGs4.start();
            }

            if (dedicatedServerProperties.enableRcon) {
                LOGGER.info("Starting remote control listener");
                this.rconThread = new RconThread(this);
                this.rconThread.start();
            }

            if (this.getMaxTickLength() > 0L) {
                Thread thread2 = new Thread(new ServerWatchdog(this));
                thread2.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(LOGGER));
                thread2.setName("Server Watchdog");
                thread2.setDaemon(true);
                thread2.start();
            }

            Items.AIR.fillItemCategory(CreativeModeTab.TAB_SEARCH, NonNullList.create());
            if (dedicatedServerProperties.enableJmxMonitoring) {
                MinecraftServerStatistics.registerJmxMonitoring(this);
            }

            return true;
        }
    }

    public String getPackHash() {
        DedicatedServerProperties dedicatedServerProperties = this.settings.getProperties();
        String string3;
        if (!dedicatedServerProperties.resourcePackSha1.isEmpty()) {
            string3 = dedicatedServerProperties.resourcePackSha1;
            if (!Strings.isNullOrEmpty(dedicatedServerProperties.resourcePackHash)) {
                LOGGER.warn("resource-pack-hash is deprecated and found along side resource-pack-sha1. resource-pack-hash will be ignored.");
            }
        } else if (!Strings.isNullOrEmpty(dedicatedServerProperties.resourcePackHash)) {
            LOGGER.warn("resource-pack-hash is deprecated. Please use resource-pack-sha1 instead.");
            string3 = dedicatedServerProperties.resourcePackHash;
        } else {
            string3 = "";
        }

        if (!string3.isEmpty() && !SHA1.matcher(string3).matches()) {
            LOGGER.warn("Invalid sha1 for ressource-pack-sha1");
        }

        if (!dedicatedServerProperties.resourcePack.isEmpty() && string3.isEmpty()) {
            LOGGER.warn("You specified a resource pack without providing a sha1 hash. Pack will be updated on the client only if you change the name of the pack.");
        }

        return string3;
    }

    public void setDefaultGameMode(GameType gameType) {
        super.setDefaultGameMode(gameType);
        this.gameType = gameType;
    }

    public DedicatedServerProperties getProperties() {
        return this.settings.getProperties();
    }

    public boolean canGenerateStructures() {
        return this.getProperties().generateStructures;
    }

    public GameType getDefaultGameType() {
        return this.gameType;
    }

    public Difficulty getDefaultDifficulty() {
        return this.getProperties().difficulty;
    }

    public boolean isHardcore() {
        return this.getProperties().hardcore;
    }

    public CrashReport fillReport(CrashReport crashReport) {
        crashReport = super.fillReport(crashReport);
        crashReport.getSystemDetails().setDetail("Is Modded", () -> {
            return (String)this.getModdedStatus().orElse("Unknown (can't tell)");
        });
        crashReport.getSystemDetails().setDetail("Type", () -> {
            return "Dedicated Server (map_server.txt)";
        });
        return crashReport;
    }

    public Optional<String> getModdedStatus() {
        String string = this.getServerModName();
        return !"vanilla".equals(string) ? Optional.of("Definitely; Server brand changed to '" + string + "'") : Optional.empty();
    }

    public void onServerExit() {
        if (this.gui != null) {
            this.gui.close();
        }

        if (this.rconThread != null) {
            this.rconThread.stop();
        }

        if (this.queryThreadGs4 != null) {
            this.queryThreadGs4.stop();
        }

    }

    public void tickChildren(BooleanSupplier booleanSupplier) {
        super.tickChildren(booleanSupplier);
        this.handleConsoleInputs();
    }

    public boolean isNetherEnabled() {
        return this.getProperties().allowNether;
    }

    public boolean getSpawnMonsters() {
        return this.getProperties().spawnMonsters;
    }

    public void populateSnooper(Snooper snooper) {
        snooper.setDynamicData("whitelist_enabled", this.getPlayerList().isUsingWhitelist());
        snooper.setDynamicData("whitelist_count", this.getPlayerList().getWhiteListNames().length);
        super.populateSnooper(snooper);
    }

    public void handleConsoleInput(String string, CommandSourceStack commandSourceStack) {
        this.consoleInput.add(new ConsoleInput(string, commandSourceStack));
    }

    public void handleConsoleInputs() {
        while(!this.consoleInput.isEmpty()) {
            ConsoleInput consoleInput = (ConsoleInput)this.consoleInput.remove(0);
            this.getCommands().performCommand(consoleInput.source, consoleInput.msg);
        }

    }

    public boolean isDedicatedServer() {
        return true;
    }

    public boolean isEpollEnabled() {
        return this.getProperties().useNativeTransport;
    }

    public DedicatedPlayerList getPlayerList() {
        return (DedicatedPlayerList)super.getPlayerList();
    }

    public boolean isPublished() {
        return true;
    }

    public String getServerIp() {
        return this.getLocalIp();
    }

    public int getServerPort() {
        return this.getPort();
    }

    public String getServerName() {
        return this.getMotd();
    }

    public void showGui() {
        if (this.gui == null) {
            this.gui = MinecraftServerGui.showFrameFor(this);
        }

    }

    public boolean hasGui() {
        return this.gui != null;
    }

    public boolean publishServer(GameType gameType, boolean bl, int i) {
        return false;
    }

    public boolean isCommandBlockEnabled() {
        return this.getProperties().enableCommandBlock;
    }

    public int getSpawnProtectionRadius() {
        return this.getProperties().spawnProtection;
    }

    public boolean isUnderSpawnProtection(Level level, BlockPos blockPos, Player player) {
        if (level.dimension.getType() != DimensionType.OVERWORLD) {
            return false;
        } else if (this.getPlayerList().getOps().isEmpty()) {
            return false;
        } else if (this.getPlayerList().isOp(player.getGameProfile())) {
            return false;
        } else if (this.getSpawnProtectionRadius() <= 0) {
            return false;
        } else {
            BlockPos blockPos2 = level.getSharedSpawnPos();
            int i = Mth.abs(blockPos.getX() - blockPos2.getX());
            int j = Mth.abs(blockPos.getZ() - blockPos2.getZ());
            int k = Math.max(i, j);
            return k <= this.getSpawnProtectionRadius();
        }
    }

    public int getOperatorUserPermissionLevel() {
        return this.getProperties().opPermissionLevel;
    }

    public int getFunctionCompilationLevel() {
        return this.getProperties().functionPermissionLevel;
    }

    public void setPlayerIdleTimeout(int i) {
        super.setPlayerIdleTimeout(i);
        this.settings.update((dedicatedServerProperties) -> {
            return (DedicatedServerProperties)dedicatedServerProperties.playerIdleTimeout.update(i);
        });
    }

    public boolean shouldRconBroadcast() {
        return this.getProperties().broadcastRconToOps;
    }

    public boolean shouldInformAdmins() {
        return this.getProperties().broadcastConsoleToOps;
    }

    public int getAbsoluteMaxWorldSize() {
        return this.getProperties().maxWorldSize;
    }

    public int getCompressionThreshold() {
        return this.getProperties().networkCompressionThreshold;
    }

    protected boolean convertOldUsers() {
        boolean bl = false;

        int i;
        for(i = 0; !bl && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
                this.waitForRetry();
            }

            bl = OldUsersConverter.convertUserBanlist(this);
        }

        boolean bl2 = false;

        for(i = 0; !bl2 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
                this.waitForRetry();
            }

            bl2 = OldUsersConverter.convertIpBanlist(this);
        }

        boolean bl3 = false;

        for(i = 0; !bl3 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
                this.waitForRetry();
            }

            bl3 = OldUsersConverter.convertOpsList(this);
        }

        boolean bl4 = false;

        for(i = 0; !bl4 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
                this.waitForRetry();
            }

            bl4 = OldUsersConverter.convertWhiteList(this);
        }

        boolean bl5 = false;

        for(i = 0; !bl5 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
                this.waitForRetry();
            }

            bl5 = OldUsersConverter.convertPlayers(this);
        }

        return bl || bl2 || bl3 || bl4 || bl5;
    }

    private void waitForRetry() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException var2) {
        }
    }

    public long getMaxTickLength() {
        return this.getProperties().maxTickTime;
    }

    public String getPluginNames() {
        return "";
    }

    public String runCommand(String string) {
        this.rconConsoleSource.prepareForCommand();
        this.executeBlocking(() -> {
            this.getCommands().performCommand(this.rconConsoleSource.createCommandSourceStack(), string);
        });
        return this.rconConsoleSource.getCommandResponse();
    }

    public void storeUsingWhiteList(boolean bl) {
        this.settings.update((dedicatedServerProperties) -> {
            return (DedicatedServerProperties)dedicatedServerProperties.whiteList.update(bl);
        });
    }

    public void stopServer() {
        super.stopServer();
        Util.shutdownBackgroundExecutor();
    }

    public boolean isSingleplayerOwner(GameProfile gameProfile) {
        return false;
    }

    public String getLevelIdName() {
        return this.storageSource.getLevelId();
    }

    public boolean forceSynchronousWrites() {
        return this.settings.getProperties().syncChunkWrites;
    }
}

