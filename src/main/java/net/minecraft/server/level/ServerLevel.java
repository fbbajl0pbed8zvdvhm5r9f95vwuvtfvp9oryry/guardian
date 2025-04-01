package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.MineExitPools;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundChangeDimensionTypePacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateUnlockedEffectsPacket;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.TheGame;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.SleepStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.Mth;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.MineData;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.component.WorldModifiers;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.UnlockCondition;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.entity.MineCrafterBlockEntity;
import net.minecraft.world.level.block.entity.MineTravellingBlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.entity.EntityPersistentStorage;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.mines.MineEvent;
import net.minecraft.world.level.mines.MineEventData;
import net.minecraft.world.level.mines.MineSpawnStrategy;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.UnlockMode;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.mines.WorldEffects;
import net.minecraft.world.level.pathfinder.PathTypeCache;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapIndex;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.LevelTicks;
import org.slf4j.Logger;

public class ServerLevel extends Level implements ServerEntityGetter, WorldGenLevel {
    public static final BlockPos END_SPAWN_POINT = new BlockPos(100, 50, 0);
    public static final IntProvider RAIN_DELAY = UniformInt.of(12000, 180000);
    public static final IntProvider RAIN_DURATION = UniformInt.of(12000, 24000);
    private static final IntProvider THUNDER_DELAY = UniformInt.of(12000, 180000);
    public static final IntProvider THUNDER_DURATION = UniformInt.of(3600, 15600);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int EMPTY_TIME_NO_TICK = 300;
    private static final int MAX_SCHEDULED_TICKS_PER_TICK = 65536;
    public static final float EXPERIENCE_KEEP_ON_DEATH_FACTOR = 0.0F;
    public static final int BASE_WIN_EXPERIENCE = 10;
    public BlockPos WARDEN_ARENA_POS = new BlockPos(0, 0, 0);
    public BlockPos DIRTY_ICE_BALL_POS = new BlockPos(0, 0, 0);
    final List<ServerPlayer> players = Lists.newArrayList();
    private final ServerChunkCache chunkSource;
    private final TheGame theGame;
    private final ServerLevelData serverLevelData;
    private int lastSpawnChunkRadius;
    final EntityTickList entityTickList = new EntityTickList();
    private final PersistentEntitySectionManager<Entity> entityManager;
    private final GameEventDispatcher gameEventDispatcher;
    public boolean noSave;
    private final SleepStatus sleepStatus;
    private int emptyTime;
    private final PortalForcer portalForcer;
    private final LevelTicks<Block> blockTicks = new LevelTicks<>(this::isPositionTickingWithEntitiesLoaded);
    private final LevelTicks<Fluid> fluidTicks = new LevelTicks<>(this::isPositionTickingWithEntitiesLoaded);
    private final PathTypeCache pathTypesByPosCache = new PathTypeCache();
    final Set<Mob> navigatingMobs = new ObjectOpenHashSet<>();
    volatile boolean isUpdatingNavigations;
    protected final Raids raids;
    protected final MineData mineData;
    private final ObjectLinkedOpenHashSet<BlockEventData> blockEvents = new ObjectLinkedOpenHashSet<>();
    private final List<BlockEventData> blockEventsToReschedule = new ArrayList<>(64);
    private boolean handlingTick;
    private final List<CustomSpawner> customSpawners;
    @Nullable
    public EndDragonFight dragonFight;
    final Int2ObjectMap<EnderDragonPart> dragonParts = new Int2ObjectOpenHashMap<>();
    private final StructureManager structureManager;
    private final StructureCheck structureCheck;
    private final boolean tickTime;
    private final RandomSequences randomSequences;
    private final Optional<SpecialMine> specialMine;
    private final Set<WorldEffect> activeEffects;
    private boolean eventsStarted;
    private final List<MineEvent> events;
    private final List<MineEvent> uncompletedEvents = new ArrayList<>();

    public ServerLevel(
        TheGame theGame,
        Executor executor,
        LevelStorageSource.LevelStorageAccess levelStorageAccess,
        ServerLevelData serverLevelData,
        ResourceKey<Level> resourceKey,
        Holder<DimensionType> holder,
        ChunkProgressListener chunkProgressListener,
        boolean bl,
        long l,
        List<CustomSpawner> list,
        boolean bl2,
        @Nullable RandomSequences randomSequences
    ) {
        super(serverLevelData, resourceKey, theGame.registryAccess(), holder, false, bl, l, theGame.server().getMaxChainedNeighborUpdates());
        this.tickTime = bl2;
        this.theGame = theGame;
        this.customSpawners = list;
        this.serverLevelData = serverLevelData;
        Optional<Holder.Reference<LevelStem>> optional = this.registryAccess().get(Registries.levelToLevelStem(resourceKey));
        this.activeEffects = optional.map(Holder::value).map(LevelStem::effects).map(ObjectArraySet::new).orElseGet(Set::of);
        this.specialMine = optional.map(Holder::value).flatMap(LevelStem::mine);
        ChunkGenerator chunkGenerator = LevelStem.generator(this.registryAccess(), optional.get());
        MinecraftServer minecraftServer = theGame.server();
        boolean bl3 = minecraftServer.forceSynchronousWrites();
        DataFixer dataFixer = theGame.getFixerUpper();
        EntityPersistentStorage<Entity> entityPersistentStorage = new EntityStorage(
            new SimpleRegionStorage(
                new RegionStorageInfo(levelStorageAccess.getLevelId(), resourceKey, "entities"),
                levelStorageAccess.getDimensionPath(resourceKey).resolve("entities"),
                dataFixer,
                bl3,
                DataFixTypes.ENTITY_CHUNK
            ),
            this,
            theGame.eventLoop()
        );
        this.entityManager = new PersistentEntitySectionManager<>(Entity.class, new ServerLevel.EntityCallbacks(), entityPersistentStorage);
        PlayerList playerList = theGame.playerList();
        this.chunkSource = new ServerChunkCache(
            this,
            levelStorageAccess,
            dataFixer,
            theGame.getStructureManager(),
            executor,
            chunkGenerator,
            playerList.getViewDistance(),
            playerList.getSimulationDistance(),
            bl3,
            chunkProgressListener,
            this.entityManager::updateChunkStatus,
            () -> theGame.overworld().getDataStorage()
        );
        this.chunkSource.getGeneratorState().ensureStructuresGenerated();
        this.portalForcer = new PortalForcer(this);
        this.updateSkyBrightness();
        this.prepareWeather();
        this.getWorldBorder().setAbsoluteMaxSize(minecraftServer.getAbsoluteMaxWorldSize());
        this.raids = this.getDataStorage().computeIfAbsent(Raids.getType(this.dimensionTypeRegistration()));
        this.mineData = this.getDataStorage().computeIfAbsent(MineData.TYPE);
        this.mineData.setMine(!this.activeEffects.isEmpty());
        if (!minecraftServer.isSingleplayer()) {
            serverLevelData.setGameType(theGame.getDefaultGameType());
        }

        long m = theGame.getWorldData().worldGenOptions().seed();
        this.structureCheck = new StructureCheck(
            this.chunkSource.chunkScanner(),
            this.registryAccess(),
            theGame.getStructureManager(),
            resourceKey,
            chunkGenerator,
            this.chunkSource.randomState(),
            this,
            chunkGenerator.getBiomeSource(),
            m,
            dataFixer
        );
        this.structureManager = new StructureManager(this, theGame.getWorldData().worldGenOptions(), this.structureCheck);
        if (this.dimension() == Level.END && this.dimensionTypeRegistration().is(BuiltinDimensionTypes.END)) {
            this.dragonFight = new EndDragonFight(this, m, theGame.getWorldData().endDragonFightData());
        } else {
            this.dragonFight = null;
        }

        MineEventData mineEventData = theGame.getWorldData().events().get(this.dimension());
        if (mineEventData != null) {
            this.eventsStarted = mineEventData.started();
            this.events = new ArrayList<>(mineEventData.events());
            this.uncompletedEvents.addAll(mineEventData.events());
            this.uncompletedEvents.removeIf(mineEvent -> mineEvent.getStatus() == MineEvent.Status.WON);
        } else {
            this.eventsStarted = false;
            this.events = new ArrayList<>();
        }

        this.sleepStatus = new SleepStatus();
        this.gameEventDispatcher = new GameEventDispatcher(this);
        this.randomSequences = Objects.requireNonNullElseGet(randomSequences, () -> this.getDataStorage().computeIfAbsent(RandomSequences.TYPE));
    }

    @Deprecated
    @VisibleForTesting
    public void setDragonFight(@Nullable EndDragonFight endDragonFight) {
        this.dragonFight = endDragonFight;
    }

    public void setWeatherParameters(int i, int j, boolean bl, boolean bl2) {
        this.serverLevelData.setClearWeatherTime(i);
        this.serverLevelData.setRainTime(j);
        this.serverLevelData.setThunderTime(j);
        this.serverLevelData.setRaining(bl);
        this.serverLevelData.setThundering(bl2);
    }

    @Override
    public Holder<Biome> getUncachedNoiseBiome(int i, int j, int k) {
        return this.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(i, j, k, this.getChunkSource().randomState().sampler());
    }

    public StructureManager structureManager() {
        return this.structureManager;
    }

    public List<ItemStack> getRewardKeys(BlockPos blockPos) {
        return this.theGame
            .reloadableRegistries()
            .getLootTable(BuiltInLootTables.ROOM_REWARD)
            .getRandomItems(
                new LootParams.Builder(this).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(blockPos)).create(LootContextParamSets.HUB_REWARD)
            );
    }

    public void tick(BooleanSupplier booleanSupplier) {
        ProfilerFiller profilerFiller = Profiler.get();
        this.handlingTick = true;
        TickRateManager tickRateManager = this.tickRateManager();
        boolean bl = tickRateManager.runsNormally();
        if (bl) {
            profilerFiller.push("world border");
            this.getWorldBorder().tick();
            profilerFiller.popPush("weather");
            this.advanceWeatherCycle();
            profilerFiller.pop();
        }

        int i = this.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
        if (this.sleepStatus.areEnoughSleeping(i) && this.sleepStatus.areEnoughDeepSleeping(i, this.players)) {
            if (this.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
                long l = this.levelData.getDayTime() + 24000L;
                this.setDayTime(l - l % 24000L);
            }

            this.wakeUpAllPlayers();
            if (this.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE) && this.isRaining()) {
                this.resetWeatherCycle();
            }
        }

        this.updateSkyBrightness();
        if (bl) {
            this.tickTime();
            this.tickEvents();
        }

        profilerFiller.push("tickPending");
        if (!this.isDebug() && bl) {
            long m = this.getGameTime();
            profilerFiller.push("blockTicks");
            this.blockTicks.tick(m, 65536, this::tickBlock);
            profilerFiller.popPush("fluidTicks");
            this.fluidTicks.tick(m, 65536, this::tickFluid);
            profilerFiller.pop();
        }

        profilerFiller.popPush("raid");
        if (bl) {
            this.raids.tick(this);
        }

        profilerFiller.popPush("chunkSource");
        this.getChunkSource().tick(booleanSupplier, true);
        profilerFiller.popPush("blockEvents");
        if (bl) {
            this.runBlockEvents();
        }

        this.handlingTick = false;
        profilerFiller.pop();
        boolean bl2 = !this.players.isEmpty() || !this.getForceLoadedChunks().isEmpty();
        if (bl2) {
            this.resetEmptyTime();
        }

        if (bl2 || this.emptyTime++ < 300) {
            profilerFiller.push("entities");
            if (this.dragonFight != null && bl) {
                profilerFiller.push("dragonFight");
                this.dragonFight.tick();
                profilerFiller.pop();
            }

            this.entityTickList
                .forEach(
                    entity -> {
                        if (!entity.isRemoved()) {
                            if (!tickRateManager.isEntityFrozen(entity)) {
                                profilerFiller.push("checkDespawn");
                                entity.checkDespawn();
                                profilerFiller.pop();
                                if (entity instanceof ServerPlayer
                                    || this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(entity.chunkPosition().toLong())) {
                                    Entity entity2 = entity.getVehicle();
                                    if (entity2 != null) {
                                        if (!entity2.isRemoved() && entity2.hasPassenger(entity)) {
                                            return;
                                        }

                                        entity.stopRiding();
                                    }

                                    profilerFiller.push("tick");
                                    this.guardEntityTick(this::tickNonPassenger, entity);
                                    profilerFiller.pop();
                                }
                            }
                        }
                    }
                );
            profilerFiller.pop();
            this.tickBlockEntities();
        }

        profilerFiller.push("entityManagement");
        this.entityManager.tick();
        profilerFiller.pop();
        profilerFiller.push("handleInProgressMap");
        this.handleInProgressMine();
        profilerFiller.pop();
    }

    private void tickEvents() {
        if (!this.players.isEmpty()) {
            WorldData worldData = this.theGame.getWorldData();
            if (worldData.events().get(this.dimension()) == null) {
                this.onMineEntered();
                this.eventsStarted = true;
                worldData.events().put(this.dimension(), new MineEventData(true, this.events));
            }

            this.events.forEach(mineEvent -> mineEvent.tick(this));
            if (this.events.stream().anyMatch(mineEvent -> mineEvent.getStatus() == MineEvent.Status.FAILED)) {
                this.handleMineLoss();
            } else if (this.isActive(WorldEffects.EVENT_EXIT)
                && !this.uncompletedEvents.isEmpty()
                && this.uncompletedEvents.stream().allMatch(mineEvent -> mineEvent.getStatus() == MineEvent.Status.WON)) {
                JigsawPlacement.generateJigsaw(
                    this,
                    this.registryAccess().getOrThrow(MineExitPools.STARTS),
                    Optional.of(ResourceLocation.withDefaultNamespace("start")),
                    7,
                    this.uncompletedEvents.getFirst().getPosition(),
                    false
                );
            }

            this.uncompletedEvents.removeIf(mineEvent -> mineEvent.getStatus() == MineEvent.Status.WON);
        }
    }

    public void startEvent(MineEvent mineEvent) {
        this.events.add(mineEvent);
        this.uncompletedEvents.add(mineEvent);
    }

    public List<MineEvent> events() {
        return this.events;
    }

    private void handleInProgressMine() {
        if (!this.players().isEmpty()) {
            if (!this.isMine()) {
                this.handleMineCountDown(blockPos -> this.leaveForMine(blockPos, false, Optional.empty()));

                for (ServerPlayer serverPlayer : this.players) {
                    if (this.mineData.hasPlayerDied(serverPlayer.getUUID()) && this.theGame.isHardcore()) {
                        serverPlayer.setGameMode(GameType.SPECTATOR);
                    }
                }

                if (!this.players.isEmpty()) {
                    Optional<ServerLevel> optional = Optional.empty();

                    for (ServerPlayer serverPlayer2 : this.theGame.playerList().getPlayers()) {
                        if (!serverPlayer2.isRevisiting() && serverPlayer2.serverLevel() != this && !serverPlayer2.serverLevel().isMineCompleted()) {
                            optional = Optional.of(serverPlayer2.serverLevel());
                            break;
                        }
                    }

                    if (optional.isPresent()) {
                        for (ServerPlayer serverPlayer3 : new ArrayList<>(this.players())) {
                            optional.get().teleportAllPlayersToMine(false, Optional.of(serverPlayer3.getUUID()));
                        }
                    }
                }
            } else {
                if (!this.isMineCompleted()) {
                    boolean bl = true;

                    for (ServerPlayer serverPlayer4 : this.players()) {
                        if (!this.mineData.hasPlayerDied(serverPlayer4.getUUID())) {
                            bl = false;
                            break;
                        }
                    }

                    if (bl) {
                        this.handleMineLoss();
                    } else {
                        this.handleMineCountDown(this::handleMineWin);
                    }
                } else {
                    this.handleCompletedMine();
                }

                for (WorldEffect worldEffect : this.activeEffects) {
                    worldEffect.onMineTick().accept(this);
                }
            }
        }
    }

    private void handleMineCountDown(Consumer<BlockPos> consumer) {
        if (!this.players().isEmpty()) {
            Optional<BlockPos> optional = this.mineData.getTravellingBlockActivated();
            if (optional.isPresent()) {
                if (this.mineData.countDown()) {
                    consumer.accept(optional.get());
                    this.mineData.resetCountdown();
                } else if (this.mineData.getLeaveCountdown() % 20 == 0) {
                    String string = this.isMine() ? "leave" : "enter";
                    float f = 1.0F - this.mineData.getLeaveCountdown() / 200.0F;
                    float g = 0.75F + 6.0F * f * f;
                    if (this.isMine()) {
                        this.theGame
                            .playerList()
                            .broadcastSystemMessage(Component.translatable("mine." + string, this.mineData.getLeaveCountdown() / 20), true);
                    } else {
                        this.theGame
                            .playerList()
                            .broadcastSystemMessage(
                                Component.translatable("mine." + string, this.mineData.getLeaveCountdown() / 20).setStyle(Style.EMPTY.withScale(g)), true
                            );
                    }

                    this.playSound(null, optional.get(), SoundEvents.END_PORTAL_SPAWN, SoundSource.AMBIENT, (float)(0.15 + 0.04 * g), (float)(0.3 + 0.08 * g));
                }
            } else if (this.mineData.getLeaveCountdown() != 200) {
                this.mineData.resetCountdown();
            }
        }
    }

    private void handleMineLoss() {
        this.players.forEach(CriteriaTriggers.LEVEL_FAILED::trigger);
        if (!this.isMineCompleted()) {
            this.markMineCompleted(false);
        }

        this.respawnPlayersIntoHub(serverPlayer -> {});
    }

    private void respawnPlayersIntoHub(Consumer<ServerPlayer> consumer) {
        for (ServerPlayer serverPlayer : new LinkedList<>(this.players())) {
            if (!serverPlayer.isRevisiting()) {
                TeleportTransition teleportTransition = this.getHubTeleport();
                if (serverPlayer.isDeadOrDying() || serverPlayer.isSpectator()) {
                    teleportTransition.newLevel().mineData.addExperienceToDrop((int)(serverPlayer.getTotalExperienceBasedOnLevels() * 0.0F));
                    serverPlayer.setExperienceLevels(0);
                    serverPlayer.setExperiencePoints(0);
                }

                if (this.isMineWon()) {
                    CriteriaTriggers.LEVEL_COMPLETED.trigger(serverPlayer);
                    if (this.isSpecialMine()) {
                        CriteriaTriggers.SPECIAL_MINE_COMPLETED.trigger(serverPlayer);
                    }
                }

                if (serverPlayer.isSpectator() || this.isMineWon()) {
                    this.respawnPlayerIntoHub(serverPlayer, consumer);
                }
            }
        }
    }

    public void respawnPlayerIntoHub(ServerPlayer serverPlayer, Consumer<ServerPlayer> consumer) {
        if (serverPlayer.isDeadOrDying() || serverPlayer.isSpectator()) {
            if (this.theGame.server().isHardcore(this.theGame)) {
                serverPlayer.setGameMode(GameType.SPECTATOR);
            } else {
                serverPlayer.setGameMode(GameType.SURVIVAL);
            }
        }

        ServerPlayer serverPlayer2 = serverPlayer.teleport(this.getHubTeleport());
        if (serverPlayer2 != null) {
            if (!serverPlayer.isRevisiting()) {
                MutableComponent mutableComponent = this.isMineWon() ? Component.translatable("mine.won") : Component.translatable("mine.lost");
                mutableComponent.setStyle(Style.EMPTY.withBold(true).withMEGA(true));
                if (this.isMineWon()) {
                    mutableComponent.withColor(-11010079);
                } else {
                    mutableComponent.withColor(-65536);
                }

                serverPlayer.displayClientMessage(mutableComponent, true);
            } else if (!this.theGame.overworld().mineData.hasPlayerDied(serverPlayer.getUUID())) {
                serverPlayer.setGameMode(GameType.SURVIVAL);
            }

            serverPlayer2.getFoodData().setFoodLevel(20);
            serverPlayer2.setHealth(serverPlayer2.getMaxHealth());
            serverPlayer2.setRevisiting(false);
            serverPlayer2.connection.resetPosition();
            consumer.accept(serverPlayer2);
            serverPlayer2.swapInventoryToHub();
        }
    }

    private TeleportTransition getHubTeleport() {
        ServerLevel serverLevel = this.theGame.overworld();
        return new TeleportTransition(
            serverLevel, serverLevel.getSharedSpawnPos().getBottomCenter(), Vec3.ZERO, serverLevel.getSharedSpawnAngle(), 0.0F, TeleportTransition.DO_NOTHING
        );
    }

    public void handleMineWin(BlockPos blockPos) {
        this.markMineCompleted(true);
        this.respawnPlayersIntoHub(serverPlayer -> this.cleanInventoryAndReward(serverPlayer, 0.0F));
    }

    private void cleanInventoryAndReward(ServerPlayer serverPlayer, float f) {
        double d = 10.0;
        List<ItemStack> list = new ArrayList<>();

        for (ItemStack itemStack : serverPlayer.getInventory()) {
            WorldModifiers worldModifiers = itemStack.get(DataComponents.WORLD_MODIFIERS);
            if (worldModifiers != null) {
                for (WorldEffect worldEffect : worldModifiers.effects()) {
                    if (itemStack.has(DataComponents.WORLD_EFFECT_UNLOCK)) {
                        this.unlockEffect(worldEffect);
                    }
                }
            } else if (itemStack.is(ItemTags.CARRY_OVER)) {
                list.add(itemStack.copy());
            } else {
                float g = itemStack.getOrDefault(DataComponents.EXCHANGE_VALUE, Item.NO_EXCHANGE).getValue(serverPlayer, itemStack);
                d += itemStack.getCount() * g;
            }

            CriteriaTriggers.INVENTORY_CASHED_IN.trigger(serverPlayer, serverPlayer.blockPosition(), itemStack);
        }

        serverPlayer.getInventory().clearContent();
        float h = 1.0F;

        for (WorldEffect worldEffect2 : this.activeEffects) {
            h += worldEffect2.experienceModifier();
        }

        d *= h;
        d *= serverPlayer.getAttributeValue(Attributes.EXPERIENCE_GAIN_MODIFIER);
        int i = (int)(d * f);
        int j = (int)(d * (1.0F - f));
        serverPlayer.giveExperiencePoints(i);

        for (ItemStack itemStack2 : list) {
            serverPlayer.addHubReward(itemStack2);
        }

        serverPlayer.serverLevel().mineData.addExperienceToDrop(j);
        this.theGame.playerList().broadcastSystemMessage(Component.translatable("mine.won.rewards", serverPlayer.getName(), j), false);
    }

    private void handleCompletedMine() {
        if (!this.isMineWon()) {
            this.respawnPlayersIntoHub(serverPlayer -> serverPlayer.getInventory().clearContent());
        } else {
            this.respawnPlayersIntoHub(serverPlayer -> this.cleanInventoryAndReward(serverPlayer, 1.0F));
        }
    }

    public void dropRewards(BlockPos blockPos) {
        int i = this.mineData.getExperienceToDrop();
        int j = this.mineData.getKeysToRoll();
        if (i > 0 || j > 0) {
            this.addExperienceToMineCrafter(60);
            int k = Mth.ceil(i / 20.0F);

            while (i > 0) {
                i -= k;
                ExperienceOrb.awardWithDirection(this, blockPos.getCenter().add(new Vec3(0.0, 2.00001F, 0.0)), new Vec3(0.0, 1.0, 0.0), k);
            }

            for (int l = 0; l < j; l++) {
                List<ItemStack> list = this.getRewardKeys(blockPos);
                if (list.isEmpty()) {
                    break;
                }

                for (ItemStack itemStack : list) {
                    ItemEntity itemEntity = new ItemEntity(this, blockPos.getX(), blockPos.getY() + 2.5 + 1.0E-5F, blockPos.getZ(), itemStack);
                    Vec3 vec3 = new Vec3(
                        (this.random.nextDouble() * 0.2F - 0.1F) * 2.0, this.random.nextDouble() * 0.4, (this.random.nextDouble() * 0.2F - 0.1F) * 2.0
                    );
                    itemEntity.push(vec3);
                    this.addFreshEntity(itemEntity);
                }
            }

            this.mineData.resetKeysToRoll();
            this.mineData.resetExperienceToDrop();
        }
    }

    public void leaveForMine(BlockPos blockPos, boolean bl, Optional<UUID> optional) {
        if (!bl) {
            this.mineData.resetMineTravvelingBlock();
        }

        if (this.getBlockEntity(blockPos) instanceof MineTravellingBlockEntity mineTravellingBlockEntity) {
            ResourceKey<Level> resourceKey = mineTravellingBlockEntity.getTargetDimension();
            ServerLevel serverLevel = this.theGame.getLevel(resourceKey);

            for (ServerPlayer serverPlayer : this.players()) {
                if ((!optional.isPresent() || optional.get().equals(serverPlayer.getUUID())) && !serverPlayer.isSpectator()) {
                    serverPlayer.swapInventoryFromHub();
                }
            }

            if (serverLevel == null) {
                this.theGame.server().sayGoodbye().thenAcceptAsync(minecraftServer -> {
                    ServerLevel serverLevelx = minecraftServer.theGame().getLevel(resourceKey);
                    if (serverLevelx != null) {
                        serverLevelx.teleportAllPlayersToMine(bl, optional);
                    }
                }, this.theGame.server());
            } else {
                serverLevel.teleportAllPlayersToMine(bl, optional);
            }
        }
    }

    public void teleportAllPlayersToMine(boolean bl, Optional<UUID> optional) {
        MineSpawnStrategy mineSpawnStrategy = this.registryAccess()
            .lookupOrThrow(Registries.LEVEL_STEM)
            .getOrThrow(Registries.levelToLevelStem(this.dimension()))
            .value()
            .spawn();
        Vec3 vec3 = mineSpawnStrategy.getSpawnPosition(this);
        BlockPos.MutableBlockPos mutableBlockPos = BlockPos.containing(vec3).mutable().move(Direction.DOWN);
        if (mutableBlockPos.getY() < this.getMinY()) {
            mutableBlockPos.setY(this.getMinY());
        }

        boolean bl2 = !bl && !this.mineData.hasPlacedStartStructures() && this.mineData.isMine();
        boolean bl3 = mineSpawnStrategy == MineSpawnStrategy.SURFACE;
        if (bl2) {
            this.mineData.setHasPlacedStartStructures(true);
            if (this.isActive(WorldEffects.WARDEN_BOSS_FIGHT)) {
                this.WARDEN_ARENA_POS = new BlockPos(mutableBlockPos.getX() + 40, mutableBlockPos.getY(), mutableBlockPos.getZ());
                this.registryAccess()
                    .getOrThrow(MiscOverworldFeatures.WARDEN_ARENA)
                    .value()
                    .place(this, this.chunkSource.getGenerator(), this.random, this.WARDEN_ARENA_POS);
                bl3 = false;
            }

            if (this.isActive(WorldEffects.KUIPER_WORLD)) {
                int i = mutableBlockPos.getX() + 15;
                int j = mutableBlockPos.getY();
                int k = mutableBlockPos.getZ() - 100;
                int l = mutableBlockPos.getX() + 225;
                int m = mutableBlockPos.getY() + 200;
                int n = mutableBlockPos.getZ() + 100;

                for (int o = 0; o < 150; o++) {
                    this.DIRTY_ICE_BALL_POS = new BlockPos(this.random.nextInt(i, l), this.random.nextInt(j, m), this.random.nextInt(k, n));
                    this.registryAccess()
                        .getOrThrow(MiscOverworldFeatures.DIRTY_ICE_BALL)
                        .value()
                        .place(this, this.chunkSource.getGenerator(), this.random, this.DIRTY_ICE_BALL_POS);
                    this.DIRTY_ICE_BALL_POS = new BlockPos(this.random.nextInt(i, l), this.random.nextInt(j, m), this.random.nextInt(k, n));
                    this.registryAccess()
                        .getOrThrow(MiscOverworldFeatures.DIRTY_ICE_BALL_GOLEMS)
                        .value()
                        .place(this, this.chunkSource.getGenerator(), this.random, this.DIRTY_ICE_BALL_POS);
                    this.DIRTY_ICE_BALL_POS = new BlockPos(this.random.nextInt(i, l), this.random.nextInt(j, m), this.random.nextInt(k, n));
                    this.registryAccess()
                        .getOrThrow(MiscOverworldFeatures.DIRTY_ICE_BALL_FOX)
                        .value()
                        .place(this, this.chunkSource.getGenerator(), this.random, this.DIRTY_ICE_BALL_POS);
                }

                this.DIRTY_ICE_BALL_POS = mutableBlockPos.immutable();
                this.registryAccess()
                    .getOrThrow(MiscOverworldFeatures.SPACE_IGLOO)
                    .value()
                    .place(this, this.chunkSource.getGenerator(), this.random, this.DIRTY_ICE_BALL_POS);
                JigsawPlacement.generateJigsaw(
                    this,
                    this.registryAccess().getOrThrow(MineExitPools.STARTS),
                    Optional.of(ResourceLocation.withDefaultNamespace("start")),
                    7,
                    new BlockPos(mutableBlockPos.getX() + 200, mutableBlockPos.getY() + 180, mutableBlockPos.getZ()),
                    false
                );
                mutableBlockPos.move(4, 10, 0);
                bl3 = false;
                bl2 = false;
            }

            if (this.isActive(WorldEffects.RAID)) {
                Holder.Reference<Structure> reference = this.registryAccess().getOrThrow(BuiltinStructures.VILLAGE_PLAINS);
                ChunkGenerator chunkGenerator = this.getChunkSource().getGenerator();
                StructureStart structureStart = reference.value()
                    .generate(
                        reference,
                        this.dimension(),
                        this.registryAccess(),
                        chunkGenerator,
                        chunkGenerator.getBiomeSource(),
                        this.chunkSource.randomState(),
                        this.getStructureManager(),
                        this.getSeed(),
                        new ChunkPos(mutableBlockPos.immutable()),
                        0,
                        this,
                        holder -> true
                    );
                BoundingBox boundingBox = structureStart.getBoundingBox();
                ChunkPos chunkPos = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.minX()), SectionPos.blockToSectionCoord(boundingBox.minZ()));
                ChunkPos chunkPos2 = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.maxX()), SectionPos.blockToSectionCoord(boundingBox.maxZ()));
                ChunkPos.rangeClosed(chunkPos, chunkPos2)
                    .forEach(
                        chunkPosx -> {
                            this.setChunkForced(chunkPosx.x, chunkPosx.z, true);
                            structureStart.placeInChunk(
                                this,
                                this.structureManager(),
                                chunkGenerator,
                                this.getRandom(),
                                new BoundingBox(
                                    chunkPosx.getMinBlockX(),
                                    this.getMinY(),
                                    chunkPosx.getMinBlockZ(),
                                    chunkPosx.getMaxBlockX(),
                                    this.getMaxY() + 1,
                                    chunkPosx.getMaxBlockZ()
                                ),
                                chunkPosx
                            );
                        }
                    );
            }
        }

        while (bl3 && this.getHeight(Heightmap.Types.WORLD_SURFACE, mutableBlockPos) <= this.getMinY()) {
            mutableBlockPos.move(Direction.NORTH);
            this.getBlockState(mutableBlockPos);
        }

        if (bl3) {
            mutableBlockPos.setY(this.getHeight(Heightmap.Types.WORLD_SURFACE, mutableBlockPos));
        }

        BlockState blockState;
        for (blockState = this.getBlockState(mutableBlockPos);
            blockState.isCollisionShapeFullBlock(this, mutableBlockPos);
            blockState = this.getBlockState(mutableBlockPos)
        ) {
            mutableBlockPos.move(Direction.UP);
        }

        if (bl2) {
            this.registryAccess()
                .getOrThrow(MiscOverworldFeatures.MINE_START)
                .value()
                .place(this, this.chunkSource.getGenerator(), this.random, mutableBlockPos.below());
        }

        VoxelShape voxelShape = blockState.getCollisionShape(this, mutableBlockPos);
        double d = voxelShape.isEmpty() ? 0.0 : voxelShape.max(Direction.Axis.Y);
        if (!Double.isFinite(d)) {
            d = 0.0;
        }

        vec3 = new Vec3(mutableBlockPos.getX() + 0.5, mutableBlockPos.getY() + d, mutableBlockPos.getZ() + 0.5);

        for (ServerPlayer serverPlayer : this.theGame.playerList().getPlayers()) {
            if ((!optional.isPresent() || optional.get().equals(serverPlayer.getUUID())) && !serverPlayer.isSpectator()) {
                serverPlayer.setGameMode(GameType.SURVIVAL);
                TeleportTransition teleportTransition = new TeleportTransition(
                    this, vec3, Vec3.ZERO, 0.0F, 0.0F, Relative.DELTA, TeleportTransition.PLACE_PORTAL_TICKET
                );
                ServerPlayer serverPlayer2 = serverPlayer.teleport(teleportTransition);
                if (serverPlayer2 == null) {
                    return;
                }

                serverPlayer2.connection.resetPosition();
                if (bl) {
                    serverPlayer2.setGameMode(GameType.ADVENTURE);
                    if (this.isMineWon()) {
                        serverPlayer2.sendSystemMessage(Component.translatable("world.mine.revisit.won"), true);
                    } else {
                        serverPlayer2.sendSystemMessage(Component.translatable("world.mine.revisit.lost"), true);
                    }

                    serverPlayer2.setRevisiting(true);
                    serverPlayer2.addOrDropItem(Items.EXIT_EYE.getDefaultInstance().copyWithCount(1));
                } else {
                    serverPlayer2.onMineEntered();
                }
            }
        }
    }

    private void onMineEntered() {
        this.theGame.overworld().setDayTime(1000L);

        for (WorldEffect worldEffect : this.activeEffects) {
            worldEffect.onMineEnter().accept(this);
        }
    }

    private void onMineLeave() {
        for (WorldEffect worldEffect : this.activeEffects) {
            worldEffect.onMineLeave().accept(this);
        }

        this.theGame.overworld().setDayTime(1000L);
    }

    @Override
    public boolean isMine() {
        return this.mineData.isMine();
    }

    public boolean isSpecialMine() {
        return this.specialMine.isPresent();
    }

    public Optional<SpecialMine> specialMine() {
        return this.specialMine;
    }

    public boolean isMineCompleted() {
        return this.mineData.getMineState() != MineData.MineState.ONGOING;
    }

    public boolean isMineWon() {
        return this.mineData.getMineState() == MineData.MineState.WON;
    }

    public void markMineCompleted(boolean bl) {
        this.serverLevelData.mineCompleted(this.specialMine, bl);
        this.mineData.setMineState(bl ? MineData.MineState.WON : MineData.MineState.FAILED);

        for (ServerPlayer serverPlayer : this.theGame.playerList().getPlayers()) {
            UnlockCondition.onMapCompleted(this, serverPlayer, this.activeEffects, bl);
            this.specialMine.ifPresent(specialMine -> UnlockCondition.onSpecialMineCompleted(this, serverPlayer, specialMine, bl));
        }

        this.events.forEach(mineEvent -> mineEvent.end(this, bl));
        if (bl) {
            for (WorldEffect worldEffect : this.activeEffects) {
                if (worldEffect.unlockMode() == UnlockMode.UNLOCKED_ON_WIN) {
                    this.unlockEffect(worldEffect);
                }
            }

            if (this.isSpecialMine()) {
                this.theGame.overworld().mineData.addKeysToRoll(1);
            } else if (this.random.nextInt(10) == 0) {
                this.theGame.overworld().mineData.addKeysToRoll(1);
            }
        }

        this.onMineLeave();
    }

    public void toggledMineTravellingBlock(BlockPos blockPos) {
        boolean bl = this.mineData.toggledMineTravellingBlock(blockPos.immutable());
        String string = this.isMine() ? "leave" : "enter";
        if (bl) {
            this.theGame
                .playerList()
                .broadcastSystemMessage(
                    Component.translatable("mine." + string + ".started").withStyle(Style.EMPTY.withScale(this.isMine() ? 1.0F : 0.75F)), true
                );
        } else {
            this.theGame
                .playerList()
                .broadcastSystemMessage(
                    Component.translatable("mine." + string + ".aborted").withStyle(Style.EMPTY.withScale(this.isMine() ? 1.0F : 0.75F)), true
                );
        }
    }

    public void unlockEffect(WorldEffect worldEffect) {
        if (!this.serverLevelData.isEffectUnlocked(worldEffect) && worldEffect.unlockMode() != UnlockMode.NEVER_UNLOCKED) {
            this.theGame.playerList().broadcastSystemMessage(Component.translatable("world.effect.unlocked", worldEffect.name()), true);
            this.theGame.playerList().broadcastSystemMessage(Component.translatable("world.effect.unlocked", worldEffect.name()), false);
            this.serverLevelData.unlockEffect(worldEffect);

            for (ServerPlayer serverPlayer : this.theGame.playerList().getPlayers()) {
                UnlockCondition.onUnlockedMapEffect(this, serverPlayer, worldEffect);
                serverPlayer.connection.send(new ClientboundUpdateUnlockedEffectsPacket(this.getUnlockedEffects()));
            }
        }
    }

    @Override
    public boolean isEffectUnlocked(WorldEffect worldEffect) {
        return this.serverLevelData.isEffectUnlocked(worldEffect);
    }

    @Override
    public boolean isActive(WorldEffect worldEffect) {
        return this.activeEffects.contains(worldEffect);
    }

    @Override
    public List<WorldEffect> getActiveEffects() {
        return new ArrayList<>(this.activeEffects);
    }

    @Override
    public List<WorldEffect> getUnlockedEffects() {
        return BuiltInRegistries.WORLD_EFFECT.stream().filter(this::isEffectUnlocked).toList();
    }

    public void dropUnlockEffect(Vec3 vec3, WorldEffect worldEffect, @Nullable ServerPlayer serverPlayer) {
        if (this.isMineCompleted()) {
            this.unlockEffect(worldEffect);
        } else if (serverPlayer == null
            || !serverPlayer.getInventory()
                .getNonEquipmentItems()
                .stream()
                .anyMatch(
                    itemStack -> itemStack.is(Items.MINE_INGREDIENT)
                        && itemStack.getOrDefault(DataComponents.WORLD_MODIFIERS, WorldModifiers.EMPTY).effects().contains(worldEffect)
                )) {
            this.addFreshEntity(new ItemEntity(this, vec3.x, vec3.y, vec3.z, WorldEffects.createEffectItem(worldEffect, true)));
        }
    }

    public int getMineCrafterLevel() {
        return this.serverLevelData.getMineCrafterLevel();
    }

    public int getMineCrafterExp() {
        return this.serverLevelData.getMineCrafterExp();
    }

    public void addExperienceToMineCrafter(int i) {
        int j = this.serverLevelData.getMineCrafterLevel();
        this.serverLevelData.addExperienceToMineCrafter(i);
        if (j != this.serverLevelData.getMineCrafterLevel()) {
            for (ServerPlayer serverPlayer : this.players) {
                CriteriaTriggers.MINE_CRAFTER_UPGRADED.trigger(serverPlayer);
            }
        }

        this.syncContainerMenuData(MenuType.MAP_MAKING, MineCrafterBlockEntity.getAdditionalData(this));
    }

    public void syncContainerMenuData(MenuType<? extends AbstractContainerMenu> menuType, List<Integer> list) {
        this.theGame.playerList().syncContainerMenuData(menuType, list);
    }

    public void unlockSpecialMine(SpecialMine specialMine) {
        this.serverLevelData.unlockSpecialMine(specialMine);
    }

    public boolean isSpecialMineUnlocked(SpecialMine specialMine) {
        return this.serverLevelData.isSpecialMineUnlocked(specialMine);
    }

    public Optional<SpecialMine> getNextSpecialMine() {
        return this.serverLevelData.getNextSpecialMine(this.random);
    }

    @Override
    public boolean shouldTickBlocksAt(long l) {
        return this.chunkSource.chunkMap.getDistanceManager().inBlockTickingRange(l);
    }

    protected void tickTime() {
        if (this.tickTime) {
            long l = this.levelData.getGameTime() + 1L;
            this.serverLevelData.setGameTime(l);
            Profiler.get().push("scheduledFunctions");
            this.serverLevelData.getScheduledEvents().tick(this.theGame, l);
            Profiler.get().pop();
            if (this.serverLevelData.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
                this.setDayTime(this.levelData.getDayTime() + 1L);
            }
        }
    }

    public void setDayTime(long l) {
        this.serverLevelData.setDayTime(l);
    }

    public void tickCustomSpawners(boolean bl, boolean bl2) {
        for (CustomSpawner customSpawner : this.customSpawners) {
            customSpawner.tick(this, bl, bl2);
        }
    }

    private void wakeUpAllPlayers() {
        this.sleepStatus.removeAllSleepers();
        this.players.stream().filter(LivingEntity::isSleeping).collect(Collectors.toList()).forEach(serverPlayer -> serverPlayer.stopSleepInBed(false, false));
    }

    public void tickChunk(LevelChunk levelChunk, int i) {
        ChunkPos chunkPos = levelChunk.getPos();
        int j = chunkPos.getMinBlockX();
        int k = chunkPos.getMinBlockZ();
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("iceandsnow");

        for (int l = 0; l < i; l++) {
            if (this.random.nextInt(48) == 0) {
                this.tickPrecipitation(this.getBlockRandomPos(j, 0, k, 15));
            }
        }

        profilerFiller.popPush("tickBlocks");
        if (i > 0) {
            LevelChunkSection[] levelChunkSections = levelChunk.getSections();

            for (int m = 0; m < levelChunkSections.length; m++) {
                LevelChunkSection levelChunkSection = levelChunkSections[m];
                if (levelChunkSection.isRandomlyTicking()) {
                    int n = levelChunk.getSectionYFromSectionIndex(m);
                    int o = SectionPos.sectionToBlockCoord(n);

                    for (int p = 0; p < i; p++) {
                        BlockPos blockPos = this.getBlockRandomPos(j, o, k, 15);
                        profilerFiller.push("randomTick");
                        BlockState blockState = levelChunkSection.getBlockState(blockPos.getX() - j, blockPos.getY() - o, blockPos.getZ() - k);
                        if (blockState.isRandomlyTicking()) {
                            blockState.randomTick(this, blockPos, this.random);
                        }

                        FluidState fluidState = blockState.getFluidState();
                        if (fluidState.isRandomlyTicking()) {
                            fluidState.randomTick(this, blockPos, this.random);
                        }

                        profilerFiller.pop();
                    }
                }
            }
        }

        profilerFiller.pop();
    }

    public void tickThunder(LevelChunk levelChunk) {
        ChunkPos chunkPos = levelChunk.getPos();
        boolean bl = this.isRaining();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("thunder");
        int k = 100000;
        boolean bl2 = this.isActive(WorldEffects.ETERNAL_LIGHTNING);
        if (bl2) {
            k = 100;
        }

        if ((bl || bl2) && this.isThundering() && this.random.nextInt(k) == 0) {
            BlockPos blockPos = this.findLightningTargetAround(this.getBlockRandomPos(i, 0, j, 15));
            if (this.isRainingAt(blockPos) || bl2) {
                DifficultyInstance difficultyInstance = this.getCurrentDifficultyAt(blockPos);
                boolean bl3 = this.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                    && this.random.nextDouble() < difficultyInstance.getEffectiveDifficulty() * 0.01
                    && !this.getBlockState(blockPos.below()).is(Blocks.LIGHTNING_ROD);
                if (bl3) {
                    SkeletonHorse skeletonHorse = EntityType.SKELETON_HORSE.create(this, EntitySpawnReason.EVENT);
                    if (skeletonHorse != null) {
                        skeletonHorse.setTrap(true);
                        skeletonHorse.setAge(0);
                        skeletonHorse.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                        this.addFreshEntity(skeletonHorse);
                    }
                }

                LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(this, EntitySpawnReason.EVENT);
                if (lightningBolt != null) {
                    lightningBolt.snapTo(Vec3.atBottomCenterOf(blockPos));
                    lightningBolt.setVisualOnly(bl3);
                    this.addFreshEntity(lightningBolt);
                }
            }
        }

        profilerFiller.pop();
    }

    @VisibleForTesting
    public void tickPrecipitation(BlockPos blockPos) {
        BlockPos blockPos2 = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos);
        BlockPos blockPos3 = blockPos2.below();
        Biome biome = this.getBiome(blockPos2).value();
        if (biome.shouldFreeze(this, blockPos3)) {
            this.setBlockAndUpdate(blockPos3, Blocks.ICE.defaultBlockState());
        }

        if (this.isRaining()) {
            int i = this.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT);
            if (i > 0 && biome.shouldSnow(this, blockPos2)) {
                BlockState blockState = this.getBlockState(blockPos2);
                if (blockState.is(Blocks.SNOW)) {
                    int j = blockState.getValue(SnowLayerBlock.LAYERS);
                    if (j < Math.min(i, 8)) {
                        BlockState blockState2 = blockState.setValue(SnowLayerBlock.LAYERS, j + 1);
                        Block.pushEntitiesUp(blockState, blockState2, this, blockPos2);
                        this.setBlockAndUpdate(blockPos2, blockState2);
                    }
                } else {
                    this.setBlockAndUpdate(blockPos2, Blocks.SNOW.defaultBlockState());
                }
            }

            Biome.Precipitation precipitation = biome.getPrecipitationAt(blockPos3, this.getSeaLevel());
            if (precipitation != Biome.Precipitation.NONE) {
                BlockState blockState3 = this.getBlockState(blockPos3);
                blockState3.getBlock().handlePrecipitation(blockState3, this, blockPos3, precipitation);
            }
        }
    }

    private Optional<BlockPos> findLightningRod(BlockPos blockPos) {
        Optional<BlockPos> optional = this.getPoiManager()
            .findClosest(
                holder -> holder.is(PoiTypes.LIGHTNING_ROD),
                blockPosx -> blockPosx.getY() == this.getHeight(Heightmap.Types.WORLD_SURFACE, blockPosx.getX(), blockPosx.getZ()) - 1,
                blockPos,
                128,
                PoiManager.Occupancy.ANY
            );
        return optional.map(blockPosx -> blockPosx.above(1));
    }

    protected BlockPos findLightningTargetAround(BlockPos blockPos) {
        BlockPos blockPos2 = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos);
        Optional<BlockPos> optional = this.findLightningRod(blockPos2);
        if (optional.isPresent()) {
            return optional.get();
        }

        AABB aABB = AABB.encapsulatingFullBlocks(blockPos2, blockPos2.atY(this.getMaxY() + 1)).inflate(3.0);
        List<LivingEntity> list = this.getEntitiesOfClass(
            LivingEntity.class, aABB, livingEntity -> livingEntity != null && livingEntity.isAlive() && this.canSeeSky(livingEntity.blockPosition())
        );
        if (!list.isEmpty()) {
            return list.get(this.random.nextInt(list.size())).blockPosition();
        }

        if (blockPos2.getY() == this.getMinY() - 1) {
            blockPos2 = blockPos2.above(2);
        }

        return blockPos2;
    }

    public boolean isHandlingTick() {
        return this.handlingTick;
    }

    public boolean canSleepThroughNights() {
        return this.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE) <= 100;
    }

    private void announceSleepStatus() {
        if (this.canSleepThroughNights()) {
            if (!this.theGame.server().isSingleplayer() || this.theGame.server().isPublished()) {
                int i = this.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
                Component component;
                if (this.sleepStatus.areEnoughSleeping(i)) {
                    component = Component.translatable("sleep.skipping_night");
                } else {
                    component = Component.translatable("sleep.players_sleeping", this.sleepStatus.amountSleeping(), this.sleepStatus.sleepersNeeded(i));
                }

                for (ServerPlayer serverPlayer : this.players) {
                    serverPlayer.displayClientMessage(component, true);
                }
            }
        }
    }

    public void updateSleepingPlayerList() {
        if (!this.players.isEmpty() && this.sleepStatus.update(this.players)) {
            this.announceSleepStatus();
        }
    }

    public ServerScoreboard getScoreboard() {
        return this.theGame.getScoreboard();
    }

    private void advanceWeatherCycle() {
        boolean bl = this.isRaining();
        if (this.dimensionType().hasSkyLight()) {
            if (this.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
                int i = this.serverLevelData.getClearWeatherTime();
                int j = this.serverLevelData.getThunderTime();
                int k = this.serverLevelData.getRainTime();
                boolean bl2 = this.levelData.isThundering();
                boolean bl3 = this.levelData.isRaining();
                if (i > 0) {
                    i--;
                    j = bl2 ? 0 : 1;
                    k = bl3 ? 0 : 1;
                    bl2 = false;
                    bl3 = false;
                } else {
                    if (j > 0) {
                        if (--j == 0) {
                            bl2 = !bl2;
                        }
                    } else if (bl2) {
                        j = THUNDER_DURATION.sample(this.random);
                    } else {
                        j = THUNDER_DELAY.sample(this.random);
                    }

                    if (k > 0) {
                        if (--k == 0) {
                            bl3 = !bl3;
                        }
                    } else if (bl3) {
                        k = RAIN_DURATION.sample(this.random);
                    } else {
                        k = RAIN_DELAY.sample(this.random);
                    }
                }

                this.serverLevelData.setThunderTime(j);
                this.serverLevelData.setRainTime(k);
                this.serverLevelData.setClearWeatherTime(i);
                this.serverLevelData.setThundering(bl2);
                this.serverLevelData.setRaining(bl3);
            }

            this.oThunderLevel = this.thunderLevel;
            if (this.levelData.isThundering()) {
                this.thunderLevel += 0.01F;
            } else {
                this.thunderLevel -= 0.01F;
            }

            this.thunderLevel = Mth.clamp(this.thunderLevel, 0.0F, 1.0F);
            this.oRainLevel = this.rainLevel;
            if (this.levelData.isRaining()) {
                this.rainLevel += 0.01F;
            } else {
                this.rainLevel -= 0.01F;
            }

            this.rainLevel = Mth.clamp(this.rainLevel, 0.0F, 1.0F);
        }

        if (this.oRainLevel != this.rainLevel) {
            this.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel), this.dimension());
        }

        if (this.oThunderLevel != this.thunderLevel) {
            this.getPlayerList()
                .broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel), this.dimension());
        }

        if (bl != this.isRaining()) {
            if (bl) {
                this.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0F));
            } else {
                this.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
            }

            this.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel));
            this.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel));
        }
    }

    private PlayerList getPlayerList() {
        return this.theGame.playerList();
    }

    @VisibleForTesting
    public void resetWeatherCycle() {
        this.serverLevelData.setRainTime(0);
        this.serverLevelData.setRaining(false);
        this.serverLevelData.setThunderTime(0);
        this.serverLevelData.setThundering(false);
    }

    public void resetEmptyTime() {
        this.emptyTime = 0;
    }

    private void tickFluid(BlockPos blockPos, Fluid fluid) {
        BlockState blockState = this.getBlockState(blockPos);
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.is(fluid)) {
            fluidState.tick(this, blockPos, blockState);
        }
    }

    private void tickBlock(BlockPos blockPos, Block block) {
        BlockState blockState = this.getBlockState(blockPos);
        if (blockState.is(block)) {
            blockState.tick(this, blockPos, this.random);
        }
    }

    public void tickNonPassenger(Entity entity) {
        entity.setOldPosAndRot();
        ProfilerFiller profilerFiller = Profiler.get();
        entity.tickCount++;
        profilerFiller.push(() -> BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        profilerFiller.incrementCounter("tickNonPassenger");
        entity.tick();
        profilerFiller.pop();

        for (Entity entity2 : entity.getPassengers()) {
            this.tickPassenger(entity, entity2);
        }
    }

    private void tickPassenger(Entity entity, Entity entity2) {
        if (entity2.isRemoved() || entity2.getVehicle() != entity) {
            entity2.stopRiding();
        } else if (entity2 instanceof Player || this.entityTickList.contains(entity2)) {
            entity2.setOldPosAndRot();
            entity2.tickCount++;
            ProfilerFiller profilerFiller = Profiler.get();
            profilerFiller.push(() -> BuiltInRegistries.ENTITY_TYPE.getKey(entity2.getType()).toString());
            profilerFiller.incrementCounter("tickPassenger");
            entity2.rideTick();
            profilerFiller.pop();

            for (Entity entity3 : entity2.getPassengers()) {
                this.tickPassenger(entity2, entity3);
            }
        }
    }

    @Override
    public boolean mayInteract(Entity entity, BlockPos blockPos) {
        return !(
            entity instanceof Player player
                && (this.theGame.server().isUnderSpawnProtection(this, blockPos, player) || !this.getWorldBorder().isWithinBounds(blockPos))
        );
    }

    public void save(@Nullable ProgressListener progressListener, boolean bl, boolean bl2) {
        ServerChunkCache serverChunkCache = this.getChunkSource();
        if (!bl2) {
            if (progressListener != null) {
                progressListener.progressStartNoAbort(Component.translatable("menu.savingLevel"));
            }

            this.saveLevelData(bl);
            if (progressListener != null) {
                progressListener.progressStage(Component.translatable("menu.savingChunks"));
            }

            serverChunkCache.save(bl);
            if (bl) {
                this.entityManager.saveAll();
            } else {
                this.entityManager.autoSave();
            }
        }
    }

    private void saveLevelData(boolean bl) {
        if (this.dragonFight != null) {
            this.theGame.getWorldData().setEndDragonFightData(this.dragonFight.saveData());
        }

        DimensionDataStorage dimensionDataStorage = this.getChunkSource().getDataStorage();
        this.theGame.getWorldData().events().put(this.dimension(), new MineEventData(this.eventsStarted, this.events));
        if (bl) {
            dimensionDataStorage.saveAndJoin();
        } else {
            dimensionDataStorage.scheduleSave();
        }
    }

    public <T extends Entity> List<? extends T> getEntities(EntityTypeTest<Entity, T> entityTypeTest, Predicate<? super T> predicate) {
        List<T> list = Lists.newArrayList();
        this.getEntities(entityTypeTest, predicate, list);
        return list;
    }

    public <T extends Entity> void getEntities(EntityTypeTest<Entity, T> entityTypeTest, Predicate<? super T> predicate, List<? super T> list) {
        this.getEntities(entityTypeTest, predicate, list, Integer.MAX_VALUE);
    }

    public <T extends Entity> void getEntities(EntityTypeTest<Entity, T> entityTypeTest, Predicate<? super T> predicate, List<? super T> list, int i) {
        this.getEntities().get(entityTypeTest, entity -> {
            if (predicate.test(entity)) {
                list.add(entity);
                if (list.size() >= i) {
                    return AbortableIterationConsumer.Continuation.ABORT;
                }
            }

            return AbortableIterationConsumer.Continuation.CONTINUE;
        });
    }

    public List<? extends EnderDragon> getDragons() {
        return this.getEntities(EntityType.ENDER_DRAGON, LivingEntity::isAlive);
    }

    public List<ServerPlayer> getPlayers(Predicate<? super ServerPlayer> predicate) {
        return this.getPlayers(predicate, Integer.MAX_VALUE);
    }

    public List<ServerPlayer> getPlayers(Predicate<? super ServerPlayer> predicate, int i) {
        List<ServerPlayer> list = Lists.newArrayList();

        for (ServerPlayer serverPlayer : this.players) {
            if (predicate.test(serverPlayer)) {
                list.add(serverPlayer);
                if (list.size() >= i) {
                    return list;
                }
            }
        }

        return list;
    }

    @Nullable
    public ServerPlayer getRandomPlayer() {
        List<ServerPlayer> list = this.getPlayers(LivingEntity::isAlive);
        return list.isEmpty() ? null : list.get(this.random.nextInt(list.size()));
    }

    @Override
    public boolean addFreshEntity(Entity entity) {
        return this.addEntity(entity);
    }

    public boolean addWithUUID(Entity entity) {
        return this.addEntity(entity);
    }

    public void addDuringTeleport(Entity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            this.addPlayer(serverPlayer);
        } else {
            this.addEntity(entity);
        }
    }

    public void addNewPlayer(ServerPlayer serverPlayer) {
        this.addPlayer(serverPlayer);
    }

    public void addRespawnedPlayer(ServerPlayer serverPlayer) {
        this.addPlayer(serverPlayer);
    }

    private void addPlayer(ServerPlayer serverPlayer) {
        Entity entity = this.getEntity(serverPlayer.getUUID());
        if (entity != null) {
            LOGGER.warn("Force-added player with duplicate UUID {}", serverPlayer.getUUID());
            entity.unRide();
            this.removePlayerImmediately((ServerPlayer)entity, Entity.RemovalReason.DISCARDED);
        }

        this.entityManager.addNewEntity(serverPlayer);
    }

    private boolean addEntity(Entity entity) {
        if (entity.isRemoved()) {
            LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityType.getKey(entity.getType()));
            return false;
        } else {
            return this.entityManager.addNewEntity(entity);
        }
    }

    public boolean tryAddFreshEntityWithPassengers(Entity entity) {
        if (entity.getSelfAndPassengers().map(Entity::getUUID).anyMatch(this.entityManager::isLoaded)) {
            return false;
        }

        this.addFreshEntityWithPassengers(entity);
        return true;
    }

    public void unload(LevelChunk levelChunk) {
        levelChunk.clearAllBlockEntities();
        levelChunk.unregisterTickContainerFromLevel(this);
    }

    public void removePlayerImmediately(ServerPlayer serverPlayer, Entity.RemovalReason removalReason) {
        serverPlayer.remove(removalReason);
    }

    @Override
    public void destroyBlockProgress(int i, BlockPos blockPos, int j) {
        for (ServerPlayer serverPlayer : this.getPlayerList().getPlayers()) {
            if (serverPlayer != null && serverPlayer.level() == this && serverPlayer.getId() != i) {
                double d = blockPos.getX() - serverPlayer.getX();
                double e = blockPos.getY() - serverPlayer.getY();
                double f = blockPos.getZ() - serverPlayer.getZ();
                if (d * d + e * e + f * f < 1024.0) {
                    serverPlayer.connection.send(new ClientboundBlockDestructionPacket(i, blockPos, j));
                }
            }
        }
    }

    @Override
    public void playSeededSound(
        @Nullable Entity entity, double d, double e, double f, Holder<SoundEvent> holder, SoundSource soundSource, float g, float h, long l
    ) {
        this.getPlayerList()
            .broadcast(
                entity instanceof Player player ? player : null,
                d,
                e,
                f,
                holder.value().getRange(g),
                this.dimension(),
                new ClientboundSoundPacket(holder, soundSource, d, e, f, g, h, l)
            );
    }

    @Override
    public void playSeededSound(@Nullable Entity entity, Entity entity2, Holder<SoundEvent> holder, SoundSource soundSource, float f, float g, long l) {
        this.getPlayerList()
            .broadcast(
                entity instanceof Player player ? player : null,
                entity2.getX(),
                entity2.getY(),
                entity2.getZ(),
                holder.value().getRange(f),
                this.dimension(),
                new ClientboundSoundEntityPacket(holder, soundSource, entity2, f, g, l)
            );
    }

    @Override
    public void globalLevelEvent(int i, BlockPos blockPos, int j) {
        if (this.getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS)) {
            this.getPlayerList().getPlayers().forEach(serverPlayer -> {
                Vec3 vec32;
                if (serverPlayer.level() == this) {
                    Vec3 vec3 = Vec3.atCenterOf(blockPos);
                    if (serverPlayer.distanceToSqr(vec3) < Mth.square(32)) {
                        vec32 = vec3;
                    } else {
                        Vec3 vec33 = vec3.subtract(serverPlayer.position()).normalize();
                        vec32 = serverPlayer.position().add(vec33.scale(32.0));
                    }
                } else {
                    vec32 = serverPlayer.position();
                }

                serverPlayer.connection.send(new ClientboundLevelEventPacket(i, BlockPos.containing(vec32), j, true));
            });
        } else {
            this.levelEvent(null, i, blockPos, j);
        }
    }

    @Override
    public void levelEvent(@Nullable Entity entity, int i, BlockPos blockPos, int j) {
        this.getPlayerList()
            .broadcast(
                entity instanceof Player player ? player : null,
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ(),
                64.0,
                this.dimension(),
                new ClientboundLevelEventPacket(i, blockPos, j, false)
            );
    }

    public int getLogicalHeight() {
        return this.dimensionType().logicalHeight();
    }

    @Override
    public void gameEvent(Holder<GameEvent> holder, Vec3 vec3, GameEvent.Context context) {
        this.gameEventDispatcher.post(holder, vec3, context);
    }

    @Override
    public void sendBlockUpdated(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        if (this.isUpdatingNavigations) {
            String string = "recursive call to sendBlockUpdated";
            Util.logAndPauseIfInIde("recursive call to sendBlockUpdated", new IllegalStateException("recursive call to sendBlockUpdated"));
        }

        this.getChunkSource().blockChanged(blockPos);
        this.pathTypesByPosCache.invalidate(blockPos);
        VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
        VoxelShape voxelShape2 = blockState2.getCollisionShape(this, blockPos);
        if (Shapes.joinIsNotEmpty(voxelShape, voxelShape2, BooleanOp.NOT_SAME)) {
            List<PathNavigation> list = new ObjectArrayList<>();

            for (Mob mob : this.navigatingMobs) {
                PathNavigation pathNavigation = mob.getNavigation();
                if (pathNavigation.shouldRecomputePath(blockPos)) {
                    list.add(pathNavigation);
                }
            }

            try {
                this.isUpdatingNavigations = true;

                for (PathNavigation pathNavigation2 : list) {
                    pathNavigation2.recomputePath();
                }
            } finally {
                this.isUpdatingNavigations = false;
            }
        }
    }

    @Override
    public void updateNeighborsAt(BlockPos blockPos, Block block) {
        this.updateNeighborsAt(blockPos, block, ExperimentalRedstoneUtils.initialOrientation(this, null, null));
    }

    @Override
    public void updateNeighborsAt(BlockPos blockPos, Block block, @Nullable Orientation orientation) {
        this.neighborUpdater.updateNeighborsAtExceptFromFacing(blockPos, block, null, orientation);
    }

    @Override
    public void updateNeighborsAtExceptFromFacing(BlockPos blockPos, Block block, Direction direction, @Nullable Orientation orientation) {
        this.neighborUpdater.updateNeighborsAtExceptFromFacing(blockPos, block, direction, orientation);
    }

    @Override
    public void neighborChanged(BlockPos blockPos, Block block, @Nullable Orientation orientation) {
        this.neighborUpdater.neighborChanged(blockPos, block, orientation);
    }

    @Override
    public void neighborChanged(BlockState blockState, BlockPos blockPos, Block block, @Nullable Orientation orientation, boolean bl) {
        this.neighborUpdater.neighborChanged(blockState, blockPos, block, orientation, bl);
    }

    @Override
    public void broadcastEntityEvent(Entity entity, byte b) {
        this.getChunkSource().broadcastAndSend(entity, new ClientboundEntityEventPacket(entity, b));
    }

    @Override
    public void broadcastDamageEvent(Entity entity, DamageSource damageSource) {
        this.getChunkSource().broadcastAndSend(entity, new ClientboundDamageEventPacket(entity, damageSource));
    }

    public ServerChunkCache getChunkSource() {
        return this.chunkSource;
    }

    @Override
    public void explode(
        @Nullable Entity entity,
        @Nullable DamageSource damageSource,
        @Nullable ExplosionDamageCalculator explosionDamageCalculator,
        double d,
        double e,
        double f,
        float g,
        boolean bl,
        Level.ExplosionInteraction explosionInteraction,
        ParticleOptions particleOptions,
        ParticleOptions particleOptions2,
        Holder<SoundEvent> holder
    ) {
        Explosion.BlockInteraction blockInteraction = switch (explosionInteraction) {
            case NONE -> Explosion.BlockInteraction.KEEP;
            case BLOCK -> this.getDestroyType(GameRules.RULE_BLOCK_EXPLOSION_DROP_DECAY);
            case MOB -> this.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                ? this.getDestroyType(GameRules.RULE_MOB_EXPLOSION_DROP_DECAY)
                : Explosion.BlockInteraction.KEEP;
            case TNT -> this.getDestroyType(GameRules.RULE_TNT_EXPLOSION_DROP_DECAY);
            case TRIGGER -> Explosion.BlockInteraction.TRIGGER_BLOCK;
        };
        Vec3 vec3 = new Vec3(d, e, f);
        ServerExplosion serverExplosion = new ServerExplosion(this, entity, damageSource, explosionDamageCalculator, vec3, g, bl, blockInteraction);
        serverExplosion.explode();
        ParticleOptions particleOptions3 = serverExplosion.isSmall() ? particleOptions : particleOptions2;

        for (ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.distanceToSqr(vec3) < 4096.0) {
                Optional<Vec3> optional = Optional.ofNullable(serverExplosion.getHitPlayers().get(serverPlayer));
                serverPlayer.connection.send(new ClientboundExplodePacket(vec3, optional, particleOptions3, holder));
            }
        }
    }

    private Explosion.BlockInteraction getDestroyType(GameRules.Key<GameRules.BooleanValue> key) {
        return this.getGameRules().getBoolean(key) ? Explosion.BlockInteraction.DESTROY_WITH_DECAY : Explosion.BlockInteraction.DESTROY;
    }

    @Override
    public void blockEvent(BlockPos blockPos, Block block, int i, int j) {
        this.blockEvents.add(new BlockEventData(blockPos, block, i, j));
    }

    private void runBlockEvents() {
        this.blockEventsToReschedule.clear();

        while (!this.blockEvents.isEmpty()) {
            BlockEventData blockEventData = this.blockEvents.removeFirst();
            if (this.shouldTickBlocksAt(blockEventData.pos())) {
                if (this.doBlockEvent(blockEventData)) {
                    this.getPlayerList()
                        .broadcast(
                            null,
                            blockEventData.pos().getX(),
                            blockEventData.pos().getY(),
                            blockEventData.pos().getZ(),
                            64.0,
                            this.dimension(),
                            new ClientboundBlockEventPacket(blockEventData.pos(), blockEventData.block(), blockEventData.paramA(), blockEventData.paramB())
                        );
                }
            } else {
                this.blockEventsToReschedule.add(blockEventData);
            }
        }

        this.blockEvents.addAll(this.blockEventsToReschedule);
    }

    private boolean doBlockEvent(BlockEventData blockEventData) {
        BlockState blockState = this.getBlockState(blockEventData.pos());
        return blockState.is(blockEventData.block())
            ? blockState.triggerEvent(this, blockEventData.pos(), blockEventData.paramA(), blockEventData.paramB())
            : false;
    }

    public LevelTicks<Block> getBlockTicks() {
        return this.blockTicks;
    }

    public LevelTicks<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    public ChunkIOErrorReporter chunkIOErrorReporter() {
        return this.theGame().chunkIOErrorReporter();
    }

    public BlockableEventLoop<?> eventLoop() {
        return this.theGame().eventLoop();
    }

    @Nonnull
    @Override
    public TheGame theGame() {
        return this.theGame;
    }

    public PortalForcer getPortalForcer() {
        return this.portalForcer;
    }

    public StructureTemplateManager getStructureManager() {
        return this.theGame.getStructureManager();
    }

    public <T extends ParticleOptions> int sendParticles(T particleOptions, double d, double e, double f, int i, double g, double h, double j, double k) {
        return this.sendParticles(particleOptions, false, false, d, e, f, i, g, h, j, k);
    }

    public <T extends ParticleOptions> int sendParticles(
        T particleOptions, boolean bl, boolean bl2, double d, double e, double f, int i, double g, double h, double j, double k
    ) {
        ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = new ClientboundLevelParticlesPacket(
            particleOptions, bl, bl2, d, e, f, (float)g, (float)h, (float)j, (float)k, i
        );
        int l = 0;

        for (int m = 0; m < this.players.size(); m++) {
            ServerPlayer serverPlayer = this.players.get(m);
            if (this.sendParticles(serverPlayer, bl, d, e, f, clientboundLevelParticlesPacket)) {
                l++;
            }
        }

        return l;
    }

    public <T extends ParticleOptions> boolean sendParticles(
        ServerPlayer serverPlayer, T particleOptions, boolean bl, boolean bl2, double d, double e, double f, int i, double g, double h, double j, double k
    ) {
        Packet<?> packet = new ClientboundLevelParticlesPacket(particleOptions, bl, bl2, d, e, f, (float)g, (float)h, (float)j, (float)k, i);
        return this.sendParticles(serverPlayer, bl, d, e, f, packet);
    }

    private boolean sendParticles(ServerPlayer serverPlayer, boolean bl, double d, double e, double f, Packet<?> packet) {
        if (serverPlayer.level() != this) {
            return false;
        } else {
            BlockPos blockPos = serverPlayer.blockPosition();
            if (blockPos.closerToCenterThan(new Vec3(d, e, f), bl ? 512.0 : 32.0)) {
                serverPlayer.connection.send(packet);
                return true;
            } else {
                return false;
            }
        }
    }

    @Nullable
    @Override
    public Entity getEntity(int i) {
        return this.getEntities().get(i);
    }

    @Deprecated
    @Nullable
    public Entity getEntityOrPart(int i) {
        Entity entity = this.getEntities().get(i);
        return entity != null ? entity : this.dragonParts.get(i);
    }

    @Override
    public Collection<EnderDragonPart> dragonParts() {
        return this.dragonParts.values();
    }

    @Nullable
    public BlockPos findNearestMapStructure(TagKey<Structure> tagKey, BlockPos blockPos, int i, boolean bl) {
        if (!this.theGame.getWorldData().worldGenOptions().generateStructures()) {
            return null;
        }

        Optional<HolderSet.Named<Structure>> optional = this.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(tagKey);
        if (optional.isEmpty()) {
            return null;
        }

        Pair<BlockPos, Holder<Structure>> pair = this.getChunkSource().getGenerator().findNearestMapStructure(this, optional.get(), blockPos, i, bl);
        return pair != null ? pair.getFirst() : null;
    }

    @Nullable
    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(Predicate<Holder<Biome>> predicate, BlockPos blockPos, int i, int j, int k) {
        return this.getChunkSource()
            .getGenerator()
            .getBiomeSource()
            .findClosestBiome3d(blockPos, i, j, k, predicate, this.getChunkSource().randomState().sampler(), this);
    }

    public RecipeManager recipeAccess() {
        return this.theGame.getRecipeManager();
    }

    public ServerTickRateManager tickRateManager() {
        return this.theGame.tickRateManager();
    }

    @Override
    public boolean noSave() {
        return this.noSave;
    }

    public DimensionDataStorage getDataStorage() {
        return this.getChunkSource().getDataStorage();
    }

    @Nullable
    @Override
    public MapItemSavedData getMapData(MapId mapId) {
        return this.theGame.overworld().getDataStorage().get(MapItemSavedData.type(mapId));
    }

    public void setMapData(MapId mapId, MapItemSavedData mapItemSavedData) {
        this.theGame.overworld().getDataStorage().set(MapItemSavedData.type(mapId), mapItemSavedData);
    }

    public MapId getFreeMapId() {
        return this.theGame.overworld().getDataStorage().computeIfAbsent(MapIndex.TYPE).getNextMapId();
    }

    public void setDefaultSpawnPos(BlockPos blockPos, float f) {
        BlockPos blockPos2 = this.levelData.getSpawnPos();
        float g = this.levelData.getSpawnAngle();
        if (!blockPos2.equals(blockPos) || g != f) {
            this.levelData.setSpawn(blockPos, f);
            this.getPlayerList().broadcastAll(new ClientboundSetDefaultSpawnPositionPacket(blockPos, f));
        }

        if (this.lastSpawnChunkRadius > 1) {
            this.getChunkSource().removeTicketWithRadius(TicketType.START, new ChunkPos(blockPos2), this.lastSpawnChunkRadius);
        }

        int i = this.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS) + 1;
        if (i > 1) {
            this.getChunkSource().addTicketWithRadius(TicketType.START, new ChunkPos(blockPos), i);
        }

        this.lastSpawnChunkRadius = i;
    }

    public LongSet getForceLoadedChunks() {
        return this.chunkSource.getForceLoadedChunks();
    }

    public boolean setChunkForced(int i, int j, boolean bl) {
        boolean bl2 = this.chunkSource.updateChunkForced(new ChunkPos(i, j), bl);
        if (bl && bl2) {
            this.getChunk(i, j);
        }

        return bl2;
    }

    @Override
    public List<ServerPlayer> players() {
        return this.players;
    }

    @Override
    public void updatePOIOnBlockStateChange(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        Optional<Holder<PoiType>> optional = PoiTypes.forState(blockState);
        Optional<Holder<PoiType>> optional2 = PoiTypes.forState(blockState2);
        if (!Objects.equals(optional, optional2)) {
            BlockPos blockPos2 = blockPos.immutable();
            optional.ifPresent(holder -> this.eventLoop().execute(() -> {
                this.getPoiManager().remove(blockPos2);
                DebugPackets.sendPoiRemovedPacket(this, blockPos2);
            }));
            optional2.ifPresent(holder -> this.eventLoop().execute(() -> {
                this.getPoiManager().add(blockPos2, (Holder<PoiType>)holder);
                DebugPackets.sendPoiAddedPacket(this, blockPos2);
            }));
        }
    }

    public PoiManager getPoiManager() {
        return this.getChunkSource().getPoiManager();
    }

    public boolean isVillage(BlockPos blockPos) {
        return this.isCloseToVillage(blockPos, 1);
    }

    public boolean isVillage(SectionPos sectionPos) {
        return this.isVillage(sectionPos.center());
    }

    public boolean isCloseToVillage(BlockPos blockPos, int i) {
        return i > 6 ? false : this.sectionsToVillage(SectionPos.of(blockPos)) <= i;
    }

    public int sectionsToVillage(SectionPos sectionPos) {
        return this.getPoiManager().sectionsToVillage(sectionPos);
    }

    public Raids getRaids() {
        return this.raids;
    }

    @Nullable
    public Raid getRaidAt(BlockPos blockPos) {
        return this.raids.getNearbyRaid(blockPos, 9216);
    }

    public boolean isRaided(BlockPos blockPos) {
        return this.getRaidAt(blockPos) != null;
    }

    public void onReputationEvent(ReputationEventType reputationEventType, Entity entity, ReputationEventHandler reputationEventHandler) {
        reputationEventHandler.onReputationEventFrom(reputationEventType, entity);
    }

    public void saveDebugReport(Path path) throws IOException {
        ChunkMap chunkMap = this.getChunkSource().chunkMap;

        try (Writer writer = Files.newBufferedWriter(path.resolve("stats.txt"))) {
            writer.write(String.format(Locale.ROOT, "spawning_chunks: %d\n", chunkMap.getDistanceManager().getNaturalSpawnChunkCount()));
            NaturalSpawner.SpawnState spawnState = this.getChunkSource().getLastSpawnState();
            if (spawnState != null) {
                for (Entry<MobCategory> entry : spawnState.getMobCategoryCounts().object2IntEntrySet()) {
                    writer.write(String.format(Locale.ROOT, "spawn_count.%s: %d\n", entry.getKey().getName(), entry.getIntValue()));
                }
            }

            writer.write(String.format(Locale.ROOT, "entities: %s\n", this.entityManager.gatherStats()));
            writer.write(String.format(Locale.ROOT, "block_entity_tickers: %d\n", this.blockEntityTickers.size()));
            writer.write(String.format(Locale.ROOT, "block_ticks: %d\n", this.getBlockTicks().count()));
            writer.write(String.format(Locale.ROOT, "fluid_ticks: %d\n", this.getFluidTicks().count()));
            writer.write("distance_manager: " + chunkMap.getDistanceManager().getDebugStatus() + "\n");
            writer.write(String.format(Locale.ROOT, "pending_tasks: %d\n", this.getChunkSource().getPendingTasksCount()));
        }

        CrashReport crashReport = new CrashReport("Level dump", new Exception("dummy"));
        this.fillReportDetails(crashReport);

        try (Writer writer2 = Files.newBufferedWriter(path.resolve("example_crash.txt"))) {
            writer2.write(crashReport.getFriendlyReport(ReportType.TEST));
        }

        Path path2 = path.resolve("chunks.csv");

        try (Writer writer3 = Files.newBufferedWriter(path2)) {
            chunkMap.dumpChunks(writer3);
        }

        Path path3 = path.resolve("entity_chunks.csv");

        try (Writer writer4 = Files.newBufferedWriter(path3)) {
            this.entityManager.dumpSections(writer4);
        }

        Path path4 = path.resolve("entities.csv");

        try (Writer writer5 = Files.newBufferedWriter(path4)) {
            dumpEntities(writer5, this.getEntities().getAll());
        }

        Path path5 = path.resolve("block_entities.csv");

        try (Writer writer6 = Files.newBufferedWriter(path5)) {
            this.dumpBlockEntityTickers(writer6);
        }
    }

    private static void dumpEntities(Writer writer, Iterable<Entity> iterable) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder()
            .addColumn("x")
            .addColumn("y")
            .addColumn("z")
            .addColumn("uuid")
            .addColumn("type")
            .addColumn("alive")
            .addColumn("display_name")
            .addColumn("custom_name")
            .build(writer);

        for (Entity entity : iterable) {
            Component component = entity.getCustomName();
            Component component2 = entity.getDisplayName();
            csvOutput.writeRow(
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                entity.getUUID(),
                BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()),
                entity.isAlive(),
                component2.getString(),
                component != null ? component.getString() : null
            );
        }
    }

    private void dumpBlockEntityTickers(Writer writer) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("type").build(writer);

        for (TickingBlockEntity tickingBlockEntity : this.blockEntityTickers) {
            BlockPos blockPos = tickingBlockEntity.getPos();
            csvOutput.writeRow(blockPos.getX(), blockPos.getY(), blockPos.getZ(), tickingBlockEntity.getType());
        }
    }

    @VisibleForTesting
    public void clearBlockEvents(BoundingBox boundingBox) {
        this.blockEvents.removeIf(blockEventData -> boundingBox.isInside(blockEventData.pos()));
    }

    @Override
    public float getShade(Direction direction, boolean bl) {
        return 1.0F;
    }

    public Iterable<Entity> getAllEntities() {
        return this.getEntities().getAll();
    }

    @Override
    public String toString() {
        return "ServerLevel[" + this.serverLevelData.getLevelName() + "]";
    }

    public boolean isFlat() {
        return this.theGame.getWorldData().isFlatWorld();
    }

    @Override
    public long getSeed() {
        return this.theGame.getWorldData().worldGenOptions().seed();
    }

    @Nullable
    public EndDragonFight getDragonFight() {
        return this.dragonFight;
    }

    @Override
    public ServerLevel getLevel() {
        return this;
    }

    @VisibleForTesting
    public String getWatchdogStats() {
        return String.format(
            Locale.ROOT,
            "players: %s, entities: %s [%s], block_entities: %d [%s], block_ticks: %d, fluid_ticks: %d, chunk_source: %s",
            this.players.size(),
            this.entityManager.gatherStats(),
            getTypeCount(this.entityManager.getEntityGetter().getAll(), entity -> BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString()),
            this.blockEntityTickers.size(),
            getTypeCount(this.blockEntityTickers, TickingBlockEntity::getType),
            this.getBlockTicks().count(),
            this.getFluidTicks().count(),
            this.gatherChunkSourceStats()
        );
    }

    private static <T> String getTypeCount(Iterable<T> iterable, Function<T, String> function) {
        try {
            Object2IntOpenHashMap<String> object2IntOpenHashMap = new Object2IntOpenHashMap<>();

            for (T object : iterable) {
                String string = function.apply(object);
                object2IntOpenHashMap.addTo(string, 1);
            }

            return object2IntOpenHashMap.object2IntEntrySet()
                .stream()
                .sorted(Comparator.comparing(Entry::getIntValue).reversed())
                .limit(5L)
                .map(entry -> entry.getKey() + ":" + entry.getIntValue())
                .collect(Collectors.joining(","));
        } catch (Exception exception) {
            return "";
        }
    }

    @Override
    protected LevelEntityGetter<Entity> getEntities() {
        return this.entityManager.getEntityGetter();
    }

    public void addLegacyChunkEntities(Stream<Entity> stream) {
        this.entityManager.addLegacyChunkEntities(stream);
    }

    public void addWorldGenChunkEntities(Stream<Entity> stream) {
        this.entityManager.addWorldGenChunkEntities(stream);
    }

    public void startTickingChunk(LevelChunk levelChunk) {
        levelChunk.unpackTicks(this.getLevelData().getGameTime());
    }

    public void onStructureStartsAvailable(ChunkAccess chunkAccess) {
        this.eventLoop().execute(() -> this.structureCheck.onStructureLoad(chunkAccess.getPos(), chunkAccess.getAllStarts()));
    }

    public PathTypeCache getPathTypeCache() {
        return this.pathTypesByPosCache;
    }

    @Override
    public void close() throws IOException {
        super.close();
        this.entityManager.close();
    }

    @Override
    public String gatherChunkSourceStats() {
        return "Chunks[S] W: " + this.chunkSource.gatherStats() + " E: " + this.entityManager.gatherStats();
    }

    public boolean areEntitiesLoaded(long l) {
        return this.entityManager.areEntitiesLoaded(l);
    }

    public boolean isPositionTickingWithEntitiesLoaded(long l) {
        return this.areEntitiesLoaded(l) && this.chunkSource.isPositionTicking(l);
    }

    public boolean isPositionEntityTicking(BlockPos blockPos) {
        return this.entityManager.canPositionTick(blockPos) && this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(ChunkPos.asLong(blockPos));
    }

    public boolean areEntitiesActuallyLoadedAndTicking(ChunkPos chunkPos) {
        return this.entityManager.isTicking(chunkPos) && this.entityManager.areEntitiesLoaded(chunkPos.toLong());
    }

    public boolean anyPlayerCloseEnoughForSpawning(BlockPos blockPos) {
        return this.anyPlayerCloseEnoughForSpawning(new ChunkPos(blockPos));
    }

    public boolean anyPlayerCloseEnoughForSpawning(ChunkPos chunkPos) {
        return this.chunkSource.chunkMap.anyPlayerCloseEnoughForSpawning(chunkPos);
    }

    public boolean canSpawnEntitiesInChunk(ChunkPos chunkPos) {
        return this.entityManager.canPositionTick(chunkPos) && this.getWorldBorder().isWithinBounds(chunkPos);
    }

    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.theGame.getWorldData().enabledFeatures();
    }

    @Override
    public PotionBrewing potionBrewing() {
        return this.theGame.potionBrewing();
    }

    @Override
    public FuelValues fuelValues() {
        return this.theGame.fuelValues();
    }

    public RandomSource getRandomSequence(ResourceLocation resourceLocation) {
        return this.randomSequences.get(resourceLocation);
    }

    public RandomSequences getRandomSequences() {
        return this.randomSequences;
    }

    public GameRules getGameRules() {
        return this.serverLevelData.getGameRules();
    }

    @Override
    public CrashReportCategory fillReportDetails(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = super.fillReportDetails(crashReport);
        crashReportCategory.setDetail("Loaded entity count", () -> String.valueOf(this.entityManager.count()));
        return crashReportCategory;
    }

    @Override
    public void setDimensionType(Holder<DimensionType> holder) {
        super.setDimensionType(holder);
        if (this.dimension() == Level.OVERWORLD) {
            this.theGame.getWorldData().setHubDimensionType(holder);
        }

        this.players.forEach(serverPlayer -> serverPlayer.connection.send(new ClientboundChangeDimensionTypePacket(holder)));
    }

    @Override
    public int getSeaLevel() {
        return this.chunkSource.getGenerator().getSeaLevel();
    }

    final class EntityCallbacks implements LevelCallback<Entity> {
        public void onCreated(Entity entity) {
        }

        public void onDestroyed(Entity entity) {
            ServerLevel.this.getScoreboard().entityRemoved(entity);
        }

        public void onTickingStart(Entity entity) {
            ServerLevel.this.entityTickList.add(entity);
        }

        public void onTickingEnd(Entity entity) {
            ServerLevel.this.entityTickList.remove(entity);
        }

        public void onTrackingStart(Entity entity) {
            ServerLevel.this.getChunkSource().addEntity(entity);
            if (entity instanceof ServerPlayer serverPlayer) {
                ServerLevel.this.players.add(serverPlayer);
                ServerLevel.this.updateSleepingPlayerList();
            }

            if (entity instanceof Mob mob) {
                if (ServerLevel.this.isUpdatingNavigations) {
                    String string = "onTrackingStart called during navigation iteration";
                    Util.logAndPauseIfInIde(
                        "onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration")
                    );
                }

                ServerLevel.this.navigatingMobs.add(mob);
            }

            if (entity instanceof EnderDragon enderDragon) {
                for (EnderDragonPart enderDragonPart : enderDragon.getSubEntities()) {
                    ServerLevel.this.dragonParts.put(enderDragonPart.getId(), enderDragonPart);
                }
            }

            entity.updateDynamicGameEventListener(DynamicGameEventListener::add);
        }

        public void onTrackingEnd(Entity entity) {
            ServerLevel.this.getChunkSource().removeEntity(entity);
            if (entity instanceof ServerPlayer serverPlayer) {
                ServerLevel.this.players.remove(serverPlayer);
                ServerLevel.this.updateSleepingPlayerList();
            }

            if (entity instanceof Mob mob) {
                if (ServerLevel.this.isUpdatingNavigations) {
                    String string = "onTrackingStart called during navigation iteration";
                    Util.logAndPauseIfInIde(
                        "onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration")
                    );
                }

                ServerLevel.this.navigatingMobs.remove(mob);
            }

            if (entity instanceof EnderDragon enderDragon) {
                for (EnderDragonPart enderDragonPart : enderDragon.getSubEntities()) {
                    ServerLevel.this.dragonParts.remove(enderDragonPart.getId());
                }
            }

            entity.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }

        public void onSectionChange(Entity entity) {
            entity.updateDynamicGameEventListener(DynamicGameEventListener::move);
        }
    }
}

