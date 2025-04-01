package net.minecraft.server;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.SystemReport;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.players.PlayerList;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.WanderingTraderSpawner;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.CommandStorage;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class TheGame implements AutoCloseable {
    private static final int SPAWN_POSITION_SEARCH_RADIUS = 5;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final BlockPos DEFAULT_SPAWN = new BlockPos(13, 2, 8);
    public static final float SPAWN_ANGLE = 90.0F;
    private final LevelStorageSource.LevelStorageAccess storageSource;
    private final LayeredRegistryAccess<RegistryLayer> registries;
    private final Map<ResourceKey<Level>, ServerLevel> levels = new LinkedHashMap<>();
    private final PackRepository packRepository;
    private final ServerFunctionManager functionManager;
    private TheGame.ReloadableResources resources;
    private final StructureTemplateManager structureTemplateManager;
    private final WorldData worldData;
    private final PotionBrewing potionBrewing;
    private FuelValues fuelValues;
    private final ServerScoreboard scoreboard;
    @Nullable
    private CommandStorage commandStorage;
    private final CustomBossEvents customBossEvents = new CustomBossEvents();
    private final MinecraftServer server;
    private final PlayerList playerList;
    private final ServerTickRateManager tickRateManager;

    private TheGame(
        MinecraftServer minecraftServer,
        PackRepository packRepository,
        WorldStem worldStem,
        LevelStorageSource.LevelStorageAccess levelStorageAccess,
        Function<TheGame, PlayerList> function
    ) {
        this.storageSource = levelStorageAccess;
        this.server = minecraftServer;
        this.registries = worldStem.registries();
        this.worldData = worldStem.worldData();
        this.playerList = function.apply(this);
        this.scoreboard = new ServerScoreboard(this.playerList::broadcastAll);
        if (!this.registries.compositeAccess().lookupOrThrow(Registries.LEVEL_STEM).containsKey(LevelStem.OVERWORLD)) {
            throw new IllegalStateException("Missing Overworld dimension data");
        }

        this.packRepository = packRepository;
        this.resources = new TheGame.ReloadableResources(worldStem.resourceManager(), worldStem.dataPackResources());
        this.functionManager = new ServerFunctionManager(this, this.resources.managers.getFunctionLibrary());
        HolderGetter<Block> holderGetter = this.registries.compositeAccess().lookupOrThrow(Registries.BLOCK).filterFeatures(this.worldData.enabledFeatures());
        this.structureTemplateManager = new StructureTemplateManager(
            worldStem.resourceManager(), levelStorageAccess, minecraftServer.getFixerUpper(), holderGetter
        );
        this.potionBrewing = PotionBrewing.bootstrap(this.worldData.enabledFeatures());
        this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
        this.fuelValues = FuelValues.vanillaBurnTimes(this.registries.compositeAccess(), this.worldData.enabledFeatures());
        this.tickRateManager = new ServerTickRateManager(this);
    }

    public MinecraftServer server() {
        return this.server;
    }

    public BlockableEventLoop<?> eventLoop() {
        return this.server;
    }

    public ChunkIOErrorReporter chunkIOErrorReporter() {
        return this.server;
    }

    public PlayerList playerList() {
        return this.playerList;
    }

    @Override
    public void close() {
        for (ServerLevel serverLevel : this.levels.values()) {
            if (serverLevel != null) {
                try {
                    serverLevel.close();
                } catch (IOException iOException) {
                    LOGGER.error("Exception closing the level", iOException);
                }
            }
        }

        this.resources.close();
    }

    public PackRepository getPackRepository() {
        return this.packRepository;
    }

    public Commands getCommands() {
        return this.resources.managers.getCommands();
    }

    public ServerAdvancementManager getAdvancements() {
        return this.resources.managers.getAdvancements();
    }

    public ServerFunctionManager getFunctions() {
        return this.functionManager;
    }

    public final ServerLevel overworld() {
        return this.levels.get(Level.OVERWORLD);
    }

    @Nullable
    public ServerLevel getLevel(ResourceKey<Level> resourceKey) {
        return this.levels.get(resourceKey);
    }

    public Set<ResourceKey<Level>> levelKeys() {
        return this.levels.keySet();
    }

    public Collection<ServerLevel> getAllLevels() {
        return this.levels.values();
    }

    public GameType getDefaultGameType() {
        return this.worldData.getGameType();
    }

    public boolean isHardcore() {
        return this.worldData.isHardcore();
    }

    public GameRules getGameRules() {
        return this.overworld().getGameRules();
    }

    public StructureTemplateManager getStructureManager() {
        return this.structureTemplateManager;
    }

    public WorldData getWorldData() {
        return this.worldData;
    }

    public RegistryAccess.Frozen registryAccess() {
        return this.registries.compositeAccess();
    }

    public LayeredRegistryAccess<RegistryLayer> registries() {
        return this.registries;
    }

    public ReloadableServerRegistries.Holder reloadableRegistries() {
        return this.resources.managers.fullRegistries();
    }

    public ResourceManager getResourceManager() {
        return this.resources.resourceManager;
    }

    public RecipeManager getRecipeManager() {
        return this.resources.managers.getRecipeManager();
    }

    public boolean isSpawningMonsters() {
        return this.worldData.getDifficulty() != Difficulty.PEACEFUL;
    }

    public void setDefaultGameType(GameType gameType) {
        this.worldData.setGameType(gameType);
    }

    public PotionBrewing potionBrewing() {
        return this.potionBrewing;
    }

    public FuelValues fuelValues() {
        return this.fuelValues;
    }

    public ServerScoreboard getScoreboard() {
        return this.scoreboard;
    }

    public ServerTickRateManager tickRateManager() {
        return this.tickRateManager;
    }

    public DataFixer getFixerUpper() {
        return this.server.getFixerUpper();
    }

    public CommandStorage getCommandStorage() {
        if (this.commandStorage == null) {
            throw new NullPointerException("Called before server init");
        } else {
            return this.commandStorage;
        }
    }

    public CustomBossEvents getCustomBossEvents() {
        return this.customBossEvents;
    }

    public static TheGame create(
        MinecraftServer minecraftServer,
        PackRepository packRepository,
        WorldStem worldStem,
        LevelStorageSource.LevelStorageAccess levelStorageAccess,
        ChunkProgressListenerFactory chunkProgressListenerFactory,
        Function<TheGame, PlayerList> function
    ) {
        TheGame theGame = new TheGame(minecraftServer, packRepository, worldStem, levelStorageAccess, function);
        if (!JvmProfiler.INSTANCE.isRunning()) {
        }

        boolean bl = false;
        ProfiledDuration profiledDuration = JvmProfiler.INSTANCE.onWorldLoadedStarted();
        theGame.worldData.setModdedInfo(minecraftServer.getServerModName(), minecraftServer.getModdedStatus().shouldReportAsModified());
        ChunkProgressListener chunkProgressListener = chunkProgressListenerFactory.create(
            theGame.worldData.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS)
        );
        theGame.createLevels(chunkProgressListener);
        minecraftServer.forceDifficulty(theGame);
        theGame.prepareLevels(minecraftServer, chunkProgressListener);
        if (profiledDuration != null) {
            profiledDuration.finish(true);
        }

        if (bl) {
            try {
                JvmProfiler.INSTANCE.stop();
            } catch (Throwable throwable) {
                LOGGER.warn("Failed to stop JFR profiling", throwable);
            }
        }

        return theGame;
    }

    private void createLevels(ChunkProgressListener chunkProgressListener) {
        ServerLevelData serverLevelData = this.worldData.overworldData();
        boolean bl = this.worldData.isDebugWorld();
        Registry<LevelStem> registry = this.registries.compositeAccess().lookupOrThrow(Registries.LEVEL_STEM);
        WorldOptions worldOptions = this.worldData.worldGenOptions();
        long l = worldOptions.seed();
        long m = BiomeManager.obfuscateSeed(l);
        List<CustomSpawner> list = ImmutableList.of(
            new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(serverLevelData)
        );
        LevelStem levelStem = registry.getValue(LevelStem.OVERWORLD);
        Holder<DimensionType> holder = this.worldData.hubDimensionType().orElse(levelStem.type());
        ServerLevel serverLevel = new ServerLevel(
            this, this.server.taskExecutor(), this.storageSource, serverLevelData, Level.OVERWORLD, holder, chunkProgressListener, bl, m, list, true, null
        );
        this.levels.put(Level.OVERWORLD, serverLevel);
        DimensionDataStorage dimensionDataStorage = serverLevel.getDataStorage();
        this.readScoreboard(dimensionDataStorage);
        this.commandStorage = new CommandStorage(dimensionDataStorage);
        WorldBorder worldBorder = serverLevel.getWorldBorder();
        if (!serverLevelData.isInitialized()) {
            try {
                setInitialSpawn(serverLevel, serverLevelData, worldOptions.generateBonusChest(), bl);
                serverLevelData.setInitialized(true);
                if (bl) {
                    this.setupDebugLevel(this.worldData);
                }
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception initializing level");

                try {
                    serverLevel.fillReportDetails(crashReport);
                } catch (Throwable var23) {
                }

                throw new ReportedException(crashReport);
            }

            serverLevelData.setInitialized(true);
        }

        this.playerList().addWorldborderListener(serverLevel);
        if (this.worldData.getCustomBossEvents() != null) {
            this.getCustomBossEvents().load(this.worldData.getCustomBossEvents(), this.registryAccess());
        }

        RandomSequences randomSequences = serverLevel.getRandomSequences();

        for (Entry<ResourceKey<LevelStem>, LevelStem> entry : registry.entrySet()) {
            ResourceKey<LevelStem> resourceKey = entry.getKey();
            if (resourceKey != LevelStem.OVERWORLD) {
                ResourceKey<Level> resourceKey2 = ResourceKey.create(Registries.DIMENSION, resourceKey.location());
                DerivedLevelData derivedLevelData = new DerivedLevelData(this.worldData, serverLevelData);
                ServerLevel serverLevel2 = new ServerLevel(
                    this,
                    this.server.taskExecutor(),
                    this.storageSource,
                    derivedLevelData,
                    resourceKey2,
                    entry.getValue().type(),
                    chunkProgressListener,
                    bl,
                    m,
                    ImmutableList.of(),
                    false,
                    randomSequences
                );
                worldBorder.addListener(new BorderChangeListener.DelegateBorderChangeListener(serverLevel2.getWorldBorder()));
                this.levels.put(resourceKey2, serverLevel2);
            }
        }

        worldBorder.applySettings(serverLevelData.getWorldBorder());
    }

    private void readScoreboard(DimensionDataStorage dimensionDataStorage) {
        dimensionDataStorage.computeIfAbsent(ServerScoreboard.TYPE);
    }

    private static void setInitialSpawn(ServerLevel serverLevel, ServerLevelData serverLevelData, boolean bl, boolean bl2) {
        serverLevelData.setSpawn(DEFAULT_SPAWN, 90.0F);
        if (bl) {
            ServerChunkCache serverChunkCache = serverLevel.getChunkSource();
            serverLevel.registryAccess()
                .lookup(Registries.CONFIGURED_FEATURE)
                .flatMap(registry -> registry.get(MiscOverworldFeatures.BONUS_CHEST))
                .ifPresent(
                    reference -> reference.value().place(serverLevel, serverChunkCache.getGenerator(), serverLevel.random, serverLevelData.getSpawnPos())
                );
        }
    }

    private void setupDebugLevel(WorldData worldData) {
        worldData.setDifficulty(Difficulty.PEACEFUL);
        worldData.setDifficultyLocked(true);
        ServerLevelData serverLevelData = worldData.overworldData();
        serverLevelData.setRaining(false);
        serverLevelData.setThundering(false);
        serverLevelData.setClearWeatherTime(1000000000);
        serverLevelData.setDayTime(6000L);
        serverLevelData.setGameType(GameType.SPECTATOR);
    }

    private void prepareLevels(MinecraftServer minecraftServer, ChunkProgressListener chunkProgressListener) {
        ServerLevel serverLevel = this.overworld();
        LOGGER.info("Preparing start region for dimension {}", serverLevel.dimension().location());
        BlockPos blockPos = serverLevel.getSharedSpawnPos();
        chunkProgressListener.updateSpawnPos(new ChunkPos(blockPos));
        minecraftServer.theGameButSuperSpecialOneForLoading = this;
        ServerChunkCache serverChunkCache = serverLevel.getChunkSource();
        minecraftServer.runNextTickNow();
        serverLevel.setDefaultSpawnPos(blockPos, serverLevel.getSharedSpawnAngle());
        int i = this.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS);
        int j = i > 0 ? Mth.square(ChunkProgressListener.calculateDiameter(i)) : 0;

        while (serverChunkCache.getTickingGenerated() < j) {
            minecraftServer.runTicksDuringServerPrepare();
        }

        minecraftServer.runTicksDuringServerPrepare();

        for (ServerLevel serverLevel2 : this.levels.values()) {
            TicketStorage ticketStorage = serverLevel2.getDataStorage().get(TicketStorage.TYPE);
            if (ticketStorage != null) {
                ticketStorage.activateAllDeactivatedTickets();
            }
        }

        minecraftServer.runTicksDuringServerPrepare();
        minecraftServer.theGameButSuperSpecialOneForLoading = null;
        chunkProgressListener.stop();
        this.updateMobSpawningFlags();
    }

    public boolean saveAllChunks(boolean bl, boolean bl2, boolean bl3) {
        boolean bl4 = false;

        for (ServerLevel serverLevel : this.getAllLevels()) {
            if (!bl) {
                LOGGER.info("Saving chunks for level '{}'/{}", serverLevel, serverLevel.dimension().location());
            }

            serverLevel.save(null, bl2, serverLevel.noSave && !bl3);
            bl4 = true;
        }

        ServerLevel serverLevel2 = this.overworld();
        ServerLevelData serverLevelData = this.worldData.overworldData();
        serverLevelData.setWorldBorder(serverLevel2.getWorldBorder().createSettings());
        this.worldData.setCustomBossEvents(this.getCustomBossEvents().save(this.registryAccess()));
        this.storageSource.saveDataTag(this.registryAccess(), this.worldData, this.playerList().getSingleplayerData());
        if (bl2) {
            Stream.concat(
                    Stream.of("world", "DIM-1", "DIM1", "Clive", "Sardines"),
                    this.getAllLevels().stream().map(serverLevel -> serverLevel.getChunkSource().chunkMap.getStorageName())
                )
                .distinct()
                .forEach(string -> LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", string));
            LOGGER.info("ThreadedAnvilChunkStorage: All dimensions are saved");
        }

        return bl4;
    }

    public void fillSystemReport(SystemReport systemReport) {
        systemReport.setDetail("Active Data Packs", () -> PackRepository.displayPackList(this.packRepository.getSelectedPacks()));
        systemReport.setDetail("Available Data Packs", () -> PackRepository.displayPackList(this.packRepository.getAvailablePacks()));
        systemReport.setDetail(
            "Enabled Feature Flags",
            () -> FeatureFlags.REGISTRY.toNames(this.worldData.enabledFeatures()).stream().map(ResourceLocation::toString).collect(Collectors.joining(", "))
        );
        systemReport.setDetail("World Generation", () -> this.worldData.worldGenSettingsLifecycle().toString());
        systemReport.setDetail("World Seed", () -> String.valueOf(this.worldData.worldGenOptions().seed()));
    }

    public void saveDebugReport(Path path) throws IOException {
        Path path2 = path.resolve("levels");

        try {
            for (Entry<ResourceKey<Level>, ServerLevel> entry : this.levels.entrySet()) {
                ResourceLocation resourceLocation = entry.getKey().location();
                Path path3 = path2.resolve(resourceLocation.getNamespace()).resolve(resourceLocation.getPath());
                Files.createDirectories(path3);
                entry.getValue().saveDebugReport(path3);
            }

            this.dumpGameRules(path.resolve("gamerules.txt"));
        } catch (IOException iOException) {
            LOGGER.warn("Failed to save debug report", iOException);
        }
    }

    private void dumpGameRules(Path path) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            final List<String> list = Lists.newArrayList();
            final GameRules gameRules = this.getGameRules();
            gameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
                @Override
                public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                    list.add(String.format(Locale.ROOT, "%s=%s\n", key.getId(), gameRules.getRule(key)));
                }
            });

            for (String string : list) {
                writer.write(string);
            }
        }
    }

    public void setDifficulty(Difficulty difficulty, boolean bl) {
        if (bl || !this.worldData.isDifficultyLocked()) {
            this.worldData.setDifficulty(this.worldData.isHardcore() ? Difficulty.HARD : difficulty);
            this.updateMobSpawningFlags();
            this.playerList().getPlayers().forEach(TheGame::sendDifficultyUpdate);
        }
    }

    public void setDifficultyLocked(PlayerList playerList, boolean bl) {
        this.worldData.setDifficultyLocked(bl);
        playerList.getPlayers().forEach(TheGame::sendDifficultyUpdate);
    }

    public static void sendDifficultyUpdate(ServerPlayer serverPlayer) {
        LevelData levelData = serverPlayer.level().getLevelData();
        serverPlayer.connection.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
    }

    private void updateMobSpawningFlags() {
        for (ServerLevel serverLevel : this.getAllLevels()) {
            serverLevel.setSpawnSettings(this.server.isSpawningMonsters(this));
        }
    }

    public CompletableFuture<Void> reloadResources(Collection<String> collection) {
        CompletableFuture<Void> completableFuture = CompletableFuture.<ImmutableList>supplyAsync(
                () -> collection.stream().map(this.packRepository::getPack).filter(Objects::nonNull).map(Pack::open).collect(ImmutableList.toImmutableList()),
                this.server
            )
            .thenCompose(
                immutableList -> {
                    CloseableResourceManager closeableResourceManager = new MultiPackResourceManager(PackType.SERVER_DATA, immutableList);
                    List<Registry.PendingTags<?>> list = TagLoader.loadTagsForExistingRegistries(closeableResourceManager, this.registries.compositeAccess());
                    return ReloadableServerResources.loadResources(
                            closeableResourceManager,
                            this.registries,
                            list,
                            this.worldData.enabledFeatures(),
                            this.server.isDedicatedServer() ? Commands.CommandSelection.DEDICATED : Commands.CommandSelection.INTEGRATED,
                            this.server.getFunctionCompilationLevel(),
                            this.server.taskExecutor(),
                            this.server
                        )
                        .whenComplete((reloadableServerResources, throwable) -> {
                            if (throwable != null) {
                                closeableResourceManager.close();
                            }
                        })
                        .thenApply(reloadableServerResources -> new TheGame.ReloadableResources(closeableResourceManager, reloadableServerResources));
                }
            )
            .thenAcceptAsync(
                reloadableResources -> {
                    this.resources.close();
                    this.resources = reloadableResources;
                    this.packRepository.setSelected(collection);
                    WorldDataConfiguration worldDataConfiguration = new WorldDataConfiguration(
                        PackStuff.getSelectedPacks(this.packRepository, true), this.worldData.enabledFeatures()
                    );
                    this.worldData.setDataConfiguration(worldDataConfiguration);
                    this.resources.managers.updateStaticRegistryTags();
                    this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
                    this.playerList().saveAll();
                    this.playerList().reloadResources(this);
                    this.functionManager.replaceLibrary(this.resources.managers.getFunctionLibrary());
                    this.structureTemplateManager.onResourceManagerReload(this.resources.resourceManager);
                    this.fuelValues = FuelValues.vanillaBurnTimes(this.registries.compositeAccess(), this.worldData.enabledFeatures());
                },
                this.server
            );
        if (this.server.isSameThread()) {
            this.server.managedBlock(completableFuture::isDone);
        }

        return completableFuture;
    }

    public CommandSourceStack createCommandSourceStack() {
        ServerLevel serverLevel = this.overworld();
        return new CommandSourceStack(
            this.server,
            serverLevel == null ? Vec3.ZERO : Vec3.atLowerCornerOf(serverLevel.getSharedSpawnPos()),
            Vec2.ZERO,
            serverLevel,
            4,
            "Server",
            Component.literal("Server"),
            this,
            null
        );
    }

    public void synchronizeTime(ServerLevel serverLevel) {
        this.playerList()
            .broadcastAll(
                new ClientboundSetTimePacket(
                    serverLevel.getGameTime(), serverLevel.getDayTime(), serverLevel.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
                ),
                serverLevel.dimension()
            );
    }

    public void forceTimeSynchronization() {
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("timeSync");

        for (ServerLevel serverLevel : this.getAllLevels()) {
            this.synchronizeTime(serverLevel);
        }

        profilerFiller.pop();
    }

    record ReloadableResources(CloseableResourceManager resourceManager, ReloadableServerResources managers) implements AutoCloseable {
        @Override
        public void close() {
            this.resourceManager.close();
        }
    }
}

