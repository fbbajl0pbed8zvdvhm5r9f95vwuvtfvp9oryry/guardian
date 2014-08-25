package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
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
import java.util.Queue;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.server.world.ReadOnlyServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldEventListener;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.AnvilWorldStorageSource;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MinecraftServer implements CommandSource, Runnable, BlockableEventLoop, SnooperPopulator {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final File USER_CACHE_FILE = new File("usercache.json");
    private static MinecraftServer instance;
    private final WorldStorageSource worldStorageSource;
    private final Snooper snooper = new Snooper("server", this, getTimeMillis());
    private final File gameDirectory;
    private final List tickables = Lists.newArrayList();
    private final CommandHandler commandHandler;
    public final Profiler profiler = new Profiler();
    private final ConnectionListener connection;
    private final ServerStatus status = new ServerStatus();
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
    public final long[] averageTickTimes;
    private int playerIdleTimeout = 0;
    private KeyPair keyPair;
    public long[][] worldTickTimes;
    private String worldSaveName;
    private String username;
    @Environment(EnvType.CLIENT)
    private String worldName;
    private boolean demo;
    private boolean bonusChestEnabled;
    private boolean stopping;
    private String resourcePackUrl;
    private String resourcePackHash;
    private boolean loading;
    private long lastWarnTime;
    private String loadingStage;
    private boolean profiling;
    private boolean forceGameMode;
    private final YggdrasilAuthenticationService authService;
    private final MinecraftSessionService sessionService;
    private long lastPlayerSampleUpdate;
    private final GameProfileRepository gameProfileRepository;
    private final GameProfileCache gameProfileCache;
    protected final Queue pendingEvents;
    private Thread thread;
    private long nextTickTime;

    @Environment(EnvType.CLIENT)
    public MinecraftServer(Proxy var1, File var2) {
        this.averageTickTimes = new long[100];
        this.resourcePackUrl = "";
        this.resourcePackHash = "";
        this.lastPlayerSampleUpdate = 0L;
        this.pendingEvents = Queues.newArrayDeque();
        this.nextTickTime = getTimeMillis();
        this.proxy = var1;
        instance = this;
        this.gameDirectory = null;
        this.connection = null;
        this.gameProfileCache = new GameProfileCache(this, var2);
        this.commandHandler = null;
        this.worldStorageSource = null;
        this.authService = new YggdrasilAuthenticationService(var1, UUID.randomUUID().toString());
        this.sessionService = this.authService.createMinecraftSessionService();
        this.gameProfileRepository = this.authService.createProfileRepository();
    }

    public MinecraftServer(File var1, Proxy var2, File var3) {
        this.averageTickTimes = new long[100];
        this.resourcePackUrl = "";
        this.resourcePackHash = "";
        this.lastPlayerSampleUpdate = 0L;
        this.pendingEvents = Queues.newArrayDeque();
        this.nextTickTime = getTimeMillis();
        this.proxy = var2;
        instance = this;
        this.gameDirectory = var1;
        this.connection = new ConnectionListener(this);
        this.gameProfileCache = new GameProfileCache(this, var3);
        this.commandHandler = this.createCommandHandler();
        this.worldStorageSource = new AnvilWorldStorageSource(var1);
        this.authService = new YggdrasilAuthenticationService(var2, UUID.randomUUID().toString());
        this.sessionService = this.authService.createMinecraftSessionService();
        this.gameProfileRepository = this.authService.createProfileRepository();
    }

    protected CommandManager createCommandHandler() {
        return new CommandManager();
    }

    protected abstract boolean init();

    protected void convertWorld(String var1) {
        if (this.getWorldStorageSource().needsConversion(var1)) {
            LOGGER.info("Converting map!");
            this.setLoadingStage("menu.convertingLevel");
            this.getWorldStorageSource().convert(var1, new MinecraftServer__80772377(this));
        }
    }

    protected synchronized void setLoadingStage(String var1) {
        this.loadingStage = var1;
    }

    protected void loadWorld(String var1, String var2, long var3, WorldGeneratorType var5, String var6) {
        this.convertWorld(var1);
        this.setLoadingStage("menu.loadingLevel");
        this.worlds = new ServerWorld[3];
        this.worldTickTimes = new long[this.worlds.length][100];
        WorldStorage var7 = this.worldStorageSource.get(var1, true);
        this.findResourcePack(this.getWorldSaveName(), var7);
        WorldData var9 = var7.loadData();
        WorldSettings var8;
        if (var9 == null) {
            if (this.isDemo()) {
                var8 = DemoServerWorld.SETTINGS;
            } else {
                var8 = new WorldSettings(var3, this.getDefaultGameMode(), this.shouldGenerateStructures(), this.isHardcore(), var5);
                var8.setGeneratorOptions(var6);
                if (this.bonusChestEnabled) {
                    var8.enableBonusChest();
                }
            }

            var9 = new WorldData(var8, var2);
        } else {
            var9.setName(var2);
            var8 = new WorldSettings(var9);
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
                    this.worlds[var10] = (ServerWorld)new DemoServerWorld(this, var7, var9, var11, this.profiler).load();
                } else {
                    this.worlds[var10] = (ServerWorld)new ServerWorld(this, var7, var9, var11, this.profiler).load();
                }

                this.worlds[var10].init(var8);
            } else {
                this.worlds[var10] = (ServerWorld)new ReadOnlyServerWorld(this, var7, var11, this.worlds[0], this.profiler).load();
            }

            this.worlds[var10].addEventListener(new ServerWorldEventListener(this, this.worlds[var10]));
            if (!this.isSingleplayer()) {
                this.worlds[var10].getData().setDefaultGameMode(this.getDefaultGameMode());
            }
        }

        this.playerManager.setWorld(this.worlds);
        this.setDifficulty(this.getDefaultDifficulty());
        this.prepareWorlds();
    }

    @Environment(EnvType.CLIENT)
    public synchronized String getLoadingStage() {
        return this.loadingStage;
    }

    protected void prepareWorlds() {
        byte var1 = 16;
        byte var2 = 4;
        short var3 = 192;
        short var4 = 625;
        int var5 = 0;
        this.setLoadingStage("menu.generatingTerrain");
        byte var6 = 0;
        LOGGER.info("Preparing start region for level " + var6);
        ServerWorld var7 = this.worlds[var6];
        BlockPos var8 = var7.getSpawnPoint();
        long var9 = getTimeMillis();

        for (short var11 = -192; var11 <= 192 && this.isRunning(); var11 += 16) {
            for (short var12 = -192; var12 <= 192 && this.isRunning(); var12 += 16) {
                long var13 = getTimeMillis();
                if (var13 - var9 > 1000L) {
                    this.logProgress("Preparing spawn area", var5 * 100 / 625);
                    var9 = var13;
                }

                var5++;
                var7.chunkCache.loadChunk(var8.getX() + var11 >> 4, var8.getZ() + var12 >> 4);
            }
        }

        this.clearProgress();
    }

    protected void findResourcePack(String var1, WorldStorage var2) {
        File var3 = new File(var2.getDirectory(), "resources.zip");
        if (var3.isFile()) {
            this.setResourcePack("level://" + var1 + "/" + var3.getName(), "");
        }
    }

    public abstract boolean shouldGenerateStructures();

    public abstract WorldSettings__GameMode getDefaultGameMode();

    public abstract Difficulty getDefaultDifficulty();

    public abstract boolean isHardcore();

    public abstract int getOpPermissionLevel();

    protected void logProgress(String var1, int var2) {
        this.progressType = var1;
        this.progress = var2;
        LOGGER.info(var1 + ": " + var2 + "%");
    }

    protected void clearProgress() {
        this.progressType = null;
        this.progress = 0;
    }

    protected void saveWorlds(boolean var1) {
        if (!this.stopping) {
            for (ServerWorld var5 : this.worlds) {
                if (var5 != null) {
                    if (!var1) {
                        LOGGER.info("Saving chunks for level '" + var5.getData().getName() + "'/" + var5.dimension.getName());
                    }

                    try {
                        var5.save(true, null);
                    } catch (SessionLockException var7) {
                        LOGGER.warn(var7.getMessage());
                    }
                }
            }
        }
    }

    public void shutdown() {
        if (!this.stopping) {
            LOGGER.info("Stopping server");
            if (this.getConnection() != null) {
                this.getConnection().close();
            }

            if (this.playerManager != null) {
                LOGGER.info("Saving players");
                this.playerManager.saveAll();
                this.playerManager.onServerClosed();
            }

            if (this.worlds != null) {
                LOGGER.info("Saving worlds");
                this.saveWorlds(false);

                for (int var1 = 0; var1 < this.worlds.length; var1++) {
                    ServerWorld var2 = this.worlds[var1];
                    var2.forceSave();
                }
            }

            if (this.snooper.isInitialized()) {
                this.snooper.interrupt();
            }
        }
    }

    @Environment(EnvType.SERVER)
    public String getServerIp() {
        return this.serverIp;
    }

    @Environment(EnvType.SERVER)
    public void setServerIp(String var1) {
        this.serverIp = var1;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void stop() {
        this.running = false;
    }

    @Override
    public void run() {
        try {
            if (this.init()) {
                this.nextTickTime = getTimeMillis();
                long var1 = 0L;
                this.status.setDescription(new LiteralText(this.motd));
                this.status.setVersion(new ServerStatus__Version("1.8-pre2", 45));
                this.setStatus(this.status);

                while (this.running) {
                    long var49 = getTimeMillis();
                    long var5 = var49 - this.nextTickTime;
                    if (var5 > 2000L && this.nextTickTime - this.lastWarnTime >= 15000L) {
                        LOGGER.warn(
                            "Can't keep up! Did the system time change, or is the server overloaded? Running {}ms behind, skipping {} tick(s)",
                            var5,
                            var5 / 50L
                        );
                        var5 = 2000L;
                        this.lastWarnTime = this.nextTickTime;
                    }

                    if (var5 < 0L) {
                        LOGGER.warn("Time ran backwards! Did the system time change?");
                        var5 = 0L;
                    }

                    var1 += var5;
                    this.nextTickTime = var49;
                    if (this.worlds[0].canSkipNight()) {
                        this.tick();
                        var1 = 0L;
                    } else {
                        while (var1 > 50L) {
                            var1 -= 50L;
                            this.tick();
                        }
                    }

                    Thread.sleep(Math.max(1L, 50L - var1));
                    this.loading = true;
                }
            } else {
                this.onServerCrashed(null);
            }
        } catch (Throwable var46) {
            LOGGER.error("Encountered an unexpected exception", var46);
            CrashReport var2 = null;
            if (var46 instanceof CrashException) {
                var2 = this.populateCrashReport(((CrashException)var46).getReport());
            } else {
                var2 = this.populateCrashReport(new CrashReport("Exception in server tick loop", var46));
            }

            File var3 = new File(
                new File(this.getRunDir(), "crash-reports"), "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt"
            );
            if (var2.writeToFile(var3)) {
                LOGGER.error("This crash report has been saved to: " + var3.getAbsolutePath());
            } else {
                LOGGER.error("We were unable to save this crash report to disk.");
            }

            this.onServerCrashed(var2);
        } finally {
            try {
                this.shutdown();
                this.stopped = true;
            } catch (Throwable var44) {
                LOGGER.error("Exception stopping the server", var44);
            } finally {
                this.exit();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected void setInstance() {
        instance = this;
    }

    private void setStatus(ServerStatus var1) {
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

    public File getRunDir() {
        return new File(".");
    }

    protected void onServerCrashed(CrashReport var1) {
    }

    protected void exit() {
    }

    public void tick() {
        long var1 = System.nanoTime();
        this.ticks++;
        if (this.profiling) {
            this.profiling = false;
            this.profiler.profiling = true;
            this.profiler.reset();
        }

        this.profiler.push("root");
        this.tickWorlds();
        if (var1 - this.lastPlayerSampleUpdate >= 5000000000L) {
            this.lastPlayerSampleUpdate = var1;
            this.status.setPlayers(new ServerStatus__Players(this.getMaxPlayerCount(), this.getPlayerCount()));
            GameProfile[] var3 = new GameProfile[Math.min(this.getPlayerCount(), 12)];
            int var4 = MathHelper.nextInt(this.random, 0, this.getPlayerCount() - var3.length);

            for (int var5 = 0; var5 < var3.length; var5++) {
                var3[var5] = ((ServerPlayerEntity)this.playerManager.players.get(var4 + var5)).getGameProfile();
            }

            Collections.shuffle(Arrays.asList(var3));
            this.status.getPlayers().set(var3);
        }

        if (this.ticks % 900 == 0) {
            this.profiler.push("save");
            this.playerManager.saveAll();
            this.saveWorlds(true);
            this.profiler.pop();
        }

        this.profiler.push("tallying");
        this.averageTickTimes[this.ticks % 100] = System.nanoTime() - var1;
        this.profiler.pop();
        this.profiler.push("snooper");
        if (!this.snooper.isInitialized() && this.ticks > 100) {
            this.snooper.init();
        }

        if (this.ticks % 6000 == 0) {
            this.snooper.populate();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public void tickWorlds() {
        this.profiler.push("jobs");
        synchronized (this.pendingEvents) {
            while (!this.pendingEvents.isEmpty()) {
                try {
                    ((FutureTask)this.pendingEvents.poll()).run();
                } catch (Throwable var9) {
                    LOGGER.fatal(var9);
                }
            }
        }

        this.profiler.swap("levels");

        for (int var11 = 0; var11 < this.worlds.length; var11++) {
            long var2 = System.nanoTime();
            if (var11 == 0 || this.isNetherAllowed()) {
                ServerWorld var4 = this.worlds[var11];
                this.profiler.push(var4.getData().getName());
                if (this.ticks % 20 == 0) {
                    this.profiler.push("timeSync");
                    this.playerManager
                        .sendPacket(
                            new WorldTimeS2CPacket(var4.getTime(), var4.getTimeOfDay(), var4.getGameRules().getBoolean("doDaylightCycle")),
                            var4.dimension.getId()
                        );
                    this.profiler.pop();
                }

                this.profiler.push("tick");

                try {
                    var4.tick();
                } catch (Throwable var8) {
                    CrashReport var6 = CrashReport.of(var8, "Exception ticking world");
                    var4.populateCrashReport(var6);
                    throw new CrashException(var6);
                }

                try {
                    var4.tickEntities();
                } catch (Throwable var7) {
                    CrashReport var13 = CrashReport.of(var7, "Exception ticking world entities");
                    var4.populateCrashReport(var13);
                    throw new CrashException(var13);
                }

                this.profiler.pop();
                this.profiler.push("tracker");
                var4.getEntityMap().tick();
                this.profiler.pop();
                this.profiler.pop();
            }

            this.worldTickTimes[var11][this.ticks % 100] = System.nanoTime() - var2;
        }

        this.profiler.swap("connection");
        this.getConnection().tick();
        this.profiler.swap("players");
        this.playerManager.tick();
        this.profiler.swap("tickables");

        for (int var12 = 0; var12 < this.tickables.size(); var12++) {
            ((Tickable)this.tickables.get(var12)).tick();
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

    @Environment(EnvType.SERVER)
    public static void main(String[] var0) {
        Bootstrap.init();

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

            DedicatedServer var15 = new DedicatedServer(new File(var3));
            if (var2 != null) {
                var15.setUsername(var2);
            }

            if (var4 != null) {
                var15.setWorldSaveName(var4);
            }

            if (var7 >= 0) {
                var15.setServerPort(var7);
            }

            if (var5) {
                var15.setDemo(true);
            }

            if (var6) {
                var15.enableBonusChest(true);
            }

            if (var1 && !GraphicsEnvironment.isHeadless()) {
                var15.createGui();
            }

            var15.start();
            Runtime.getRuntime().addShutdownHook(new MinecraftServer__54297108("Server Shutdown Thread", var15));
        } catch (Exception var14) {
            LOGGER.fatal("Failed to start the minecraft server", var14);
        }
    }

    public void start() {
        this.thread = new Thread(this, "Server thread");
        this.thread.start();
    }

    public File getFile(String var1) {
        return new File(this.getRunDir(), var1);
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

    @Environment(EnvType.SERVER)
    public int getPort() {
        return this.serverPort;
    }

    @Environment(EnvType.SERVER)
    public String getMotd() {
        return this.motd;
    }

    public String getGameVersion() {
        return "1.8-pre2";
    }

    public int getPlayerCount() {
        return this.playerManager.getCount();
    }

    public int getMaxPlayerCount() {
        return this.playerManager.getMaxCount();
    }

    public String[] getPlayerNames() {
        return this.playerManager.getNames();
    }

    public GameProfile[] getGameProfiles() {
        return this.playerManager.getProfiles();
    }

    @Environment(EnvType.SERVER)
    public String getPlugins() {
        return "";
    }

    public String getServerModName() {
        return "vanilla";
    }

    @Environment(EnvType.SERVER)
    public String runRconCommand(String var1) {
        Console.getInstance().destroy();
        this.commandHandler.run(Console.getInstance(), var1);
        return Console.getInstance().getTextAsString();
    }

    @Environment(EnvType.SERVER)
    public boolean isDebuggingEnabled() {
        return false;
    }

    @Environment(EnvType.SERVER)
    public void error(String var1) {
        LOGGER.error(var1);
    }

    @Environment(EnvType.SERVER)
    public void log(String var1) {
        if (this.isDebuggingEnabled()) {
            LOGGER.info(var1);
        }
    }

    public CrashReport populateCrashReport(CrashReport var1) {
        var1.getSystemDetails().add("Profiler Position", new MinecraftServer__28951039(this));
        if (this.playerManager != null) {
            var1.getSystemDetails().add("Player Count", new MinecraftServer__08098790(this));
        }

        return var1;
    }

    public List getCommandSuggestions(CommandSource var1, String var2, BlockPos var3) {
        ArrayList var4 = Lists.newArrayList();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
            boolean var12 = !var2.contains(" ");
            List var13 = this.commandHandler.getSuggestions(var1, var2, var3);
            if (var13 != null) {
                for (String var15 : var13) {
                    if (var12) {
                        var4.add("/" + var15);
                    } else {
                        var4.add(var15);
                    }
                }
            }

            return var4;
        } else {
            String[] var5 = var2.split(" ", -1);
            String var6 = var5[var5.length - 1];

            for (String var10 : this.playerManager.getNames()) {
                if (AbstractCommand.doesStringStartWith(var6, var10)) {
                    var4.add(var10);
                }
            }

            return var4;
        }
    }

    public static MinecraftServer getInstance() {
        return instance;
    }

    public boolean hasGameDirectory() {
        return this.gameDirectory != null;
    }

    @Override
    public String getName() {
        return "Server";
    }

    @Override
    public void sendMessage(Text var1) {
        LOGGER.info(var1.getString());
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    public CommandHandler getCommandHandler() {
        return this.commandHandler;
    }

    public KeyPair getKeyPair() {
        return this.keyPair;
    }

    @Environment(EnvType.SERVER)
    public int getServerPort() {
        return this.serverPort;
    }

    public String getUsername() {
        return this.username;
    }

    @Environment(EnvType.SERVER)
    public void setServerPort(int var1) {
        this.serverPort = var1;
    }

    public void setUsername(String var1) {
        this.username = var1;
    }

    public boolean isSingleplayer() {
        return this.username != null;
    }

    public String getWorldSaveName() {
        return this.worldSaveName;
    }

    public void setWorldSaveName(String var1) {
        this.worldSaveName = var1;
    }

    public void setKeyPair(KeyPair var1) {
        this.keyPair = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setWorldName(String var1) {
        this.worldName = var1;
    }

    @Environment(EnvType.CLIENT)
    public String getWorldName() {
        return this.worldName;
    }

    public void setDifficulty(Difficulty var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            ServerWorld var3 = this.worlds[var2];
            if (var3 != null) {
                if (var3.getData().isHardcore()) {
                    var3.getData().setDifficulty(Difficulty.HARD);
                    var3.setAllowedMobSpawns(true, true);
                } else if (this.isSingleplayer()) {
                    var3.getData().setDifficulty(var1);
                    var3.setAllowedMobSpawns(var3.getDifficulty() != Difficulty.PEACEFUL, true);
                } else {
                    var3.getData().setDifficulty(var1);
                    var3.setAllowedMobSpawns(this.isMonsterSpawningEnabled(), this.spawnAnimals);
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

    public void enableBonusChest(boolean var1) {
        this.bonusChestEnabled = var1;
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    public void deleteWorldAndStop() {
        this.stopping = true;
        this.getWorldStorageSource().flush();

        for (int var1 = 0; var1 < this.worlds.length; var1++) {
            ServerWorld var2 = this.worlds[var1];
            if (var2 != null) {
                var2.forceSave();
            }
        }

        this.getWorldStorageSource().delete(this.worlds[0].getStorage().getName());
        this.stop();
    }

    public String getResourcePackUrl() {
        return this.resourcePackUrl;
    }

    public String getResourcePackHash() {
        return this.resourcePackHash;
    }

    public void setResourcePack(String var1, String var2) {
        this.resourcePackUrl = var1;
        this.resourcePackHash = var2;
    }

    @Override
    public void populateSnooper(Snooper var1) {
        var1.putDynamic("whitelist_enabled", false);
        var1.putDynamic("whitelist_count", 0);
        if (this.playerManager != null) {
            var1.putDynamic("players_current", this.getPlayerCount());
            var1.putDynamic("players_max", this.getMaxPlayerCount());
            var1.putDynamic("players_seen", this.playerManager.getSavedIds().length);
        }

        var1.putDynamic("uses_auth", this.onlineMode);
        var1.putDynamic("gui_state", this.hasGui() ? "enabled" : "disabled");
        var1.putDynamic("run_time", (getTimeMillis() - var1.getInitTime()) / 60L * 1000L);
        var1.putDynamic("avg_tick_ms", (int)(MathHelper.average(this.averageTickTimes) * 1.0E-6));
        int var2 = 0;
        if (this.worlds != null) {
            for (int var3 = 0; var3 < this.worlds.length; var3++) {
                if (this.worlds[var3] != null) {
                    ServerWorld var4 = this.worlds[var3];
                    WorldData var5 = var4.getData();
                    var1.putDynamic("world[" + var2 + "][dimension]", var4.dimension.getId());
                    var1.putDynamic("world[" + var2 + "][mode]", var5.getDefaultGamemode());
                    var1.putDynamic("world[" + var2 + "][difficulty]", var4.getDifficulty());
                    var1.putDynamic("world[" + var2 + "][hardcore]", var5.isHardcore());
                    var1.putDynamic("world[" + var2 + "][generator_name]", var5.getGeneratorType().getKey());
                    var1.putDynamic("world[" + var2 + "][generator_version]", var5.getGeneratorType().getVersion());
                    var1.putDynamic("world[" + var2 + "][height]", this.worldHeight);
                    var1.putDynamic("world[" + var2 + "][chunks_loaded]", var4.getChunkSource().size());
                    var2++;
                }
            }
        }

        var1.putDynamic("worlds", var2);
    }

    @Override
    public void initSnooper(Snooper var1) {
        var1.putFixed("singleplayer", this.isSingleplayer());
        var1.putFixed("server_brand", this.getServerModName());
        var1.putFixed("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
        var1.putFixed("dedicated", this.isDedicated());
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
    public boolean hasStopped() {
        return this.stopped;
    }

    public PlayerManager getPlayerManager() {
        return this.playerManager;
    }

    public void setPlayerManager(PlayerManager var1) {
        this.playerManager = var1;
    }

    public void setDefaultGameMode(WorldSettings__GameMode var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            getInstance().worlds[var2].getData().setDefaultGameMode(var1);
        }
    }

    public ConnectionListener getConnection() {
        return this.connection;
    }

    public boolean hasGui() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public boolean isLoading() {
        return this.loading;
    }

    public abstract String publish(WorldSettings__GameMode worldSettings__GameMode, boolean bl);

    public int getTicks() {
        return this.ticks;
    }

    public void enableProfiling() {
        this.profiling = true;
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return BlockPos.ORIGIN;
    }

    @Environment(EnvType.CLIENT)
    public Snooper getSnooper() {
        return this.snooper;
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(0.0, 0.0, 0.0);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.worlds[0];
    }

    @Override
    public Entity asEntity() {
        return null;
    }

    public int getSpawnProtectionRadius() {
        return 16;
    }

    public boolean isSpawnProtected(World var1, BlockPos var2, PlayerEntity var3) {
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
    public Text getDisplayName() {
        return new LiteralText(this.getName());
    }

    public boolean shouldAnnouncePlayerAchievements() {
        return true;
    }

    public MinecraftSessionService getSessionService() {
        return this.sessionService;
    }

    public GameProfileRepository getGameProfileRepository() {
        return this.gameProfileRepository;
    }

    public GameProfileCache getGameProfileCache() {
        return this.gameProfileCache;
    }

    public ServerStatus getStatus() {
        return this.status;
    }

    public void forcePlayerSampleUpdate() {
        this.lastPlayerSampleUpdate = 0L;
    }

    public Entity getEntity(UUID var1) {
        for (ServerWorld var5 : this.worlds) {
            if (var5 != null) {
                Entity var6 = var5.getEntity(var1);
                if (var6 != null) {
                    return var6;
                }
            }
        }

        return null;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return getInstance().worlds[0].getGameRules().getBoolean("sendCommandFeedback");
    }

    @Override
    public void addResult(CommandResults__Type var1, int var2) {
    }

    public int getMaxWorldSize() {
        return 29999984;
    }

    public ListenableFuture executeTask(Callable var1) {
        Validate.notNull(var1);
        if (!this.isOnSameThread()) {
            ListenableFutureTask var2 = ListenableFutureTask.create(var1);
            synchronized (this.pendingEvents) {
                this.pendingEvents.add(var2);
                return var2;
            }
        } else {
            try {
                return Futures.immediateFuture(var1.call());
            } catch (Exception var6) {
                return Futures.immediateFailedCheckedFuture(var6);
            }
        }
    }

    @Override
    public ListenableFuture executeTask(Runnable var1) {
        Validate.notNull(var1);
        return this.executeTask(Executors.callable(var1));
    }

    @Override
    public boolean isOnSameThread() {
        return Thread.currentThread() == this.thread;
    }

    public int getNetworkCompressionThreshold() {
        return 256;
    }

    @Environment(EnvType.SERVER)
    public long getNextTickTime() {
        return this.nextTickTime;
    }

    @Environment(EnvType.SERVER)
    public Thread getThread() {
        return this.thread;
    }
}

