package net.minecraft.gametest.framework;

import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Lifecycle;
import java.net.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.SystemReport;
import net.minecraft.Util;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.LoggerChunkProgressListener;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.slf4j.Logger;

public class GameTestServer extends MinecraftServer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int PROGRESS_REPORT_INTERVAL = 20;
    private static final Services NO_SERVICES;
    private final List<GameTestBatch> testBatches;
    private final BlockPos spawnPos;
    private static final GameRules TEST_GAME_RULES;
    private static final WorldOptions WORLD_OPTIONS;
    @Nullable
    private MultipleTestTracker testTracker;

    public static GameTestServer create(Thread thread, LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, Collection<GameTestBatch> collection, BlockPos blockPos) {
        if (collection.isEmpty()) {
            throw new IllegalArgumentException("No test batches were given!");
        } else {
            packRepository.reload();
            WorldDataConfiguration worldDataConfiguration = new WorldDataConfiguration(new DataPackConfig(new ArrayList(packRepository.getAvailableIds()), List.of()), FeatureFlags.REGISTRY.allFlags());
            LevelSettings levelSettings = new LevelSettings("Test Level", GameType.CREATIVE, false, Difficulty.NORMAL, true, TEST_GAME_RULES, worldDataConfiguration);
            WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, worldDataConfiguration, false, true);
            WorldLoader.InitConfig initConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.DEDICATED, 4);

            try {
                LOGGER.debug("Starting resource loading");
                Stopwatch stopwatch = Stopwatch.createStarted();
                WorldStem worldStem = (WorldStem)Util.blockUntilDone((executor) -> {
                    return WorldLoader.load(initConfig, (dataLoadContext) -> {
                        Registry<LevelStem> registry = (new MappedRegistry(Registries.LEVEL_STEM, Lifecycle.stable())).freeze();
                        WorldDimensions.Complete complete = ((WorldPreset)dataLoadContext.datapackWorldgen().registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value()).createWorldDimensions().bake(registry);
                        return new WorldLoader.DataLoadOutput(new PrimaryLevelData(levelSettings, WORLD_OPTIONS, complete.specialWorldProperty(), complete.lifecycle()), complete.dimensionsRegistryAccess());
                    }, WorldStem::new, Util.backgroundExecutor(), executor);
                }).get();
                stopwatch.stop();
                LOGGER.debug((String)"Finished resource loading after {} ms", (Object)stopwatch.elapsed(TimeUnit.MILLISECONDS));
                return new GameTestServer(thread, levelStorageAccess, packRepository, worldStem, collection, blockPos);
            } catch (Exception var11) {
                LOGGER.warn((String)"Failed to load vanilla datapack, bit oops", (Throwable)var11);
                System.exit(-1);
                throw new IllegalStateException();
            }
        }
    }

    private GameTestServer(Thread thread, LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, Collection<GameTestBatch> collection, BlockPos blockPos) {
        super(thread, levelStorageAccess, packRepository, worldStem, Proxy.NO_PROXY, DataFixers.getDataFixer(), NO_SERVICES, LoggerChunkProgressListener::new);
        this.testBatches = Lists.newArrayList((Iterable)collection);
        this.spawnPos = blockPos;
    }

    public boolean initServer() {
        this.setPlayerList(new PlayerList(this, this.registries(), this.playerDataStorage, 1) {
        });
        this.loadLevel();
        ServerLevel serverLevel = this.overworld();
        serverLevel.setDefaultSpawnPos(this.spawnPos, 0.0F);
        int i = 20000000;
        serverLevel.setWeatherParameters(20000000, 20000000, false, false);
        LOGGER.info("Started game test server");
        return true;
    }

    public void tickServer(BooleanSupplier booleanSupplier) {
        super.tickServer(booleanSupplier);
        ServerLevel serverLevel = this.overworld();
        if (!this.haveTestsStarted()) {
            this.startTests(serverLevel);
        }

        if (serverLevel.getGameTime() % 20L == 0L) {
            LOGGER.info(this.testTracker.getProgressBar());
        }

        if (this.testTracker.isDone()) {
            this.halt(false);
            LOGGER.info(this.testTracker.getProgressBar());
            GlobalTestReporter.finish();
            LOGGER.info((String)"========= {} GAME TESTS COMPLETE ======================", (Object)this.testTracker.getTotalCount());
            if (this.testTracker.hasFailedRequired()) {
                LOGGER.info((String)"{} required tests failed :(", (Object)this.testTracker.getFailedRequiredCount());
                this.testTracker.getFailedRequired().forEach((gameTestInfo) -> {
                    LOGGER.info((String)"   - {}", (Object)gameTestInfo.getTestName());
                });
            } else {
                LOGGER.info((String)"All {} required tests passed :)", (Object)this.testTracker.getTotalCount());
            }

            if (this.testTracker.hasFailedOptional()) {
                LOGGER.info((String)"{} optional tests failed", (Object)this.testTracker.getFailedOptionalCount());
                this.testTracker.getFailedOptional().forEach((gameTestInfo) -> {
                    LOGGER.info((String)"   - {}", (Object)gameTestInfo.getTestName());
                });
            }

            LOGGER.info("====================================================");
        }

    }

    public void waitUntilNextTick() {
        this.runAllTasks();
    }

    public SystemReport fillServerSystemReport(SystemReport systemReport) {
        systemReport.setDetail("Type", "Game test server");
        return systemReport;
    }

    public void onServerExit() {
        super.onServerExit();
        LOGGER.info("Game test server shutting down");
        System.exit(this.testTracker.getFailedRequiredCount());
    }

    public void onServerCrash(CrashReport crashReport) {
        super.onServerCrash(crashReport);
        LOGGER.error((String)"Game test server crashed\n{}", (Object)crashReport.getFriendlyReport());
        System.exit(1);
    }

    private void startTests(ServerLevel serverLevel) {
        Collection<GameTestInfo> collection = GameTestRunner.runTestBatches(this.testBatches, new BlockPos(0, -60, 0), Rotation.NONE, serverLevel, GameTestTicker.SINGLETON, 8);
        this.testTracker = new MultipleTestTracker(collection);
        LOGGER.info((String)"{} tests are now running!", (Object)this.testTracker.getTotalCount());
    }

    private boolean haveTestsStarted() {
        return this.testTracker != null;
    }

    public boolean isHardcore() {
        return false;
    }

    public int getOperatorUserPermissionLevel() {
        return 0;
    }

    public int getFunctionCompilationLevel() {
        return 4;
    }

    public boolean shouldRconBroadcast() {
        return false;
    }

    public boolean isDedicatedServer() {
        return false;
    }

    public int getRateLimitPacketsPerSecond() {
        return 0;
    }

    public boolean isEpollEnabled() {
        return false;
    }

    public boolean isCommandBlockEnabled() {
        return true;
    }

    public boolean isPublished() {
        return false;
    }

    public boolean shouldInformAdmins() {
        return false;
    }

    public boolean isSingleplayerOwner(GameProfile gameProfile) {
        return false;
    }

    static {
        NO_SERVICES = new Services((MinecraftSessionService)null, SignatureValidator.NO_VALIDATION, (GameProfileRepository)null, (GameProfileCache)null);
        TEST_GAME_RULES = (GameRules)Util.make(new GameRules(), (gameRules) -> {
            ((GameRules.BooleanValue)gameRules.getRule(GameRules.RULE_DOMOBSPAWNING)).set(false, (MinecraftServer)null);
            ((GameRules.BooleanValue)gameRules.getRule(GameRules.RULE_WEATHER_CYCLE)).set(false, (MinecraftServer)null);
        });
        WORLD_OPTIONS = new WorldOptions(0L, false, false);
    }
}

