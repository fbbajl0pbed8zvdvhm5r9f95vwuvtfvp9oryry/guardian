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
import net.minecraft.unmapped.C_41635789;
import net.minecraft.unmapped.C_74804493;
import net.minecraft.unmapped.C_88680675;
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
    private final C_74804493 f_92224744;
    private GameMode defaultGameMode;
    @Nullable
    private DedicatedServerGui f_22509722;

    public DedicatedServer(
        File file,
        C_74804493 c_74804493,
        DataFixer dataFixer,
        YggdrasilAuthenticationService yggdrasilAuthenticationService,
        MinecraftSessionService minecraftSessionService,
        GameProfileRepository gameProfileRepository,
        GameProfileCache gameProfileCache,
        C_88680675 c_88680675,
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
            c_88680675,
            string
        );
        this.f_92224744 = c_74804493;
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
        LOGGER.info("Starting minecraft server version " + SharedConstants.m_66841122().getName());
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        LOGGER.info("Loading properties");
        C_41635789 c_41635789 = this.f_92224744.m_90750633();
        if (this.isSingleplayer()) {
            this.setServerIp("127.0.0.1");
        } else {
            this.setOnlineMode(c_41635789.f_53930961);
            this.setPreventProxyConnections(c_41635789.f_56650703);
            this.setServerIp(c_41635789.f_26074420);
        }

        this.setSpawnAnimals(c_41635789.f_86376858);
        this.setSpawnNpcs(c_41635789.f_91002266);
        this.setPvpEnabled(c_41635789.f_51020374);
        this.setFlightEnabled(c_41635789.f_53682610);
        this.setResourcePack(c_41635789.f_13358273, this.getResourcePackHashFromProperties());
        this.setMotd(c_41635789.f_74004995);
        this.setForceGameMode(c_41635789.f_73633319);
        super.setPlayerIdleTimeout(c_41635789.f_65259950.get());
        this.setEnforceWhitelist(c_41635789.f_04285361);
        this.defaultGameMode = c_41635789.f_71996969;
        LOGGER.info("Default game type: {}", this.defaultGameMode);
        InetAddress inetAddress = null;
        if (!this.getServerIp().isEmpty()) {
            inetAddress = InetAddress.getByName(this.getServerIp());
        }

        if (this.getServerPort() < 0) {
            this.setServerPort(c_41635789.f_20928170);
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
        String string = c_41635789.f_72742134;
        String string2 = c_41635789.f_64973829;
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

        WorldGeneratorType worldGeneratorType = c_41635789.f_59995699;
        this.setWorldHeight(c_41635789.f_37733870);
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
        if (c_41635789.f_91382604 != null) {
            this.getGameRules().get(GameRules.ANNOUNCE_ADVANCEMENTS).set(c_41635789.f_91382604, this);
        }

        if (c_41635789.f_73544628) {
            LOGGER.info("Starting GS4 status listener");
            this.queryResponseHandler = new QueryResponseHandler(this);
            this.queryResponseHandler.start();
        }

        if (c_41635789.f_87524007) {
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
        C_41635789 c_41635789 = this.f_92224744.m_90750633();
        String string;
        if (!c_41635789.f_21673735.isEmpty()) {
            string = c_41635789.f_21673735;
            if (!Strings.isNullOrEmpty(c_41635789.f_06901680)) {
                LOGGER.warn("resource-pack-hash is deprecated and found along side resource-pack-sha1. resource-pack-hash will be ignored.");
            }
        } else if (!Strings.isNullOrEmpty(c_41635789.f_06901680)) {
            LOGGER.warn("resource-pack-hash is deprecated. Please use resource-pack-sha1 instead.");
            string = c_41635789.f_06901680;
        } else {
            string = "";
        }

        if (!string.isEmpty() && !SHA1.matcher(string).matches()) {
            LOGGER.warn("Invalid sha1 for ressource-pack-sha1");
        }

        if (!c_41635789.f_13358273.isEmpty() && string.isEmpty()) {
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
    public C_41635789 m_90008518() {
        return this.f_92224744.m_90750633();
    }

    @Override
    public boolean shouldGenerateStructures() {
        return this.m_90008518().f_85289352;
    }

    @Override
    public GameMode getDefaultGameMode() {
        return this.defaultGameMode;
    }

    @Override
    public Difficulty getDefaultDifficulty() {
        return this.m_90008518().f_01573625;
    }

    @Override
    public boolean isHardcore() {
        return this.m_90008518().f_81412754;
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
        if (this.f_22509722 != null) {
            this.f_22509722.m_22576446();
        }

        if (this.rconServer != null) {
            this.rconServer.m_34716533();
        }

        if (this.queryResponseHandler != null) {
            this.queryResponseHandler.m_34716533();
        }
    }

    @Override
    public void tickWorlds(BooleanSupplier booleanSupplier) {
        super.tickWorlds(booleanSupplier);
        this.runPendingCommands();
    }

    @Override
    public boolean isNetherAllowed() {
        return this.m_90008518().f_95894191;
    }

    @Override
    public boolean isMonsterSpawningEnabled() {
        return this.m_90008518().f_31541881;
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
        return this.m_90008518().f_01520235;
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
        if (this.f_22509722 == null) {
            this.f_22509722 = DedicatedServerGui.create(this);
        }
    }

    @Override
    public boolean hasGui() {
        return this.f_22509722 != null;
    }

    @Override
    public boolean publish(GameMode gameMode, boolean bl, int i) {
        return false;
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return this.m_90008518().f_82336954;
    }

    @Override
    public int getSpawnProtectionRadius() {
        return this.m_90008518().f_03966625;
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
        return this.m_90008518().f_86859146;
    }

    @Override
    public int m_80724457() {
        return this.m_90008518().f_12783533;
    }

    @Override
    public void setPlayerIdleTimeout(int i) {
        super.setPlayerIdleTimeout(i);
        this.f_92224744.m_98185227(c_41635789 -> c_41635789.f_65259950.m_14750434(i));
    }

    @Override
    public boolean broadcastRconToOps() {
        return this.m_90008518().f_22614349;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return this.m_90008518().f_66447764;
    }

    @Override
    public int getMaxWorldSize() {
        return this.m_90008518().f_47522989;
    }

    @Override
    public int getNetworkCompressionThreshold() {
        return this.m_90008518().f_90244978;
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
        return this.m_90008518().f_99537136;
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

    public void m_81709437(boolean bl) {
        this.f_92224744.m_98185227(c_41635789 -> c_41635789.f_85256598.m_14750434(bl));
    }

    @Override
    public void shutdown() {
        super.shutdown();
        Utils.m_29048105();
    }

    @Override
    public boolean m_98789226(GameProfile gameProfile) {
        return false;
    }
}

