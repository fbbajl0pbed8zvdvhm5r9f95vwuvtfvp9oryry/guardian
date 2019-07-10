package net.minecraft.server.dedicated;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.datafixers.DataFixer;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Items;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.Console;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.UserConverter;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;
import net.minecraft.server.rcon.QueryResponseHandler;
import net.minecraft.server.rcon.RconServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.unmapped.C_4487387;
import net.minecraft.unmapped.C_5804195;
import net.minecraft.unmapped.C_7217989;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DedicatedServer extends MinecraftServer implements DedicatedServerAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
    private final List<PendingCommand> pendingCommands = Collections.synchronizedList(Lists.newArrayList());
    private QueryResponseHandler queryResponseHandler;
    private final Console console;
    private RconServer rconServer;
    private final C_5804195 f_4697789;
    private GameMode defaultGameMode;
    @Nullable
    private DedicatedServerGui f_2982344;

    public DedicatedServer(
        File file,
        C_5804195 c_5804195,
        DataFixer dataFixer,
        YggdrasilAuthenticationService yggdrasilAuthenticationService,
        MinecraftSessionService minecraftSessionService,
        GameProfileRepository gameProfileRepository,
        GameProfileCache gameProfileCache,
        C_4487387 c_4487387,
        String string
    ) {
        super(
            file,
            Proxy.NO_PROXY,
            dataFixer,
            new CommandManager(true),
            yggdrasilAuthenticationService,
            minecraftSessionService,
            gameProfileRepository,
            gameProfileCache,
            c_4487387,
            string
        );
        this.f_4697789 = c_5804195;
        this.console = new Console(this);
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
    public boolean init() throws IOException {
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
        LOGGER.info("Starting minecraft server version " + SharedConstants.m_0171173().getName());
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        LOGGER.info("Loading properties");
        C_7217989 c_7217989 = this.f_4697789.m_3201597();
        if (this.isSingleplayer()) {
            this.setServerIp("127.0.0.1");
        } else {
            this.setOnlineMode(c_7217989.f_7857009);
            this.setPreventProxyConnections(c_7217989.f_3438127);
            this.setServerIp(c_7217989.f_5576790);
        }

        this.setSpawnAnimals(c_7217989.f_2709014);
        this.setSpawnNpcs(c_7217989.f_1502920);
        this.setPvpEnabled(c_7217989.f_5781204);
        this.setFlightEnabled(c_7217989.f_0512351);
        this.setResourcePack(c_7217989.f_7413122, this.getResourcePackHashFromProperties());
        this.setMotd(c_7217989.f_7713064);
        this.setForceGameMode(c_7217989.f_9329588);
        super.setPlayerIdleTimeout(c_7217989.f_7568242.get());
        this.setEnforceWhitelist(c_7217989.f_3657132);
        this.defaultGameMode = c_7217989.f_0834337;
        LOGGER.info("Default game type: {}", this.defaultGameMode);
        InetAddress inetAddress = null;
        if (!this.getServerIp().isEmpty()) {
            inetAddress = InetAddress.getByName(this.getServerIp());
        }

        if (this.getServerPort() < 0) {
            this.setServerPort(c_7217989.f_4623113);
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

        if (!UserConverter.areUsersConverted(this)) {
            return false;
        }

        this.setPlayerManager(new DedicatedPlayerManager(this));
        long l = Utils.getTimeNanos();
        String string = c_7217989.f_1404981;
        String string2 = c_7217989.f_6585886;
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

        WorldGeneratorType worldGeneratorType = c_7217989.f_0231995;
        this.setWorldHeight(c_7217989.f_8852294);
        SkullBlockEntity.setPlayerCache(this.getGameProfileCache());
        SkullBlockEntity.setSessionService(this.getSessionService());
        GameProfileCache.setOnlineMode(this.isOnlineMode());
        LOGGER.info("Preparing level \"{}\"", this.getWorldSaveName());
        JsonObject jsonObject = new JsonObject();
        if (worldGeneratorType == WorldGeneratorType.FLAT) {
            jsonObject.addProperty("flat_world_options", string2);
        } else if (!string2.isEmpty()) {
            jsonObject = JsonUtils.getJsonObject(string2);
        }

        this.loadWorld(this.getWorldSaveName(), this.getWorldSaveName(), m, worldGeneratorType, jsonObject);
        long o = Utils.getTimeNanos() - l;
        String string3 = String.format(Locale.ROOT, "%.3fs", o / 1.0E9);
        LOGGER.info("Done ({})! For help, type \"help\"", string3);
        if (c_7217989.f_2582513 != null) {
            this.getGameRules().get(GameRules.ANNOUNCE_ADVANCEMENTS).set(c_7217989.f_2582513, this);
        }

        if (c_7217989.f_7264373) {
            LOGGER.info("Starting GS4 status listener");
            this.queryResponseHandler = new QueryResponseHandler(this);
            this.queryResponseHandler.start();
        }

        if (c_7217989.f_4511096) {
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
        C_7217989 c_7217989 = this.f_4697789.m_3201597();
        String string;
        if (!c_7217989.f_3483270.isEmpty()) {
            string = c_7217989.f_3483270;
            if (!Strings.isNullOrEmpty(c_7217989.f_6974953)) {
                LOGGER.warn("resource-pack-hash is deprecated and found along side resource-pack-sha1. resource-pack-hash will be ignored.");
            }
        } else if (!Strings.isNullOrEmpty(c_7217989.f_6974953)) {
            LOGGER.warn("resource-pack-hash is deprecated. Please use resource-pack-sha1 instead.");
            string = c_7217989.f_6974953;
        } else {
            string = "";
        }

        if (!string.isEmpty() && !SHA1.matcher(string).matches()) {
            LOGGER.warn("Invalid sha1 for ressource-pack-sha1");
        }

        if (!c_7217989.f_7413122.isEmpty() && string.isEmpty()) {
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
    public C_7217989 m_0987704() {
        return this.f_4697789.m_3201597();
    }

    @Override
    public boolean shouldGenerateStructures() {
        return this.m_0987704().f_7216400;
    }

    @Override
    public GameMode getDefaultGameMode() {
        return this.defaultGameMode;
    }

    @Override
    public Difficulty getDefaultDifficulty() {
        return this.m_0987704().f_2431137;
    }

    @Override
    public boolean isHardcore() {
        return this.m_0987704().f_6928532;
    }

    @Override
    public CrashReport populateCrashReport(CrashReport crashReport) {
        crashReport = super.populateCrashReport(crashReport);
        crashReport.getSystemDetails().add("Is Modded", () -> {
            String string = this.getServerModName();
            return !"vanilla".equals(string) ? "Definitely; Server brand changed to '" + string + "'" : "Unknown (can't tell)";
        });
        crashReport.getSystemDetails().add("Type", () -> "Dedicated Server (map_server.txt)");
        return crashReport;
    }

    @Override
    public void exit() {
        if (this.f_2982344 != null) {
            this.f_2982344.m_7772937();
        }

        if (this.rconServer != null) {
            this.rconServer.m_7754776();
        }

        if (this.queryResponseHandler != null) {
            this.queryResponseHandler.m_7754776();
        }
    }

    @Override
    public void tickWorlds(BooleanSupplier booleanSupplier) {
        super.tickWorlds(booleanSupplier);
        this.runPendingCommands();
    }

    @Override
    public boolean isNetherAllowed() {
        return this.m_0987704().f_2925962;
    }

    @Override
    public boolean isMonsterSpawningEnabled() {
        return this.m_0987704().f_2659193;
    }

    @Override
    public void populateSnooper(Snooper snooper) {
        snooper.putDynamic("whitelist_enabled", this.getPlayerManager().isWhitelistEnforced());
        snooper.putDynamic("whitelist_count", this.getPlayerManager().getWhitelistNames().length);
        super.populateSnooper(snooper);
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
        return this.m_0987704().f_4248181;
    }

    public DedicatedPlayerManager getPlayerManager() {
        return (DedicatedPlayerManager)super.getPlayerManager();
    }

    @Override
    public boolean isPublished() {
        return true;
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

    public void createGui() {
        if (this.f_2982344 == null) {
            this.f_2982344 = DedicatedServerGui.create(this);
        }
    }

    @Override
    public boolean hasGui() {
        return this.f_2982344 != null;
    }

    @Override
    public boolean publish(GameMode gameMode, boolean bl, int i) {
        return false;
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return this.m_0987704().f_3987028;
    }

    @Override
    public int getSpawnProtectionRadius() {
        return this.m_0987704().f_1068398;
    }

    @Override
    public boolean isSpawnProtected(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        if (world.dimension.getType() != DimensionType.OVERWORLD) {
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
    public int getOpPermissionLevel() {
        return this.m_0987704().f_2700040;
    }

    @Override
    public int m_7307006() {
        return this.m_0987704().f_3508222;
    }

    @Override
    public void setPlayerIdleTimeout(int i) {
        super.setPlayerIdleTimeout(i);
        this.f_4697789.m_8326920(c_7217989 -> c_7217989.f_7568242.m_8169709(i));
    }

    @Override
    public boolean broadcastRconToOps() {
        return this.m_0987704().f_0995523;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return this.m_0987704().f_1480326;
    }

    @Override
    public int getMaxWorldSize() {
        return this.m_0987704().f_0337427;
    }

    @Override
    public int getNetworkCompressionThreshold() {
        return this.m_0987704().f_3621517;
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

            bl5 = UserConverter.convertPlayers(this);
        }

        return bl || bl2 || bl3 || bl4 || bl5;
    }

    private void sleep() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException interruptedException) {
        }
    }

    public long getMaxTickTime() {
        return this.m_0987704().f_9488544;
    }

    @Override
    public String getPlugins() {
        return "";
    }

    @Override
    public String runRconCommand(String string) {
        this.console.destroy();
        this.executeBlocking(() -> this.getCommandHandler().run(this.console.createCommandSourceStack(), string));
        return this.console.getTextAsString();
    }

    public void m_0341894(boolean bl) {
        this.f_4697789.m_8326920(c_7217989 -> c_7217989.f_8826001.m_8169709(bl));
    }

    @Override
    public void shutdown() {
        super.shutdown();
        Utils.m_6400847();
    }

    @Override
    public boolean m_2388199(GameProfile gameProfile) {
        return false;
    }
}

