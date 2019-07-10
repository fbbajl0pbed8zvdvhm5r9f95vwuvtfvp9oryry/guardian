package net.minecraft.server;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.datafixers.DataFixer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.net.Proxy;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.client.FrameTimeLogger;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ReloadableResourceManager;
import net.minecraft.resource.manager.SimpleReloadableResourceManager;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackType;
import net.minecraft.resource.pack.repository.DirectoryRepositorySource;
import net.minecraft.resource.pack.repository.PackRepository;
import net.minecraft.resource.pack.repository.UnopenedPack;
import net.minecraft.scoreboard.SavedScoreboardData;
import net.minecraft.server.boss.CustomBossEvents;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.resource.pack.DataPacks;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.world.ReadOnlyServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.tag.TagManager;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_08114195;
import net.minecraft.unmapped.C_19746946;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_36465616;
import net.minecraft.unmapped.C_61669465;
import net.minecraft.unmapped.C_63795010;
import net.minecraft.unmapped.C_74804493;
import net.minecraft.unmapped.C_75765617;
import net.minecraft.unmapped.C_78821150;
import net.minecraft.unmapped.C_88680675;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.SavedForcedChunkData;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.loot.LootTables;
import net.minecraft.world.saveddata.SavedDataDirtyMarker;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MinecraftServer extends C_08114195<C_36465616> implements SnooperPopulator, CommandSource, AutoCloseable, Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final File USER_CACHE_FILE = new File("usercache.json");
    private static final CompletableFuture<C_75765617> f_57377239 = CompletableFuture.completedFuture(C_75765617.INSTANCE);
    public static final WorldSettings f_99517375 = new WorldSettings("North Carolina".hashCode(), GameMode.SURVIVAL, true, false, WorldGeneratorType.DEFAULT)
        .enableBonusChest();
    private final WorldStorageSource worldStorageSource;
    private final Snooper snooper = new Snooper("server", this, Utils.getTimeMillis());
    private final File gameDirectory;
    private final List<Runnable> tickables = Lists.newArrayList();
    private final C_78821150 profiler = new C_78821150(this::getTicks);
    private final ConnectionListener connection;
    protected final C_88680675 f_52740393;
    private final ServerStatus status = new ServerStatus();
    private final Random random = new Random();
    private final DataFixer dfu;
    private String serverIp;
    private int serverPort = -1;
    private final Map<DimensionType, ServerWorld> worlds = Maps.newIdentityHashMap();
    private PlayerManager playerManager;
    private volatile boolean running = true;
    private boolean stopped;
    private int ticks;
    protected final Proxy proxy;
    private boolean onlineMode;
    private boolean preventProxyConnections;
    private boolean spawnAnimals;
    private boolean spawnNpcs;
    private boolean pvpEnabled;
    private boolean flightEnabled;
    @Nullable
    private String motd;
    private int worldHeight;
    private int playerIdleTimeout;
    public final long[] averageTickTimes = new long[100];
    @Nullable
    private KeyPair keyPair;
    @Nullable
    private String username;
    private final String worldSaveName;
    @Nullable
    @Environment(EnvType.CLIENT)
    private String worldName;
    private boolean demo;
    private boolean bonusChestEnabled;
    private String resourcePackUrl = "";
    private String resourcePackHash = "";
    private volatile boolean loading;
    private long lastWarnTime;
    @Nullable
    private Text loadingStage;
    private boolean profiling;
    private boolean forceGameMode;
    @Nullable
    private final YggdrasilAuthenticationService authService;
    private final MinecraftSessionService sessionService;
    private final GameProfileRepository gameProfileRepository;
    private final GameProfileCache gameProfileCache;
    private long lastPlayerSampleUpdate;
    protected final Thread thread = Utils.make(
        new Thread(this, "Server thread"), thread -> thread.setUncaughtExceptionHandler((threadx, throwable) -> LOGGER.error(throwable))
    );
    private long nextTickTime = Utils.getTimeMillis();
    private long f_91369690;
    private boolean f_71059040;
    @Environment(EnvType.CLIENT)
    private boolean hasIcon;
    private final ReloadableResourceManager resourceManager = new SimpleReloadableResourceManager(PackType.SERVER_DATA, this.thread);
    private final PackRepository<UnopenedPack> packRepository = new PackRepository<>(UnopenedPack::new);
    @Nullable
    private DirectoryRepositorySource packSource;
    private final CommandManager commandHandler;
    private final CraftingManager craftingManager = new CraftingManager();
    private final TagManager tags = new TagManager();
    private final ServerScoreboard scoreboard = new ServerScoreboard(this);
    private final CustomBossEvents customBossEvents = new CustomBossEvents(this);
    private final LootTables lootTables = new LootTables();
    private final AdvancementManager advancements = new AdvancementManager();
    private final FunctionManager functions = new FunctionManager(this);
    private final FrameTimeLogger f_18532875 = new FrameTimeLogger();
    private boolean enforceWhitelist;
    private boolean forceUpgrade;
    private boolean f_60815937;
    private float averageTickTime;
    private final Executor f_24082877;
    @Nullable
    private String f_95582995;

    public MinecraftServer(
        File file,
        Proxy proxy,
        DataFixer dataFixer,
        CommandManager commandManager,
        YggdrasilAuthenticationService yggdrasilAuthenticationService,
        MinecraftSessionService minecraftSessionService,
        GameProfileRepository gameProfileRepository,
        GameProfileCache gameProfileCache,
        C_88680675 c_88680675,
        String string
    ) {
        super("Server");
        this.proxy = proxy;
        this.commandHandler = commandManager;
        this.authService = yggdrasilAuthenticationService;
        this.sessionService = minecraftSessionService;
        this.gameProfileRepository = gameProfileRepository;
        this.gameProfileCache = gameProfileCache;
        this.gameDirectory = file;
        this.connection = new ConnectionListener(this);
        this.f_52740393 = c_88680675;
        this.worldStorageSource = new WorldStorageSource(file.toPath(), file.toPath().resolve("../backups"), dataFixer);
        this.dfu = dataFixer;
        this.resourceManager.addListener(this.tags);
        this.resourceManager.addListener(this.craftingManager);
        this.resourceManager.addListener(this.lootTables);
        this.resourceManager.addListener(this.functions);
        this.resourceManager.addListener(this.advancements);
        this.f_24082877 = Utils.m_82786589();
        this.worldSaveName = string;
    }

    private void m_28314401(SavedDataStorage savedDataStorage) {
        SavedScoreboardData savedScoreboardData = savedDataStorage.m_34885892(SavedScoreboardData::new, "scoreboard");
        savedScoreboardData.setScoreboard(this.getScoreboard());
        this.getScoreboard().addDirtyListener(new SavedDataDirtyMarker(savedScoreboardData));
    }

    protected abstract boolean init() throws IOException;

    protected void convertWorld(String string) {
        if (this.getWorldStorageSource().isConvertible(string)) {
            LOGGER.info("Converting map!");
            this.setLoadingStage(new TranslatableText("menu.convertingLevel"));
            this.getWorldStorageSource().m_42636472(string, new ProgressListener() {
                private long lastLogTime = Utils.getTimeMillis();

                @Override
                public void progressStartNoAbort(Text text) {
                }

                @Environment(EnvType.CLIENT)
                @Override
                public void updateTitle(Text text) {
                }

                @Override
                public void progressStagePercentage(int i) {
                    if (Utils.getTimeMillis() - this.lastLogTime >= 1000L) {
                        this.lastLogTime = Utils.getTimeMillis();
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

        if (this.forceUpgrade) {
            LOGGER.info("Forcing world upgrade!");
            WorldData worldData = this.getWorldStorageSource().needsConversion(this.getWorldSaveName());
            if (worldData != null) {
                C_63795010 c_63795010 = new C_63795010(this.getWorldSaveName(), this.getWorldStorageSource(), worldData, this.f_60815937);
                Text text = null;

                while (!c_63795010.m_39023156()) {
                    Text text2 = c_63795010.m_25779707();
                    if (text != text2) {
                        text = text2;
                        LOGGER.info(c_63795010.m_25779707().getString());
                    }

                    int i = c_63795010.m_94735791();
                    if (i > 0) {
                        int j = c_63795010.m_63432642() + c_63795010.m_44556679();
                        LOGGER.info("{}% completed ({} / {} chunks)...", MathHelper.floor((float)j / i * 100.0F), j, i);
                    }

                    if (this.hasStopped()) {
                        c_63795010.m_67141268();
                    } else {
                        try {
                            Thread.sleep(1000L);
                        } catch (InterruptedException var8) {
                        }
                    }
                }
            }
        }
    }

    protected synchronized void setLoadingStage(Text text) {
        this.loadingStage = text;
    }

    protected void loadWorld(String string, String string2, long l, WorldGeneratorType worldGeneratorType, JsonElement jsonElement) {
        this.convertWorld(string);
        this.setLoadingStage(new TranslatableText("menu.loadingLevel"));
        AlphaWorldStorage alphaWorldStorage = this.getWorldStorageSource().get(string, this);
        this.findResourcePack(this.getWorldSaveName(), alphaWorldStorage);
        WorldData worldData = alphaWorldStorage.m_16306786();
        WorldSettings worldSettings;
        if (worldData == null) {
            if (this.isDemo()) {
                worldSettings = f_99517375;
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

        this.loadDataPacks(alphaWorldStorage.m_52081685(), worldData);
        C_27121018 c_27121018 = this.f_52740393.m_23126523(11);
        this.initWorlds(alphaWorldStorage, worldData, worldSettings, c_27121018);
        this.setDifficulty(this.getDefaultDifficulty(), true);
        this.prepareWorlds(c_27121018);
    }

    protected void initWorlds(AlphaWorldStorage alphaWorldStorage, WorldData worldData, WorldSettings worldSettings, C_27121018 c_27121018) {
        if (this.isDemo()) {
            worldData.setSettings(f_99517375);
        }

        ServerWorld serverWorld = new ServerWorld(this, this.f_24082877, alphaWorldStorage, worldData, DimensionType.OVERWORLD, this.profiler, c_27121018);
        this.worlds.put(DimensionType.OVERWORLD, serverWorld);
        this.m_28314401(serverWorld.m_56962503());
        serverWorld.getWorldBorder().m_59500507(worldData);
        ServerWorld serverWorld2 = this.getWorld(DimensionType.OVERWORLD);
        if (!worldData.isInitialized()) {
            try {
                serverWorld2.m_94503539(worldSettings);
                if (worldData.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
                    this.m_89241358(worldData);
                }

                worldData.setInitialized(true);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Exception initializing level");

                try {
                    serverWorld2.populateCrashReport(crashReport);
                } catch (Throwable var10) {
                }

                throw new CrashException(crashReport);
            }

            worldData.setInitialized(true);
        }

        this.getPlayerManager().setWorld(serverWorld2);
        if (worldData.getCustomBossEvents() != null) {
            this.getCustomBossEvents().readNbt(worldData.getCustomBossEvents());
        }

        for (DimensionType dimensionType : DimensionType.getAll()) {
            if (dimensionType != DimensionType.OVERWORLD) {
                this.worlds
                    .put(
                        dimensionType,
                        new ReadOnlyServerWorld(serverWorld2, this, this.f_24082877, alphaWorldStorage, dimensionType, this.profiler, c_27121018)
                    );
            }
        }
    }

    private void m_89241358(WorldData worldData) {
        worldData.setAllowStructures(false);
        worldData.setAllowCommands(true);
        worldData.setRaining(false);
        worldData.setThundering(false);
        worldData.setClearWeatherTime(1000000000);
        worldData.setTimeOfDay(6000L);
        worldData.setDefaultGameMode(GameMode.SPECTATOR);
        worldData.setHardcore(false);
        worldData.setDifficulty(Difficulty.PEACEFUL);
        worldData.setDifficultyLocked(true);
        worldData.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, this);
    }

    protected void loadDataPacks(File file, WorldData worldData) {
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

    protected void prepareWorlds(C_27121018 c_27121018) {
        this.setLoadingStage(new TranslatableText("menu.generatingTerrain"));
        ServerWorld serverWorld = this.getWorld(DimensionType.OVERWORLD);
        LOGGER.info("Preparing start region for dimension " + DimensionType.getKey(serverWorld.dimension.getType()));
        BlockPos blockPos = serverWorld.getSpawnPoint();
        c_27121018.m_14812484(new ChunkPos(blockPos));
        ServerChunkCache serverChunkCache = serverWorld.getChunkSource();
        serverChunkCache.m_01002137().m_53375474(500);
        this.nextTickTime = Utils.getTimeMillis();
        serverChunkCache.m_94955033(C_61669465.START, new ChunkPos(blockPos), 11, C_75765617.INSTANCE);

        while (serverChunkCache.m_49309773() != 441) {
            this.nextTickTime = Utils.getTimeMillis() + 10L;
            this.m_83688254();
        }

        this.nextTickTime = Utils.getTimeMillis() + 10L;
        this.m_83688254();

        for (DimensionType dimensionType : DimensionType.getAll()) {
            SavedForcedChunkData savedForcedChunkData = this.getWorld(dimensionType).m_56962503().m_08516238(SavedForcedChunkData::new, "chunks");
            if (savedForcedChunkData != null) {
                ServerWorld serverWorld2 = this.getWorld(dimensionType);
                LongIterator longIterator = savedForcedChunkData.getForcedChunks().iterator();

                while (longIterator.hasNext()) {
                    long l = longIterator.nextLong();
                    ChunkPos chunkPos = new ChunkPos(l);
                    serverWorld2.getChunkSource().m_51642709(chunkPos, true);
                }
            }
        }

        this.nextTickTime = Utils.getTimeMillis() + 10L;
        this.m_83688254();
        c_27121018.m_23012151();
        serverChunkCache.m_01002137().m_53375474(5);
    }

    protected void findResourcePack(String string, AlphaWorldStorage alphaWorldStorage) {
        File file = new File(alphaWorldStorage.m_52081685(), "resources.zip");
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

    public abstract int m_80724457();

    public abstract boolean broadcastRconToOps();

    public boolean saveWorlds(boolean bl, boolean bl2, boolean bl3) {
        boolean bl4 = false;

        for (ServerWorld serverWorld : this.getWorlds()) {
            if (!bl) {
                LOGGER.info("Saving chunks for level '{}'/{}", serverWorld.getData().getName(), DimensionType.getKey(serverWorld.dimension.getType()));
            }

            try {
                serverWorld.save(null, bl2, serverWorld.savingDisabled && !bl3);
            } catch (SessionLockException sessionLockException) {
                LOGGER.warn(sessionLockException.getMessage());
            }

            bl4 = true;
        }

        ServerWorld serverWorld2 = this.getWorld(DimensionType.OVERWORLD);
        WorldData worldData = serverWorld2.getData();
        serverWorld2.getWorldBorder().m_06498337(worldData);
        worldData.setCustomBossEvents(this.getCustomBossEvents().toNbt());
        serverWorld2.m_73575718().m_92317641(worldData, this.getPlayerManager().getSingleplayerData());
        return bl4;
    }

    @Override
    public void close() {
        this.shutdown();
    }

    protected void shutdown() {
        LOGGER.info("Stopping server");
        if (this.getConnection() != null) {
            this.getConnection().close();
        }

        if (this.playerManager != null) {
            LOGGER.info("Saving players");
            this.playerManager.saveAll();
            this.playerManager.onServerClosed();
        }

        LOGGER.info("Saving worlds");

        for (ServerWorld serverWorld : this.getWorlds()) {
            if (serverWorld != null) {
                serverWorld.savingDisabled = false;
            }
        }

        this.saveWorlds(false, true, false);

        for (ServerWorld serverWorld2 : this.getWorlds()) {
            if (serverWorld2 != null) {
                try {
                    serverWorld2.close();
                } catch (IOException iOException) {
                    LOGGER.error("Exception closing the level", iOException);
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

    public void stop(boolean bl) {
        this.running = false;
        if (bl) {
            try {
                this.thread.join();
            } catch (InterruptedException interruptedException) {
                LOGGER.error("Error while shutting down", interruptedException);
            }
        }
    }

    @Override
    public void run() {
        try {
            if (this.init()) {
                this.nextTickTime = Utils.getTimeMillis();
                this.status.setDescription(new LiteralText(this.motd));
                this.status.setVersion(new ServerStatus.Version(SharedConstants.m_66841122().getName(), SharedConstants.m_66841122().getProtocolVersion()));
                this.setStatus(this.status);

                while (this.running) {
                    long l = Utils.getTimeMillis() - this.nextTickTime;
                    if (l > 2000L && this.nextTickTime - this.lastWarnTime >= 15000L) {
                        long m = l / 50L;
                        LOGGER.warn("Can't keep up! Is the server overloaded? Running {}ms or {} ticks behind", l, m);
                        this.nextTickTime += m * 50L;
                        this.lastWarnTime = this.nextTickTime;
                    }

                    this.nextTickTime += 50L;
                    if (this.profiling) {
                        this.profiling = false;
                        this.profiler.m_84934006().m_46542442();
                    }

                    this.profiler.start();
                    this.profiler.push("tick");
                    this.tick(this::hasTimeLeft);
                    this.profiler.swap("nextTickWait");
                    this.f_71059040 = true;
                    this.f_91369690 = Math.max(Utils.getTimeMillis() + 50L, this.nextTickTime);
                    this.m_83688254();
                    this.profiler.pop();
                    this.profiler.stop();
                    this.loading = true;
                }
            } else {
                this.onServerCrashed(null);
            }
        } catch (Throwable throwable2) {
            LOGGER.error("Encountered an unexpected exception", throwable2);
            CrashReport crashReport;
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

    private boolean hasTimeLeft() {
        return this.m_59088784() || Utils.getTimeMillis() < (this.f_71059040 ? this.f_91369690 : this.nextTickTime);
    }

    protected void m_83688254() {
        this.runAllTasks();
        this.managedBlock(() -> !this.hasTimeLeft());
    }

    protected C_36465616 wrapTask(Runnable runnable) {
        return new C_36465616(this.ticks, runnable);
    }

    protected boolean shouldRun(C_36465616 c_36465616) {
        return c_36465616.m_54948933() + 3 < this.ticks || this.hasTimeLeft();
    }

    @Override
    public boolean runNextTask() {
        boolean bl = this.m_11649563();
        this.f_71059040 = bl;
        return bl;
    }

    private boolean m_11649563() {
        if (super.runNextTask()) {
            return true;
        }

        if (this.hasTimeLeft()) {
            for (ServerWorld serverWorld : this.getWorlds()) {
                if (serverWorld.getChunkSource().m_76590268()) {
                    return true;
                }
            }
        }

        return false;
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
                serverStatus.setFavicon("data:image/png;base64," + StandardCharsets.UTF_8.decode(byteBuffer));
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

    protected void onServerCrashed(CrashReport crashReport) {
    }

    protected void exit() {
    }

    protected void tick(BooleanSupplier booleanSupplier) {
        long l = Utils.getTimeNanos();
        this.ticks++;
        this.tickWorlds(booleanSupplier);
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

        if (this.ticks % 6000 == 0) {
            LOGGER.debug("Autosave started");
            this.profiler.push("save");
            this.playerManager.saveAll();
            this.saveWorlds(true, false, false);
            this.profiler.pop();
            LOGGER.debug("Autosave finished");
        }

        this.profiler.push("snooper");
        if (!this.snooper.isInitialized() && this.ticks > 100) {
            this.snooper.init();
        }

        if (this.ticks % 6000 == 0) {
            this.snooper.populate();
        }

        this.profiler.pop();
        this.profiler.push("tallying");
        long m = this.averageTickTimes[this.ticks % 100] = Utils.getTimeNanos() - l;
        this.averageTickTime = this.averageTickTime * 0.8F + (float)m / 1000000.0F * 0.19999999F;
        long n = Utils.getTimeNanos();
        this.f_18532875.log(n - l);
        this.profiler.pop();
    }

    protected void tickWorlds(BooleanSupplier booleanSupplier) {
        this.profiler.push("commandFunctions");
        this.getFunctions().m_12407198();
        this.profiler.swap("levels");

        for (ServerWorld serverWorld : this.getWorlds()) {
            if (serverWorld.dimension.getType() == DimensionType.OVERWORLD || this.isNetherAllowed()) {
                this.profiler.push(() -> serverWorld.getData().getName() + " " + Registry.DIMENSION_TYPE.getKey(serverWorld.dimension.getType()));
                if (this.ticks % 20 == 0) {
                    this.profiler.push("timeSync");
                    this.playerManager
                        .sendPacket(
                            new WorldTimeS2CPacket(
                                serverWorld.getTime(), serverWorld.getTimeOfDay(), serverWorld.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)
                            ),
                            serverWorld.dimension.getType()
                        );
                    this.profiler.pop();
                }

                this.profiler.push("tick");

                try {
                    serverWorld.tick(booleanSupplier);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Exception ticking world");
                    serverWorld.populateCrashReport(crashReport);
                    throw new CrashException(crashReport);
                }

                this.profiler.pop();
                this.profiler.pop();
            }
        }

        this.profiler.swap("connection");
        this.getConnection().tick();
        this.profiler.swap("players");
        this.playerManager.tick();
        this.profiler.swap("server gui refresh");

        for (int i = 0; i < this.tickables.size(); i++) {
            this.tickables.get(i).run();
        }

        this.profiler.pop();
    }

    public boolean isNetherAllowed() {
        return true;
    }

    public void addTickable(Runnable runnable) {
        this.tickables.add(runnable);
    }

    public static void main(String[] strings) {
        OptionParser optionParser = new OptionParser();
        OptionSpec<Void> optionSpec = optionParser.accepts("nogui");
        OptionSpec<Void> optionSpec2 = optionParser.accepts("initSettings", "Initializes 'server.properties' and 'eula.txt', then quits");
        OptionSpec<Void> optionSpec3 = optionParser.accepts("demo");
        OptionSpec<Void> optionSpec4 = optionParser.accepts("bonusChest");
        OptionSpec<Void> optionSpec5 = optionParser.accepts("forceUpgrade");
        OptionSpec<Void> optionSpec6 = optionParser.accepts("eraseCache");
        OptionSpec<Void> optionSpec7 = optionParser.accepts("help").forHelp();
        OptionSpec<String> optionSpec8 = optionParser.accepts("singleplayer").withRequiredArg();
        OptionSpec<String> optionSpec9 = optionParser.accepts("universe").withRequiredArg().defaultsTo(".");
        OptionSpec<String> optionSpec10 = optionParser.accepts("world").withRequiredArg();
        OptionSpec<Integer> optionSpec11 = optionParser.accepts("port").withRequiredArg().ofType(Integer.class).defaultsTo(-1);
        OptionSpec<String> optionSpec12 = optionParser.accepts("serverId").withRequiredArg();
        OptionSpec<String> optionSpec13 = optionParser.nonOptions();

        try {
            OptionSet optionSet = optionParser.parse(strings);
            if (optionSet.has(optionSpec7)) {
                optionParser.printHelpOn(System.err);
                return;
            }

            Path path = Paths.get("server.properties");
            C_74804493 c_74804493 = new C_74804493(path);
            c_74804493.m_76695027();
            Path path2 = Paths.get("eula.txt");
            Eula eula = new Eula(path2);
            if (optionSet.has(optionSpec2)) {
                LOGGER.info("Initialized '" + path.toAbsolutePath().toString() + "' and '" + path2.toAbsolutePath().toString() + "'");
                return;
            }

            if (!eula.isAccepted()) {
                LOGGER.info("You need to agree to the EULA in order to run the server. Go to eula.txt for more info.");
                return;
            }

            Bootstrap.init();
            Bootstrap.m_55361936();
            String string = optionSet.valueOf(optionSpec9);
            YggdrasilAuthenticationService yggdrasilAuthenticationService = new YggdrasilAuthenticationService(Proxy.NO_PROXY, UUID.randomUUID().toString());
            MinecraftSessionService minecraftSessionService = yggdrasilAuthenticationService.createMinecraftSessionService();
            GameProfileRepository gameProfileRepository = yggdrasilAuthenticationService.createProfileRepository();
            GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, new File(string, USER_CACHE_FILE.getName()));
            String string2 = Optional.ofNullable(optionSet.valueOf(optionSpec10)).orElse(c_74804493.m_90750633().f_22832516);
            final DedicatedServer dedicatedServer = new DedicatedServer(
                new File(string),
                c_74804493,
                DataFixes.getDataFixer(),
                yggdrasilAuthenticationService,
                minecraftSessionService,
                gameProfileRepository,
                gameProfileCache,
                C_19746946::new,
                string2
            );
            dedicatedServer.setUsername(optionSet.valueOf(optionSpec8));
            dedicatedServer.setServerPort(optionSet.valueOf(optionSpec11));
            dedicatedServer.setDemo(optionSet.has(optionSpec3));
            dedicatedServer.enableBonusChest(optionSet.has(optionSpec4));
            dedicatedServer.setForceUpgrade(optionSet.has(optionSpec5));
            dedicatedServer.m_38739879(optionSet.has(optionSpec6));
            dedicatedServer.m_56797786(optionSet.valueOf(optionSpec12));
            boolean bl = !optionSet.has(optionSpec) && !optionSet.valuesOf(optionSpec13).contains("nogui");
            if (bl && !GraphicsEnvironment.isHeadless()) {
                dedicatedServer.createGui();
            }

            dedicatedServer.start();
            Thread thread = new Thread("Server Shutdown Thread") {
                @Override
                public void run() {
                    dedicatedServer.stop(true);
                }
            };
            thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
            Runtime.getRuntime().addShutdownHook(thread);
        } catch (Exception exception) {
            LOGGER.fatal("Failed to start the minecraft server", exception);
        }
    }

    protected void m_56797786(String string) {
        this.f_95582995 = string;
    }

    protected void setForceUpgrade(boolean bl) {
        this.forceUpgrade = bl;
    }

    protected void m_38739879(boolean bl) {
        this.f_60815937 = bl;
    }

    public void start() {
        this.thread.start();
    }

    @Environment(EnvType.CLIENT)
    public boolean m_40208563() {
        return !this.thread.isAlive();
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

    public ServerWorld getWorld(DimensionType dimensionType) {
        return this.worlds.get(dimensionType);
    }

    public Iterable<ServerWorld> getWorlds() {
        return this.worlds.values();
    }

    public String getGameVersion() {
        return SharedConstants.m_66841122().getName();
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
        if (this.playerManager != null) {
            crashReport.getSystemDetails()
                .add("Player Count", () -> this.playerManager.getCount() + " / " + this.playerManager.getMaxCount() + "; " + this.playerManager.getAll());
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
        if (this.f_95582995 != null) {
            crashReport.getSystemDetails().add("Server Id", () -> this.f_95582995);
        }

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

    public void setDifficulty(Difficulty difficulty, boolean bl) {
        for (ServerWorld serverWorld : this.getWorlds()) {
            WorldData worldData = serverWorld.getData();
            if (bl || !worldData.isDifficultyLocked()) {
                if (worldData.isHardcore()) {
                    worldData.setDifficulty(Difficulty.HARD);
                    serverWorld.setAllowedMobSpawns(true, true);
                } else if (this.isSingleplayer()) {
                    worldData.setDifficulty(difficulty);
                    serverWorld.setAllowedMobSpawns(serverWorld.getDifficulty() != Difficulty.PEACEFUL, true);
                } else {
                    worldData.setDifficulty(difficulty);
                    serverWorld.setAllowedMobSpawns(this.isMonsterSpawningEnabled(), this.spawnAnimals);
                }
            }
        }

        this.getPlayerManager().getAll().forEach(this::m_88849658);
    }

    public void m_84234086(boolean bl) {
        for (ServerWorld serverWorld : this.getWorlds()) {
            WorldData worldData = serverWorld.getData();
            worldData.setDifficultyLocked(bl);
        }

        this.getPlayerManager().getAll().forEach(this::m_88849658);
    }

    private void m_88849658(ServerPlayerEntity serverPlayerEntity) {
        WorldData worldData = serverPlayerEntity.getServerWorld().getData();
        serverPlayerEntity.networkHandler.sendPacket(new DifficultyS2CPacket(worldData.getDifficulty(), worldData.isDifficultyLocked()));
    }

    protected boolean isMonsterSpawningEnabled() {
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
            snooper.putDynamic("players_seen", this.getWorld(DimensionType.OVERWORLD).m_73575718().m_96794794().length);
        }

        snooper.putDynamic("uses_auth", this.onlineMode);
        snooper.putDynamic("gui_state", this.hasGui() ? "enabled" : "disabled");
        snooper.putDynamic("run_time", (Utils.getTimeMillis() - snooper.getInitTime()) / 60L * 1000L);
        snooper.putDynamic("avg_tick_ms", (int)(MathHelper.average(this.averageTickTimes) * 1.0E-6));
        int i = 0;

        for (ServerWorld serverWorld : this.getWorlds()) {
            if (serverWorld != null) {
                WorldData worldData = serverWorld.getData();
                snooper.putDynamic("world[" + i + "][dimension]", serverWorld.dimension.getType());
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

        snooper.putDynamic("worlds", i);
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
        for (ServerWorld serverWorld : this.getWorlds()) {
            serverWorld.getData().setDefaultGameMode(gameMode);
        }
    }

    @Nullable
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

    @Override
    public boolean shouldScheduleTasks() {
        return super.shouldScheduleTasks() && !this.hasStopped();
    }

    @Override
    public Thread getThread() {
        return this.thread;
    }

    public int getNetworkCompressionThreshold() {
        return 256;
    }

    public long getNextTickTime() {
        return this.nextTickTime;
    }

    public DataFixer getDataFixerUpper() {
        return this.dfu;
    }

    public int getSpawnRadius(@Nullable ServerWorld serverWorld) {
        return serverWorld != null ? serverWorld.getGameRules().getInt(GameRules.SPAWN_RADIUS) : 10;
    }

    public AdvancementManager getAdvancements() {
        return this.advancements;
    }

    public FunctionManager getFunctions() {
        return this.functions;
    }

    public void reloadResources() {
        if (!this.isOnSameThread()) {
            this.execute(this::reloadResources);
        } else {
            this.getPlayerManager().saveAll();
            this.packRepository.reload();
            this.reloadDataPacks(this.getWorld(DimensionType.OVERWORLD).getData());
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
        this.packRepository.getSelected().forEach(unopenedPack -> list2.add(unopenedPack.build()));
        CompletableFuture<C_75765617> completableFuture = this.resourceManager.reload(this.f_24082877, this, list2, f_57377239);
        this.managedBlock(completableFuture::isDone);

        try {
            completableFuture.get();
        } catch (Exception exception) {
            LOGGER.error("Failed to reload data packs", exception);
        }

        worldData.getEnabledDataPacks().clear();
        worldData.getDisabledDataPacks().clear();
        this.packRepository.getSelected().forEach(unopenedPack -> worldData.getEnabledDataPacks().add(unopenedPack.getId()));
        this.packRepository.getAvailable().forEach(unopenedPack -> {
            if (!this.packRepository.getSelected().contains(unopenedPack)) {
                worldData.getDisabledDataPacks().add(unopenedPack.getId());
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

    public CommandManager getCommandHandler() {
        return this.commandHandler;
    }

    public CommandSourceStack createCommandSourceStack() {
        return new CommandSourceStack(
            this,
            this.getWorld(DimensionType.OVERWORLD) == null ? Vec3d.ZERO : new Vec3d(this.getWorld(DimensionType.OVERWORLD).getSpawnPoint()),
            Vec2f.ZERO,
            this.getWorld(DimensionType.OVERWORLD),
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
        return this.getWorld(DimensionType.OVERWORLD).getGameRules();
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

    public float getAverageTickTime() {
        return this.averageTickTime;
    }

    public int getPermissions(GameProfile gameProfile) {
        if (this.getPlayerManager().isOp(gameProfile)) {
            OpEntry opEntry = this.getPlayerManager().getOps().get(gameProfile);
            if (opEntry != null) {
                return opEntry.getPermissionLevel();
            } else if (this.m_98789226(gameProfile)) {
                return 4;
            } else if (this.isSingleplayer()) {
                return this.getPlayerManager().allowCommands() ? 4 : 0;
            } else {
                return this.getOpPermissionLevel();
            }
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public FrameTimeLogger m_14131051() {
        return this.f_18532875;
    }

    public C_78821150 m_87981447() {
        return this.profiler;
    }

    public Executor m_83603477() {
        return this.f_24082877;
    }

    public abstract boolean m_98789226(GameProfile gameProfile);

    public void m_26911041(Path path) throws IOException {
        Path path2 = path.resolve("levels");

        for (Entry<DimensionType, ServerWorld> entry : this.worlds.entrySet()) {
            Identifier identifier = DimensionType.getKey(entry.getKey());
            Path path3 = path2.resolve(identifier.getNamespace()).resolve(identifier.getPath());
            Files.createDirectories(path3);
            entry.getValue().m_63949124(path3);
        }

        this.m_03337553(path.resolve("gamerules.txt"));
        this.m_97177679(path.resolve("classpath.txt"));
        this.m_05135081(path.resolve("example_crash.txt"));
        this.m_60905658(path.resolve("stats.txt"));
        this.m_57185839(path.resolve("threads.txt"));
    }

    private void m_60905658(Path path) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            writer.write(String.format("pending_tasks: %d\n", this.getPendingTasksCount()));
            writer.write(String.format("average_tick_time: %f\n", this.getAverageTickTime()));
            writer.write(String.format("tick_times: %s\n", Arrays.toString(this.averageTickTimes)));
            writer.write(String.format("queue: %s\n", Utils.m_82786589()));
        }
    }

    private void m_05135081(Path path) throws IOException {
        CrashReport crashReport = new CrashReport("Server dump", new Exception("dummy"));
        this.populateCrashReport(crashReport);

        try (Writer writer = Files.newBufferedWriter(path)) {
            writer.write(crashReport.build());
        }
    }

    private void m_03337553(Path path) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            final List<String> list = Lists.newArrayList();
            final GameRules gameRules = this.getGameRules();
            GameRules.visit(new GameRules.Visitor() {
                @Override
                public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                    list.add(String.format("%s=%s\n", key.getName(), gameRules.<T>get(key).toString()));
                }
            });

            for (String string : list) {
                writer.write(string);
            }
        }
    }

    private void m_97177679(Path path) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            String string = System.getProperty("java.class.path");
            String string2 = System.getProperty("path.separator");

            for (String string3 : Splitter.on(string2).split(string)) {
                writer.write(string3);
                writer.write("\n");
            }
        }
    }

    private void m_57185839(Path path) throws IOException {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        ThreadInfo[] threadInfos = threadMXBean.dumpAllThreads(true, true);
        Arrays.sort(threadInfos, Comparator.comparing(ThreadInfo::getThreadName));

        try (Writer writer = Files.newBufferedWriter(path)) {
            for (ThreadInfo threadInfo : threadInfos) {
                writer.write(threadInfo.toString());
                writer.write(10);
            }
        }
    }
}

