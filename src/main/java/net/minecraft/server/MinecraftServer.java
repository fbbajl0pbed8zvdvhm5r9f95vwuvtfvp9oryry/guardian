package net.minecraft.server;

import com.google.common.base.Preconditions;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.datafixers.DataFixer;
import com.mojang.jtracy.DiscontinuousFrame;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Writer;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.net.Proxy;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.FileUtil;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.Util;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestTicker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.server.level.DemoMode;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.network.ServerConnectionListener;
import net.minecraft.server.network.ServerHibernateConfigPacketListenerImpl;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.ModCheck;
import net.minecraft.util.Mth;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.metrics.profiling.ActiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.InactiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.ServerMetricsSamplersProvider;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.slf4j.Logger;

public abstract class MinecraftServer extends ReentrantBlockableEventLoop<TickTask> implements ServerInfo, ChunkIOErrorReporter, CommandSource {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String VANILLA_BRAND = "vanilla";
    private static final float AVERAGE_TICK_TIME_SMOOTHING = 0.8F;
    private static final int TICK_STATS_SPAN = 100;
    private static final long OVERLOADED_THRESHOLD_NANOS = 20L * TimeUtil.NANOSECONDS_PER_SECOND / 20L;
    private static final int OVERLOADED_TICKS_THRESHOLD = 20;
    private static final long OVERLOADED_WARNING_INTERVAL_NANOS = 10L * TimeUtil.NANOSECONDS_PER_SECOND;
    private static final int OVERLOADED_TICKS_WARNING_INTERVAL = 100;
    private static final long STATUS_EXPIRE_TIME_NANOS = 5L * TimeUtil.NANOSECONDS_PER_SECOND;
    private static final long PREPARE_LEVELS_DEFAULT_DELAY_NANOS = 10L * TimeUtil.NANOSECONDS_PER_MILLISECOND;
    private static final int MAX_STATUS_PLAYER_SAMPLE = 12;
    private static final int AUTOSAVE_INTERVAL = 6000;
    private static final int MIMINUM_AUTOSAVE_TICKS = 100;
    private static final int MAX_TICK_LATENCY = 3;
    public static final int ABSOLUTE_MAX_WORLD_SIZE = 29999984;
    public static final LevelSettings DEMO_SETTINGS = new LevelSettings(
        "Demo World", GameType.SURVIVAL, false, Difficulty.NORMAL, false, new GameRules(FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT
    );
    public static final GameProfile ANONYMOUS_PLAYER_PROFILE = new GameProfile(Util.NIL_UUID, "Anonymous Player");
    public static final long PLAYER_RECONFIG_KICK_PERIOD = TimeUnit.SECONDS.toMillis(30L);
    protected final LevelStorageSource.LevelStorageAccess storageSource;
    protected final PlayerDataStorage playerDataStorage;
    private final List<Runnable> tickables = Lists.newArrayList();
    private MetricsRecorder metricsRecorder = InactiveMetricsRecorder.INSTANCE;
    private Consumer<ProfileResults> onMetricsRecordingStopped = profileResults -> this.stopRecordingMetrics();
    private Consumer<Path> onMetricsRecordingFinished = path -> {};
    private boolean willStartRecordingMetrics;
    @Nullable
    private MinecraftServer.TimeProfiler debugCommandProfiler;
    private boolean debugCommandProfilerDelayStart;
    private final ServerConnectionListener connection;
    @Nullable
    private ServerStatus status;
    @Nullable
    private ServerStatus.Favicon statusIcon;
    private final RandomSource random = RandomSource.create();
    private final DataFixer fixerUpper;
    private String localIp;
    private int port = -1;
    private volatile boolean running = true;
    private boolean stopped;
    private int tickCount;
    private int ticksUntilAutosave = 6000;
    protected final Proxy proxy;
    private boolean onlineMode;
    private boolean preventProxyConnections;
    private boolean pvp;
    private boolean allowFlight;
    @Nullable
    private String motd;
    private int playerIdleTimeout;
    private final long[] tickTimesNanos = new long[100];
    private long aggregatedTickTimesNanos = 0L;
    @Nullable
    private KeyPair keyPair;
    @Nullable
    private GameProfile singleplayerProfile;
    private boolean isDemo;
    private volatile boolean isReady;
    private long lastOverloadWarningNanos;
    protected final Services services;
    private long lastServerStatus;
    private final Thread serverThread;
    private long lastTickNanos = Util.getNanos();
    private long taskExecutionStartNanos = Util.getNanos();
    private long idleTimeNanos;
    private long nextTickTimeNanos = Util.getNanos();
    private boolean waitingForNextTick = false;
    private long delayedTasksMaxNextTickTimeNanos;
    private boolean mayHaveDelayedTasks;
    private boolean enforceWhitelist;
    private float smoothedTickTimeMillis;
    private final Executor executor;
    @Nullable
    private String serverId;
    private int emptyTicks;
    private volatile boolean isSaving;
    private static final AtomicReference<RuntimeException> fatalException = new AtomicReference<>();
    private final SuppressedExceptionCollector suppressedExceptions = new SuppressedExceptionCollector();
    private final DiscontinuousFrame tickFrame;
    @Nullable
    protected TheGame theGame;
    @Nullable
    public TheGame theGameButSuperSpecialOneForLoading;
    @Nullable
    private CompletableFuture<MinecraftServer> reloadFuture;
    @Nullable
    private CompletableFuture<MinecraftServer> rejoinFuture;

    public static <S extends MinecraftServer> S spin(
        PackRepository packRepository,
        WorldStem worldStem,
        MinecraftServer.WorldReloader worldReloader,
        ChunkProgressListenerFactory chunkProgressListenerFactory,
        Function<Thread, S> function
    ) {
        AtomicReference<S> atomicReference = new AtomicReference<>();
        Thread thread = new Thread(
            () -> atomicReference.get().runServer(packRepository, worldStem, worldReloader, chunkProgressListenerFactory), "Server thread"
        );
        thread.setUncaughtExceptionHandler((threadx, throwable) -> LOGGER.error("Uncaught exception in server thread", throwable));
        if (Runtime.getRuntime().availableProcessors() > 4) {
            thread.setPriority(8);
        }

        S minecraftServer = (S)function.apply(thread);
        atomicReference.set(minecraftServer);
        thread.start();
        return minecraftServer;
    }

    public MinecraftServer(Thread thread, LevelStorageSource.LevelStorageAccess levelStorageAccess, Proxy proxy, DataFixer dataFixer, Services services) {
        super("Server");
        this.proxy = proxy;
        this.services = services;
        if (services.profileCache() != null) {
            services.profileCache().setExecutor(this);
        }

        this.connection = new ServerConnectionListener(this);
        this.storageSource = levelStorageAccess;
        this.playerDataStorage = levelStorageAccess.createPlayerStorage();
        this.fixerUpper = dataFixer;
        this.serverThread = thread;
        this.executor = Util.backgroundExecutor();
        this.tickFrame = TracyClient.createDiscontinuousFrame("Server Tick");
    }

    @Nullable
    public TheGame theGame() {
        return this.theGame;
    }

    public Executor taskExecutor() {
        return this.executor;
    }

    protected abstract boolean initServer() throws IOException;

    protected abstract TheGame initGame(PackRepository packRepository, WorldStem worldStem, ChunkProgressListenerFactory chunkProgressListenerFactory) throws IOException;

    public void forceDifficulty(TheGame theGame) {
    }

    public abstract int getOperatorUserPermissionLevel();

    public abstract int getFunctionCompilationLevel();

    public abstract boolean shouldRconBroadcast();

    @Override
    public void close() {
        this.stopServer(this.theGame());
    }

    public void stopServer(@Nullable TheGame theGame) {
        if (this.metricsRecorder.isRecording()) {
            this.cancelRecordingMetrics();
        }

        LOGGER.info("Stopping server");
        this.getConnection().stop();
        this.isSaving = true;
        if (theGame != null) {
            this.stopTheGame(theGame);
        }

        try {
            this.storageSource.close();
        } catch (IOException iOException) {
            LOGGER.error("Failed to unlock level {}", this.storageSource.getLevelId(), iOException);
        }
    }

    private void stopTheGame(TheGame theGame) {
        PlayerList playerList = theGame.playerList();
        LOGGER.info("Saving players");
        playerList.saveAll();
        playerList.removeAll();
        LOGGER.info("Saving worlds");
        Collection<ServerLevel> collection = theGame.getAllLevels();

        for (ServerLevel serverLevel : collection) {
            if (serverLevel != null) {
                serverLevel.noSave = false;
            }
        }

        while (collection.stream().anyMatch(serverLevel -> serverLevel.getChunkSource().chunkMap.hasWork())) {
            this.nextTickTimeNanos = Util.getNanos() + TimeUtil.NANOSECONDS_PER_MILLISECOND;

            for (ServerLevel serverLevel2 : collection) {
                serverLevel2.getChunkSource().deactivateTicketsOnClosing();
                serverLevel2.getChunkSource().tick(() -> true, false);
            }

            this.waitUntilNextTick();
        }

        theGame.saveAllChunks(false, true, false);
        this.isSaving = false;
        theGame.close();
    }

    public String getLocalIp() {
        return this.localIp;
    }

    public void setLocalIp(String string) {
        this.localIp = string;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void halt(boolean bl) {
        this.running = false;
        if (bl) {
            try {
                this.serverThread.join();
            } catch (InterruptedException interruptedException) {
                LOGGER.error("Error while shutting down", interruptedException);
            }
        }
    }

    protected void runServer(
        PackRepository packRepository,
        WorldStem worldStem,
        MinecraftServer.WorldReloader worldReloader,
        ChunkProgressListenerFactory chunkProgressListenerFactory
    ) {
        try {
            if (!this.initServer()) {
                throw new IllegalStateException("Failed to initialize server");
            }

            while (this.running) {
                TheGame theGame = this.initGame(packRepository, worldStem, chunkProgressListenerFactory);
                this.theGame = theGame;
                if (this.reloadFuture != null) {
                    this.restoreAllPlayersConfigPlayers(theGame);
                    this.rejoinFuture = this.reloadFuture;
                    this.reloadFuture = null;
                }

                this.innerServerLoopWowo(theGame);
                if (this.reloadFuture != null) {
                    this.waitForPlayersToEnterConfig();
                }

                this.stopTheGame(theGame);
                CompoundTag compoundTag = theGame.playerList().getSingleplayerData();
                this.theGame = null;
                if (this.running) {
                    worldStem = worldReloader.reload(this.storageSource, packRepository, worldStem, compoundTag);
                }
            }
        } catch (Throwable throwable2) {
            LOGGER.error("Encountered an unexpected exception", throwable2);
            CrashReport crashReport = constructOrExtractCrashReport(throwable2);
            this.fillSystemReport(crashReport.getSystemReport());
            Path path = this.getServerDirectory().resolve("crash-reports").resolve("crash-" + Util.getFilenameFormattedDateTime() + "-server.txt");
            if (crashReport.saveToFile(path, ReportType.CRASH)) {
                LOGGER.error("This crash report has been saved to: {}", path.toAbsolutePath());
            } else {
                LOGGER.error("We were unable to save this crash report to disk.");
            }

            this.onServerCrash(crashReport);
        } finally {
            try {
                this.stopped = true;
                this.stopServer(this.theGame());
            } catch (Throwable throwable4) {
                LOGGER.error("Exception stopping the server", throwable4);
            } finally {
                if (this.services.profileCache() != null) {
                    this.services.profileCache().clearExecutor();
                }

                this.onServerExit();
            }
        }
    }

    private void restoreAllPlayersConfigPlayers(TheGame theGame) {
        for (Connection connection : this.connection.getConnections()) {
            if (connection.getPacketListener() instanceof ServerHibernateConfigPacketListenerImpl serverHibernateConfigPacketListenerImpl) {
                ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl = serverHibernateConfigPacketListenerImpl.unfreeze(theGame);
                connection.replaceListener(serverConfigurationPacketListenerImpl);
                serverConfigurationPacketListenerImpl.returnToWorld();
            } else {
                LOGGER.warn("Found weird listener while restoring players: {}", connection.getPacketListener());
            }
        }
    }

    private void waitForPlayersToEnterConfig() {
        long l = Util.getMillis();

        while (this.running) {
            boolean bl = true;

            for (Connection connection : this.connection.getConnections()) {
                if (connection.isConnected() && !(connection.getPacketListener() instanceof ServerHibernateConfigPacketListenerImpl)) {
                    bl = false;
                    break;
                }
            }

            if (bl) {
                break;
            }

            long m = Util.getMillis();
            if (m - l > PLAYER_RECONFIG_KICK_PERIOD) {
                for (Connection connection2 : this.connection.getConnections()) {
                    if (connection2.isConnected()
                        && !connection2.isMemoryConnection()
                        && !(connection2.getPacketListener() instanceof ServerHibernateConfigPacketListenerImpl)) {
                        LOGGER.warn("Kicking player {} due to slow reconfig", connection2.getLoggableAddress(this.logIPs()));
                        connection2.disconnect(Component.translatable("player.kick.too_long"));
                    }
                }
            }
        }
    }

    private void innerServerLoopWowo(TheGame theGame) {
        this.nextTickTimeNanos = Util.getNanos();
        this.statusIcon = this.loadStatusIcon().orElse(null);
        this.status = this.buildServerStatus(theGame);
        ServerTickRateManager serverTickRateManager = theGame.tickRateManager();

        while (this.running && this.reloadFuture == null) {
            if (this.rejoinFuture != null
                && this.connection
                    .getConnections()
                    .stream()
                    .allMatch(connection -> connection.getPacketListener() != null && connection.getPacketListener().protocol() == ConnectionProtocol.PLAY)) {
                this.rejoinFuture.complete(this);
                this.rejoinFuture = null;
            }

            long l;
            if (!this.isPaused() && serverTickRateManager.isSprinting() && serverTickRateManager.checkShouldSprintThisTick()) {
                l = 0L;
                this.nextTickTimeNanos = Util.getNanos();
                this.lastOverloadWarningNanos = this.nextTickTimeNanos;
            } else {
                l = serverTickRateManager.nanosecondsPerTick();
                long n = Util.getNanos() - this.nextTickTimeNanos;
                if (n > OVERLOADED_THRESHOLD_NANOS + 20L * l
                    && this.nextTickTimeNanos - this.lastOverloadWarningNanos >= OVERLOADED_WARNING_INTERVAL_NANOS + 100L * l) {
                    long o = n / l;
                    LOGGER.warn("Can't keep up! Is the server overloaded? Running {}ms or {} ticks behind", n / TimeUtil.NANOSECONDS_PER_MILLISECOND, o);
                    this.nextTickTimeNanos += o * l;
                    this.lastOverloadWarningNanos = this.nextTickTimeNanos;
                }
            }

            boolean bl = l == 0L;
            if (this.debugCommandProfilerDelayStart) {
                this.debugCommandProfilerDelayStart = false;
                this.debugCommandProfiler = new MinecraftServer.TimeProfiler(Util.getNanos(), this.tickCount);
            }

            this.nextTickTimeNanos += l;

            try (Profiler.Scope scope = Profiler.use(this.createProfiler())) {
                ProfilerFiller profilerFiller = Profiler.get();
                profilerFiller.push("tick");
                this.tickFrame.start();
                this.tickServer(theGame, bl ? () -> false : this::haveTime);
                this.tickFrame.end();
                profilerFiller.popPush("nextTickWait");
                this.mayHaveDelayedTasks = true;
                this.delayedTasksMaxNextTickTimeNanos = Math.max(Util.getNanos() + l, this.nextTickTimeNanos);
                this.startMeasuringTaskExecutionTime();
                this.waitUntilNextTick();
                this.finishMeasuringTaskExecutionTime();
                if (bl) {
                    serverTickRateManager.endTickWork();
                }

                profilerFiller.pop();
                this.logFullTickTime();
            } finally {
                this.endMetricsRecordingTick();
            }

            this.isReady = true;
            JvmProfiler.INSTANCE.onServerTick(this.smoothedTickTimeMillis);
        }
    }

    private void logFullTickTime() {
        long l = Util.getNanos();
        SampleLogger sampleLogger = this.getTickTimeLoggerIfEnabled();
        if (sampleLogger != null) {
            sampleLogger.logSample(l - this.lastTickNanos);
        }

        this.lastTickNanos = l;
    }

    private void startMeasuringTaskExecutionTime() {
        if (this.getTickTimeLoggerIfEnabled() != null) {
            this.taskExecutionStartNanos = Util.getNanos();
            this.idleTimeNanos = 0L;
        }
    }

    private void finishMeasuringTaskExecutionTime() {
        SampleLogger sampleLogger = this.getTickTimeLoggerIfEnabled();
        if (sampleLogger != null) {
            sampleLogger.logPartialSample(Util.getNanos() - this.taskExecutionStartNanos - this.idleTimeNanos, TpsDebugDimensions.SCHEDULED_TASKS.ordinal());
            sampleLogger.logPartialSample(this.idleTimeNanos, TpsDebugDimensions.IDLE.ordinal());
        }
    }

    private static CrashReport constructOrExtractCrashReport(Throwable throwable) {
        ReportedException reportedException = null;

        for (Throwable throwable2 = throwable; throwable2 != null; throwable2 = throwable2.getCause()) {
            if (throwable2 instanceof ReportedException reportedException2) {
                reportedException = reportedException2;
            }
        }

        CrashReport crashReport;
        if (reportedException != null) {
            crashReport = reportedException.getReport();
            if (reportedException != throwable) {
                crashReport.addCategory("Wrapped in").setDetailError("Wrapping exception", throwable);
            }
        } else {
            crashReport = new CrashReport("Exception in server tick loop", throwable);
        }

        return crashReport;
    }

    private boolean haveTime() {
        return this.runningTask() || Util.getNanos() < (this.mayHaveDelayedTasks ? this.delayedTasksMaxNextTickTimeNanos : this.nextTickTimeNanos);
    }

    public static boolean throwIfFatalException() {
        RuntimeException runtimeException = fatalException.get();
        if (runtimeException != null) {
            throw runtimeException;
        } else {
            return true;
        }
    }

    public static void setFatalException(RuntimeException runtimeException) {
        fatalException.compareAndSet(null, runtimeException);
    }

    @Override
    public void managedBlock(BooleanSupplier booleanSupplier) {
        super.managedBlock(() -> throwIfFatalException() && booleanSupplier.getAsBoolean());
    }

    protected void waitUntilNextTick() {
        this.runAllTasks();
        this.waitingForNextTick = true;

        try {
            this.managedBlock(() -> !this.haveTime());
        } finally {
            this.waitingForNextTick = false;
        }
    }

    @Override
    public void waitForTasks() {
        boolean bl = this.getTickTimeLoggerIfEnabled() != null;
        long l = bl ? Util.getNanos() : 0L;
        long m = this.waitingForNextTick ? this.nextTickTimeNanos - Util.getNanos() : 100000L;
        LockSupport.parkNanos("waiting for tasks", m);
        if (bl) {
            this.idleTimeNanos = this.idleTimeNanos + (Util.getNanos() - l);
        }
    }

    public TickTask wrapRunnable(Runnable runnable) {
        return new TickTask(this.tickCount, runnable);
    }

    protected boolean shouldRun(TickTask tickTask) {
        return tickTask.getTick() + 3 < this.tickCount || this.haveTime();
    }

    @Override
    public boolean pollTask() {
        TheGame theGame = this.theGame();
        if (theGame == null) {
            theGame = this.theGameButSuperSpecialOneForLoading;
        }

        if (theGame == null) {
            return false;
        }

        boolean bl = this.pollTaskInternal(theGame);
        this.mayHaveDelayedTasks = bl;
        return bl;
    }

    private boolean pollTaskInternal(TheGame theGame) {
        if (super.pollTask()) {
            return true;
        }

        if (theGame.tickRateManager().isSprinting() || this.haveTime()) {
            for (ServerLevel serverLevel : theGame.getAllLevels()) {
                if (serverLevel.getChunkSource().pollTask()) {
                    return true;
                }
            }
        }

        return false;
    }

    protected void doRunTask(TickTask tickTask) {
        Profiler.get().incrementCounter("runTask");
        super.doRunTask(tickTask);
    }

    private Optional<ServerStatus.Favicon> loadStatusIcon() {
        Optional<Path> optional = Optional.of(this.getFile("server-icon.png"))
            .filter(path -> Files.isRegularFile(path))
            .or(() -> this.storageSource.getIconFile().filter(path -> Files.isRegularFile(path)));
        return optional.flatMap(path -> {
            try {
                BufferedImage bufferedImage = ImageIO.read(path.toFile());
                Preconditions.checkState(bufferedImage.getWidth() == 64, "Must be 64 pixels wide");
                Preconditions.checkState(bufferedImage.getHeight() == 64, "Must be 64 pixels high");
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                ImageIO.write(bufferedImage, "PNG", byteArrayOutputStream);
                return Optional.of(new ServerStatus.Favicon(byteArrayOutputStream.toByteArray()));
            } catch (Exception exception) {
                LOGGER.error("Couldn't load server icon", exception);
                return Optional.empty();
            }
        });
    }

    public Optional<Path> getWorldScreenshotFile() {
        return this.storageSource.getIconFile();
    }

    public Path getServerDirectory() {
        return Path.of("");
    }

    public void onServerCrash(CrashReport crashReport) {
    }

    public void onServerExit() {
    }

    public boolean isPaused() {
        return false;
    }

    public void tickServer(TheGame theGame, BooleanSupplier booleanSupplier) {
        long l = Util.getNanos();
        int i = this.pauseWhileEmptySeconds() * 20;
        if (i > 0) {
            if (theGame.playerList().getPlayerCount() == 0 && !theGame.tickRateManager().isSprinting()) {
                this.emptyTicks++;
            } else {
                this.emptyTicks = 0;
            }

            if (this.emptyTicks >= i) {
                if (this.emptyTicks == i) {
                    LOGGER.info("Server empty for {} seconds, pausing", this.pauseWhileEmptySeconds());
                    this.autoSave(theGame);
                }

                this.tickConnection();
                return;
            }
        }

        this.tickCount++;
        theGame.tickRateManager().tick();
        this.tickChildren(theGame, booleanSupplier);
        if (l - this.lastServerStatus >= STATUS_EXPIRE_TIME_NANOS) {
            this.lastServerStatus = l;
            this.status = this.buildServerStatus(theGame);
        }

        this.ticksUntilAutosave--;
        if (this.ticksUntilAutosave <= 0) {
            this.autoSave(theGame);
        }

        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("tallying");
        long m = Util.getNanos() - l;
        int j = this.tickCount % 100;
        this.aggregatedTickTimesNanos = this.aggregatedTickTimesNanos - this.tickTimesNanos[j];
        this.aggregatedTickTimesNanos += m;
        this.tickTimesNanos[j] = m;
        this.smoothedTickTimeMillis = this.smoothedTickTimeMillis * 0.8F + (float)m / (float)TimeUtil.NANOSECONDS_PER_MILLISECOND * 0.19999999F;
        this.logTickMethodTime(l);
        profilerFiller.pop();
    }

    private void autoSave(TheGame theGame) {
        this.ticksUntilAutosave = this.computeNextAutosaveInterval(theGame);
        LOGGER.debug("Autosave started");
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("save");
        this.saveEverything(theGame, true, false, false);
        profilerFiller.pop();
        LOGGER.debug("Autosave finished");
    }

    private void logTickMethodTime(long l) {
        SampleLogger sampleLogger = this.getTickTimeLoggerIfEnabled();
        if (sampleLogger != null) {
            sampleLogger.logPartialSample(Util.getNanos() - l, TpsDebugDimensions.TICK_SERVER_METHOD.ordinal());
        }
    }

    private int computeNextAutosaveInterval(TheGame theGame) {
        ServerTickRateManager serverTickRateManager = theGame.tickRateManager();
        float f;
        if (serverTickRateManager.isSprinting()) {
            long l = this.getAverageTickTimeNanos() + 1L;
            f = (float)TimeUtil.NANOSECONDS_PER_SECOND / (float)l;
        } else {
            f = serverTickRateManager.tickrate();
        }

        int i = 300;
        return Math.max(100, (int)(f * 300.0F));
    }

    public void onTickRateChanged(TheGame theGame) {
        int i = this.computeNextAutosaveInterval(theGame);
        if (i < this.ticksUntilAutosave) {
            this.ticksUntilAutosave = i;
        }
    }

    @Nullable
    protected abstract SampleLogger getTickTimeLoggerIfEnabled();

    private ServerStatus buildServerStatus(@Nullable TheGame theGame) {
        ServerStatus.Players players = this.buildPlayerStatus(theGame != null ? theGame.playerList() : null);
        return new ServerStatus(
            Component.nullToEmpty(this.motd),
            Optional.of(players),
            Optional.of(ServerStatus.Version.current()),
            Optional.ofNullable(this.statusIcon),
            this.enforceSecureProfile()
        );
    }

    private ServerStatus.Players buildPlayerStatus(@Nullable PlayerList playerList) {
        List<ServerPlayer> list = playerList != null ? playerList.getPlayers() : List.of();
        int i = this.getMaxPlayers();
        if (this.hidesOnlinePlayers()) {
            return new ServerStatus.Players(i, list.size(), List.of());
        }

        int j = Math.min(list.size(), 12);
        ObjectArrayList<GameProfile> objectArrayList = new ObjectArrayList<>(j);
        int k = Mth.nextInt(this.random, 0, list.size() - j);

        for (int l = 0; l < j; l++) {
            ServerPlayer serverPlayer = list.get(k + l);
            objectArrayList.add(serverPlayer.allowsListing() ? serverPlayer.getGameProfile() : ANONYMOUS_PLAYER_PROFILE);
        }

        Util.shuffle(objectArrayList, this.random);
        return new ServerStatus.Players(i, list.size(), objectArrayList);
    }

    protected void tickChildren(TheGame theGame, BooleanSupplier booleanSupplier) {
        ProfilerFiller profilerFiller = Profiler.get();
        PlayerList playerList = theGame.playerList();
        playerList.getPlayers().forEach(serverPlayerx -> serverPlayerx.connection.suspendFlushing());
        profilerFiller.push("commandFunctions");
        theGame.getFunctions().tick();
        profilerFiller.popPush("levels");

        for (ServerLevel serverLevel : theGame.getAllLevels()) {
            profilerFiller.push(() -> serverLevel + " " + serverLevel.dimension().location());
            if (this.tickCount % 20 == 0) {
                profilerFiller.push("timeSync");
                theGame.synchronizeTime(serverLevel);
                profilerFiller.pop();
            }

            profilerFiller.push("tick");

            try {
                serverLevel.tick(booleanSupplier);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception ticking world");
                serverLevel.fillReportDetails(crashReport);
                throw new ReportedException(crashReport);
            }

            profilerFiller.pop();
            profilerFiller.pop();
        }

        profilerFiller.popPush("connection");
        this.tickConnection();
        profilerFiller.popPush("players");
        playerList.tick();
        if (theGame.tickRateManager().runsNormally()) {
            GameTestTicker.SINGLETON.tick();
        }

        profilerFiller.popPush("server gui refresh");

        for (int i = 0; i < this.tickables.size(); i++) {
            this.tickables.get(i).run();
        }

        profilerFiller.popPush("send chunks");

        for (ServerPlayer serverPlayer : playerList.getPlayers()) {
            serverPlayer.connection.chunkSender.sendNextChunks(serverPlayer);
            serverPlayer.connection.resumeFlushing();
        }

        profilerFiller.pop();
    }

    public void tickConnection() {
        this.getConnection().tick();
    }

    public boolean isLevelEnabled(Level level) {
        return true;
    }

    public void addTickable(Runnable runnable) {
        this.tickables.add(runnable);
    }

    protected void setId(String string) {
        this.serverId = string;
    }

    public boolean isShutdown() {
        return !this.serverThread.isAlive();
    }

    public Path getFile(String string) {
        return this.getServerDirectory().resolve(string);
    }

    @Override
    public String getServerVersion() {
        return SharedConstants.getCurrentVersion().getName();
    }

    @Override
    public int getPlayerCount() {
        TheGame theGame = this.theGame();
        return theGame != null ? theGame.playerList().getPlayerCount() : 0;
    }

    @Override
    public int getMaxPlayers() {
        TheGame theGame = this.theGame();
        return theGame != null ? theGame.playerList().getMaxPlayers() : 0;
    }

    @DontObfuscate
    public String getServerModName() {
        return "vanilla";
    }

    public SystemReport fillSystemReport(SystemReport systemReport) {
        systemReport.setDetail("Server Running", () -> Boolean.toString(this.running));
        TheGame theGame = this.theGame();
        if (theGame != null) {
            systemReport.setDetail("The Game", "Still On");
            PlayerList playerList = theGame.playerList();
            systemReport.setDetail("Player Count", () -> playerList.getPlayerCount() + " / " + playerList.getMaxPlayers() + "; " + playerList.getPlayers());
            theGame.fillSystemReport(systemReport);
        } else {
            systemReport.setDetail("The Game", "Lost");
        }

        systemReport.setDetail("Suppressed Exceptions", this.suppressedExceptions::dump);
        if (this.serverId != null) {
            systemReport.setDetail("Server Id", () -> this.serverId);
        }

        return this.fillServerSystemReport(systemReport);
    }

    public abstract SystemReport fillServerSystemReport(SystemReport systemReport);

    public ModCheck getModdedStatus() {
        return ModCheck.identify("vanilla", this::getServerModName, "Server", MinecraftServer.class);
    }

    @Override
    public void sendSystemMessage(Component component) {
        LOGGER.info(component.getString());
    }

    public KeyPair getKeyPair() {
        return this.keyPair;
    }

    public int getPort() {
        return this.port;
    }

    public void setPort(int i) {
        this.port = i;
    }

    @Nullable
    public GameProfile getSingleplayerProfile() {
        return this.singleplayerProfile;
    }

    public void setSingleplayerProfile(@Nullable GameProfile gameProfile) {
        this.singleplayerProfile = gameProfile;
    }

    public boolean isSingleplayer() {
        return this.singleplayerProfile != null;
    }

    protected void initializeKeyPair() {
        LOGGER.info("Generating keypair");

        try {
            this.keyPair = Crypt.generateKeyPair();
        } catch (CryptException cryptException) {
            throw new IllegalStateException("Failed to generate key pair", cryptException);
        }
    }

    public int getScaledTrackingDistance(int i) {
        return i;
    }

    public boolean isDemo() {
        return this.isDemo;
    }

    public void setDemo(boolean bl) {
        this.isDemo = bl;
    }

    public Optional<MinecraftServer.ServerResourcePackInfo> getServerResourcePack() {
        return Optional.empty();
    }

    public boolean isResourcePackRequired() {
        return this.getServerResourcePack().filter(MinecraftServer.ServerResourcePackInfo::isRequired).isPresent();
    }

    public abstract boolean isDedicatedServer();

    public abstract int getRateLimitPacketsPerSecond();

    public boolean usesAuthentication() {
        return this.onlineMode;
    }

    public void setUsesAuthentication(boolean bl) {
        this.onlineMode = bl;
    }

    public boolean getPreventProxyConnections() {
        return this.preventProxyConnections;
    }

    public void setPreventProxyConnections(boolean bl) {
        this.preventProxyConnections = bl;
    }

    public abstract boolean isEpollEnabled();

    public boolean isPvpAllowed() {
        return this.pvp;
    }

    public void setPvpAllowed(boolean bl) {
        this.pvp = bl;
    }

    public boolean isFlightAllowed() {
        return this.allowFlight;
    }

    public void setFlightAllowed(boolean bl) {
        this.allowFlight = bl;
    }

    public abstract boolean isCommandBlockEnabled();

    @Override
    public String getMotd() {
        return this.motd;
    }

    public void setMotd(String string) {
        this.motd = string;
    }

    public boolean isStopped() {
        return this.stopped;
    }

    public abstract boolean isPublished();

    public ServerConnectionListener getConnection() {
        return this.connection;
    }

    public boolean isReady() {
        return this.isReady;
    }

    public boolean hasGui() {
        return false;
    }

    public boolean publishServer(TheGame theGame, @Nullable GameType gameType, boolean bl, int i) {
        return false;
    }

    public int getTickCount() {
        return this.tickCount;
    }

    public int getSpawnProtectionRadius() {
        return 0;
    }

    public boolean isUnderSpawnProtection(ServerLevel serverLevel, BlockPos blockPos, Player player) {
        return false;
    }

    public boolean repliesToStatus() {
        return true;
    }

    public boolean hidesOnlinePlayers() {
        return false;
    }

    public Proxy getProxy() {
        return this.proxy;
    }

    public int getPlayerIdleTimeout() {
        return this.playerIdleTimeout;
    }

    public void setPlayerIdleTimeout(TheGame theGame, int i) {
        this.playerIdleTimeout = i;
    }

    public MinecraftSessionService getSessionService() {
        return this.services.sessionService();
    }

    @Nullable
    public SignatureValidator getProfileKeySignatureValidator() {
        return this.services.profileKeySignatureValidator();
    }

    public GameProfileRepository getProfileRepository() {
        return this.services.profileRepository();
    }

    @Nullable
    public GameProfileCache getProfileCache() {
        return this.services.profileCache();
    }

    @Nullable
    public ServerStatus getStatus() {
        return this.status;
    }

    public void invalidateStatus() {
        this.lastServerStatus = 0L;
    }

    public int getAbsoluteMaxWorldSize() {
        return 29999984;
    }

    @Override
    public boolean scheduleExecutables() {
        return super.scheduleExecutables() && !this.isStopped();
    }

    @Override
    public void executeIfPossible(Runnable runnable) {
        if (this.isStopped()) {
            throw new RejectedExecutionException("Server already shutting down");
        }

        super.executeIfPossible(runnable);
    }

    @Override
    public Thread getRunningThread() {
        return this.serverThread;
    }

    public int getCompressionThreshold() {
        return 256;
    }

    public boolean enforceSecureProfile() {
        return false;
    }

    public long getNextTickTime() {
        return this.nextTickTimeNanos;
    }

    public DataFixer getFixerUpper() {
        return this.fixerUpper;
    }

    public int getSpawnRadius(@Nullable ServerLevel serverLevel) {
        return serverLevel != null ? serverLevel.getGameRules().getInt(GameRules.RULE_SPAWN_RADIUS) : 10;
    }

    public void kickUnlistedPlayers(CommandSourceStack commandSourceStack) {
        if (this.isEnforceWhitelist()) {
            PlayerList playerList = commandSourceStack.playerList();
            UserWhiteList userWhiteList = playerList.getWhiteList();

            for (ServerPlayer serverPlayer : Lists.newArrayList(playerList.getPlayers())) {
                if (!userWhiteList.isWhiteListed(serverPlayer.getGameProfile())) {
                    serverPlayer.connection.disconnect(Component.translatable("multiplayer.disconnect.not_whitelisted"));
                }
            }
        }
    }

    @Override
    public boolean acceptsSuccess() {
        return true;
    }

    @Override
    public boolean acceptsFailure() {
        return true;
    }

    @Override
    public abstract boolean shouldInformAdmins();

    public boolean isEnforceWhitelist() {
        return this.enforceWhitelist;
    }

    public void setEnforceWhitelist(boolean bl) {
        this.enforceWhitelist = bl;
    }

    public float getCurrentSmoothedTickTime() {
        return this.smoothedTickTimeMillis;
    }

    public long getAverageTickTimeNanos() {
        return this.aggregatedTickTimesNanos / Math.min(100, Math.max(this.tickCount, 1));
    }

    public long[] getTickTimesNanos() {
        return this.tickTimesNanos;
    }

    public int getProfilePermissions(GameProfile gameProfile) {
        TheGame theGame = this.theGame();
        if (theGame != null) {
            PlayerList playerList = theGame.playerList();
            if (playerList.isOp(gameProfile)) {
                ServerOpListEntry serverOpListEntry = playerList.getOps().get(gameProfile);
                if (serverOpListEntry != null) {
                    return serverOpListEntry.getLevel();
                }

                if (this.isSingleplayerOwner(gameProfile)) {
                    return 4;
                }

                if (this.isSingleplayer()) {
                    return playerList.isAllowCommandsForAllPlayers() ? 4 : 0;
                }

                return this.getOperatorUserPermissionLevel();
            }
        }

        return 0;
    }

    public abstract boolean isSingleplayerOwner(GameProfile gameProfile);

    public void dumpServerProperties(Path path) throws IOException {
    }

    private void dumpMiscStats(Path path) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            writer.write(String.format(Locale.ROOT, "pending_tasks: %d\n", this.getPendingTasksCount()));
            writer.write(String.format(Locale.ROOT, "average_tick_time: %f\n", this.getCurrentSmoothedTickTime()));
            writer.write(String.format(Locale.ROOT, "tick_times: %s\n", Arrays.toString(this.tickTimesNanos)));
            writer.write(String.format(Locale.ROOT, "queue: %s\n", Util.backgroundExecutor()));
        }
    }

    public void saveDebugReport(Path path) {
        try {
            TheGame theGame = this.theGame();
            if (theGame != null) {
                theGame.saveDebugReport(path);
            }

            this.dumpClasspath(path.resolve("classpath.txt"));
            this.dumpMiscStats(path.resolve("stats.txt"));
            this.dumpThreads(path.resolve("threads.txt"));
            this.dumpServerProperties(path.resolve("server.properties.txt"));
            this.dumpNativeModules(path.resolve("modules.txt"));
        } catch (IOException iOException) {
            LOGGER.warn("Failed to save debug report", iOException);
        }
    }

    private void dumpClasspath(Path path) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            String string = System.getProperty("java.class.path");
            String string2 = System.getProperty("path.separator");

            for (String string3 : Splitter.on(string2).split(string)) {
                writer.write(string3);
                writer.write("\n");
            }
        }
    }

    private void dumpThreads(Path path) throws IOException {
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

    private void dumpNativeModules(Path path) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            List<NativeModuleLister.NativeModuleInfo> list;
            try {
                list = Lists.newArrayList(NativeModuleLister.listModules());
            } catch (Throwable throwable) {
                LOGGER.warn("Failed to list native modules", throwable);
                return;
            }

            list.sort(Comparator.comparing(nativeModuleInfox -> nativeModuleInfox.name));

            for (NativeModuleLister.NativeModuleInfo nativeModuleInfo : list) {
                writer.write(nativeModuleInfo.toString());
                writer.write(10);
            }
        }
    }

    private ProfilerFiller createProfiler() {
        if (this.willStartRecordingMetrics) {
            this.metricsRecorder = ActiveMetricsRecorder.createStarted(
                new ServerMetricsSamplersProvider(Util.timeSource, this.isDedicatedServer()),
                Util.timeSource,
                Util.ioPool(),
                new MetricsPersister("server"),
                this.onMetricsRecordingStopped,
                path -> {
                    this.executeBlocking(() -> this.saveDebugReport(path.resolve("server")));
                    this.onMetricsRecordingFinished.accept(path);
                }
            );
            this.willStartRecordingMetrics = false;
        }

        this.metricsRecorder.startTick();
        return SingleTickProfiler.decorateFiller(this.metricsRecorder.getProfiler(), SingleTickProfiler.createTickProfiler("Server"));
    }

    public void endMetricsRecordingTick() {
        this.metricsRecorder.endTick();
    }

    public boolean isRecordingMetrics() {
        return this.metricsRecorder.isRecording();
    }

    public void startRecordingMetrics(Consumer<ProfileResults> consumer, Consumer<Path> consumer2) {
        this.onMetricsRecordingStopped = profileResults -> {
            this.stopRecordingMetrics();
            consumer.accept(profileResults);
        };
        this.onMetricsRecordingFinished = consumer2;
        this.willStartRecordingMetrics = true;
    }

    public void stopRecordingMetrics() {
        this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
    }

    public void finishRecordingMetrics() {
        this.metricsRecorder.end();
    }

    public void cancelRecordingMetrics() {
        this.metricsRecorder.cancel();
    }

    public Path getWorldPath(LevelResource levelResource) {
        return this.storageSource.getLevelPath(levelResource);
    }

    public boolean forceSynchronousWrites() {
        return true;
    }

    public TextFilter createTextFilterForPlayer(ServerPlayer serverPlayer) {
        return TextFilter.DUMMY;
    }

    public ServerPlayerGameMode createGameModeForPlayer(ServerPlayer serverPlayer) {
        return this.isDemo() ? new DemoMode(serverPlayer) : new ServerPlayerGameMode(serverPlayer);
    }

    @Nullable
    public GameType getForcedGameType(TheGame theGame) {
        return null;
    }

    public boolean isCurrentlySaving() {
        return this.isSaving;
    }

    public boolean isTimeProfilerRunning() {
        return this.debugCommandProfilerDelayStart || this.debugCommandProfiler != null;
    }

    public void startTimeProfiler() {
        this.debugCommandProfilerDelayStart = true;
    }

    public ProfileResults stopTimeProfiler() {
        if (this.debugCommandProfiler == null) {
            return EmptyProfileResults.EMPTY;
        }

        ProfileResults profileResults = this.debugCommandProfiler.stop(Util.getNanos(), this.tickCount);
        this.debugCommandProfiler = null;
        return profileResults;
    }

    public int getMaxChainedNeighborUpdates() {
        return 1000000;
    }

    public void logChatMessage(Component component, ChatType.Bound bound, @Nullable String string) {
        String string2 = bound.decorate(component).getString();
        if (string != null) {
            LOGGER.info("[{}] {}", string, string2);
        } else {
            LOGGER.info("{}", string2);
        }
    }

    public ChatDecorator getChatDecorator() {
        return ChatDecorator.PLAIN;
    }

    public boolean logIPs() {
        return true;
    }

    public void subscribeToDebugSample(ServerPlayer serverPlayer, RemoteDebugSampleType remoteDebugSampleType) {
    }

    public void runNextTickNow() {
        this.nextTickTimeNanos = Util.getNanos();
    }

    public void runTicksDuringServerPrepare() {
        this.nextTickTimeNanos = Util.getNanos() + PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
        this.waitUntilNextTick();
    }

    public CompletableFuture<MinecraftServer> sayGoodbye() {
        if (this.reloadFuture != null) {
            LOGGER.warn("Already reloading");
            return this.reloadFuture;
        }

        TheGame theGame = this.theGame();
        if (theGame == null) {
            LOGGER.warn("Am already dead");
            return null;
        }

        this.reloadFuture = new CompletableFuture<>();

        for (ServerPlayer serverPlayer : List.copyOf(theGame.playerList().getPlayers())) {
            serverPlayer.connection.switchToConfig();
        }

        return this.reloadFuture;
    }

    public boolean acceptsTransfers() {
        return false;
    }

    private void storeChunkIoError(CrashReport crashReport, ChunkPos chunkPos, RegionStorageInfo regionStorageInfo) {
        Util.ioPool().execute(() -> {
            try {
                Path path = this.getFile("debug");
                FileUtil.createDirectoriesSafe(path);
                String string = FileUtil.sanitizeName(regionStorageInfo.level());
                Path path2 = path.resolve("chunk-" + string + "-" + Util.getFilenameFormattedDateTime() + "-server.txt");
                FileStore fileStore = Files.getFileStore(path);
                long l = fileStore.getUsableSpace();
                if (l < 8192L) {
                    LOGGER.warn("Not storing chunk IO report due to low space on drive {}", fileStore.name());
                    return;
                }

                CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk Info");
                crashReportCategory.setDetail("Level", regionStorageInfo::level);
                crashReportCategory.setDetail("Dimension", () -> regionStorageInfo.dimension().location().toString());
                crashReportCategory.setDetail("Storage", regionStorageInfo::type);
                crashReportCategory.setDetail("Position", chunkPos::toString);
                crashReport.saveToFile(path2, ReportType.CHUNK_IO_ERROR);
                LOGGER.info("Saved details to {}", crashReport.getSaveFile());
            } catch (Exception exception) {
                LOGGER.warn("Failed to store chunk IO exception", exception);
            }
        });
    }

    @Override
    public void reportChunkLoadFailure(Throwable throwable, RegionStorageInfo regionStorageInfo, ChunkPos chunkPos) {
        LOGGER.error("Failed to load chunk {},{}", chunkPos.x, chunkPos.z, throwable);
        this.suppressedExceptions.addEntry("chunk/load", throwable);
        this.storeChunkIoError(CrashReport.forThrowable(throwable, "Chunk load failure"), chunkPos, regionStorageInfo);
    }

    @Override
    public void reportChunkSaveFailure(Throwable throwable, RegionStorageInfo regionStorageInfo, ChunkPos chunkPos) {
        LOGGER.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, throwable);
        this.suppressedExceptions.addEntry("chunk/save", throwable);
        this.storeChunkIoError(CrashReport.forThrowable(throwable, "Chunk save failure"), chunkPos, regionStorageInfo);
    }

    public void reportPacketHandlingException(Throwable throwable, PacketType<?> packetType) {
        this.suppressedExceptions.addEntry("packet/" + packetType.toString(), throwable);
    }

    public ServerLinks serverLinks() {
        return ServerLinks.EMPTY;
    }

    protected int pauseWhileEmptySeconds() {
        return 0;
    }

    public boolean isSpawningMonsters(TheGame theGame) {
        return theGame.isSpawningMonsters();
    }

    public boolean isHardcore(TheGame theGame) {
        return theGame.isHardcore();
    }

    public void setDefaultGameType(TheGame theGame, GameType gameType) {
        theGame.setDefaultGameType(gameType);
    }

    public boolean saveEverything(TheGame theGame, boolean bl, boolean bl2, boolean bl3) {
        try {
            this.isSaving = true;
            theGame.playerList().saveAll();
            return theGame.saveAllChunks(bl, bl2, bl3);
        } finally {
            this.isSaving = false;
        }
    }

    public record ServerResourcePackInfo(UUID id, String url, String hash, boolean isRequired, @Nullable Component prompt) {
    }

    static class TimeProfiler {
        final long startNanos;
        final int startTick;

        TimeProfiler(long l, int i) {
            this.startNanos = l;
            this.startTick = i;
        }

        ProfileResults stop(final long l, final int i) {
            return new ProfileResults() {
                @Override
                public List<ResultField> getTimes(String string) {
                    return Collections.emptyList();
                }

                @Override
                public boolean saveResults(Path path) {
                    return false;
                }

                @Override
                public long getStartTimeNano() {
                    return TimeProfiler.this.startNanos;
                }

                @Override
                public int getStartTimeTicks() {
                    return TimeProfiler.this.startTick;
                }

                @Override
                public long getEndTimeNano() {
                    return l;
                }

                @Override
                public int getEndTimeTicks() {
                    return i;
                }

                @Override
                public String getProfilerResults() {
                    return "";
                }
            };
        }
    }

    @FunctionalInterface
    public interface WorldReloader {
        WorldStem reload(
            LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, @Nullable CompoundTag compoundTag
        );
    }
}

