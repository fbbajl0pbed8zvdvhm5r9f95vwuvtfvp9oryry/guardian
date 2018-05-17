package net.minecraft.server;

import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.Proxy;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.resource.manager.ReloadableResourceManager;
import net.minecraft.resource.manager.SimpleReloadableResourceManager;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackType;
import net.minecraft.resource.pack.repository.DirectoryRepositorySource;
import net.minecraft.resource.pack.repository.PackRepository;
import net.minecraft.resource.pack.repository.UnopenedPack;
import net.minecraft.server.boss.CustomBossEvents;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.resource.pack.DataPacks;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.server.world.ReadOnlyServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldEventListener;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.tag.TagManager;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.Tickable;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.loot.LootTables;
import net.minecraft.world.storage.AnvilWorldStorageSource;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MinecraftServer implements BlockableEventLoop, SnooperPopulator, CommandSource, Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final File USER_CACHE_FILE = new File("usercache.json");
    private final WorldStorageSource worldStorageSource;
    private final Snooper snooper = new Snooper("server", this, getTimeMillis());
    private final File gameDirectory;
    private final List<Tickable> tickables = Lists.newArrayList();
    public final Profiler profiler = new Profiler();
    private final ConnectionListener connection;
    private final ServerStatus status = new ServerStatus();
    private final Random random = new Random();
    private final DataFixerUpper dfu;
    private String serverIp;
    private int serverPort = -1;
    public ServerWorld[] worlds;
    private PlayerManager playerManager;
    private boolean running = true;
    private boolean stopped;
    private int ticks;
    protected final Proxy proxy;
    private Text progressType;
    private int progress;
    private boolean onlineMode;
    private boolean preventProxyConnections;
    private boolean spawnAnimals;
    private boolean spawnNpcs;
    private boolean pvpEnabled;
    private boolean flightEnabled;
    private String motd;
    private int worldHeight;
    private int playerIdleTimeout;
    public final long[] averageTickTimes = new long[100];
    public long[][] worldTickTimes;
    private KeyPair keyPair;
    private String username;
    private String worldSaveName;
    @Environment(EnvType.CLIENT)
    private String worldName;
    private boolean demo;
    private boolean bonusChestEnabled;
    private String resourcePackUrl = "";
    private String resourcePackHash = "";
    private boolean loading;
    private long lastWarnTime;
    private Text loadingStage;
    private boolean profiling;
    private boolean forceGameMode;
    private final YggdrasilAuthenticationService authService;
    private final MinecraftSessionService sessionService;
    private final GameProfileRepository gameProfileRepository;
    private final GameProfileCache gameProfileCache;
    private long lastPlayerSampleUpdate;
    public final Queue<FutureTask<?>> pendingEvents = Queues.newArrayDeque();
    private Thread thread;
    private long nextTickTime = getTimeMillis();
    private final ReloadableResourceManager resourceManager = new SimpleReloadableResourceManager(PackType.SERVER_DATA);
    @Environment(EnvType.CLIENT)
    private boolean hasIcon;
    private final PackRepository<UnopenedPack> packRepository = new PackRepository<>(UnopenedPack::new);
    private DirectoryRepositorySource packSource;
    private final CommandManager commandHandler;
    private final CraftingManager craftingManager = new CraftingManager();
    private final TagManager tags = new TagManager();
    private final ServerScoreboard scoreboard = new ServerScoreboard(this);
    private final CustomBossEvents customBossEvents = new CustomBossEvents(this);
    private final LootTables lootTables = new LootTables();
    private final AdvancementManager advancements = new AdvancementManager();
    private final FunctionManager functions = new FunctionManager(this);
    private boolean enforceWhitelist = false;

    public MinecraftServer(
        @Nullable File file,
        Proxy proxy,
        DataFixerUpper dataFixerUpper,
        CommandManager commandManager,
        YggdrasilAuthenticationService yggdrasilAuthenticationService,
        MinecraftSessionService minecraftSessionService,
        GameProfileRepository gameProfileRepository,
        GameProfileCache gameProfileCache
    ) {
        this.proxy = proxy;
        this.commandHandler = commandManager;
        this.authService = yggdrasilAuthenticationService;
        this.sessionService = minecraftSessionService;
        this.gameProfileRepository = gameProfileRepository;
        this.gameProfileCache = gameProfileCache;
        this.gameDirectory = file;
        this.connection = file == null ? null : new ConnectionListener(this);
        this.worldStorageSource = file == null ? null : new AnvilWorldStorageSource(file.toPath(), file.toPath().resolve("../backups"), dataFixerUpper);
        this.dfu = dataFixerUpper;
        this.resourceManager.addListener(this.tags);
        this.resourceManager.addListener(this.craftingManager);
        this.resourceManager.addListener(this.lootTables);
        this.resourceManager.addListener(this.functions);
        this.resourceManager.addListener(this.advancements);
    }

    public abstract boolean init() throws IOException;

    public void convertWorld(String string) {
        if (this.getWorldStorageSource().needsConversion(string)) {
            LOGGER.info("Converting map!");
            this.setLoadingStage(new TranslatableText("menu.convertingLevel"));
            this.getWorldStorageSource().convert(string, new ProgressListener() {
                private long lastLogTime = MinecraftServer.getTimeMillis();

                @Override
                public void progressStartNoAbort(Text text) {
                }

                @Environment(EnvType.CLIENT)
                @Override
                public void updateTitle(Text text) {
                }

                @Override
                public void progressStagePercentage(int i) {
                    if (MinecraftServer.getTimeMillis() - this.lastLogTime >= 1000L) {
                        this.lastLogTime = MinecraftServer.getTimeMillis();
                        MinecraftServer.LOGGER.info("Converting... {}%", i);
                    }
                }

                @Override
                public void progressStage(Text text) {
                }

                @Environment(EnvType.CLIENT)
                @Override
                public void setDone() {
                }
            });
        }
    }

    protected synchronized void setLoadingStage(Text text) {
        this.loadingStage = text;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public synchronized Text getLoadingStage() {
        return this.loadingStage;
    }

    public void loadWorld(String string, String string2, long l, WorldGeneratorType worldGeneratorType, JsonElement jsonElement) {
        this.convertWorld(string);
        this.setLoadingStage(new TranslatableText("menu.loadingLevel"));
        this.worlds = new ServerWorld[3];
        this.worldTickTimes = new long[this.worlds.length][100];
        WorldStorage worldStorage = this.worldStorageSource.get(string, this);
        this.findResourcePack(this.getWorldSaveName(), worldStorage);
        WorldData worldData = worldStorage.loadData();
        WorldSettings worldSettings;
        if (worldData == null) {
            if (this.isDemo()) {
                worldSettings = DemoServerWorld.SETTINGS;
            } else {
                worldSettings = new WorldSettings(l, this.getDefaultGameMode(), this.shouldGenerateStructures(), this.isHardcore(), worldGeneratorType);
                worldSettings.setGeneratorOptions(jsonElement);
                if (this.bonusChestEnabled) {
                    worldSettings.enableBonusChest();
                }
            }

            worldData = new WorldData(worldSettings, string2);
        } else {
            worldData.setName(string2);
            worldSettings = new WorldSettings(worldData);
        }

        this.loadDataPacks(worldStorage.getDirectory(), worldData);

        for (int i = 0; i < this.worlds.length; i++) {
            int j = 0;
            if (i == 1) {
                j = -1;
            }

            if (i == 2) {
                j = 1;
            }

            if (i == 0) {
                if (this.isDemo()) {
                    this.worlds[i] = (ServerWorld)new DemoServerWorld(this, worldStorage, worldData, j, this.profiler).load();
                } else {
                    this.worlds[i] = (ServerWorld)new ServerWorld(this, worldStorage, worldData, j, this.profiler).load();
                }

                this.worlds[i].init(worldSettings);
            } else {
                this.worlds[i] = (ServerWorld)new ReadOnlyServerWorld(this, worldStorage, j, this.worlds[0], this.profiler).load();
            }

            this.worlds[i].addEventListener(new ServerWorldEventListener(this, this.worlds[i]));
            if (!this.isSingleplayer()) {
                this.worlds[i].getData().setDefaultGameMode(this.getDefaultGameMode());
            }
        }

        this.playerManager.setWorld(this.worlds);
        if (worldData.getCustomBossEvents() != null) {
            this.getCustomBossEvents().readNbt(worldData.getCustomBossEvents());
        }

        this.setDifficulty(this.getDefaultDifficulty());
        this.prepareWorlds();
    }

    public void loadDataPacks(File file, WorldData worldData) {
        this.packRepository.addSource(new DataPacks());
        this.packSource = new DirectoryRepositorySource(new File(file, "datapacks"));
        this.packRepository.addSource(this.packSource);
        this.packRepository.reload();
        List<UnopenedPack> list = Lists.newArrayList();

        for (String string : worldData.getEnabledDataPacks()) {
            UnopenedPack unopenedPack = this.packRepository.getPack(string);
            if (unopenedPack != null) {
                list.add(unopenedPack);
            } else {
                LOGGER.warn("Missing data pack {}", string);
            }
        }

        this.packRepository.select(list);
        this.reloadDataPacks(worldData);
    }

    public void prepareWorlds() {
        int i = 16;
        int j = 4;
        int k = 12;
        int l = 192;
        int m = 625;
        this.setLoadingStage(new TranslatableText("menu.generatingTerrain"));
        int n = 0;
        LOGGER.info("Preparing start region for level 0");
        ServerWorld serverWorld = this.worlds[0];
        BlockPos blockPos = serverWorld.getSpawnPoint();
        List<ChunkPos> list = Lists.newArrayList();
        Set<ChunkPos> set = Sets.newConcurrentHashSet();
        Stopwatch stopwatch = Stopwatch.createStarted();

        for (int o = -192; o <= 192 && this.isRunning(); o += 16) {
            for (int p = -192; p <= 192 && this.isRunning(); p += 16) {
                list.add(new ChunkPos(blockPos.getX() + o >> 4, blockPos.getZ() + p >> 4));
            }

            CompletableFuture<?> completableFuture = serverWorld.getChunkSource().generateChunks(list, worldChunk -> set.add(worldChunk.getPos()));

            while (!completableFuture.isDone()) {
                try {
                    completableFuture.get(1L, TimeUnit.SECONDS);
                } catch (InterruptedException | ExecutionException exception) {
                    throw new RuntimeException(exception);
                } catch (TimeoutException timeoutException) {
                    this.logProgress(new LiteralText("Preparing spawn area"), set.size() * 100 / 625);
                }
            }

            this.logProgress(new LiteralText("Preparing spawn area"), set.size() * 100 / 625);
        }

        this.clearProgress();
        LOGGER.info("Time elapsed: {} ms", stopwatch.elapsed(TimeUnit.MILLISECONDS));
    }

    public void findResourcePack(String string, WorldStorage worldStorage) {
        File file = new File(worldStorage.getDirectory(), "resources.zip");
        if (file.isFile()) {
            try {
                this.setResourcePack("level://" + URLEncoder.encode(string, StandardCharsets.UTF_8.toString()) + "/" + "resources.zip", "");
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                LOGGER.warn("Something went wrong url encoding {}", string);
            }
        }
    }

    public abstract boolean shouldGenerateStructures();

    public abstract GameMode getDefaultGameMode();

    public abstract Difficulty getDefaultDifficulty();

    public abstract boolean isHardcore();

    public abstract int getOpPermissionLevel();

    public abstract boolean broadcastRconToOps();

    protected void logProgress(Text text, int i) {
        this.progressType = text;
        this.progress = i;
        LOGGER.info("{}: {}%", text.getString(), i);
    }

    protected void clearProgress() {
        this.progressType = null;
        this.progress = 0;
    }

    public void saveWorlds(boolean bl) {
        for (ServerWorld serverWorld : this.worlds) {
            if (serverWorld != null) {
                if (!bl) {
                    LOGGER.info("Saving chunks for level '{}'/{}", serverWorld.getData().getName(), serverWorld.dimension.getType().getKey());
                }

                try {
                    serverWorld.save(true, null);
                } catch (SessionLockException sessionLockException) {
                    LOGGER.warn(sessionLockException.getMessage());
                }
            }
        }
    }

    public void shutdown() {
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

            for (ServerWorld serverWorld : this.worlds) {
                if (serverWorld != null) {
                    serverWorld.savingDisabled = false;
                }
            }

            this.saveWorlds(false);

            for (ServerWorld serverWorld2 : this.worlds) {
                if (serverWorld2 != null) {
                    serverWorld2.close();
                }
            }
        }

        if (this.snooper.isInitialized()) {
            this.snooper.interrupt();
        }
    }

    public String getServerIp() {
        return this.serverIp;
    }

    public void setServerIp(String string) {
        this.serverIp = string;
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
                long l = 0L;
                this.status.setDescription(new LiteralText(this.motd));
                this.status.setVersion(new ServerStatus.Version("18w20c", 377));
                this.setStatus(this.status);

                while (this.running) {
                    long m = getTimeMillis();
                    long n = m - this.nextTickTime;
                    if (n > 2000L && this.nextTickTime - this.lastWarnTime >= 15000L) {
                        LOGGER.warn(
                            "Can't keep up! Did the system time change, or is the server overloaded? Running {}ms behind, skipping {} tick(s)", n, n / 50L
                        );
                        n = 2000L;
                        this.lastWarnTime = this.nextTickTime;
                    }

                    if (n < 0L) {
                        LOGGER.warn("Time ran backwards! Did the system time change?");
                        n = 0L;
                    }

                    l += n;
                    this.nextTickTime = m;
                    if (this.worlds[0].canSkipNight()) {
                        this.tick();
                        l = 0L;
                    } else {
                        while (l > 50L) {
                            l -= 50L;
                            this.tick();
                        }
                    }

                    Thread.sleep(Math.max(1L, 50L - l));
                    this.loading = true;
                }
            } else {
                this.onServerCrashed(null);
            }
        } catch (Throwable throwable2) {
            LOGGER.error("Encountered an unexpected exception", throwable2);
            CrashReport crashReport = null;
            if (throwable2 instanceof CrashException) {
                crashReport = this.populateCrashReport(((CrashException)throwable2).getReport());
            } else {
                crashReport = this.populateCrashReport(new CrashReport("Exception in server tick loop", throwable2));
            }

            File file = new File(
                new File(this.getRunDir(), "crash-reports"), "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt"
            );
            if (crashReport.writeToFile(file)) {
                LOGGER.error("This crash report has been saved to: {}", file.getAbsolutePath());
            } else {
                LOGGER.error("We were unable to save this crash report to disk.");
            }

            this.onServerCrashed(crashReport);
        } finally {
            try {
                this.stopped = true;
                this.shutdown();
            } catch (Throwable throwable4) {
                LOGGER.error("Exception stopping the server", throwable4);
            } finally {
                this.exit();
            }
        }
    }

    public void setStatus(ServerStatus serverStatus) {
        File file = this.getFile("server-icon.png");
        if (!file.exists()) {
            file = this.getWorldStorageSource().getFile(this.getWorldSaveName(), "icon.png");
        }

        if (file.isFile()) {
            ByteBuf byteBuf = Unpooled.buffer();

            try {
                BufferedImage bufferedImage = ImageIO.read(file);
                Validate.validState(bufferedImage.getWidth() == 64, "Must be 64 pixels wide");
                Validate.validState(bufferedImage.getHeight() == 64, "Must be 64 pixels high");
                ImageIO.write(bufferedImage, "PNG", new ByteBufOutputStream(byteBuf));
                ByteBuffer byteBuffer = Base64.getEncoder().encode(byteBuf.nioBuffer());
                serverStatus.setFavicon("data:image/png;base64," + StandardCharsets.UTF_8.decode(byteBuffer).toString());
            } catch (Exception exception) {
                LOGGER.error("Couldn't load server icon", exception);
            } finally {
                byteBuf.release();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean hasIcon() {
        this.hasIcon = this.hasIcon || this.getIcon().isFile();
        return this.hasIcon;
    }

    @Environment(EnvType.CLIENT)
    public File getIcon() {
        return this.getWorldStorageSource().getFile(this.getWorldSaveName(), "icon.png");
    }

    public File getRunDir() {
        return new File(".");
    }

    public void onServerCrashed(CrashReport crashReport) {
    }

    public void exit() {
    }

    public void tick() {
        long l = System.nanoTime();
        this.ticks++;
        if (this.profiling) {
            this.profiling = false;
            this.profiler.reset(this.ticks);
        }

        this.profiler.push("root");
        this.tickWorlds();
        if (l - this.lastPlayerSampleUpdate >= 5000000000L) {
            this.lastPlayerSampleUpdate = l;
            this.status.setPlayers(new ServerStatus.Players(this.getMaxPlayerCount(), this.getPlayerCount()));
            GameProfile[] gameProfiles = new GameProfile[Math.min(this.getPlayerCount(), 12)];
            int i = MathHelper.nextInt(this.random, 0, this.getPlayerCount() - gameProfiles.length);

            for (int j = 0; j < gameProfiles.length; j++) {
                gameProfiles[j] = this.playerManager.getAll().get(i + j).getGameProfile();
            }

            Collections.shuffle(Arrays.asList(gameProfiles));
            this.status.getPlayers().set(gameProfiles);
        }

        if (this.ticks % 900 == 0) {
            this.profiler.push("save");
            this.playerManager.saveAll();
            this.saveWorlds(true);
            this.profiler.pop();
        }

        this.profiler.push("tallying");
        this.averageTickTimes[this.ticks % 100] = System.nanoTime() - l;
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
                Utils.run(this.pendingEvents.poll(), LOGGER);
            }
        }

        this.profiler.swap("commandFunctions");
        this.getFunctions().tick();
        this.profiler.swap("levels");

        for (int i = 0; i < this.worlds.length; i++) {
            long l = System.nanoTime();
            if (i == 0 || this.isNetherAllowed()) {
                ServerWorld serverWorld = this.worlds[i];
                this.profiler.push(() -> serverWorld.getData().getName());
                if (this.ticks % 20 == 0) {
                    this.profiler.push("timeSync");
                    this.playerManager
                        .sendPacket(
                            new WorldTimeS2CPacket(serverWorld.getTime(), serverWorld.getTimeOfDay(), serverWorld.getGameRules().getBoolean("doDaylightCycle")),
                            serverWorld.dimension.getType().getId()
                        );
                    this.profiler.pop();
                }

                this.profiler.push("tick");

                try {
                    serverWorld.tick();
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Exception ticking world");
                    serverWorld.populateCrashReport(crashReport);
                    throw new CrashException(crashReport);
                }

                try {
                    serverWorld.tickEntities();
                } catch (Throwable throwable2) {
                    CrashReport crashReport2 = CrashReport.of(throwable2, "Exception ticking world entities");
                    serverWorld.populateCrashReport(crashReport2);
                    throw new CrashException(crashReport2);
                }

                this.profiler.pop();
                this.profiler.push("tracker");
                serverWorld.getEntityMap().tick();
                this.profiler.pop();
                this.profiler.pop();
            }

            this.worldTickTimes[i][this.ticks % 100] = System.nanoTime() - l;
        }

        this.profiler.swap("connection");
        this.getConnection().tick();
        this.profiler.swap("players");
        this.playerManager.tick();
        this.profiler.swap("tickables");

        for (int j = 0; j < this.tickables.size(); j++) {
            this.tickables.get(j).tick();
        }

        this.profiler.pop();
    }

    public boolean isNetherAllowed() {
        return true;
    }

    public void addTickable(Tickable tickable) {
        this.tickables.add(tickable);
    }

    public static void main(String[] strings) {
        Bootstrap.init();

        try {
            boolean bl = true;
            String string = null;
            String string2 = ".";
            String string3 = null;
            boolean bl2 = false;
            boolean bl3 = false;
            int i = -1;

            for (int j = 0; j < strings.length; j++) {
                String string4 = strings[j];
                String string5 = j == strings.length - 1 ? null : strings[j + 1];
                boolean bl4 = false;
                if ("nogui".equals(string4) || "--nogui".equals(string4)) {
                    bl = false;
                } else if ("--port".equals(string4) && string5 != null) {
                    bl4 = true;

                    try {
                        i = Integer.parseInt(string5);
                    } catch (NumberFormatException var14) {
                    }
                } else if ("--singleplayer".equals(string4) && string5 != null) {
                    bl4 = true;
                    string = string5;
                } else if ("--universe".equals(string4) && string5 != null) {
                    bl4 = true;
                    string2 = string5;
                } else if ("--world".equals(string4) && string5 != null) {
                    bl4 = true;
                    string3 = string5;
                } else if ("--demo".equals(string4)) {
                    bl2 = true;
                } else if ("--bonusChest".equals(string4)) {
                    bl3 = true;
                }

                if (bl4) {
                    j++;
                }
            }

            YggdrasilAuthenticationService yggdrasilAuthenticationService = new YggdrasilAuthenticationService(Proxy.NO_PROXY, UUID.randomUUID().toString());
            MinecraftSessionService minecraftSessionService = yggdrasilAuthenticationService.createMinecraftSessionService();
            GameProfileRepository gameProfileRepository = yggdrasilAuthenticationService.createProfileRepository();
            GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, new File(string2, USER_CACHE_FILE.getName()));
            final DedicatedServer dedicatedServer = new DedicatedServer(
                new File(string2),
                DataFixes.createDataFixerUpper(),
                yggdrasilAuthenticationService,
                minecraftSessionService,
                gameProfileRepository,
                gameProfileCache
            );
            if (string != null) {
                dedicatedServer.setUsername(string);
            }

            if (string3 != null) {
                dedicatedServer.setWorldSaveName(string3);
            }

            if (i >= 0) {
                dedicatedServer.setServerPort(i);
            }

            if (bl2) {
                dedicatedServer.setDemo(true);
            }

            if (bl3) {
                dedicatedServer.enableBonusChest(true);
            }

            if (bl && !GraphicsEnvironment.isHeadless()) {
                dedicatedServer.createGui();
            }

            dedicatedServer.start();
            Thread thread = new Thread("Server Shutdown Thread") {
                @Override
                public void run() {
                    dedicatedServer.shutdown();
                }
            };
            thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
            Runtime.getRuntime().addShutdownHook(thread);
        } catch (Exception exception) {
            LOGGER.fatal("Failed to start the minecraft server", exception);
        }
    }

    public void start() {
        this.thread = new Thread(this, "Server thread");
        this.thread.setUncaughtExceptionHandler((thread, throwable) -> LOGGER.error(throwable));
        this.thread.start();
    }

    public File getFile(String string) {
        return new File(this.getRunDir(), string);
    }

    public void info(String string) {
        LOGGER.info(string);
    }

    public void warn(String string) {
        LOGGER.warn(string);
    }

    public ServerWorld getWorld(int i) {
        if (i == -1) {
            return this.worlds[1];
        } else {
            return i == 1 ? this.worlds[2] : this.worlds[0];
        }
    }

    public ServerWorld getWorld(DimensionType dimensionType) {
        if (dimensionType == DimensionType.NETHER) {
            return this.worlds[1];
        } else {
            return dimensionType == DimensionType.THE_END ? this.worlds[2] : this.worlds[0];
        }
    }

    public String getGameVersion() {
        return "18w20c";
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

    public boolean isDebuggingEnabled() {
        return false;
    }

    public void error(String string) {
        LOGGER.error(string);
    }

    public void log(String string) {
        if (this.isDebuggingEnabled()) {
            LOGGER.info(string);
        }
    }

    public String getServerModName() {
        return "vanilla";
    }

    public CrashReport populateCrashReport(CrashReport crashReport) {
        crashReport.getSystemDetails().add("Profiler Position", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return MinecraftServer.this.profiler.isProfiling() ? MinecraftServer.this.profiler.getCurrentLocation() : "N/A (disabled)";
            }
        });
        if (this.playerManager != null) {
            crashReport.getSystemDetails()
                .add(
                    "Player Count",
                    new CrashReportDetail<String>() {
                        public String call() {
                            return MinecraftServer.this.playerManager.getCount()
                                + " / "
                                + MinecraftServer.this.playerManager.getMaxCount()
                                + "; "
                                + MinecraftServer.this.playerManager.getAll();
                        }
                    }
                );
        }

        crashReport.getSystemDetails().add("Data Packs", () -> {
            StringBuilder stringBuilder = new StringBuilder();

            for (UnopenedPack unopenedPack : this.packRepository.getSelected()) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(", ");
                }

                stringBuilder.append(unopenedPack.getId());
                if (!unopenedPack.getCompatibility().isCompatible()) {
                    stringBuilder.append(" (incompatible)");
                }
            }

            return stringBuilder.toString();
        });
        return crashReport;
    }

    public boolean hasGameDirectory() {
        return this.gameDirectory != null;
    }

    @Override
    public void sendMessage(Text text) {
        LOGGER.info(text.getString());
    }

    public KeyPair getKeyPair() {
        return this.keyPair;
    }

    public int getServerPort() {
        return this.serverPort;
    }

    public void setServerPort(int i) {
        this.serverPort = i;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String string) {
        this.username = string;
    }

    public boolean isSingleplayer() {
        return this.username != null;
    }

    public String getWorldSaveName() {
        return this.worldSaveName;
    }

    public void setWorldSaveName(String string) {
        this.worldSaveName = string;
    }

    public void setKeyPair(KeyPair keyPair) {
        this.keyPair = keyPair;
    }

    @Environment(EnvType.CLIENT)
    public void setWorldName(String string) {
        this.worldName = string;
    }

    @Environment(EnvType.CLIENT)
    public String getWorldName() {
        return this.worldName;
    }

    public void setDifficulty(Difficulty difficulty) {
        for (ServerWorld serverWorld : this.worlds) {
            if (serverWorld != null) {
                if (serverWorld.getData().isHardcore()) {
                    serverWorld.getData().setDifficulty(Difficulty.HARD);
                    serverWorld.setAllowedMobSpawns(true, true);
                } else if (this.isSingleplayer()) {
                    serverWorld.getData().setDifficulty(difficulty);
                    serverWorld.setAllowedMobSpawns(serverWorld.getDifficulty() != Difficulty.PEACEFUL, true);
                } else {
                    serverWorld.getData().setDifficulty(difficulty);
                    serverWorld.setAllowedMobSpawns(this.isMonsterSpawningEnabled(), this.spawnAnimals);
                }
            }
        }
    }

    public boolean isMonsterSpawningEnabled() {
        return true;
    }

    public boolean isDemo() {
        return this.demo;
    }

    public void setDemo(boolean bl) {
        this.demo = bl;
    }

    public void enableBonusChest(boolean bl) {
        this.bonusChestEnabled = bl;
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    public String getResourcePackUrl() {
        return this.resourcePackUrl;
    }

    public String getResourcePackHash() {
        return this.resourcePackHash;
    }

    public void setResourcePack(String string, String string2) {
        this.resourcePackUrl = string;
        this.resourcePackHash = string2;
    }

    @Override
    public void populateSnooper(Snooper snooper) {
        snooper.putDynamic("whitelist_enabled", false);
        snooper.putDynamic("whitelist_count", 0);
        if (this.playerManager != null) {
            snooper.putDynamic("players_current", this.getPlayerCount());
            snooper.putDynamic("players_max", this.getMaxPlayerCount());
            snooper.putDynamic("players_seen", this.playerManager.getSavedIds().length);
        }

        snooper.putDynamic("uses_auth", this.onlineMode);
        snooper.putDynamic("gui_state", this.hasGui() ? "enabled" : "disabled");
        snooper.putDynamic("run_time", (getTimeMillis() - snooper.getInitTime()) / 60L * 1000L);
        snooper.putDynamic("avg_tick_ms", (int)(MathHelper.average(this.averageTickTimes) * 1.0E-6));
        int i = 0;
        if (this.worlds != null) {
            for (ServerWorld serverWorld : this.worlds) {
                if (serverWorld != null) {
                    WorldData worldData = serverWorld.getData();
                    snooper.putDynamic("world[" + i + "][dimension]", serverWorld.dimension.getType().getId());
                    snooper.putDynamic("world[" + i + "][mode]", worldData.getDefaultGameMode());
                    snooper.putDynamic("world[" + i + "][difficulty]", serverWorld.getDifficulty());
                    snooper.putDynamic("world[" + i + "][hardcore]", worldData.isHardcore());
                    snooper.putDynamic("world[" + i + "][generator_name]", worldData.getGeneratorType().getKey());
                    snooper.putDynamic("world[" + i + "][generator_version]", worldData.getGeneratorType().getVersion());
                    snooper.putDynamic("world[" + i + "][height]", this.worldHeight);
                    snooper.putDynamic("world[" + i + "][chunks_loaded]", serverWorld.getChunkSource().size());
                    i++;
                }
            }
        }

        snooper.putDynamic("worlds", i);
    }

    @Override
    public void initSnooper(Snooper snooper) {
        snooper.putFixed("singleplayer", this.isSingleplayer());
        snooper.putFixed("server_brand", this.getServerModName());
        snooper.putFixed("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
        snooper.putFixed("dedicated", this.isDedicated());
    }

    @Override
    public boolean isSnooperEnabled() {
        return true;
    }

    public abstract boolean isDedicated();

    public boolean isOnlineMode() {
        return this.onlineMode;
    }

    public void setOnlineMode(boolean bl) {
        this.onlineMode = bl;
    }

    public boolean shouldPreventProxyConnections() {
        return this.preventProxyConnections;
    }

    public void setPreventProxyConnections(boolean bl) {
        this.preventProxyConnections = bl;
    }

    public boolean shouldSpawnAnimals() {
        return this.spawnAnimals;
    }

    public void setSpawnAnimals(boolean bl) {
        this.spawnAnimals = bl;
    }

    public boolean shouldSpawnNpcs() {
        return this.spawnNpcs;
    }

    public abstract boolean useNativeTransport();

    public void setSpawnNpcs(boolean bl) {
        this.spawnNpcs = bl;
    }

    public boolean isPvpEnabled() {
        return this.pvpEnabled;
    }

    public void setPvpEnabled(boolean bl) {
        this.pvpEnabled = bl;
    }

    public boolean isFlightEnabled() {
        return this.flightEnabled;
    }

    public void setFlightEnabled(boolean bl) {
        this.flightEnabled = bl;
    }

    public abstract boolean areCommandBlocksEnabled();

    public String getServerMotd() {
        return this.motd;
    }

    public void setMotd(String string) {
        this.motd = string;
    }

    public int getWorldHeight() {
        return this.worldHeight;
    }

    public void setWorldHeight(int i) {
        this.worldHeight = i;
    }

    public boolean hasStopped() {
        return this.stopped;
    }

    public PlayerManager getPlayerManager() {
        return this.playerManager;
    }

    public void setPlayerManager(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    public abstract boolean isPublished();

    public void setDefaultGameMode(GameMode gameMode) {
        for (ServerWorld serverWorld : this.worlds) {
            serverWorld.getData().setDefaultGameMode(gameMode);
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

    public abstract boolean publish(GameMode gameMode, boolean bl, int i);

    public int getTicks() {
        return this.ticks;
    }

    public void enableProfiling() {
        this.profiling = true;
    }

    public int getSpawnProtectionRadius() {
        return 16;
    }

    @Environment(EnvType.CLIENT)
    public Snooper getSnooper() {
        return this.snooper;
    }

    public boolean isSpawnProtected(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        return false;
    }

    public void setForceGameMode(boolean bl) {
        this.forceGameMode = bl;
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

    public void setPlayerIdleTimeout(int i) {
        this.playerIdleTimeout = i;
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

    public int getMaxWorldSize() {
        return 29999984;
    }

    public <V> ListenableFuture<V> executeTask(Callable<V> callable) {
        Validate.notNull(callable);
        if (!this.isOnSameThread() && !this.hasStopped()) {
            ListenableFutureTask<V> listenableFutureTask = ListenableFutureTask.create(callable);
            synchronized (this.pendingEvents) {
                this.pendingEvents.add(listenableFutureTask);
                return listenableFutureTask;
            }
        } else {
            try {
                return Futures.immediateFuture(callable.call());
            } catch (Exception exception) {
                return Futures.immediateFailedCheckedFuture(exception);
            }
        }
    }

    @Override
    public ListenableFuture<Object> executeTask(Runnable runnable) {
        Validate.notNull(runnable);
        return this.executeTask(Executors.callable(runnable));
    }

    @Override
    public boolean isOnSameThread() {
        return Thread.currentThread() == this.thread;
    }

    public int getNetworkCompressionThreshold() {
        return 256;
    }

    public long getNextTickTime() {
        return this.nextTickTime;
    }

    public Thread getThread() {
        return this.thread;
    }

    public DataFixerUpper getDataFixerUpper() {
        return this.dfu;
    }

    public int getSpawnRadius(@Nullable ServerWorld serverWorld) {
        return serverWorld != null ? serverWorld.getGameRules().getInt("spawnRadius") : 10;
    }

    public AdvancementManager getAdvancements() {
        return this.advancements;
    }

    public FunctionManager getFunctions() {
        return this.functions;
    }

    public void reloadResources() {
        if (!this.isOnSameThread()) {
            this.executeTask(this::reloadResources);
        } else {
            this.getPlayerManager().saveAll();
            this.packRepository.reload();
            this.reloadDataPacks(this.worlds[0].getData());
            this.getPlayerManager().reloadResources();
        }
    }

    private void reloadDataPacks(WorldData worldData) {
        List<UnopenedPack> list = Lists.newArrayList(this.packRepository.getSelected());

        for (UnopenedPack unopenedPack : this.packRepository.getAvailable()) {
            if (!worldData.getDisabledDataPacks().contains(unopenedPack.getId()) && !list.contains(unopenedPack)) {
                LOGGER.info("Found new data pack {}, loading it automatically", unopenedPack.getId());
                unopenedPack.getPosition().insert(list, unopenedPack, unopenedPackx -> unopenedPackx, false);
            }
        }

        this.packRepository.select(list);
        List<Pack> list2 = Lists.newArrayList();
        this.packRepository.getSelected().forEach(unopenedPackx -> list2.add(unopenedPackx.build()));
        this.resourceManager.reload(list2);
        worldData.getEnabledDataPacks().clear();
        worldData.getDisabledDataPacks().clear();
        this.packRepository.getSelected().forEach(unopenedPackx -> worldData.getEnabledDataPacks().add(unopenedPackx.getId()));
        this.packRepository.getAvailable().forEach(unopenedPackx -> {
            if (!this.packRepository.getSelected().contains(unopenedPackx)) {
                worldData.getDisabledDataPacks().add(unopenedPackx.getId());
            }
        });
    }

    public void kickNotWhitelistedPlayers(CommandSourceStack commandSourceStack) {
        if (this.shouldEnforceWhitelist()) {
            PlayerManager playerManager = commandSourceStack.getServer().getPlayerManager();
            Whitelist whitelist = playerManager.getWhitelist();
            if (whitelist.isEnabled()) {
                for (ServerPlayerEntity serverPlayerEntity : Lists.newArrayList(playerManager.getAll())) {
                    if (!whitelist.isWhitelisted(serverPlayerEntity.getGameProfile())) {
                        serverPlayerEntity.networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.not_whitelisted"));
                    }
                }
            }
        }
    }

    public ReloadableResourceManager getResourceManager() {
        return this.resourceManager;
    }

    public PackRepository<UnopenedPack> getDataPackManager() {
        return this.packRepository;
    }

    @Environment(EnvType.CLIENT)
    public Text getProgressType() {
        return this.progressType;
    }

    @Environment(EnvType.CLIENT)
    public int getProgress() {
        return this.progress;
    }

    public CommandManager getCommandHandler() {
        return this.commandHandler;
    }

    public CommandSourceStack createCommandSourceStack() {
        return new CommandSourceStack(
            this,
            this.worlds[0] == null ? Vec3d.ZERO : new Vec3d(this.worlds[0].getSpawnPoint()),
            Vec2f.ZERO,
            this.worlds[0],
            4,
            "Server",
            new LiteralText("Server"),
            this,
            null
        );
    }

    @Override
    public boolean sendCommandSuccess() {
        return true;
    }

    @Override
    public boolean sendCommandFailure() {
        return true;
    }

    public CraftingManager getCraftingManager() {
        return this.craftingManager;
    }

    public TagManager getTags() {
        return this.tags;
    }

    public ServerScoreboard getScoreboard() {
        return this.scoreboard;
    }

    public LootTables getLootTables() {
        return this.lootTables;
    }

    public GameRules getGameRules() {
        return this.worlds[0].getGameRules();
    }

    public CustomBossEvents getCustomBossEvents() {
        return this.customBossEvents;
    }

    public boolean shouldEnforceWhitelist() {
        return this.enforceWhitelist;
    }

    public void setEnforceWhitelist(boolean bl) {
        this.enforceWhitelist = bl;
    }
}

