package net.minecraft.server;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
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
import net.minecraft.Bootstrap;
import net.minecraft.class_2082;
import net.minecraft.class_2085;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.CommandRegistryProvider;
import net.minecraft.server.command.Console;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldManager;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Tickable;
import net.minecraft.util.UserCache;
import net.minecraft.util.class_737;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.provider.server.PlayerCountProvider;
import net.minecraft.util.crash.provider.server.ProfilerLocationProvider;
import net.minecraft.util.crash.provider.server.ServerVec3dPoolSizeProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.snooper.Snoopable;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.DemoServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.MultiServerWorld;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.World;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.AnvilLevelStorage;
import net.minecraft.world.level.storage.LevelStorageAccess;
import net.minecraft.world.level.storage.WorldSaveException;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MinecraftServer implements CommandSource, Runnable, Snoopable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final File USER_CACHE_FILE = new File("usercache.json");
    private static MinecraftServer instance;
    private final LevelStorageAccess saveStorage;
    private final Snooper snooper = new Snooper("server", this, getTimeMillis());
    private final File gameDir;
    private final List tickables = new ArrayList();
    private final CommandRegistryProvider provider;
    public final Profiler profiler = new Profiler();
    private final ServerNetworkIo networkIo;
    private final ServerMetadata serverMetadata = new ServerMetadata();
    private final Random random = new Random();
    @Environment(EnvType.SERVER)
    private String serverIp;
    public ServerWorld[] worlds;
    private int serverPort = -1;
    private boolean running = true;
    private PlayerManager playerManager;
    private int ticks;
    private boolean stopped;
    public String progressType;
    protected final Proxy proxy;
    private boolean onlineMode;
    public int progress;
    private boolean spawnNpcs;
    private boolean spawnAnimals;
    private boolean flightEnabled;
    private boolean pvpEnabled;
    private int worldHeight;
    private String motd;
    public final long[] lastTickLengths;
    private int playerIdleTimeout = 0;
    private KeyPair keyPair;
    public long[][] field_3858;
    private String levelName;
    private String userName;
    @Environment(EnvType.CLIENT)
    private String displayName;
    private boolean demo;
    private boolean forceWorldUpgrade;
    private boolean shouldResetWorld;
    private String resourcePackUrl;
    private boolean loading;
    private long lastWarnTime;
    private String serverOperation;
    private boolean profiling;
    private boolean forceGameMode;
    private final YggdrasilAuthenticationService authService;
    private final MinecraftSessionService sessionService;
    private long lastPlayerSampleUpdate;
    private final GameProfileRepository gameProfileRepo;
    private final UserCache userCache;

    public MinecraftServer(File var1, Proxy var2) {
        this.lastTickLengths = new long[100];
        this.resourcePackUrl = "";
        this.lastPlayerSampleUpdate = 0L;
        this.userCache = new UserCache(this, USER_CACHE_FILE);
        instance = this;
        this.proxy = var2;
        this.gameDir = var1;
        this.networkIo = new ServerNetworkIo(this);
        this.provider = new CommandManager();
        this.saveStorage = new AnvilLevelStorage(var1);
        this.authService = new YggdrasilAuthenticationService(var2, UUID.randomUUID().toString());
        this.sessionService = this.authService.createMinecraftSessionService();
        this.gameProfileRepo = this.authService.createProfileRepository();
    }

    protected abstract boolean setupServer();

    protected void upgradeWorld(String var1) {
        if (this.getSaveStorage().needsConversion(var1)) {
            LOGGER.info("Converting map!");
            this.setServerOperation("menu.convertingLevel");
            this.getSaveStorage().convert(var1, new class_737(this));
        }
    }

    protected synchronized void setServerOperation(String var1) {
        this.serverOperation = var1;
    }

    @Environment(EnvType.CLIENT)
    public synchronized String getServerOperation() {
        return this.serverOperation;
    }

    protected void setupWorld(String var1, String var2, long var3, LevelGeneratorType var5, String var6) {
        this.upgradeWorld(var1);
        this.setServerOperation("menu.loadingLevel");
        this.worlds = new ServerWorld[3];
        this.field_3858 = new long[this.worlds.length][100];
        SaveHandler var7 = this.saveStorage.createSaveHandler(var1, true);
        LevelProperties var9 = var7.getLevelProperties();
        LevelInfo var8;
        if (var9 == null) {
            var8 = new LevelInfo(var3, this.method_3026(), this.shouldGenerateStructures(), this.isHardcore(), var5);
            var8.setGeneratorOptions(var6);
        } else {
            var8 = new LevelInfo(var9);
        }

        if (this.forceWorldUpgrade) {
            var8.setBonusChest();
        }

        for (int var10 = 0; var10 < this.worlds.length; var10++) {
            byte var11 = 0;
            if (var10 == 1) {
                var11 = -1;
            }

            if (var10 == 2) {
                var11 = 1;
            }

            if (var10 == 0) {
                if (this.isDemo()) {
                    this.worlds[var10] = new DemoServerWorld(this, var7, var2, var11, this.profiler);
                } else {
                    this.worlds[var10] = new ServerWorld(this, var7, var2, var11, var8, this.profiler);
                }
            } else {
                this.worlds[var10] = new MultiServerWorld(this, var7, var2, var11, var8, this.worlds[0], this.profiler);
            }

            this.worlds[var10].addListener(new ServerWorldManager(this, this.worlds[var10]));
            if (!this.isSinglePlayer()) {
                this.worlds[var10].getLevelProperties().getGameMode(this.method_3026());
            }

            this.playerManager.setMainWorld(this.worlds);
        }

        this.setDifficulty(this.getDefaultDifficulty());
        this.prepareWorlds();
    }

    protected void prepareWorlds() {
        byte var1 = 16;
        byte var2 = 4;
        short var3 = 192;
        short var4 = 625;
        int var5 = 0;
        this.setServerOperation("menu.generatingTerrain");
        byte var6 = 0;
        LOGGER.info("Preparing start region for level " + var6);
        ServerWorld var7 = this.worlds[var6];
        BlockPos var8 = var7.getWorldSpawnPos();
        long var9 = getTimeMillis();

        for (short var11 = -192; var11 <= 192 && this.isRunning(); var11 += 16) {
            for (short var12 = -192; var12 <= 192 && this.isRunning(); var12 += 16) {
                long var13 = getTimeMillis();
                if (var13 - var9 > 1000L) {
                    this.logProgress("Preparing spawn area", var5 * 100 / 625);
                    var9 = var13;
                }

                var5++;
                var7.chunkCache.getOrGenerateChunk(var8.x + var11 >> 4, var8.z + var12 >> 4);
            }
        }

        this.save();
    }

    public abstract boolean shouldGenerateStructures();

    public abstract GameMode method_3026();

    public abstract Difficulty getDefaultDifficulty();

    public abstract boolean isHardcore();

    public abstract int getOpPermissionLevel();

    public abstract boolean shouldBroadcastRconToOps();

    protected void logProgress(String var1, int var2) {
        this.progressType = var1;
        this.progress = var2;
        LOGGER.info(var1 + ": " + var2 + "%");
    }

    protected void save() {
        this.progressType = null;
        this.progress = 0;
    }

    protected void saveWorlds(boolean var1) {
        if (!this.shouldResetWorld) {
            for (ServerWorld var5 : this.worlds) {
                if (var5 != null) {
                    if (!var1) {
                        LOGGER.info("Saving chunks for level '" + var5.getLevelProperties().getLevelName() + "'/" + var5.dimension.getName());
                    }

                    try {
                        var5.save(true, null);
                    } catch (WorldSaveException var7) {
                        LOGGER.warn(var7.getMessage());
                    }
                }
            }
        }
    }

    public void stopServer() {
        if (!this.shouldResetWorld) {
            LOGGER.info("Stopping server");
            if (this.getNetworkIo() != null) {
                this.getNetworkIo().stop();
            }

            if (this.playerManager != null) {
                LOGGER.info("Saving players");
                this.playerManager.saveAllPlayerData();
                this.playerManager.disconnectAllPlayers();
            }

            if (this.worlds != null) {
                LOGGER.info("Saving worlds");
                this.saveWorlds(false);

                for (int var1 = 0; var1 < this.worlds.length; var1++) {
                    ServerWorld var2 = this.worlds[var1];
                    var2.close();
                }
            }

            if (this.snooper.isActive()) {
                this.snooper.cancel();
            }
        }
    }

    @Environment(EnvType.SERVER)
    public String getServerIp() {
        return this.serverIp;
    }

    public boolean isRunning() {
        return this.running;
    }

    @Environment(EnvType.SERVER)
    public void setServerIp(String var1) {
        this.serverIp = var1;
    }

    public void stopRunning() {
        this.running = false;
    }

    @Override
    public void run() {
        try {
            if (this.setupServer()) {
                long var1 = getTimeMillis();
                long var51 = 0L;
                this.serverMetadata.setDescription(new LiteralText(this.motd));
                this.serverMetadata.method_8073(new class_2085("1.7.10-pre1", 5));
                this.setServerMeta(this.serverMetadata);

                while (this.running) {
                    long var5 = getTimeMillis();
                    long var7 = var5 - var1;
                    if (var7 > 2000L && var1 - this.lastWarnTime >= 15000L) {
                        LOGGER.warn(
                            "Can't keep up! Did the system time change, or is the server overloaded? Running {}ms behind, skipping {} tick(s)",
                            var7,
                            var7 / 50L
                        );
                        var7 = 2000L;
                        this.lastWarnTime = var1;
                    }

                    if (var7 < 0L) {
                        LOGGER.warn("Time ran backwards! Did the system time change?");
                        var7 = 0L;
                    }

                    var51 += var7;
                    var1 = var5;
                    if (this.worlds[0].isReady()) {
                        this.setupWorld();
                        var51 = 0L;
                    } else {
                        while (var51 > 50L) {
                            var51 -= 50L;
                            this.setupWorld();
                        }
                    }

                    Thread.sleep(Math.max(1L, 50L - var51));
                    this.loading = true;
                }
            } else {
                this.setCrashReport(null);
            }
        } catch (Throwable var48) {
            LOGGER.error("Encountered an unexpected exception", var48);
            CrashReport var2 = null;
            if (var48 instanceof CrashException) {
                var2 = this.populateCrashReport(((CrashException)var48).getReport());
            } else {
                var2 = this.populateCrashReport(new CrashReport("Exception in server tick loop", var48));
            }

            File var3 = new File(
                new File(this.getRunDirectory(), "crash-reports"), "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt"
            );
            if (var2.writeToFile(var3)) {
                LOGGER.error("This crash report has been saved to: " + var3.getAbsolutePath());
            } else {
                LOGGER.error("We were unable to save this crash report to disk.");
            }

            this.setCrashReport(var2);
        } finally {
            try {
                this.stopServer();
                this.stopped = true;
            } catch (Throwable var46) {
                LOGGER.error("Exception stopping the server", var46);
            } finally {
                this.exit();
            }
        }
    }

    private void setServerMeta(ServerMetadata var1) {
        File var2 = this.getFile("server-icon.png");
        if (var2.isFile()) {
            ByteBuf var3 = Unpooled.buffer();

            try {
                BufferedImage var4 = ImageIO.read(var2);
                Validate.validState(var4.getWidth() == 64, "Must be 64 pixels wide");
                Validate.validState(var4.getHeight() == 64, "Must be 64 pixels high");
                ImageIO.write(var4, "PNG", new ByteBufOutputStream(var3));
                ByteBuf var5 = Base64.encode(var3);
                var1.setFavicon("data:image/png;base64," + var5.toString(Charsets.UTF_8));
            } catch (Exception var9) {
                LOGGER.error("Couldn't load server icon", var9);
            } finally {
                var3.release();
            }
        }
    }

    protected File getRunDirectory() {
        return new File(".");
    }

    protected void setCrashReport(CrashReport var1) {
    }

    protected void exit() {
    }

    public void setupWorld() {
        long var1 = System.nanoTime();
        this.ticks++;
        if (this.profiling) {
            this.profiling = false;
            this.profiler.enabled = true;
            this.profiler.reset();
        }

        this.profiler.push("root");
        this.tick();
        if (var1 - this.lastPlayerSampleUpdate >= 5000000000L) {
            this.lastPlayerSampleUpdate = var1;
            this.serverMetadata.method_8072(new class_2082(this.getMaxPlayerCount(), this.getCurrentPlayerCount()));
            GameProfile[] var3 = new GameProfile[Math.min(this.getCurrentPlayerCount(), 12)];
            int var4 = MathHelper.nextInt(this.random, 0, this.getCurrentPlayerCount() - var3.length);

            for (int var5 = 0; var5 < var3.length; var5++) {
                var3[var5] = ((ServerPlayerEntity)this.playerManager.players.get(var4 + var5)).getGameProfile();
            }

            Collections.shuffle(Arrays.asList(var3));
            this.serverMetadata.method_8074().method_8078(var3);
        }

        if (this.ticks % 900 == 0) {
            this.profiler.push("save");
            this.playerManager.saveAllPlayerData();
            this.saveWorlds(true);
            this.profiler.pop();
        }

        this.profiler.push("tallying");
        this.lastTickLengths[this.ticks % 100] = System.nanoTime() - var1;
        this.profiler.pop();
        this.profiler.push("snooper");
        if (!this.snooper.isActive() && this.ticks > 100) {
            this.snooper.setActive();
        }

        if (this.ticks % 6000 == 0) {
            this.snooper.addCpuInfo();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public void tick() {
        this.profiler.push("levels");

        for (int var1 = 0; var1 < this.worlds.length; var1++) {
            long var2 = System.nanoTime();
            if (var1 == 0 || this.isNetherAllowed()) {
                ServerWorld var4 = this.worlds[var1];
                this.profiler.push(var4.getLevelProperties().getLevelName());
                this.profiler.push("pools");
                this.profiler.pop();
                if (this.ticks % 20 == 0) {
                    this.profiler.push("timeSync");
                    this.playerManager
                        .sendToDimension(
                            new WorldTimeUpdateS2CPacket(var4.getLastUpdateTime(), var4.getTimeOfDay(), var4.getGameRules().getBoolean("doDaylightCycle")),
                            var4.dimension.dimensionType
                        );
                    this.profiler.pop();
                }

                this.profiler.push("tick");

                try {
                    var4.tick();
                } catch (Throwable var8) {
                    CrashReport var6 = CrashReport.create(var8, "Exception ticking world");
                    var4.addToCrashReport(var6);
                    throw new CrashException(var6);
                }

                try {
                    var4.tickEntities();
                } catch (Throwable var7) {
                    CrashReport var10 = CrashReport.create(var7, "Exception ticking world entities");
                    var4.addToCrashReport(var10);
                    throw new CrashException(var10);
                }

                this.profiler.pop();
                this.profiler.push("tracker");
                var4.getEntityTracker().method_2095();
                this.profiler.pop();
                this.profiler.pop();
            }

            this.field_3858[var1][this.ticks % 100] = System.nanoTime() - var2;
        }

        this.profiler.swap("connection");
        this.getNetworkIo().tick();
        this.profiler.swap("players");
        this.playerManager.updatePlayerLatency();
        this.profiler.swap("tickables");

        for (int var9 = 0; var9 < this.tickables.size(); var9++) {
            ((Tickable)this.tickables.get(var9)).tick();
        }

        this.profiler.pop();
    }

    public boolean isNetherAllowed() {
        return true;
    }

    @Environment(EnvType.SERVER)
    public void addTickable(Tickable var1) {
        this.tickables.add(var1);
    }

    public void startServerThread() {
        new class_739(this, "Server thread").start();
    }

    @Environment(EnvType.SERVER)
    public static void main(String[] var0) {
        Bootstrap.initialize();

        try {
            boolean var1 = true;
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

            MinecraftDedicatedServer var15 = new MinecraftDedicatedServer(new File(var3));
            if (var2 != null) {
                var15.setUserName(var2);
            }

            if (var4 != null) {
                var15.setLevelName(var4);
            }

            if (var7 >= 0) {
                var15.setServerPort(var7);
            }

            if (var5) {
                var15.setDemo(true);
            }

            if (var6) {
                var15.setForceWorldUpgrade(true);
            }

            if (var1 && !GraphicsEnvironment.isHeadless()) {
                var15.createGui();
            }

            var15.startServerThread();
            Runtime.getRuntime().addShutdownHook(new class_738("Server Shutdown Thread", var15));
        } catch (Exception var14) {
            LOGGER.fatal("Failed to start the minecraft server", var14);
        }
    }

    public File getFile(String var1) {
        return new File(this.getRunDirectory(), var1);
    }

    @Environment(EnvType.SERVER)
    public void info(String var1) {
        LOGGER.info(var1);
    }

    public void warn(String var1) {
        LOGGER.warn(var1);
    }

    public ServerWorld getWorld(int var1) {
        if (var1 == -1) {
            return this.worlds[1];
        } else {
            return var1 == 1 ? this.worlds[2] : this.worlds[0];
        }
    }

    @Environment(EnvType.SERVER)
    public String getIp() {
        return this.serverIp;
    }

    public String getVersion() {
        return "1.7.10-pre1";
    }

    @Environment(EnvType.SERVER)
    public int getPort() {
        return this.serverPort;
    }

    @Environment(EnvType.SERVER)
    public String getMotd() {
        return this.motd;
    }

    public int getCurrentPlayerCount() {
        return this.playerManager.getCurrentPlayerCount();
    }

    public int getMaxPlayerCount() {
        return this.playerManager.getMaxPlayerCount();
    }

    public String[] getPlayerNames() {
        return this.playerManager.getPlayerNames();
    }

    public GameProfile[] getProfiles() {
        return this.playerManager.getProfiles();
    }

    @Environment(EnvType.SERVER)
    public String method_2026() {
        return "";
    }

    @Environment(EnvType.SERVER)
    public String method_2036(String var1) {
        Console.INSTANCE.destroy();
        this.provider.execute(Console.INSTANCE, var1);
        return Console.INSTANCE.getTextAsString();
    }

    @Environment(EnvType.SERVER)
    public boolean isDebuggingEnabled() {
        return false;
    }

    @Environment(EnvType.SERVER)
    public void logError(String var1) {
        LOGGER.error(var1);
    }

    @Environment(EnvType.SERVER)
    public void log(String var1) {
        if (this.isDebuggingEnabled()) {
            LOGGER.info(var1);
        }
    }

    public String getServerModName() {
        return "vanilla";
    }

    public CrashReport populateCrashReport(CrashReport var1) {
        var1.getSystemDetailsSection().add("Profiler Position", new ProfilerLocationProvider(this));
        if (this.worlds != null && this.worlds.length > 0 && this.worlds[0] != null) {
            var1.getSystemDetailsSection().add("Vec3 Pool Size", new ServerVec3dPoolSizeProvider(this));
        }

        if (this.playerManager != null) {
            var1.getSystemDetailsSection().add("Player Count", new PlayerCountProvider(this));
        }

        return var1;
    }

    public List method_2998(CommandSource var1, String var2) {
        ArrayList var3 = new ArrayList();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
            boolean var11 = !var2.contains(" ");
            List var12 = this.provider.method_3311(var1, var2);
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

            for (String var9 : this.playerManager.getPlayerNames()) {
                if (AbstractCommand.method_2883(var5, var9)) {
                    var3.add(var9);
                }
            }

            return var3;
        }
    }

    public static MinecraftServer getServer() {
        return instance;
    }

    @Override
    public String getTranslationKey() {
        return "Server";
    }

    @Override
    public void sendMessage(Text var1) {
        LOGGER.info(var1.asUnformattedString());
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    public CommandRegistryProvider getCommandManager() {
        return this.provider;
    }

    public KeyPair getKeyPair() {
        return this.keyPair;
    }

    @Environment(EnvType.SERVER)
    public int getServerPort() {
        return this.serverPort;
    }

    public String getUserName() {
        return this.userName;
    }

    @Environment(EnvType.SERVER)
    public void setServerPort(int var1) {
        this.serverPort = var1;
    }

    public void setUserName(String var1) {
        this.userName = var1;
    }

    public boolean isSinglePlayer() {
        return this.userName != null;
    }

    public String getLevelName() {
        return this.levelName;
    }

    public void setLevelName(String var1) {
        this.levelName = var1;
    }

    public void setKeyPair(KeyPair var1) {
        this.keyPair = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setServerName(String var1) {
        this.displayName = var1;
    }

    @Environment(EnvType.CLIENT)
    public String getServerName() {
        return this.displayName;
    }

    public void setDifficulty(Difficulty var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            ServerWorld var3 = this.worlds[var2];
            if (var3 != null) {
                if (var3.getLevelProperties().isHardcore()) {
                    var3.difficulty = Difficulty.HARD;
                    var3.setMobSpawning(true, true);
                } else if (this.isSinglePlayer()) {
                    var3.difficulty = var1;
                    var3.setMobSpawning(var3.difficulty != Difficulty.PEACEFUL, true);
                } else {
                    var3.difficulty = var1;
                    var3.setMobSpawning(this.isMonsterSpawningEnabled(), this.spawnAnimals);
                }
            }
        }
    }

    protected boolean isMonsterSpawningEnabled() {
        return true;
    }

    public boolean isDemo() {
        return this.demo;
    }

    public void setDemo(boolean var1) {
        this.demo = var1;
    }

    public void setForceWorldUpgrade(boolean var1) {
        this.forceWorldUpgrade = var1;
    }

    public LevelStorageAccess getSaveStorage() {
        return this.saveStorage;
    }

    public void method_2980() {
        this.shouldResetWorld = true;
        this.getSaveStorage().clearAll();

        for (int var1 = 0; var1 < this.worlds.length; var1++) {
            ServerWorld var2 = this.worlds[var1];
            if (var2 != null) {
                var2.close();
            }
        }

        this.getSaveStorage().deleteLevel(this.worlds[0].getSaveHandler().getWorldName());
        this.stopRunning();
    }

    public String getResourcePackUrl() {
        return this.resourcePackUrl;
    }

    @Environment(EnvType.SERVER)
    public void method_3043(String var1) {
        this.resourcePackUrl = var1;
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addGameInfo("whitelist_enabled", false);
        var1.addGameInfo("whitelist_count", 0);
        var1.addGameInfo("players_current", this.getCurrentPlayerCount());
        var1.addGameInfo("players_max", this.getMaxPlayerCount());
        var1.addGameInfo("players_seen", this.playerManager.getSavedPlayerIds().length);
        var1.addGameInfo("uses_auth", this.onlineMode);
        var1.addGameInfo("gui_state", this.hasGui() ? "enabled" : "disabled");
        var1.addGameInfo("run_time", (getTimeMillis() - var1.getStartTime()) / 60L * 1000L);
        var1.addGameInfo("avg_tick_ms", (int)(MathHelper.average(this.lastTickLengths) * 1.0E-6));
        int var2 = 0;

        for (int var3 = 0; var3 < this.worlds.length; var3++) {
            if (this.worlds[var3] != null) {
                ServerWorld var4 = this.worlds[var3];
                LevelProperties var5 = var4.getLevelProperties();
                var1.addGameInfo("world[" + var2 + "][dimension]", var4.dimension.dimensionType);
                var1.addGameInfo("world[" + var2 + "][mode]", var5.getGamemode());
                var1.addGameInfo("world[" + var2 + "][difficulty]", var4.difficulty);
                var1.addGameInfo("world[" + var2 + "][hardcore]", var5.isHardcore());
                var1.addGameInfo("world[" + var2 + "][generator_name]", var5.getGeneratorType().getName());
                var1.addGameInfo("world[" + var2 + "][generator_version]", var5.getGeneratorType().getVersion());
                var1.addGameInfo("world[" + var2 + "][height]", this.worldHeight);
                var1.addGameInfo("world[" + var2 + "][chunks_loaded]", var4.getChunkProvider().getLoadedChunksCount());
                var2++;
            }
        }

        var1.addGameInfo("worlds", var2);
    }

    @Override
    public void addSnooper(Snooper var1) {
        var1.addSystemInfo("singleplayer", this.isSinglePlayer());
        var1.addSystemInfo("server_brand", this.getServerModName());
        var1.addSystemInfo("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
        var1.addSystemInfo("dedicated", this.isDedicated());
    }

    @Override
    public boolean isSnooperEnabled() {
        return true;
    }

    public abstract boolean isDedicated();

    public boolean isOnlineMode() {
        return this.onlineMode;
    }

    public void setOnlineMode(boolean var1) {
        this.onlineMode = var1;
    }

    public boolean shouldSpawnAnimals() {
        return this.spawnAnimals;
    }

    public void setSpawnAnimals(boolean var1) {
        this.spawnAnimals = var1;
    }

    public boolean shouldSpawnNpcs() {
        return this.spawnNpcs;
    }

    public void setSpawnNpcs(boolean var1) {
        this.spawnNpcs = var1;
    }

    public boolean isPvpEnabled() {
        return this.pvpEnabled;
    }

    public void setPvpEnabled(boolean var1) {
        this.pvpEnabled = var1;
    }

    public boolean isFlightEnabled() {
        return this.flightEnabled;
    }

    public void setFlightEnabled(boolean var1) {
        this.flightEnabled = var1;
    }

    public abstract boolean areCommandBlocksEnabled();

    public String getServerMotd() {
        return this.motd;
    }

    public void setMotd(String var1) {
        this.motd = var1;
    }

    public int getWorldHeight() {
        return this.worldHeight;
    }

    public void setWorldHeight(int var1) {
        this.worldHeight = var1;
    }

    @Environment(EnvType.SERVER)
    public boolean isStopped() {
        return this.stopped;
    }

    public PlayerManager getPlayerManager() {
        return this.playerManager;
    }

    public void setPlayerManager(PlayerManager var1) {
        this.playerManager = var1;
    }

    public void method_2999(GameMode var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            getServer().worlds[var2].getLevelProperties().getGameMode(var1);
        }
    }

    public ServerNetworkIo getNetworkIo() {
        return this.networkIo;
    }

    public boolean hasGui() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public boolean isLoading() {
        return this.loading;
    }

    public abstract String openToLAN(GameMode mode, boolean cheats);

    public int getTicks() {
        return this.ticks;
    }

    public void enableProfiler() {
        this.profiling = true;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(0, 0, 0);
    }

    @Environment(EnvType.CLIENT)
    public Snooper getSnooper() {
        return this.snooper;
    }

    @Override
    public World getWorld() {
        return this.worlds[0];
    }

    public int getSpawnProtectionRadius() {
        return 16;
    }

    public boolean method_5385(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        return false;
    }

    @Environment(EnvType.SERVER)
    public void setForceGameMode(boolean var1) {
        this.forceGameMode = var1;
    }

    public boolean shouldForceGameMode() {
        return this.forceGameMode;
    }

    public Proxy getProxy() {
        return this.proxy;
    }

    public static long getTimeMillis() {
        return System.currentTimeMillis();
    }

    public int getPlayerIdleTimeout() {
        return this.playerIdleTimeout;
    }

    public void setPlayerIdleTimeout(int var1) {
        this.playerIdleTimeout = var1;
    }

    @Override
    public Text getName() {
        return new LiteralText(this.getTranslationKey());
    }

    public boolean shouldAnnouncePlayerAchievements() {
        return true;
    }

    public MinecraftSessionService getSessionService() {
        return this.sessionService;
    }

    public GameProfileRepository getGameProfileRepo() {
        return this.gameProfileRepo;
    }

    public UserCache getUserCache() {
        return this.userCache;
    }

    public ServerMetadata getServerMetadata() {
        return this.serverMetadata;
    }

    public void forcePlayerSampleUpdate() {
        this.lastPlayerSampleUpdate = 0L;
    }
}

