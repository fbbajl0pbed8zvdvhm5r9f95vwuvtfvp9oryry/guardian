package net.minecraft.server.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.util.thread.ProcessorHandle;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

public class ChunkMap extends ChunkStorage implements ChunkHolder.PlayerProvider {
    private static final byte CHUNK_TYPE_REPLACEABLE = -1;
    private static final byte CHUNK_TYPE_UNKNOWN = 0;
    private static final byte CHUNK_TYPE_FULL = 1;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int CHUNK_SAVED_PER_TICK = 200;
    private static final int CHUNK_SAVED_EAGERLY_PER_TICK = 20;
    private static final int EAGER_CHUNK_SAVE_COOLDOWN_IN_MILLIS = 10000;
    private static final int MIN_VIEW_DISTANCE = 3;
    public static final int MAX_VIEW_DISTANCE = 33;
    public static final int MAX_CHUNK_DISTANCE = 33 + ChunkStatus.maxDistance();
    public static final int FORCED_TICKET_LEVEL = 31;
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> updatingChunkMap = new Long2ObjectLinkedOpenHashMap();
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> visibleChunkMap;
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> pendingUnloads;
    private final LongSet entitiesInLevel;
    final ServerLevel level;
    private final ThreadedLevelLightEngine lightEngine;
    private final BlockableEventLoop<Runnable> mainThreadExecutor;
    private ChunkGenerator generator;
    private final RandomState randomState;
    private final ChunkGeneratorStructureState chunkGeneratorState;
    private final Supplier<DimensionDataStorage> overworldDataStorage;
    private final PoiManager poiManager;
    final LongSet toDrop;
    private boolean modified;
    private final ChunkTaskPriorityQueueSorter queueSorter;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> worldgenMailbox;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> mainThreadMailbox;
    private final ChunkProgressListener progressListener;
    private final ChunkStatusUpdateListener chunkStatusListener;
    private final DistanceManager distanceManager;
    private final AtomicInteger tickingGenerated;
    private final StructureTemplateManager structureTemplateManager;
    private final String storageName;
    private final PlayerMap playerMap;
    private final Int2ObjectMap<TrackedEntity> entityMap;
    private final Long2ByteMap chunkTypeCache;
    private final Long2LongMap chunkSaveCooldowns;
    private final Queue<Runnable> unloadQueue;
    int viewDistance;

    public ChunkMap(ServerLevel serverLevel, LevelStorageSource.LevelStorageAccess levelStorageAccess, DataFixer dataFixer, StructureTemplateManager structureTemplateManager, Executor executor, BlockableEventLoop<Runnable> blockableEventLoop, LightChunkGetter lightChunkGetter, ChunkGenerator chunkGenerator, ChunkProgressListener chunkProgressListener, ChunkStatusUpdateListener chunkStatusUpdateListener, Supplier<DimensionDataStorage> supplier, int i, boolean bl) {
        super(levelStorageAccess.getDimensionPath(serverLevel.dimension()).resolve("region"), dataFixer, bl);
        this.visibleChunkMap = this.updatingChunkMap.clone();
        this.pendingUnloads = new Long2ObjectLinkedOpenHashMap();
        this.entitiesInLevel = new LongOpenHashSet();
        this.toDrop = new LongOpenHashSet();
        this.tickingGenerated = new AtomicInteger();
        this.playerMap = new PlayerMap();
        this.entityMap = new Int2ObjectOpenHashMap();
        this.chunkTypeCache = new Long2ByteOpenHashMap();
        this.chunkSaveCooldowns = new Long2LongOpenHashMap();
        this.unloadQueue = Queues.newConcurrentLinkedQueue();
        this.structureTemplateManager = structureTemplateManager;
        Path path = levelStorageAccess.getDimensionPath(serverLevel.dimension());
        this.storageName = path.getFileName().toString();
        this.level = serverLevel;
        this.generator = chunkGenerator;
        RegistryAccess registryAccess = serverLevel.registryAccess();
        long l = serverLevel.getSeed();
        if (chunkGenerator instanceof NoiseBasedChunkGenerator noiseBasedChunkGenerator) {
            this.randomState = RandomState.create((NoiseGeneratorSettings)((NoiseGeneratorSettings)noiseBasedChunkGenerator.generatorSettings().value()), (HolderGetter)registryAccess.lookupOrThrow(Registries.NOISE), l);
        } else {
            this.randomState = RandomState.create((NoiseGeneratorSettings)NoiseGeneratorSettings.dummy(), (HolderGetter)registryAccess.lookupOrThrow(Registries.NOISE), l);
        }

        this.chunkGeneratorState = chunkGenerator.createState(registryAccess.lookupOrThrow(Registries.STRUCTURE_SET), this.randomState, l);
        this.mainThreadExecutor = blockableEventLoop;
        ProcessorMailbox<Runnable> processorMailbox = ProcessorMailbox.create(executor, "worldgen");
        Objects.requireNonNull(blockableEventLoop);
        ProcessorHandle<Runnable> processorHandle = ProcessorHandle.of("main", blockableEventLoop::tell);
        this.progressListener = chunkProgressListener;
        this.chunkStatusListener = chunkStatusUpdateListener;
        ProcessorMailbox<Runnable> processorMailbox2 = ProcessorMailbox.create(executor, "light");
        this.queueSorter = new ChunkTaskPriorityQueueSorter(ImmutableList.of(processorMailbox, processorHandle, processorMailbox2), executor, Integer.MAX_VALUE);
        this.worldgenMailbox = this.queueSorter.getProcessor(processorMailbox, false);
        this.mainThreadMailbox = this.queueSorter.getProcessor(processorHandle, false);
        this.lightEngine = new ThreadedLevelLightEngine(lightChunkGetter, this, this.level.dimensionType().hasSkyLight(), processorMailbox2, this.queueSorter.getProcessor(processorMailbox2, false));
        this.distanceManager = new DistanceManager(executor, blockableEventLoop);
        this.overworldDataStorage = supplier;
        this.poiManager = new PoiManager(path.resolve("poi"), dataFixer, bl, registryAccess, serverLevel);
        this.setViewDistance(i);
    }

    protected ChunkGenerator generator() {
        return this.generator;
    }

    protected ChunkGeneratorStructureState generatorState() {
        return this.chunkGeneratorState;
    }

    protected RandomState randomState() {
        return this.randomState;
    }

    public void debugReloadGenerator() {
        DataResult<JsonElement> dataResult = ChunkGenerator.CODEC.encodeStart(JsonOps.INSTANCE, this.generator);
        DataResult<ChunkGenerator> dataResult2 = dataResult.flatMap((jsonElement) -> {
            return ChunkGenerator.CODEC.parse(JsonOps.INSTANCE, jsonElement);
        });
        dataResult2.result().ifPresent((chunkGenerator) -> {
            this.generator = chunkGenerator;
        });
    }

    private static double euclideanDistanceSquared(ChunkPos chunkPos, Entity entity) {
        double d = (double)SectionPos.sectionToBlockCoord(chunkPos.x, 8);
        double e = (double)SectionPos.sectionToBlockCoord(chunkPos.z, 8);
        double f = d - entity.getX();
        double g = e - entity.getZ();
        return f * f + g * g;
    }

    public static boolean isChunkInRange(int i, int j, int k, int l, int m) {
        int n = Math.max(0, Math.abs(i - k) - 1);
        int o = Math.max(0, Math.abs(j - l) - 1);
        long p = (long)Math.max(0, Math.max(n, o) - 1);
        long q = (long)Math.min(n, o);
        long r = q * q + p * p;
        int s = m - 1;
        int t = s * s;
        return r <= (long)t;
    }

    private static boolean isChunkOnRangeBorder(int i, int j, int k, int l, int m) {
        if (!isChunkInRange(i, j, k, l, m)) {
            return false;
        } else if (!isChunkInRange(i + 1, j, k, l, m)) {
            return true;
        } else if (!isChunkInRange(i, j + 1, k, l, m)) {
            return true;
        } else if (!isChunkInRange(i - 1, j, k, l, m)) {
            return true;
        } else {
            return !isChunkInRange(i, j - 1, k, l, m);
        }
    }

    protected ThreadedLevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    @Nullable
    protected ChunkHolder getUpdatingChunkIfPresent(long l) {
        return (ChunkHolder)this.updatingChunkMap.get(l);
    }

    @Nullable
    protected ChunkHolder getVisibleChunkIfPresent(long l) {
        return (ChunkHolder)this.visibleChunkMap.get(l);
    }

    protected IntSupplier getChunkQueueLevel(long l) {
        return () -> {
            ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(l);
            return chunkHolder == null ? ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1 : Math.min(chunkHolder.getQueueLevel(), ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1);
        };
    }

    public String getChunkDebugData(ChunkPos chunkPos) {
        ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(chunkPos.toLong());
        if (chunkHolder == null) {
            return "null";
        } else {
            String string = chunkHolder.getTicketLevel() + "\n";
            ChunkStatus chunkStatus = chunkHolder.getLastAvailableStatus();
            ChunkAccess chunkAccess = chunkHolder.getLastAvailable();
            if (chunkStatus != null) {
                string = string + "St: §" + chunkStatus.getIndex() + chunkStatus + "§r\n";
            }

            if (chunkAccess != null) {
                string = string + "Ch: §" + chunkAccess.getStatus().getIndex() + chunkAccess.getStatus() + "§r\n";
            }

            ChunkHolder.FullChunkStatus fullChunkStatus = chunkHolder.getFullStatus();
            string = string + "§" + fullChunkStatus.ordinal() + fullChunkStatus;
            return string + "§r";
        }
    }

    private CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> getChunkRangeFuture(ChunkHolder chunkHolder, int i, IntFunction<ChunkStatus> intFunction) {
        if (i == 0) {
            ChunkStatus chunkStatus = (ChunkStatus)intFunction.apply(0);
            return chunkHolder.getOrScheduleFuture(chunkStatus, this).thenApply((either) -> {
                return either.mapLeft(List::of);
            });
        } else {
            List<CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> list = new ArrayList();
            List<ChunkHolder> list2 = new ArrayList();
            ChunkPos chunkPos = chunkHolder.getPos();
            int j = chunkPos.x;
            int k = chunkPos.z;

            for(int l = -i; l <= i; ++l) {
                for(int m = -i; m <= i; ++m) {
                    int n = Math.max(Math.abs(m), Math.abs(l));
                    final ChunkPos chunkPos2 = new ChunkPos(j + m, k + l);
                    long o = chunkPos2.toLong();
                    ChunkHolder chunkHolder2 = this.getUpdatingChunkIfPresent(o);
                    if (chunkHolder2 == null) {
                        return CompletableFuture.completedFuture(Either.right(new ChunkHolder.ChunkLoadingFailure() {
                            public String toString() {
                                return "Unloaded " + chunkPos2;
                            }
                        }));
                    }

                    ChunkStatus chunkStatus2 = (ChunkStatus)intFunction.apply(n);
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = chunkHolder2.getOrScheduleFuture(chunkStatus2, this);
                    list2.add(chunkHolder2);
                    list.add(completableFuture);
                }
            }

            CompletableFuture<List<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> completableFuture2 = Util.sequence(list);
            CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> completableFuture3 = completableFuture2.thenApply((listx) -> {
                List<ChunkAccess> list2 = Lists.newArrayList();
                final int l = 0;

                for(Iterator var7 = listx.iterator(); var7.hasNext(); ++l) {
                    final Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> either = (Either)var7.next();
                    if (either == null) {
                        throw this.debugFuturesAndCreateReportedException(new IllegalStateException("At least one of the chunk futures were null"), "n/a");
                    }

                    Optional<ChunkAccess> optional = either.left();
                    if (!optional.isPresent()) {
                        return Either.right(new ChunkHolder.ChunkLoadingFailure() {
                            public String toString() {
                                ChunkPos var10000 = new ChunkPos(i + l % (j * 2 + 1), k + l / (j * 2 + 1));
                                return "Unloaded " + var10000 + " " + either.right().get();
                            }
                        });
                    }

                    list2.add((ChunkAccess)optional.get());
                }

                return Either.left(list2);
            });
            Iterator var21 = list2.iterator();

            while(var21.hasNext()) {
                ChunkHolder chunkHolder3 = (ChunkHolder)var21.next();
                chunkHolder3.addSaveDependency("getChunkRangeFuture " + chunkPos + " " + i, completableFuture3);
            }

            return completableFuture3;
        }
    }

    public ReportedException debugFuturesAndCreateReportedException(IllegalStateException illegalStateException, String string) {
        StringBuilder stringBuilder = new StringBuilder();
        Consumer<ChunkHolder> consumer = (chunkHolder) -> {
            chunkHolder.getAllFutures().forEach((pair) -> {
                ChunkStatus chunkStatus = (ChunkStatus)pair.getFirst();
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = (CompletableFuture)pair.getSecond();
                if (completableFuture != null && completableFuture.isDone() && completableFuture.join() == null) {
                    stringBuilder.append(chunkHolder.getPos()).append(" - status: ").append(chunkStatus).append(" future: ").append(completableFuture).append(System.lineSeparator());
                }

            });
        };
        stringBuilder.append("Updating:").append(System.lineSeparator());
        this.updatingChunkMap.values().forEach(consumer);
        stringBuilder.append("Visible:").append(System.lineSeparator());
        this.visibleChunkMap.values().forEach(consumer);
        CrashReport crashReport = CrashReport.forThrowable(illegalStateException, "Chunk loading");
        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk loading");
        crashReportCategory.setDetail("Details", (Object)string);
        crashReportCategory.setDetail("Futures", (Object)stringBuilder);
        return new ReportedException(crashReport);
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> prepareEntityTickingChunk(ChunkHolder chunkHolder) {
        return this.getChunkRangeFuture(chunkHolder, 2, (i) -> {
            return ChunkStatus.FULL;
        }).thenApplyAsync((either) -> {
            return either.mapLeft((list) -> {
                return (LevelChunk)list.get(list.size() / 2);
            });
        }, this.mainThreadExecutor);
    }

    @Nullable
    ChunkHolder updateChunkScheduling(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
        if (j > MAX_CHUNK_DISTANCE && i > MAX_CHUNK_DISTANCE) {
            return chunkHolder;
        } else {
            if (chunkHolder != null) {
                chunkHolder.setTicketLevel(i);
            }

            if (chunkHolder != null) {
                if (i > MAX_CHUNK_DISTANCE) {
                    this.toDrop.add(l);
                } else {
                    this.toDrop.remove(l);
                }
            }

            if (i <= MAX_CHUNK_DISTANCE && chunkHolder == null) {
                chunkHolder = (ChunkHolder)this.pendingUnloads.remove(l);
                if (chunkHolder != null) {
                    chunkHolder.setTicketLevel(i);
                } else {
                    chunkHolder = new ChunkHolder(new ChunkPos(l), i, this.level, this.lightEngine, this.queueSorter, this);
                }

                this.updatingChunkMap.put(l, chunkHolder);
                this.modified = true;
            }

            return chunkHolder;
        }
    }

    public void close() throws IOException {
        try {
            this.queueSorter.close();
            this.poiManager.close();
        } finally {
            super.close();
        }

    }

    protected void saveAllChunks(boolean bl) {
        if (bl) {
            List<ChunkHolder> list = (List)this.visibleChunkMap.values().stream().filter(ChunkHolder::wasAccessibleSinceLastSave).peek(ChunkHolder::refreshAccessibility).collect(Collectors.toList());
            MutableBoolean mutableBoolean = new MutableBoolean();

            do {
                mutableBoolean.setFalse();
                list.stream().map((chunkHolder) -> {
                    CompletableFuture completableFuture;
                    do {
                        completableFuture = chunkHolder.getChunkToSave();
                        BlockableEventLoop var10000 = this.mainThreadExecutor;
                        Objects.requireNonNull(completableFuture);
                        var10000.managedBlock(completableFuture::isDone);
                    } while(completableFuture != chunkHolder.getChunkToSave());

                    return (ChunkAccess)completableFuture.join();
                }).filter((chunkAccess) -> {
                    return chunkAccess instanceof ImposterProtoChunk || chunkAccess instanceof LevelChunk;
                }).filter(this::save).forEach((chunkAccess) -> {
                    mutableBoolean.setTrue();
                });
            } while(mutableBoolean.isTrue());

            this.processUnloads(() -> {
                return true;
            });
            this.flushWorker();
        } else {
            this.visibleChunkMap.values().forEach(this::saveChunkIfNeeded);
        }

    }

    protected void tick(BooleanSupplier booleanSupplier) {
        ProfilerFiller profilerFiller = this.level.getProfiler();
        profilerFiller.push("poi");
        this.poiManager.tick(booleanSupplier);
        profilerFiller.popPush("chunk_unload");
        if (!this.level.noSave()) {
            this.processUnloads(booleanSupplier);
        }

        profilerFiller.pop();
    }

    public boolean hasWork() {
        return this.lightEngine.hasLightWork() || !this.pendingUnloads.isEmpty() || !this.updatingChunkMap.isEmpty() || this.poiManager.hasWork() || !this.toDrop.isEmpty() || !this.unloadQueue.isEmpty() || this.queueSorter.hasWork() || this.distanceManager.hasTickets();
    }

    private void processUnloads(BooleanSupplier booleanSupplier) {
        LongIterator longIterator = this.toDrop.iterator();

        for(int i = 0; longIterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.toDrop.size() > 2000); longIterator.remove()) {
            long l = longIterator.nextLong();
            ChunkHolder chunkHolder = (ChunkHolder)this.updatingChunkMap.remove(l);
            if (chunkHolder != null) {
                this.pendingUnloads.put(l, chunkHolder);
                this.modified = true;
                ++i;
                this.scheduleUnload(l, chunkHolder);
            }
        }

        int j = Math.max(0, this.unloadQueue.size() - 2000);

        Runnable runnable;
        while((booleanSupplier.getAsBoolean() || j > 0) && (runnable = (Runnable)this.unloadQueue.poll()) != null) {
            --j;
            runnable.run();
        }

        int k = 0;
        ObjectIterator<ChunkHolder> objectIterator = this.visibleChunkMap.values().iterator();

        while(k < 20 && booleanSupplier.getAsBoolean() && objectIterator.hasNext()) {
            if (this.saveChunkIfNeeded((ChunkHolder)objectIterator.next())) {
                ++k;
            }
        }

    }

    private void scheduleUnload(long l, ChunkHolder chunkHolder) {
        CompletableFuture<ChunkAccess> completableFuture = chunkHolder.getChunkToSave();
        Consumer var10001 = (chunkAccess) -> {
            CompletableFuture<ChunkAccess> completableFuture2 = chunkHolder.getChunkToSave();
            if (completableFuture2 != completableFuture) {
                this.scheduleUnload(l, chunkHolder);
            } else {
                if (this.pendingUnloads.remove(l, chunkHolder) && chunkAccess != null) {
                    if (chunkAccess instanceof LevelChunk) {
                        ((LevelChunk)chunkAccess).setLoaded(false);
                    }

                    this.save(chunkAccess);
                    if (this.entitiesInLevel.remove(l) && chunkAccess instanceof LevelChunk) {
                        LevelChunk levelChunk = (LevelChunk)chunkAccess;
                        this.level.unload(levelChunk);
                    }

                    this.lightEngine.updateChunkStatus(chunkAccess.getPos());
                    this.lightEngine.tryScheduleUpdate();
                    this.progressListener.onStatusChange(chunkAccess.getPos(), (ChunkStatus)null);
                    this.chunkSaveCooldowns.remove(chunkAccess.getPos().toLong());
                }

            }
        };
        Queue var10002 = this.unloadQueue;
        Objects.requireNonNull(var10002);
        completableFuture.thenAcceptAsync(var10001, var10002::add).whenComplete((void_, throwable) -> {
            if (throwable != null) {
                LOGGER.error((String)"Failed to save chunk {}", (Object)chunkHolder.getPos(), (Object)throwable);
            }

        });
    }

    protected boolean promoteChunkMap() {
        if (!this.modified) {
            return false;
        } else {
            this.visibleChunkMap = this.updatingChunkMap.clone();
            this.modified = false;
            return true;
        }
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> schedule(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        if (chunkStatus == ChunkStatus.EMPTY) {
            return this.scheduleChunkLoad(chunkPos);
        } else {
            if (chunkStatus == ChunkStatus.LIGHT) {
                this.distanceManager.addTicket(TicketType.LIGHT, chunkPos, 33 + ChunkStatus.getDistance(ChunkStatus.LIGHT), chunkPos);
            }

            if (!chunkStatus.hasLoadDependencies()) {
                Optional<ChunkAccess> optional = ((Either)chunkHolder.getOrScheduleFuture(chunkStatus.getParent(), this).getNow(ChunkHolder.UNLOADED_CHUNK)).left();
                if (optional.isPresent() && ((ChunkAccess)optional.get()).getStatus().isOrAfter(chunkStatus)) {
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = chunkStatus.load(this.level, this.structureTemplateManager, this.lightEngine, (chunkAccess) -> {
                        return this.protoChunkToFullChunk(chunkHolder);
                    }, (ChunkAccess)optional.get());
                    this.progressListener.onStatusChange(chunkPos, chunkStatus);
                    return completableFuture;
                }
            }

            return this.scheduleChunkGeneration(chunkHolder, chunkStatus);
        }
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> scheduleChunkLoad(ChunkPos chunkPos) {
        return this.readChunk(chunkPos).thenApply((optional) -> {
            return optional.filter((compoundTag) -> {
                boolean bl = isChunkDataValid(compoundTag);
                if (!bl) {
                    LOGGER.error((String)"Chunk file at {} is missing level data, skipping", (Object)chunkPos);
                }

                return bl;
            });
        }).thenApplyAsync((optional) -> {
            this.level.getProfiler().incrementCounter("chunkLoad");
            if (optional.isPresent()) {
                ChunkAccess chunkAccess = ChunkSerializer.read(this.level, this.poiManager, chunkPos, (CompoundTag)optional.get());
                this.markPosition(chunkPos, chunkAccess.getStatus().getChunkType());
                return Either.left(chunkAccess);
            } else {
                return Either.left(this.createEmptyChunk(chunkPos));
            }
        }, this.mainThreadExecutor).exceptionallyAsync((throwable) -> {
            return this.handleChunkLoadFailure(throwable, chunkPos);
        }, this.mainThreadExecutor);
    }

    private static boolean isChunkDataValid(CompoundTag compoundTag) {
        return compoundTag.contains("Status", 8);
    }

    private Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> handleChunkLoadFailure(Throwable throwable, ChunkPos chunkPos) {
        if (throwable instanceof ReportedException reportedException) {
            Throwable throwable2 = reportedException.getCause();
            if (!(throwable2 instanceof IOException)) {
                this.markPositionReplaceable(chunkPos);
                throw reportedException;
            }

            LOGGER.error((String)"Couldn't load chunk {}", (Object)chunkPos, (Object)throwable2);
        } else if (throwable instanceof IOException) {
            LOGGER.error((String)"Couldn't load chunk {}", (Object)chunkPos, (Object)throwable);
        }

        return Either.left(this.createEmptyChunk(chunkPos));
    }

    private ChunkAccess createEmptyChunk(ChunkPos chunkPos) {
        this.markPositionReplaceable(chunkPos);
        return new ProtoChunk(chunkPos, UpgradeData.EMPTY, this.level, this.level.registryAccess().registryOrThrow(Registries.BIOME), (BlendingData)null);
    }

    private void markPositionReplaceable(ChunkPos chunkPos) {
        this.chunkTypeCache.put(chunkPos.toLong(), (byte)-1);
    }

    private byte markPosition(ChunkPos chunkPos, ChunkStatus.ChunkType chunkType) {
        return this.chunkTypeCache.put(chunkPos.toLong(), (byte)(chunkType == ChunkStatus.ChunkType.PROTOCHUNK ? -1 : 1));
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> scheduleChunkGeneration(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> completableFuture = this.getChunkRangeFuture(chunkHolder, chunkStatus.getRange(), (i) -> {
            return this.getDependencyStatus(chunkStatus, i);
        });
        this.level.getProfiler().incrementCounter(() -> {
            return "chunkGenerate " + chunkStatus.getName();
        });
        Executor executor = (runnable) -> {
            this.worldgenMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable));
        };
        return completableFuture.thenComposeAsync((either) -> {
            return (CompletionStage)either.map((list) -> {
                try {
                    ChunkAccess chunkAccess = (ChunkAccess)list.get(list.size() / 2);
                    CompletableFuture completableFuture2;
                    if (chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                        completableFuture2 = chunkStatus.load(this.level, this.structureTemplateManager, this.lightEngine, (chunkAccessx) -> {
                            return this.protoChunkToFullChunk(chunkHolder);
                        }, chunkAccess);
                    } else {
                        completableFuture2 = chunkStatus.generate(executor, this.level, this.generator, this.structureTemplateManager, this.lightEngine, (chunkAccessx) -> {
                            return this.protoChunkToFullChunk(chunkHolder);
                        }, list);
                    }

                    this.progressListener.onStatusChange(chunkPos, chunkStatus);
                    return completableFuture2;
                } catch (Exception var9) {
                    var9.getStackTrace();
                    CrashReport crashReport = CrashReport.forThrowable(var9, "Exception generating new chunk");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                    crashReportCategory.setDetail("Location", (Object)String.format(Locale.ROOT, "%d,%d", chunkPos.x, chunkPos.z));
                    crashReportCategory.setDetail("Position hash", (Object)ChunkPos.asLong(chunkPos.x, chunkPos.z));
                    crashReportCategory.setDetail("Generator", (Object)this.generator);
                    this.mainThreadExecutor.execute(() -> {
                        throw new ReportedException(crashReport);
                    });
                    throw new ReportedException(crashReport);
                }
            }, (chunkLoadingFailure) -> {
                this.releaseLightTicket(chunkPos);
                return CompletableFuture.completedFuture(Either.right(chunkLoadingFailure));
            });
        }, executor);
    }

    protected void releaseLightTicket(ChunkPos chunkPos) {
        this.mainThreadExecutor.tell(Util.name(() -> {
            this.distanceManager.removeTicket(TicketType.LIGHT, chunkPos, 33 + ChunkStatus.getDistance(ChunkStatus.LIGHT), chunkPos);
        }, () -> {
            return "release light ticket " + chunkPos;
        }));
    }

    private ChunkStatus getDependencyStatus(ChunkStatus chunkStatus, int i) {
        ChunkStatus chunkStatus3;
        if (i == 0) {
            chunkStatus3 = chunkStatus.getParent();
        } else {
            chunkStatus3 = ChunkStatus.getStatusAroundFullChunk(ChunkStatus.getDistance(chunkStatus) + i);
        }

        return chunkStatus3;
    }

    private static void postLoadProtoChunk(ServerLevel serverLevel, List<CompoundTag> list) {
        if (!list.isEmpty()) {
            serverLevel.addWorldGenChunkEntities(EntityType.loadEntitiesRecursive(list, serverLevel));
        }

    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> protoChunkToFullChunk(ChunkHolder chunkHolder) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = chunkHolder.getFutureIfPresentUnchecked(ChunkStatus.FULL.getParent());
        return completableFuture.thenApplyAsync((either) -> {
            ChunkStatus chunkStatus = ChunkHolder.getStatus(chunkHolder.getTicketLevel());
            return !chunkStatus.isOrAfter(ChunkStatus.FULL) ? ChunkHolder.UNLOADED_CHUNK : either.mapLeft((chunkAccess) -> {
                ChunkPos chunkPos = chunkHolder.getPos();
                ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
                LevelChunk levelChunk2;
                if (protoChunk instanceof ImposterProtoChunk) {
                    levelChunk2 = ((ImposterProtoChunk)protoChunk).getWrapped();
                } else {
                    levelChunk2 = new LevelChunk(this.level, protoChunk, (levelChunk) -> {
                        postLoadProtoChunk(this.level, protoChunk.getEntities());
                    });
                    chunkHolder.replaceProtoChunk(new ImposterProtoChunk(levelChunk2, false));
                }

                levelChunk2.setFullStatus(() -> {
                    return ChunkHolder.getFullChunkStatus(chunkHolder.getTicketLevel());
                });
                levelChunk2.runPostLoad();
                if (this.entitiesInLevel.add(chunkPos.toLong())) {
                    levelChunk2.setLoaded(true);
                    levelChunk2.registerAllBlockEntitiesAfterLevelLoad();
                    levelChunk2.registerTickContainerInLevel(this.level);
                }

                return levelChunk2;
            });
        }, (runnable) -> {
            ProcessorHandle var10000 = this.mainThreadMailbox;
            long var10002 = chunkHolder.getPos().toLong();
            Objects.requireNonNull(chunkHolder);
            var10000.tell(ChunkTaskPriorityQueueSorter.message(runnable, var10002, chunkHolder::getTicketLevel));
        });
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> prepareTickingChunk(ChunkHolder chunkHolder) {
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> completableFuture = this.getChunkRangeFuture(chunkHolder, 1, (i) -> {
            return ChunkStatus.FULL;
        });
        CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> completableFuture2 = completableFuture.thenApplyAsync((either) -> {
            return either.mapLeft((list) -> {
                return (LevelChunk)list.get(list.size() / 2);
            });
        }, (runnable) -> {
            this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable));
        }).thenApplyAsync((either) -> {
            return either.ifLeft((levelChunk) -> {
                levelChunk.postProcessGeneration();
                this.level.startTickingChunk(levelChunk);
            });
        }, this.mainThreadExecutor);
        completableFuture2.thenAcceptAsync((either) -> {
            either.ifLeft((levelChunk) -> {
                this.tickingGenerated.getAndIncrement();
                MutableObject<ClientboundLevelChunkWithLightPacket> mutableObject = new MutableObject();
                this.getPlayers(chunkHolder.getPos(), false).forEach((serverPlayer) -> {
                    this.playerLoadedChunk(serverPlayer, mutableObject, levelChunk);
                });
            });
        }, (runnable) -> {
            this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable));
        });
        return completableFuture2;
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> prepareAccessibleChunk(ChunkHolder chunkHolder) {
        return this.getChunkRangeFuture(chunkHolder, 1, ChunkStatus::getStatusAroundFullChunk).thenApplyAsync((either) -> {
            return either.mapLeft((list) -> {
                LevelChunk levelChunk = (LevelChunk)list.get(list.size() / 2);
                return levelChunk;
            });
        }, (runnable) -> {
            this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable));
        });
    }

    public int getTickingGenerated() {
        return this.tickingGenerated.get();
    }

    private boolean saveChunkIfNeeded(ChunkHolder chunkHolder) {
        if (!chunkHolder.wasAccessibleSinceLastSave()) {
            return false;
        } else {
            ChunkAccess chunkAccess = (ChunkAccess)chunkHolder.getChunkToSave().getNow((Object)null);
            if (!(chunkAccess instanceof ImposterProtoChunk) && !(chunkAccess instanceof LevelChunk)) {
                return false;
            } else {
                long l = chunkAccess.getPos().toLong();
                long m = this.chunkSaveCooldowns.getOrDefault(l, -1L);
                long n = System.currentTimeMillis();
                if (n < m) {
                    return false;
                } else {
                    boolean bl = this.save(chunkAccess);
                    chunkHolder.refreshAccessibility();
                    if (bl) {
                        this.chunkSaveCooldowns.put(l, n + 10000L);
                    }

                    return bl;
                }
            }
        }
    }

    private boolean save(ChunkAccess chunkAccess) {
        this.poiManager.flush(chunkAccess.getPos());
        if (!chunkAccess.isUnsaved()) {
            return false;
        } else {
            chunkAccess.setUnsaved(false);
            ChunkPos chunkPos = chunkAccess.getPos();

            try {
                ChunkStatus chunkStatus = chunkAccess.getStatus();
                if (chunkStatus.getChunkType() != ChunkStatus.ChunkType.LEVELCHUNK) {
                    if (this.isExistingChunkFull(chunkPos)) {
                        return false;
                    }

                    if (chunkStatus == ChunkStatus.EMPTY && chunkAccess.getAllStarts().values().stream().noneMatch(StructureStart::isValid)) {
                        return false;
                    }
                }

                this.level.getProfiler().incrementCounter("chunkSave");
                CompoundTag compoundTag = ChunkSerializer.write(this.level, chunkAccess);
                this.write(chunkPos, compoundTag);
                this.markPosition(chunkPos, chunkStatus.getChunkType());
                return true;
            } catch (Exception var5) {
                LOGGER.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, var5);
                return false;
            }
        }
    }

    private boolean isExistingChunkFull(ChunkPos chunkPos) {
        byte b = this.chunkTypeCache.get(chunkPos.toLong());
        if (b != 0) {
            return b == 1;
        } else {
            CompoundTag compoundTag2;
            try {
                compoundTag2 = (CompoundTag)((Optional)this.readChunk(chunkPos).join()).orElse((Object)null);
                if (compoundTag2 == null) {
                    this.markPositionReplaceable(chunkPos);
                    return false;
                }
            } catch (Exception var5) {
                LOGGER.error((String)"Failed to read chunk {}", (Object)chunkPos, (Object)var5);
                this.markPositionReplaceable(chunkPos);
                return false;
            }

            ChunkStatus.ChunkType chunkType = ChunkSerializer.getChunkTypeFromTag(compoundTag2);
            return this.markPosition(chunkPos, chunkType) == 1;
        }
    }

    protected void setViewDistance(int i) {
        int j = Mth.clamp(i + 1, 3, 33);
        if (j != this.viewDistance) {
            int k = this.viewDistance;
            this.viewDistance = j;
            this.distanceManager.updatePlayerTickets(this.viewDistance + 1);
            ObjectIterator var4 = this.updatingChunkMap.values().iterator();

            while(var4.hasNext()) {
                ChunkHolder chunkHolder = (ChunkHolder)var4.next();
                ChunkPos chunkPos = chunkHolder.getPos();
                MutableObject<ClientboundLevelChunkWithLightPacket> mutableObject = new MutableObject();
                this.getPlayers(chunkPos, false).forEach((serverPlayer) -> {
                    SectionPos sectionPos = serverPlayer.getLastSectionPos();
                    boolean bl = isChunkInRange(chunkPos.x, chunkPos.z, sectionPos.x(), sectionPos.z(), k);
                    boolean bl2 = isChunkInRange(chunkPos.x, chunkPos.z, sectionPos.x(), sectionPos.z(), this.viewDistance);
                    this.updateChunkTracking(serverPlayer, chunkPos, mutableObject, bl, bl2);
                });
            }
        }

    }

    protected void updateChunkTracking(ServerPlayer serverPlayer, ChunkPos chunkPos, MutableObject<ClientboundLevelChunkWithLightPacket> mutableObject, boolean bl, boolean bl2) {
        if (serverPlayer.level == this.level) {
            if (bl2 && !bl) {
                ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(chunkPos.toLong());
                if (chunkHolder != null) {
                    LevelChunk levelChunk = chunkHolder.getTickingChunk();
                    if (levelChunk != null) {
                        this.playerLoadedChunk(serverPlayer, mutableObject, levelChunk);
                    }

                    DebugPackets.sendPoiPacketsForChunk(this.level, chunkPos);
                }
            }

            if (!bl2 && bl) {
                serverPlayer.untrackChunk(chunkPos);
            }

        }
    }

    public int size() {
        return this.visibleChunkMap.size();
    }

    public net.minecraft.server.level.DistanceManager getDistanceManager() {
        return this.distanceManager;
    }

    protected Iterable<ChunkHolder> getChunks() {
        return Iterables.unmodifiableIterable((Iterable)this.visibleChunkMap.values());
    }

    void dumpChunks(Writer writer) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("z").addColumn("level").addColumn("in_memory").addColumn("status").addColumn("full_status").addColumn("accessible_ready").addColumn("ticking_ready").addColumn("entity_ticking_ready").addColumn("ticket").addColumn("spawning").addColumn("block_entity_count").addColumn("ticking_ticket").addColumn("ticking_level").addColumn("block_ticks").addColumn("fluid_ticks").build(writer);
        TickingTracker tickingTracker = this.distanceManager.tickingTracker();
        ObjectBidirectionalIterator var4 = this.visibleChunkMap.long2ObjectEntrySet().iterator();

        while(var4.hasNext()) {
            Long2ObjectMap.Entry<ChunkHolder> entry = (Long2ObjectMap.Entry)var4.next();
            long l = entry.getLongKey();
            ChunkPos chunkPos = new ChunkPos(l);
            ChunkHolder chunkHolder = (ChunkHolder)entry.getValue();
            Optional<ChunkAccess> optional = Optional.ofNullable(chunkHolder.getLastAvailable());
            Optional<LevelChunk> optional2 = optional.flatMap((chunkAccess) -> {
                return chunkAccess instanceof LevelChunk ? Optional.of((LevelChunk)chunkAccess) : Optional.empty();
            });
            csvOutput.writeRow(chunkPos.x, chunkPos.z, chunkHolder.getTicketLevel(), optional.isPresent(), optional.map(ChunkAccess::getStatus).orElse((Object)null), optional2.map(LevelChunk::getFullStatus).orElse((Object)null), printFuture(chunkHolder.getFullChunkFuture()), printFuture(chunkHolder.getTickingChunkFuture()), printFuture(chunkHolder.getEntityTickingChunkFuture()), this.distanceManager.getTicketDebugString(l), this.anyPlayerCloseEnoughForSpawning(chunkPos), optional2.map((levelChunk) -> {
                return levelChunk.getBlockEntities().size();
            }).orElse(0), tickingTracker.getTicketDebugString(l), tickingTracker.getLevel(l), optional2.map((levelChunk) -> {
                return levelChunk.getBlockTicks().count();
            }).orElse(0), optional2.map((levelChunk) -> {
                return levelChunk.getFluidTicks().count();
            }).orElse(0));
        }

    }

    private static String printFuture(CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> completableFuture) {
        try {
            Either<LevelChunk, ChunkHolder.ChunkLoadingFailure> either = (Either)completableFuture.getNow((Object)null);
            return either != null ? (String)either.map((levelChunk) -> {
                return "done";
            }, (chunkLoadingFailure) -> {
                return "unloaded";
            }) : "not completed";
        } catch (CompletionException var2) {
            return "failed " + var2.getCause().getMessage();
        } catch (CancellationException var3) {
            return "cancelled";
        }
    }

    private CompletableFuture<Optional<CompoundTag>> readChunk(ChunkPos chunkPos) {
        return this.read(chunkPos).thenApplyAsync((optional) -> {
            return optional.map(this::upgradeChunkTag);
        }, Util.backgroundExecutor());
    }

    private CompoundTag upgradeChunkTag(CompoundTag compoundTag) {
        return this.upgradeChunkTag(this.level.dimension(), this.overworldDataStorage, compoundTag, this.generator.getTypeNameForDataFixer());
    }

    boolean anyPlayerCloseEnoughForSpawning(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        if (!this.distanceManager.hasPlayersNearby(l)) {
            return false;
        } else {
            Iterator var4 = this.playerMap.getPlayers(l).iterator();

            ServerPlayer serverPlayer;
            do {
                if (!var4.hasNext()) {
                    return false;
                }

                serverPlayer = (ServerPlayer)var4.next();
            } while(!this.playerIsCloseEnoughForSpawning(serverPlayer, chunkPos));

            return true;
        }
    }

    public List<ServerPlayer> getPlayersCloseForSpawning(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        if (!this.distanceManager.hasPlayersNearby(l)) {
            return List.of();
        } else {
            ImmutableList.Builder<ServerPlayer> builder = ImmutableList.builder();
            Iterator var5 = this.playerMap.getPlayers(l).iterator();

            while(var5.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var5.next();
                if (this.playerIsCloseEnoughForSpawning(serverPlayer, chunkPos)) {
                    builder.add((Object)serverPlayer);
                }
            }

            return builder.build();
        }
    }

    private boolean playerIsCloseEnoughForSpawning(ServerPlayer serverPlayer, ChunkPos chunkPos) {
        if (serverPlayer.isSpectator()) {
            return false;
        } else {
            double d = euclideanDistanceSquared(chunkPos, serverPlayer);
            return d < 16384.0;
        }
    }

    private boolean skipPlayer(ServerPlayer serverPlayer) {
        return serverPlayer.isSpectator() && !this.level.getGameRules().getBoolean(GameRules.RULE_SPECTATORSGENERATECHUNKS);
    }

    void updatePlayerStatus(ServerPlayer serverPlayer, boolean bl) {
        boolean bl2 = this.skipPlayer(serverPlayer);
        boolean bl3 = this.playerMap.ignoredOrUnknown(serverPlayer);
        int i = SectionPos.blockToSectionCoord(serverPlayer.getBlockX());
        int j = SectionPos.blockToSectionCoord(serverPlayer.getBlockZ());
        if (bl) {
            this.playerMap.addPlayer(ChunkPos.asLong(i, j), serverPlayer, bl2);
            this.updatePlayerPos(serverPlayer);
            if (!bl2) {
                this.distanceManager.addPlayer(SectionPos.of((EntityAccess)serverPlayer), serverPlayer);
            }
        } else {
            SectionPos sectionPos = serverPlayer.getLastSectionPos();
            this.playerMap.removePlayer(sectionPos.chunk().toLong(), serverPlayer);
            if (!bl3) {
                this.distanceManager.removePlayer(sectionPos, serverPlayer);
            }
        }

        for(int k = i - this.viewDistance - 1; k <= i + this.viewDistance + 1; ++k) {
            for(int l = j - this.viewDistance - 1; l <= j + this.viewDistance + 1; ++l) {
                if (isChunkInRange(k, l, i, j, this.viewDistance)) {
                    ChunkPos chunkPos = new ChunkPos(k, l);
                    this.updateChunkTracking(serverPlayer, chunkPos, new MutableObject(), !bl, bl);
                }
            }
        }

    }

    private SectionPos updatePlayerPos(ServerPlayer serverPlayer) {
        SectionPos sectionPos = SectionPos.of((EntityAccess)serverPlayer);
        serverPlayer.setLastSectionPos(sectionPos);
        serverPlayer.connection.send(new ClientboundSetChunkCacheCenterPacket(sectionPos.x(), sectionPos.z()));
        return sectionPos;
    }

    public void move(ServerPlayer serverPlayer) {
        ObjectIterator var2 = this.entityMap.values().iterator();

        while(var2.hasNext()) {
            TrackedEntity trackedEntity = (TrackedEntity)var2.next();
            if (trackedEntity.entity == serverPlayer) {
                trackedEntity.updatePlayers(this.level.players());
            } else {
                trackedEntity.updatePlayer(serverPlayer);
            }
        }

        int i = SectionPos.blockToSectionCoord(serverPlayer.getBlockX());
        int j = SectionPos.blockToSectionCoord(serverPlayer.getBlockZ());
        SectionPos sectionPos = serverPlayer.getLastSectionPos();
        SectionPos sectionPos2 = SectionPos.of((EntityAccess)serverPlayer);
        long l = sectionPos.chunk().toLong();
        long m = sectionPos2.chunk().toLong();
        boolean bl = this.playerMap.ignored(serverPlayer);
        boolean bl2 = this.skipPlayer(serverPlayer);
        boolean bl3 = sectionPos.asLong() != sectionPos2.asLong();
        if (bl3 || bl != bl2) {
            this.updatePlayerPos(serverPlayer);
            if (!bl) {
                this.distanceManager.removePlayer(sectionPos, serverPlayer);
            }

            if (!bl2) {
                this.distanceManager.addPlayer(sectionPos2, serverPlayer);
            }

            if (!bl && bl2) {
                this.playerMap.ignorePlayer(serverPlayer);
            }

            if (bl && !bl2) {
                this.playerMap.unIgnorePlayer(serverPlayer);
            }

            if (l != m) {
                this.playerMap.updatePlayer(l, m, serverPlayer);
            }
        }

        int k = sectionPos.x();
        int n = sectionPos.z();
        int w;
        int x;
        if (Math.abs(k - i) <= this.viewDistance * 2 && Math.abs(n - j) <= this.viewDistance * 2) {
            w = Math.min(i, k) - this.viewDistance - 1;
            x = Math.min(j, n) - this.viewDistance - 1;
            int q = Math.max(i, k) + this.viewDistance + 1;
            int r = Math.max(j, n) + this.viewDistance + 1;

            for(int s = w; s <= q; ++s) {
                for(int t = x; t <= r; ++t) {
                    boolean bl4 = isChunkInRange(s, t, k, n, this.viewDistance);
                    boolean bl5 = isChunkInRange(s, t, i, j, this.viewDistance);
                    this.updateChunkTracking(serverPlayer, new ChunkPos(s, t), new MutableObject(), bl4, bl5);
                }
            }
        } else {
            boolean bl8;
            boolean bl9;
            for(w = k - this.viewDistance - 1; w <= k + this.viewDistance + 1; ++w) {
                for(x = n - this.viewDistance - 1; x <= n + this.viewDistance + 1; ++x) {
                    if (isChunkInRange(w, x, k, n, this.viewDistance)) {
                        bl8 = true;
                        bl9 = false;
                        this.updateChunkTracking(serverPlayer, new ChunkPos(w, x), new MutableObject(), true, false);
                    }
                }
            }

            for(w = i - this.viewDistance - 1; w <= i + this.viewDistance + 1; ++w) {
                for(x = j - this.viewDistance - 1; x <= j + this.viewDistance + 1; ++x) {
                    if (isChunkInRange(w, x, i, j, this.viewDistance)) {
                        bl8 = false;
                        bl9 = true;
                        this.updateChunkTracking(serverPlayer, new ChunkPos(w, x), new MutableObject(), false, true);
                    }
                }
            }
        }

    }

    public List<ServerPlayer> getPlayers(ChunkPos chunkPos, boolean bl) {
        Set<ServerPlayer> set = this.playerMap.getPlayers(chunkPos.toLong());
        ImmutableList.Builder<ServerPlayer> builder = ImmutableList.builder();
        Iterator var5 = set.iterator();

        while(true) {
            ServerPlayer serverPlayer;
            SectionPos sectionPos;
            do {
                if (!var5.hasNext()) {
                    return builder.build();
                }

                serverPlayer = (ServerPlayer)var5.next();
                sectionPos = serverPlayer.getLastSectionPos();
            } while((!bl || !isChunkOnRangeBorder(chunkPos.x, chunkPos.z, sectionPos.x(), sectionPos.z(), this.viewDistance)) && (bl || !isChunkInRange(chunkPos.x, chunkPos.z, sectionPos.x(), sectionPos.z(), this.viewDistance)));

            builder.add((Object)serverPlayer);
        }
    }

    protected void addEntity(Entity entity) {
        if (!(entity instanceof EnderDragonPart)) {
            EntityType<?> entityType = entity.getType();
            int i = entityType.clientTrackingRange() * 16;
            if (i != 0) {
                int j = entityType.updateInterval();
                if (this.entityMap.containsKey(entity.getId())) {
                    throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Entity is already tracked!"));
                } else {
                    TrackedEntity trackedEntity = new TrackedEntity(entity, i, j, entityType.trackDeltas());
                    this.entityMap.put(entity.getId(), trackedEntity);
                    trackedEntity.updatePlayers(this.level.players());
                    if (entity instanceof ServerPlayer) {
                        ServerPlayer serverPlayer = (ServerPlayer)entity;
                        this.updatePlayerStatus(serverPlayer, true);
                        ObjectIterator var7 = this.entityMap.values().iterator();

                        while(var7.hasNext()) {
                            TrackedEntity trackedEntity2 = (TrackedEntity)var7.next();
                            if (trackedEntity2.entity != serverPlayer) {
                                trackedEntity2.updatePlayer(serverPlayer);
                            }
                        }
                    }

                }
            }
        }
    }

    protected void removeEntity(Entity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            this.updatePlayerStatus(serverPlayer, false);
            ObjectIterator var3 = this.entityMap.values().iterator();

            while(var3.hasNext()) {
                TrackedEntity trackedEntity = (TrackedEntity)var3.next();
                trackedEntity.removePlayer(serverPlayer);
            }
        }

        TrackedEntity trackedEntity2 = (TrackedEntity)this.entityMap.remove(entity.getId());
        if (trackedEntity2 != null) {
            trackedEntity2.broadcastRemoved();
        }

    }

    protected void tick() {
        List<ServerPlayer> list = Lists.newArrayList();
        List<ServerPlayer> list2 = this.level.players();
        ObjectIterator var3 = this.entityMap.values().iterator();

        TrackedEntity trackedEntity2;
        while(var3.hasNext()) {
            trackedEntity2 = (TrackedEntity)var3.next();
            SectionPos sectionPos = trackedEntity2.lastSectionPos;
            SectionPos sectionPos2 = SectionPos.of((EntityAccess)trackedEntity2.entity);
            boolean bl = !Objects.equals(sectionPos, sectionPos2);
            if (bl) {
                trackedEntity2.updatePlayers(list2);
                Entity entity = trackedEntity2.entity;
                if (entity instanceof ServerPlayer) {
                    list.add((ServerPlayer)entity);
                }

                trackedEntity2.lastSectionPos = sectionPos2;
            }

            if (bl || this.distanceManager.inEntityTickingRange(sectionPos2.chunk().toLong())) {
                trackedEntity2.serverEntity.sendChanges();
            }
        }

        if (!list.isEmpty()) {
            var3 = this.entityMap.values().iterator();

            while(var3.hasNext()) {
                trackedEntity2 = (TrackedEntity)var3.next();
                trackedEntity2.updatePlayers(list);
            }
        }

    }

    public void broadcast(Entity entity, Packet<?> packet) {
        TrackedEntity trackedEntity = (TrackedEntity)this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.broadcast(packet);
        }

    }

    protected void broadcastAndSend(Entity entity, Packet<?> packet) {
        TrackedEntity trackedEntity = (TrackedEntity)this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.broadcastAndSend(packet);
        }

    }

    public void resendBiomesForChunks(List<ChunkAccess> list) {
        Map<ServerPlayer, List<LevelChunk>> map = new HashMap();
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            ChunkAccess chunkAccess = (ChunkAccess)var3.next();
            ChunkPos chunkPos = chunkAccess.getPos();
            LevelChunk levelChunk3;
            if (chunkAccess instanceof LevelChunk levelChunk) {
                levelChunk3 = levelChunk;
            } else {
                levelChunk3 = this.level.getChunk(chunkPos.x, chunkPos.z);
            }

            Iterator var9 = this.getPlayers(chunkPos, false).iterator();

            while(var9.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var9.next();
                ((List)map.computeIfAbsent(serverPlayer, (serverPlayerx) -> {
                    return new ArrayList();
                })).add(levelChunk3);
            }
        }

        map.forEach((serverPlayerx, listx) -> {
            serverPlayerx.connection.send(ClientboundChunksBiomesPacket.forChunks(listx));
        });
    }

    private void playerLoadedChunk(ServerPlayer serverPlayer, MutableObject<ClientboundLevelChunkWithLightPacket> mutableObject, LevelChunk levelChunk) {
        if (mutableObject.getValue() == null) {
            mutableObject.setValue(new ClientboundLevelChunkWithLightPacket(levelChunk, this.lightEngine, (BitSet)null, (BitSet)null, true));
        }

        serverPlayer.trackChunk(levelChunk.getPos(), (Packet)mutableObject.getValue());
        DebugPackets.sendPoiPacketsForChunk(this.level, levelChunk.getPos());
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();
        ObjectIterator var6 = this.entityMap.values().iterator();

        while(var6.hasNext()) {
            TrackedEntity trackedEntity = (TrackedEntity)var6.next();
            Entity entity = trackedEntity.entity;
            if (entity != serverPlayer && entity.chunkPosition().equals(levelChunk.getPos())) {
                trackedEntity.updatePlayer(serverPlayer);
                if (entity instanceof Mob && ((Mob)entity).getLeashHolder() != null) {
                    list.add(entity);
                }

                if (!entity.getPassengers().isEmpty()) {
                    list2.add(entity);
                }
            }
        }

        Iterator var9;
        Entity entity3;
        if (!list.isEmpty()) {
            var9 = list.iterator();

            while(var9.hasNext()) {
                entity3 = (Entity)var9.next();
                serverPlayer.connection.send(new ClientboundSetEntityLinkPacket(entity3, ((Mob)entity3).getLeashHolder()));
            }
        }

        if (!list2.isEmpty()) {
            var9 = list2.iterator();

            while(var9.hasNext()) {
                entity3 = (Entity)var9.next();
                serverPlayer.connection.send(new ClientboundSetPassengersPacket(entity3));
            }
        }

    }

    protected PoiManager getPoiManager() {
        return this.poiManager;
    }

    public String getStorageName() {
        return this.storageName;
    }

    void onFullChunkStatusChange(ChunkPos chunkPos, ChunkHolder.FullChunkStatus fullChunkStatus) {
        this.chunkStatusListener.onChunkStatusChange(chunkPos, fullChunkStatus);
    }

    class DistanceManager extends net.minecraft.server.level.DistanceManager {
        protected DistanceManager(Executor executor, Executor executor2) {
            super(executor, executor2);
        }

        protected boolean isChunkToRemove(long l) {
            return ChunkMap.this.toDrop.contains(l);
        }

        @Nullable
        protected ChunkHolder getChunk(long l) {
            return ChunkMap.this.getUpdatingChunkIfPresent(l);
        }

        @Nullable
        protected ChunkHolder updateChunkScheduling(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
            return ChunkMap.this.updateChunkScheduling(l, i, chunkHolder, j);
        }
    }

    class TrackedEntity {
        final ServerEntity serverEntity;
        final Entity entity;
        private final int range;
        SectionPos lastSectionPos;
        private final Set<ServerPlayerConnection> seenBy = Sets.newIdentityHashSet();

        public TrackedEntity(Entity entity, int i, int j, boolean bl) {
            this.serverEntity = new ServerEntity(ChunkMap.this.level, entity, j, bl, this::broadcast);
            this.entity = entity;
            this.range = i;
            this.lastSectionPos = SectionPos.of((EntityAccess)entity);
        }

        public boolean equals(Object object) {
            if (object instanceof TrackedEntity) {
                return ((TrackedEntity)object).entity.getId() == this.entity.getId();
            } else {
                return false;
            }
        }

        public int hashCode() {
            return this.entity.getId();
        }

        public void broadcast(Packet<?> packet) {
            Iterator var2 = this.seenBy.iterator();

            while(var2.hasNext()) {
                ServerPlayerConnection serverPlayerConnection = (ServerPlayerConnection)var2.next();
                serverPlayerConnection.send(packet);
            }

        }

        public void broadcastAndSend(Packet<?> packet) {
            this.broadcast(packet);
            if (this.entity instanceof ServerPlayer) {
                ((ServerPlayer)this.entity).connection.send(packet);
            }

        }

        public void broadcastRemoved() {
            Iterator var1 = this.seenBy.iterator();

            while(var1.hasNext()) {
                ServerPlayerConnection serverPlayerConnection = (ServerPlayerConnection)var1.next();
                this.serverEntity.removePairing(serverPlayerConnection.getPlayer());
            }

        }

        public void removePlayer(ServerPlayer serverPlayer) {
            if (this.seenBy.remove(serverPlayer.connection)) {
                this.serverEntity.removePairing(serverPlayer);
            }

        }

        public void updatePlayer(ServerPlayer serverPlayer) {
            if (serverPlayer != this.entity) {
                Vec3 vec3 = serverPlayer.position().subtract(this.entity.position());
                double d = (double)Math.min(this.getEffectiveRange(), (ChunkMap.this.viewDistance - 1) * 16);
                double e = vec3.x * vec3.x + vec3.z * vec3.z;
                double f = d * d;
                boolean bl = e <= f && this.entity.broadcastToPlayer(serverPlayer);
                if (bl) {
                    if (this.seenBy.add(serverPlayer.connection)) {
                        this.serverEntity.addPairing(serverPlayer);
                    }
                } else if (this.seenBy.remove(serverPlayer.connection)) {
                    this.serverEntity.removePairing(serverPlayer);
                }

            }
        }

        private int scaledRange(int i) {
            return ChunkMap.this.level.getServer().getScaledTrackingDistance(i);
        }

        private int getEffectiveRange() {
            int i = this.range;
            Iterator var2 = this.entity.getIndirectPassengers().iterator();

            while(var2.hasNext()) {
                Entity entity = (Entity)var2.next();
                int j = entity.getType().clientTrackingRange() * 16;
                if (j > i) {
                    i = j;
                }
            }

            return this.scaledRange(i);
        }

        public void updatePlayers(List<ServerPlayer> list) {
            Iterator var2 = list.iterator();

            while(var2.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var2.next();
                this.updatePlayer(serverPlayer);
            }

        }
    }
}

