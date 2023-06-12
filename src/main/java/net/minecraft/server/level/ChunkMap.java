package net.minecraft.server.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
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
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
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
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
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
    private static final int MIN_VIEW_DISTANCE = 2;
    public static final int MAX_VIEW_DISTANCE = 32;
    public static final int FORCED_TICKET_LEVEL = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
    /**
     * Chunks in memory. This should only ever be manipulated by the main thread.
     */
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> updatingChunkMap = new Long2ObjectLinkedOpenHashMap<>();
    /**
     * Same as {@link #loadedChunks}, but immutable for access from other threads. <em>This should never be mutated.</em>
     */
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> visibleChunkMap = this.updatingChunkMap.clone();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> pendingUnloads = new Long2ObjectLinkedOpenHashMap<>();
    /**
     * Chunk positions in this set have fully loaded and their TE's and entities are accessible from the world
     */
    private final LongSet entitiesInLevel = new LongOpenHashSet();
    final ServerLevel level;
    private final ThreadedLevelLightEngine lightEngine;
    private final BlockableEventLoop<Runnable> mainThreadExecutor;
    private ChunkGenerator generator;
    private final RandomState randomState;
    private final ChunkGeneratorStructureState chunkGeneratorState;
    private final Supplier<DimensionDataStorage> overworldDataStorage;
    private final PoiManager poiManager;
    /**
     * Chunks that have been requested to be unloaded, but haven't been unloaded yet.
     */
    final LongSet toDrop = new LongOpenHashSet();
    /**
     * True if changes have been made to {@link #loadedChunks} and thus a new copy of the collection has to be made into {@link #immutableLoadedChunks}.
     */
    private boolean modified;
    private final ChunkTaskPriorityQueueSorter queueSorter;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> worldgenMailbox;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> mainThreadMailbox;
    private final ChunkProgressListener progressListener;
    private final ChunkStatusUpdateListener chunkStatusListener;
    private final ChunkMap.DistanceManager distanceManager;
    private final AtomicInteger tickingGenerated = new AtomicInteger();
    private final StructureTemplateManager structureTemplateManager;
    private final String storageName;
    private final PlayerMap playerMap = new PlayerMap();
    private final Int2ObjectMap<ChunkMap.TrackedEntity> entityMap = new Int2ObjectOpenHashMap<>();
    private final Long2ByteMap chunkTypeCache = new Long2ByteOpenHashMap();
    private final Long2LongMap chunkSaveCooldowns = new Long2LongOpenHashMap();
    private final Queue<Runnable> unloadQueue = Queues.newConcurrentLinkedQueue();
    int viewDistance;

    public ChunkMap(
        ServerLevel level,
        LevelStorageSource.LevelStorageAccess levelStorageAccess,
        DataFixer fixerUpper,
        StructureTemplateManager structureManager,
        Executor dispatcher,
        BlockableEventLoop<Runnable> mainThreadExecutor,
        LightChunkGetter lightChunk,
        ChunkGenerator generator,
        ChunkProgressListener progressListener,
        ChunkStatusUpdateListener chunkStatusListener,
        Supplier<DimensionDataStorage> overworldDataStorage,
        int viewDistance,
        boolean sync
    ) {
        super(levelStorageAccess.getDimensionPath(level.dimension()).resolve("region"), fixerUpper, sync);
        this.structureTemplateManager = structureManager;
        Path path = levelStorageAccess.getDimensionPath(level.dimension());
        this.storageName = path.getFileName().toString();
        this.level = level;
        this.generator = generator;
        RegistryAccess registryAccess = level.registryAccess();
        long l = level.getSeed();
        if (generator instanceof NoiseBasedChunkGenerator noiseBasedChunkGenerator) {
            this.randomState = RandomState.create(noiseBasedChunkGenerator.generatorSettings().value(), registryAccess.lookupOrThrow(Registries.NOISE), l);
        } else {
            this.randomState = RandomState.create(NoiseGeneratorSettings.dummy(), registryAccess.lookupOrThrow(Registries.NOISE), l);
        }

        this.chunkGeneratorState = generator.createState(registryAccess.lookupOrThrow(Registries.STRUCTURE_SET), this.randomState, l);
        this.mainThreadExecutor = mainThreadExecutor;
        ProcessorMailbox<Runnable> processorMailbox = ProcessorMailbox.create(dispatcher, "worldgen");
        ProcessorHandle<Runnable> processorHandle = ProcessorHandle.of("main", mainThreadExecutor::tell);
        this.progressListener = progressListener;
        this.chunkStatusListener = chunkStatusListener;
        ProcessorMailbox<Runnable> processorMailbox2 = ProcessorMailbox.create(dispatcher, "light");
        this.queueSorter = new ChunkTaskPriorityQueueSorter(
            ImmutableList.of(processorMailbox, processorHandle, processorMailbox2), dispatcher, Integer.MAX_VALUE
        );
        this.worldgenMailbox = this.queueSorter.getProcessor(processorMailbox, false);
        this.mainThreadMailbox = this.queueSorter.getProcessor(processorHandle, false);
        this.lightEngine = new ThreadedLevelLightEngine(
            lightChunk, this, this.level.dimensionType().hasSkyLight(), processorMailbox2, this.queueSorter.getProcessor(processorMailbox2, false)
        );
        this.distanceManager = new ChunkMap.DistanceManager(dispatcher, mainThreadExecutor);
        this.overworldDataStorage = overworldDataStorage;
        this.poiManager = new PoiManager(path.resolve("poi"), fixerUpper, sync, registryAccess, level);
        this.setViewDistance(viewDistance);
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
        DataResult<ChunkGenerator> dataResult2 = dataResult.flatMap(jsonElement -> ChunkGenerator.CODEC.parse(JsonOps.INSTANCE, jsonElement));
        dataResult2.result().ifPresent(generator -> this.generator = generator);
    }

    /**
     * Returns the squared distance to the center of the chunk.
     */
    private static double euclideanDistanceSquared(ChunkPos chunkPos, Entity entity) {
        double d = SectionPos.sectionToBlockCoord(chunkPos.x, 8);
        double e = SectionPos.sectionToBlockCoord(chunkPos.z, 8);
        double f = d - entity.getX();
        double g = e - entity.getZ();
        return f * f + g * g;
    }

    public static boolean isChunkInRange(int x1, int z1, int x2, int z2, int maxDistance) {
        int i = Math.max(0, Math.abs(x1 - x2) - 1);
        int j = Math.max(0, Math.abs(z1 - z2) - 1);
        long l = Math.max(0, Math.max(i, j) - 1);
        long m = Math.min(i, j);
        long n = m * m + l * l;
        int k = maxDistance * maxDistance;
        return n < k;
    }

    private static boolean isChunkOnRangeBorder(int x1, int z1, int x2, int z2, int maxDistance) {
        return !isChunkInRange(x1, z1, x2, z2, maxDistance)
            ? false
            : !isChunkInRange(x1 + 1, z1 + 1, x2, z2, maxDistance)
                || !isChunkInRange(x1 - 1, z1 + 1, x2, z2, maxDistance)
                || !isChunkInRange(x1 + 1, z1 - 1, x2, z2, maxDistance)
                || !isChunkInRange(x1 - 1, z1 - 1, x2, z2, maxDistance);
    }

    protected ThreadedLevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    @Nullable
    protected ChunkHolder getUpdatingChunkIfPresent(long chunkPos) {
        return this.updatingChunkMap.get(chunkPos);
    }

    @Nullable
    protected ChunkHolder getVisibleChunkIfPresent(long chunkPos) {
        return this.visibleChunkMap.get(chunkPos);
    }

    protected IntSupplier getChunkQueueLevel(long chunkPos) {
        return () -> {
            ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(chunkPos);
            return chunkHolder == null
                ? ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1
                : Math.min(chunkHolder.getQueueLevel(), ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1);
        };
    }

    public String getChunkDebugData(ChunkPos pos) {
        ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(pos.toLong());
        if (chunkHolder == null) {
            return "null";
        }

        String string = chunkHolder.getTicketLevel() + "\n";
        ChunkStatus chunkStatus = chunkHolder.getLastAvailableStatus();
        ChunkAccess chunkAccess = chunkHolder.getLastAvailable();
        if (chunkStatus != null) {
            string = string + "St: §" + chunkStatus.getIndex() + chunkStatus + "§r\n";
        }

        if (chunkAccess != null) {
            string = string + "Ch: §" + chunkAccess.getStatus().getIndex() + chunkAccess.getStatus() + "§r\n";
        }

        FullChunkStatus fullChunkStatus = chunkHolder.getFullStatus();
        string = string + "§" + fullChunkStatus.ordinal() + fullChunkStatus;
        return string + "§r";
    }

    private CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> getChunkRangeFuture(
        ChunkHolder chunkHolder, int range, IntFunction<ChunkStatus> statusGetter
    ) {
        if (range == 0) {
            ChunkStatus chunkStatus = statusGetter.apply(0);
            return chunkHolder.getOrScheduleFuture(chunkStatus, this).thenApply(either -> either.mapLeft(List::of));
        }

        List<CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> list = new ArrayList<>();
        List<ChunkHolder> list2 = new ArrayList<>();
        ChunkPos chunkPos = chunkHolder.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;

        for (int k = -range; k <= range; k++) {
            for (int l = -range; l <= range; l++) {
                int m = Math.max(Math.abs(l), Math.abs(k));
                final ChunkPos chunkPos2 = new ChunkPos(i + l, j + k);
                long n = chunkPos2.toLong();
                ChunkHolder chunkHolder2 = this.getUpdatingChunkIfPresent(n);
                if (chunkHolder2 == null) {
                    return CompletableFuture.completedFuture(Either.right(new ChunkHolder.ChunkLoadingFailure() {
                        @Override
                        public String toString() {
                            return "Unloaded " + chunkPos2;
                        }
                    }));
                }

                ChunkStatus chunkStatus2 = statusGetter.apply(m);
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = chunkHolder2.getOrScheduleFuture(chunkStatus2, this);
                list2.add(chunkHolder2);
                list.add(completableFuture);
            }
        }

        CompletableFuture<List<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> completableFuture2 = Util.sequence(list);
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> completableFuture3 = completableFuture2.thenApply(listx -> {
            List<ChunkAccess> list2x = Lists.newArrayList();
            int l = 0;

            for (final Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> either : listx) {
                if (either == null) {
                    throw this.debugFuturesAndCreateReportedException(new IllegalStateException("At least one of the chunk futures were null"), "n/a");
                }

                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    final int mx = l;
                    return Either.right(new ChunkHolder.ChunkLoadingFailure() {
                        @Override
                        public String toString() {
                            return "Unloaded " + new ChunkPos(i + mx % (range * 2 + 1), j + mx / (range * 2 + 1)) + " " + either.right().get();
                        }
                    });
                }

                list2x.add(optional.get());
                l++;
            }

            return Either.left(list2x);
        });

        for (ChunkHolder chunkHolder3 : list2) {
            chunkHolder3.addSaveDependency("getChunkRangeFuture " + chunkPos + " " + range, completableFuture3);
        }

        return completableFuture3;
    }

    public ReportedException debugFuturesAndCreateReportedException(IllegalStateException exception, String details) {
        StringBuilder stringBuilder = new StringBuilder();
        Consumer<ChunkHolder> consumer = chunkHolder -> chunkHolder.getAllFutures()
            .forEach(
                pair -> {
                    ChunkStatus chunkStatus = pair.getFirst();
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = pair.getSecond();
                    if (completableFuture != null && completableFuture.isDone() && completableFuture.join() == null) {
                        stringBuilder.append(chunkHolder.getPos())
                            .append(" - status: ")
                            .append(chunkStatus)
                            .append(" future: ")
                            .append(completableFuture)
                            .append(System.lineSeparator());
                    }
                }
            );
        stringBuilder.append("Updating:").append(System.lineSeparator());
        this.updatingChunkMap.values().forEach(consumer);
        stringBuilder.append("Visible:").append(System.lineSeparator());
        this.visibleChunkMap.values().forEach(consumer);
        CrashReport crashReport = CrashReport.forThrowable(exception, "Chunk loading");
        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk loading");
        crashReportCategory.setDetail("Details", details);
        crashReportCategory.setDetail("Futures", stringBuilder);
        return new ReportedException(crashReport);
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> prepareEntityTickingChunk(ChunkHolder chunk) {
        return this.getChunkRangeFuture(chunk, 2, i -> ChunkStatus.FULL)
            .thenApplyAsync(either -> either.mapLeft(list -> (LevelChunk)list.get(list.size() / 2)), this.mainThreadExecutor);
    }

    /**
     * Sets level and loads/unloads chunk.
     * 
     * @param holder The {@link net.minecraft.server.level.ChunkHolder} of the chunk if it is loaded, and null otherwise.
     */
    @Nullable
    ChunkHolder updateChunkScheduling(long chunkPos, int newLevel, @Nullable ChunkHolder holder, int oldLevel) {
        if (!ChunkLevel.isLoaded(oldLevel) && !ChunkLevel.isLoaded(newLevel)) {
            return holder;
        }

        if (holder != null) {
            holder.setTicketLevel(newLevel);
        }

        if (holder != null) {
            if (!ChunkLevel.isLoaded(newLevel)) {
                this.toDrop.add(chunkPos);
            } else {
                this.toDrop.remove(chunkPos);
            }
        }

        if (ChunkLevel.isLoaded(newLevel) && holder == null) {
            holder = this.pendingUnloads.remove(chunkPos);
            if (holder != null) {
                holder.setTicketLevel(newLevel);
            } else {
                holder = new ChunkHolder(new ChunkPos(chunkPos), newLevel, this.level, this.lightEngine, this.queueSorter, this);
            }

            this.updatingChunkMap.put(chunkPos, holder);
            this.modified = true;
        }

        return holder;
    }

    @Override
    public void close() throws IOException {
        try {
            this.queueSorter.close();
            this.poiManager.close();
        } finally {
            super.close();
        }
    }

    protected void saveAllChunks(boolean flush) {
        if (flush) {
            List<ChunkHolder> list = this.visibleChunkMap
                .values()
                .stream()
                .filter(ChunkHolder::wasAccessibleSinceLastSave)
                .peek(ChunkHolder::refreshAccessibility)
                .collect(Collectors.toList());
            MutableBoolean mutableBoolean = new MutableBoolean();

            do {
                mutableBoolean.setFalse();
                list.stream()
                    .map(chunkHolder -> {
                        CompletableFuture<ChunkAccess> completableFuture;
                        do {
                            completableFuture = chunkHolder.getChunkToSave();
                            this.mainThreadExecutor.managedBlock(completableFuture::isDone);
                        } while (completableFuture != chunkHolder.getChunkToSave());

                        return completableFuture.join();
                    })
                    .filter(chunkAccess -> chunkAccess instanceof ImposterProtoChunk || chunkAccess instanceof LevelChunk)
                    .filter(this::save)
                    .forEach(chunkAccess -> mutableBoolean.setTrue());
            } while (mutableBoolean.isTrue());

            this.processUnloads(() -> true);
            this.flushWorker();
        } else {
            this.visibleChunkMap.values().forEach(this::saveChunkIfNeeded);
        }
    }

    protected void tick(BooleanSupplier hasMoreTime) {
        ProfilerFiller profilerFiller = this.level.getProfiler();
        profilerFiller.push("poi");
        this.poiManager.tick(hasMoreTime);
        profilerFiller.popPush("chunk_unload");
        if (!this.level.noSave()) {
            this.processUnloads(hasMoreTime);
        }

        profilerFiller.pop();
    }

    public boolean hasWork() {
        return this.lightEngine.hasLightWork()
            || !this.pendingUnloads.isEmpty()
            || !this.updatingChunkMap.isEmpty()
            || this.poiManager.hasWork()
            || !this.toDrop.isEmpty()
            || !this.unloadQueue.isEmpty()
            || this.queueSorter.hasWork()
            || this.distanceManager.hasTickets();
    }

    private void processUnloads(BooleanSupplier hasMoreTime) {
        LongIterator longIterator = this.toDrop.iterator();

        for (int i = 0; longIterator.hasNext() && (hasMoreTime.getAsBoolean() || i < 200 || this.toDrop.size() > 2000); longIterator.remove()) {
            long l = longIterator.nextLong();
            ChunkHolder chunkHolder = this.updatingChunkMap.remove(l);
            if (chunkHolder != null) {
                this.pendingUnloads.put(l, chunkHolder);
                this.modified = true;
                i++;
                this.scheduleUnload(l, chunkHolder);
            }
        }

        int j = Math.max(0, this.unloadQueue.size() - 2000);

        Runnable runnable;
        while ((hasMoreTime.getAsBoolean() || j > 0) && (runnable = this.unloadQueue.poll()) != null) {
            j--;
            runnable.run();
        }

        int k = 0;
        ObjectIterator<ChunkHolder> objectIterator = this.visibleChunkMap.values().iterator();

        while (k < 20 && hasMoreTime.getAsBoolean() && objectIterator.hasNext()) {
            if (this.saveChunkIfNeeded(objectIterator.next())) {
                k++;
            }
        }
    }

    private void scheduleUnload(long chunkPos, ChunkHolder chunkHolder) {
        CompletableFuture<ChunkAccess> completableFuture = chunkHolder.getChunkToSave();
        completableFuture.thenAcceptAsync(chunkAccess -> {
            CompletableFuture<ChunkAccess> completableFuture2 = chunkHolder.getChunkToSave();
            if (completableFuture2 != completableFuture) {
                this.scheduleUnload(chunkPos, chunkHolder);
            } else {
                if (this.pendingUnloads.remove(chunkPos, chunkHolder) && chunkAccess != null) {
                    if (chunkAccess instanceof LevelChunk) {
                        ((LevelChunk)chunkAccess).setLoaded(false);
                    }

                    this.save(chunkAccess);
                    if (this.entitiesInLevel.remove(chunkPos) && chunkAccess instanceof LevelChunk levelChunk) {
                        this.level.unload(levelChunk);
                    }

                    this.lightEngine.updateChunkStatus(chunkAccess.getPos());
                    this.lightEngine.tryScheduleUpdate();
                    this.progressListener.onStatusChange(chunkAccess.getPos(), null);
                    this.chunkSaveCooldowns.remove(chunkAccess.getPos().toLong());
                }
            }
        }, this.unloadQueue::add).whenComplete((void_, throwable) -> {
            if (throwable != null) {
                LOGGER.error("Failed to save chunk {}", chunkHolder.getPos(), throwable);
            }
        });
    }

    protected boolean promoteChunkMap() {
        if (!this.modified) {
            return false;
        }

        this.visibleChunkMap = this.updatingChunkMap.clone();
        this.modified = false;
        return true;
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> schedule(ChunkHolder holder, ChunkStatus status) {
        ChunkPos chunkPos = holder.getPos();
        if (status == ChunkStatus.EMPTY) {
            return this.scheduleChunkLoad(chunkPos);
        }

        if (status == ChunkStatus.LIGHT) {
            this.distanceManager.addTicket(TicketType.LIGHT, chunkPos, ChunkLevel.byStatus(ChunkStatus.LIGHT), chunkPos);
        }

        if (!status.hasLoadDependencies()) {
            Optional<ChunkAccess> optional = holder.getOrScheduleFuture(status.getParent(), this).getNow(ChunkHolder.UNLOADED_CHUNK).left();
            if (optional.isPresent() && optional.get().getStatus().isOrAfter(status)) {
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = status.load(
                    this.level, this.structureTemplateManager, this.lightEngine, chunkAccess -> this.protoChunkToFullChunk(holder), optional.get()
                );
                this.progressListener.onStatusChange(chunkPos, status);
                return completableFuture;
            }
        }

        return this.scheduleChunkGeneration(holder, status);
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> scheduleChunkLoad(ChunkPos chunkPos) {
        return this.readChunk(chunkPos).thenApply(optional -> optional.filter(compoundTag -> {
            boolean bl = isChunkDataValid(compoundTag);
            if (!bl) {
                LOGGER.error("Chunk file at {} is missing level data, skipping", chunkPos);
            }

            return bl;
        })).thenApplyAsync(optional -> {
            this.level.getProfiler().incrementCounter("chunkLoad");
            if (optional.isPresent()) {
                ChunkAccess chunkAccess = ChunkSerializer.read(this.level, this.poiManager, chunkPos, optional.get());
                this.markPosition(chunkPos, chunkAccess.getStatus().getChunkType());
                return Either.left(chunkAccess);
            } else {
                return Either.left(this.createEmptyChunk(chunkPos));
            }
        }, this.mainThreadExecutor).exceptionallyAsync(throwable -> this.handleChunkLoadFailure(throwable, chunkPos), this.mainThreadExecutor);
    }

    private static boolean isChunkDataValid(CompoundTag tag) {
        return tag.contains("Status", 8);
    }

    private Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> handleChunkLoadFailure(Throwable exception, ChunkPos chunkPos) {
        if (exception instanceof ReportedException reportedException) {
            Throwable throwable = reportedException.getCause();
            if (!(throwable instanceof IOException)) {
                this.markPositionReplaceable(chunkPos);
                throw reportedException;
            }

            LOGGER.error("Couldn't load chunk {}", chunkPos, throwable);
        } else if (exception instanceof IOException) {
            LOGGER.error("Couldn't load chunk {}", chunkPos, exception);
        }

        return Either.left(this.createEmptyChunk(chunkPos));
    }

    private ChunkAccess createEmptyChunk(ChunkPos chunkPos) {
        this.markPositionReplaceable(chunkPos);
        return new ProtoChunk(chunkPos, UpgradeData.EMPTY, this.level, this.level.registryAccess().registryOrThrow(Registries.BIOME), null);
    }

    private void markPositionReplaceable(ChunkPos chunkPos) {
        this.chunkTypeCache.put(chunkPos.toLong(), (byte)-1);
    }

    private byte markPosition(ChunkPos chunkPos, ChunkStatus.ChunkType chunkType) {
        return this.chunkTypeCache.put(chunkPos.toLong(), (byte)(chunkType == ChunkStatus.ChunkType.PROTOCHUNK ? -1 : 1));
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> scheduleChunkGeneration(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> completableFuture = this.getChunkRangeFuture(
            chunkHolder, chunkStatus.getRange(), i -> this.getDependencyStatus(chunkStatus, i)
        );
        this.level.getProfiler().incrementCounter(() -> "chunkGenerate " + chunkStatus);
        Executor executor = runnable -> this.worldgenMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable));
        return completableFuture.thenComposeAsync(
            either -> either.map(
                list -> {
                    try {
                        ChunkAccess chunkAccess = list.get(list.size() / 2);
                        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuturex;
                        if (chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                            completableFuturex = chunkStatus.load(
                                this.level,
                                this.structureTemplateManager,
                                this.lightEngine,
                                chunkAccessx -> this.protoChunkToFullChunk(chunkHolder),
                                chunkAccess
                            );
                        } else {
                            completableFuturex = chunkStatus.generate(
                                executor,
                                this.level,
                                this.generator,
                                this.structureTemplateManager,
                                this.lightEngine,
                                chunkAccessx -> this.protoChunkToFullChunk(chunkHolder),
                                (List<ChunkAccess>)list
                            );
                        }

                        this.progressListener.onStatusChange(chunkPos, chunkStatus);
                        return completableFuturex;
                    } catch (Exception exception) {
                        exception.getStackTrace();
                        CrashReport crashReport = CrashReport.forThrowable(exception, "Exception generating new chunk");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                        crashReportCategory.setDetail("Location", String.format(Locale.ROOT, "%d,%d", chunkPos.x, chunkPos.z));
                        crashReportCategory.setDetail("Position hash", ChunkPos.asLong(chunkPos.x, chunkPos.z));
                        crashReportCategory.setDetail("Generator", this.generator);
                        this.mainThreadExecutor.execute(() -> {
                            throw new ReportedException(crashReport);
                        });
                        throw new ReportedException(crashReport);
                    }
                },
                chunkLoadingFailure -> {
                    this.releaseLightTicket(chunkPos);
                    return CompletableFuture.completedFuture(Either.right(chunkLoadingFailure));
                }
            ),
            executor
        );
    }

    protected void releaseLightTicket(ChunkPos chunkPos) {
        this.mainThreadExecutor
            .tell(
                Util.name(
                    () -> this.distanceManager.removeTicket(TicketType.LIGHT, chunkPos, ChunkLevel.byStatus(ChunkStatus.LIGHT), chunkPos),
                    () -> "release light ticket " + chunkPos
                )
            );
    }

    private ChunkStatus getDependencyStatus(ChunkStatus chunkStatus, int i) {
        ChunkStatus chunkStatus2;
        if (i == 0) {
            chunkStatus2 = chunkStatus.getParent();
        } else {
            chunkStatus2 = ChunkStatus.getStatusAroundFullChunk(ChunkStatus.getDistance(chunkStatus) + i);
        }

        return chunkStatus2;
    }

    private static void postLoadProtoChunk(ServerLevel level, List<CompoundTag> tags) {
        if (!tags.isEmpty()) {
            level.addWorldGenChunkEntities(EntityType.loadEntitiesRecursive(tags, level));
        }
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> protoChunkToFullChunk(ChunkHolder holder) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = holder.getFutureIfPresentUnchecked(
            ChunkStatus.FULL.getParent()
        );
        return completableFuture.thenApplyAsync(either -> {
            ChunkStatus chunkStatus = ChunkLevel.generationStatus(holder.getTicketLevel());
            return !chunkStatus.isOrAfter(ChunkStatus.FULL) ? ChunkHolder.UNLOADED_CHUNK : either.mapLeft(chunkAccess -> {
                ChunkPos chunkPos = holder.getPos();
                ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
                LevelChunk levelChunk;
                if (protoChunk instanceof ImposterProtoChunk) {
                    levelChunk = ((ImposterProtoChunk)protoChunk).getWrapped();
                } else {
                    levelChunk = new LevelChunk(this.level, protoChunk, levelChunkx -> postLoadProtoChunk(this.level, protoChunk.getEntities()));
                    holder.replaceProtoChunk(new ImposterProtoChunk(levelChunk, false));
                }

                levelChunk.setFullStatus(() -> ChunkLevel.fullStatus(holder.getTicketLevel()));
                levelChunk.runPostLoad();
                if (this.entitiesInLevel.add(chunkPos.toLong())) {
                    levelChunk.setLoaded(true);
                    levelChunk.registerAllBlockEntitiesAfterLevelLoad();
                    levelChunk.registerTickContainerInLevel(this.level);
                }

                return levelChunk;
            });
        }, runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(runnable, holder.getPos().toLong(), holder::getTicketLevel)));
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> prepareTickingChunk(ChunkHolder holder) {
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> completableFuture = this.getChunkRangeFuture(
            holder, 1, i -> ChunkStatus.FULL
        );
        CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> completableFuture2 = completableFuture.<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>>thenApplyAsync(
                either -> either.mapLeft(list -> (LevelChunk)list.get(list.size() / 2)),
                runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(holder, runnable))
            )
            .thenApplyAsync(either -> either.ifLeft(levelChunk -> {
                levelChunk.postProcessGeneration();
                this.level.startTickingChunk(levelChunk);
            }), this.mainThreadExecutor);
        completableFuture2.handle((either, throwable) -> {
            this.tickingGenerated.getAndIncrement();
            return null;
        });
        completableFuture2.thenAcceptAsync(either -> either.ifLeft(levelChunk -> {
            MutableObject<ClientboundLevelChunkWithLightPacket> mutableObject = new MutableObject<>();
            this.getPlayers(holder.getPos(), false).forEach(serverPlayer -> this.playerLoadedChunk(serverPlayer, mutableObject, levelChunk));
        }), runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(holder, runnable)));
        return completableFuture2;
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> prepareAccessibleChunk(ChunkHolder holder) {
        return this.getChunkRangeFuture(holder, 1, ChunkStatus::getStatusAroundFullChunk)
            .thenApplyAsync(
                either -> either.mapLeft(list -> (LevelChunk)list.get(list.size() / 2)),
                runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(holder, runnable))
            );
    }

    public int getTickingGenerated() {
        return this.tickingGenerated.get();
    }

    private boolean saveChunkIfNeeded(ChunkHolder holder) {
        if (!holder.wasAccessibleSinceLastSave()) {
            return false;
        }

        ChunkAccess chunkAccess = holder.getChunkToSave().getNow(null);
        if (!(chunkAccess instanceof ImposterProtoChunk) && !(chunkAccess instanceof LevelChunk)) {
            return false;
        }

        long l = chunkAccess.getPos().toLong();
        long m = this.chunkSaveCooldowns.getOrDefault(l, -1L);
        long n = System.currentTimeMillis();
        if (n < m) {
            return false;
        }

        boolean bl = this.save(chunkAccess);
        holder.refreshAccessibility();
        if (bl) {
            this.chunkSaveCooldowns.put(l, n + 10000L);
        }

        return bl;
    }

    private boolean save(ChunkAccess chunk) {
        this.poiManager.flush(chunk.getPos());
        if (!chunk.isUnsaved()) {
            return false;
        }

        chunk.setUnsaved(false);
        ChunkPos chunkPos = chunk.getPos();

        try {
            ChunkStatus chunkStatus = chunk.getStatus();
            if (chunkStatus.getChunkType() != ChunkStatus.ChunkType.LEVELCHUNK) {
                if (this.isExistingChunkFull(chunkPos)) {
                    return false;
                }

                if (chunkStatus == ChunkStatus.EMPTY && chunk.getAllStarts().values().stream().noneMatch(StructureStart::isValid)) {
                    return false;
                }
            }

            this.level.getProfiler().incrementCounter("chunkSave");
            CompoundTag compoundTag = ChunkSerializer.write(this.level, chunk);
            this.write(chunkPos, compoundTag);
            this.markPosition(chunkPos, chunkStatus.getChunkType());
            return true;
        } catch (Exception exception) {
            LOGGER.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, exception);
            return false;
        }
    }

    private boolean isExistingChunkFull(ChunkPos chunkPos) {
        byte b = this.chunkTypeCache.get(chunkPos.toLong());
        if (b != 0) {
            return b == 1;
        }

        CompoundTag compoundTag;
        try {
            compoundTag = this.readChunk(chunkPos).join().orElse(null);
            if (compoundTag == null) {
                this.markPositionReplaceable(chunkPos);
                return false;
            }
        } catch (Exception exception) {
            LOGGER.error("Failed to read chunk {}", chunkPos, exception);
            this.markPositionReplaceable(chunkPos);
            return false;
        }

        ChunkStatus.ChunkType chunkType = ChunkSerializer.getChunkTypeFromTag(compoundTag);
        return this.markPosition(chunkPos, chunkType) == 1;
    }

    protected void setViewDistance(int viewDistance) {
        int i = Mth.clamp(viewDistance, 2, 32);
        if (i != this.viewDistance) {
            int j = this.viewDistance;
            this.viewDistance = i;
            this.distanceManager.updatePlayerTickets(this.viewDistance);

            for (ChunkHolder chunkHolder : this.updatingChunkMap.values()) {
                ChunkPos chunkPos = chunkHolder.getPos();
                MutableObject<ClientboundLevelChunkWithLightPacket> mutableObject = new MutableObject<>();
                this.getPlayers(chunkPos, false).forEach(serverPlayer -> {
                    SectionPos sectionPos = serverPlayer.getLastSectionPos();
                    boolean bl = isChunkInRange(chunkPos.x, chunkPos.z, sectionPos.x(), sectionPos.z(), j);
                    boolean bl2 = isChunkInRange(chunkPos.x, chunkPos.z, sectionPos.x(), sectionPos.z(), this.viewDistance);
                    this.updateChunkTracking(serverPlayer, chunkPos, mutableObject, bl, bl2);
                });
            }
        }
    }

    /**
     * Sends the chunk to the client, or tells it to unload it.
     */
    protected void updateChunkTracking(
        ServerPlayer player, ChunkPos chunkPos, MutableObject<ClientboundLevelChunkWithLightPacket> packetCache, boolean wasLoaded, boolean load
    ) {
        if (player.level() == this.level) {
            if (load && !wasLoaded) {
                ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(chunkPos.toLong());
                if (chunkHolder != null) {
                    LevelChunk levelChunk = chunkHolder.getTickingChunk();
                    if (levelChunk != null) {
                        this.playerLoadedChunk(player, packetCache, levelChunk);
                    }

                    DebugPackets.sendPoiPacketsForChunk(this.level, chunkPos);
                }
            }

            if (!load && wasLoaded) {
                player.untrackChunk(chunkPos);
            }
        }
    }

    public int size() {
        return this.visibleChunkMap.size();
    }

    public net.minecraft.server.level.DistanceManager getDistanceManager() {
        return this.distanceManager;
    }

    /**
     * Gets an unmodifiable iterable of all loaded chunks in the chunk manager
     */
    protected Iterable<ChunkHolder> getChunks() {
        return Iterables.unmodifiableIterable(this.visibleChunkMap.values());
    }

    void dumpChunks(Writer writer) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder()
            .addColumn("x")
            .addColumn("z")
            .addColumn("level")
            .addColumn("in_memory")
            .addColumn("status")
            .addColumn("full_status")
            .addColumn("accessible_ready")
            .addColumn("ticking_ready")
            .addColumn("entity_ticking_ready")
            .addColumn("ticket")
            .addColumn("spawning")
            .addColumn("block_entity_count")
            .addColumn("ticking_ticket")
            .addColumn("ticking_level")
            .addColumn("block_ticks")
            .addColumn("fluid_ticks")
            .build(writer);
        TickingTracker tickingTracker = this.distanceManager.tickingTracker();

        for (Entry<ChunkHolder> entry : this.visibleChunkMap.long2ObjectEntrySet()) {
            long l = entry.getLongKey();
            ChunkPos chunkPos = new ChunkPos(l);
            ChunkHolder chunkHolder = entry.getValue();
            Optional<ChunkAccess> optional = Optional.ofNullable(chunkHolder.getLastAvailable());
            Optional<LevelChunk> optional2 = optional.flatMap(
                chunkAccess -> chunkAccess instanceof LevelChunk ? Optional.of((LevelChunk)chunkAccess) : Optional.empty()
            );
            csvOutput.writeRow(
                chunkPos.x,
                chunkPos.z,
                chunkHolder.getTicketLevel(),
                optional.isPresent(),
                optional.map(ChunkAccess::getStatus).orElse(null),
                optional2.map(LevelChunk::getFullStatus).orElse(null),
                printFuture(chunkHolder.getFullChunkFuture()),
                printFuture(chunkHolder.getTickingChunkFuture()),
                printFuture(chunkHolder.getEntityTickingChunkFuture()),
                this.distanceManager.getTicketDebugString(l),
                this.anyPlayerCloseEnoughForSpawning(chunkPos),
                optional2.<Integer>map(levelChunk -> levelChunk.getBlockEntities().size()).orElse(0),
                tickingTracker.getTicketDebugString(l),
                tickingTracker.getLevel(l),
                optional2.<Integer>map(levelChunk -> levelChunk.getBlockTicks().count()).orElse(0),
                optional2.<Integer>map(levelChunk -> levelChunk.getFluidTicks().count()).orElse(0)
            );
        }
    }

    private static String printFuture(CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> future) {
        try {
            Either<LevelChunk, ChunkHolder.ChunkLoadingFailure> either = future.getNow(null);
            return either != null ? either.map(levelChunk -> "done", chunkLoadingFailure -> "unloaded") : "not completed";
        } catch (CompletionException completionException) {
            return "failed " + completionException.getCause().getMessage();
        } catch (CancellationException cancellationException) {
            return "cancelled";
        }
    }

    private CompletableFuture<Optional<CompoundTag>> readChunk(ChunkPos pos) {
        return this.read(pos).thenApplyAsync(optional -> optional.map(this::upgradeChunkTag), Util.backgroundExecutor());
    }

    private CompoundTag upgradeChunkTag(CompoundTag tag) {
        return this.upgradeChunkTag(this.level.dimension(), this.overworldDataStorage, tag, this.generator.getTypeNameForDataFixer());
    }

    boolean anyPlayerCloseEnoughForSpawning(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        if (!this.distanceManager.hasPlayersNearby(l)) {
            return false;
        }

        for (ServerPlayer serverPlayer : this.playerMap.getPlayers(l)) {
            if (this.playerIsCloseEnoughForSpawning(serverPlayer, chunkPos)) {
                return true;
            }
        }

        return false;
    }

    public List<ServerPlayer> getPlayersCloseForSpawning(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        if (!this.distanceManager.hasPlayersNearby(l)) {
            return List.of();
        }

        Builder<ServerPlayer> builder = ImmutableList.builder();

        for (ServerPlayer serverPlayer : this.playerMap.getPlayers(l)) {
            if (this.playerIsCloseEnoughForSpawning(serverPlayer, chunkPos)) {
                builder.add(serverPlayer);
            }
        }

        return builder.build();
    }

    private boolean playerIsCloseEnoughForSpawning(ServerPlayer player, ChunkPos chunkPos) {
        if (player.isSpectator()) {
            return false;
        }

        double d = euclideanDistanceSquared(chunkPos, player);
        return d < 16384.0;
    }

    private boolean skipPlayer(ServerPlayer player) {
        return player.isSpectator() && !this.level.getGameRules().getBoolean(GameRules.RULE_SPECTATORSGENERATECHUNKS);
    }

    void updatePlayerStatus(ServerPlayer player, boolean track) {
        boolean bl = this.skipPlayer(player);
        boolean bl2 = this.playerMap.ignoredOrUnknown(player);
        int i = SectionPos.blockToSectionCoord(player.getBlockX());
        int j = SectionPos.blockToSectionCoord(player.getBlockZ());
        if (track) {
            this.playerMap.addPlayer(ChunkPos.asLong(i, j), player, bl);
            this.updatePlayerPos(player);
            if (!bl) {
                this.distanceManager.addPlayer(SectionPos.of(player), player);
            }
        } else {
            SectionPos sectionPos = player.getLastSectionPos();
            this.playerMap.removePlayer(sectionPos.chunk().toLong(), player);
            if (!bl2) {
                this.distanceManager.removePlayer(sectionPos, player);
            }
        }

        for (int k = i - this.viewDistance - 1; k <= i + this.viewDistance + 1; k++) {
            for (int l = j - this.viewDistance - 1; l <= j + this.viewDistance + 1; l++) {
                if (isChunkInRange(k, l, i, j, this.viewDistance)) {
                    ChunkPos chunkPos = new ChunkPos(k, l);
                    this.updateChunkTracking(player, chunkPos, new MutableObject<>(), !track, track);
                }
            }
        }
    }

    private SectionPos updatePlayerPos(ServerPlayer player) {
        SectionPos sectionPos = SectionPos.of(player);
        player.setLastSectionPos(sectionPos);
        player.connection.send(new ClientboundSetChunkCacheCenterPacket(sectionPos.x(), sectionPos.z()));
        return sectionPos;
    }

    public void move(ServerPlayer player) {
        for (ChunkMap.TrackedEntity trackedEntity : this.entityMap.values()) {
            if (trackedEntity.entity == player) {
                trackedEntity.updatePlayers(this.level.players());
            } else {
                trackedEntity.updatePlayer(player);
            }
        }

        int i = SectionPos.blockToSectionCoord(player.getBlockX());
        int j = SectionPos.blockToSectionCoord(player.getBlockZ());
        SectionPos sectionPos = player.getLastSectionPos();
        SectionPos sectionPos2 = SectionPos.of(player);
        long l = sectionPos.chunk().toLong();
        long m = sectionPos2.chunk().toLong();
        boolean bl = this.playerMap.ignored(player);
        boolean bl2 = this.skipPlayer(player);
        boolean bl3 = sectionPos.asLong() != sectionPos2.asLong();
        if (bl3 || bl != bl2) {
            this.updatePlayerPos(player);
            if (!bl) {
                this.distanceManager.removePlayer(sectionPos, player);
            }

            if (!bl2) {
                this.distanceManager.addPlayer(sectionPos2, player);
            }

            if (!bl && bl2) {
                this.playerMap.ignorePlayer(player);
            }

            if (bl && !bl2) {
                this.playerMap.unIgnorePlayer(player);
            }

            if (l != m) {
                this.playerMap.updatePlayer(l, m, player);
            }
        }

        int k = sectionPos.x();
        int n = sectionPos.z();
        int o = this.viewDistance + 1;
        if (Math.abs(k - i) <= o * 2 && Math.abs(n - j) <= o * 2) {
            int p = Math.min(i, k) - o;
            int q = Math.min(j, n) - o;
            int r = Math.max(i, k) + o;
            int s = Math.max(j, n) + o;

            for (int t = p; t <= r; t++) {
                for (int u = q; u <= s; u++) {
                    boolean bl4 = isChunkInRange(t, u, k, n, this.viewDistance);
                    boolean bl5 = isChunkInRange(t, u, i, j, this.viewDistance);
                    this.updateChunkTracking(player, new ChunkPos(t, u), new MutableObject<>(), bl4, bl5);
                }
            }
        } else {
            for (int v = k - o; v <= k + o; v++) {
                for (int w = n - o; w <= n + o; w++) {
                    if (isChunkInRange(v, w, k, n, this.viewDistance)) {
                        boolean bl6 = true;
                        boolean bl7 = false;
                        this.updateChunkTracking(player, new ChunkPos(v, w), new MutableObject<>(), true, false);
                    }
                }
            }

            for (int x = i - o; x <= i + o; x++) {
                for (int y = j - o; y <= j + o; y++) {
                    if (isChunkInRange(x, y, i, j, this.viewDistance)) {
                        boolean bl8 = false;
                        boolean bl9 = true;
                        this.updateChunkTracking(player, new ChunkPos(x, y), new MutableObject<>(), false, true);
                    }
                }
            }
        }
    }

    /**
     * Returns the players tracking the given chunk.
     */
    @Override
    public List<ServerPlayer> getPlayers(ChunkPos pos, boolean boundaryOnly) {
        Set<ServerPlayer> set = this.playerMap.getPlayers(pos.toLong());
        Builder<ServerPlayer> builder = ImmutableList.builder();

        for (ServerPlayer serverPlayer : set) {
            SectionPos sectionPos = serverPlayer.getLastSectionPos();
            if (boundaryOnly && isChunkOnRangeBorder(pos.x, pos.z, sectionPos.x(), sectionPos.z(), this.viewDistance)
                || !boundaryOnly && isChunkInRange(pos.x, pos.z, sectionPos.x(), sectionPos.z(), this.viewDistance)) {
                builder.add(serverPlayer);
            }
        }

        return builder.build();
    }

    protected void addEntity(Entity entity) {
        if (!(entity instanceof EnderDragonPart)) {
            EntityType<?> entityType = entity.getType();
            int i = entityType.clientTrackingRange() * 16;
            if (i != 0) {
                int j = entityType.updateInterval();
                if (this.entityMap.containsKey(entity.getId())) {
                    throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Entity is already tracked!"));
                }

                ChunkMap.TrackedEntity trackedEntity = new ChunkMap.TrackedEntity(entity, i, j, entityType.trackDeltas());
                this.entityMap.put(entity.getId(), trackedEntity);
                trackedEntity.updatePlayers(this.level.players());
                if (entity instanceof ServerPlayer serverPlayer) {
                    this.updatePlayerStatus(serverPlayer, true);

                    for (ChunkMap.TrackedEntity trackedEntity2 : this.entityMap.values()) {
                        if (trackedEntity2.entity != serverPlayer) {
                            trackedEntity2.updatePlayer(serverPlayer);
                        }
                    }
                }
            }
        }
    }

    protected void removeEntity(Entity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            this.updatePlayerStatus(serverPlayer, false);

            for (ChunkMap.TrackedEntity trackedEntity : this.entityMap.values()) {
                trackedEntity.removePlayer(serverPlayer);
            }
        }

        ChunkMap.TrackedEntity trackedEntity2 = this.entityMap.remove(entity.getId());
        if (trackedEntity2 != null) {
            trackedEntity2.broadcastRemoved();
        }
    }

    protected void tick() {
        List<ServerPlayer> list = Lists.newArrayList();
        List<ServerPlayer> list2 = this.level.players();

        for (ChunkMap.TrackedEntity trackedEntity : this.entityMap.values()) {
            SectionPos sectionPos = trackedEntity.lastSectionPos;
            SectionPos sectionPos2 = SectionPos.of(trackedEntity.entity);
            boolean bl = !Objects.equals(sectionPos, sectionPos2);
            if (bl) {
                trackedEntity.updatePlayers(list2);
                Entity entity = trackedEntity.entity;
                if (entity instanceof ServerPlayer) {
                    list.add((ServerPlayer)entity);
                }

                trackedEntity.lastSectionPos = sectionPos2;
            }

            if (bl || this.distanceManager.inEntityTickingRange(sectionPos2.chunk().toLong())) {
                trackedEntity.serverEntity.sendChanges();
            }
        }

        if (!list.isEmpty()) {
            for (ChunkMap.TrackedEntity trackedEntity2 : this.entityMap.values()) {
                trackedEntity2.updatePlayers(list);
            }
        }
    }

    public void broadcast(Entity entity, Packet<?> packet) {
        ChunkMap.TrackedEntity trackedEntity = this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.broadcast(packet);
        }
    }

    protected void broadcastAndSend(Entity entity, Packet<?> packet) {
        ChunkMap.TrackedEntity trackedEntity = this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.broadcastAndSend(packet);
        }
    }

    public void resendBiomesForChunks(List<ChunkAccess> chunks) {
        Map<ServerPlayer, List<LevelChunk>> map = new HashMap<>();

        for (ChunkAccess chunkAccess : chunks) {
            ChunkPos chunkPos = chunkAccess.getPos();
            LevelChunk levelChunk2;
            if (chunkAccess instanceof LevelChunk levelChunk) {
                levelChunk2 = levelChunk;
            } else {
                levelChunk2 = this.level.getChunk(chunkPos.x, chunkPos.z);
            }

            for (ServerPlayer serverPlayer : this.getPlayers(chunkPos, false)) {
                map.computeIfAbsent(serverPlayer, serverPlayerx -> new ArrayList<>()).add(levelChunk2);
            }
        }

        map.forEach((serverPlayerx, list) -> serverPlayerx.connection.send(ClientboundChunksBiomesPacket.forChunks((List<LevelChunk>)list)));
    }

    private void playerLoadedChunk(ServerPlayer player, MutableObject<ClientboundLevelChunkWithLightPacket> packetCache, LevelChunk chunk) {
        if (packetCache.getValue() == null) {
            packetCache.setValue(new ClientboundLevelChunkWithLightPacket(chunk, this.lightEngine, null, null));
        }

        player.trackChunk(chunk.getPos(), packetCache.getValue());
        DebugPackets.sendPoiPacketsForChunk(this.level, chunk.getPos());
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();

        for (ChunkMap.TrackedEntity trackedEntity : this.entityMap.values()) {
            Entity entity = trackedEntity.entity;
            if (entity != player && entity.chunkPosition().equals(chunk.getPos())) {
                trackedEntity.updatePlayer(player);
                if (entity instanceof Mob && ((Mob)entity).getLeashHolder() != null) {
                    list.add(entity);
                }

                if (!entity.getPassengers().isEmpty()) {
                    list2.add(entity);
                }
            }
        }

        if (!list.isEmpty()) {
            for (Entity entity2 : list) {
                player.connection.send(new ClientboundSetEntityLinkPacket(entity2, ((Mob)entity2).getLeashHolder()));
            }
        }

        if (!list2.isEmpty()) {
            for (Entity entity3 : list2) {
                player.connection.send(new ClientboundSetPassengersPacket(entity3));
            }
        }
    }

    protected PoiManager getPoiManager() {
        return this.poiManager;
    }

    public String getStorageName() {
        return this.storageName;
    }

    void onFullChunkStatusChange(ChunkPos chunkPos, FullChunkStatus fullChunkStatus) {
        this.chunkStatusListener.onChunkStatusChange(chunkPos, fullChunkStatus);
    }

    class DistanceManager extends net.minecraft.server.level.DistanceManager {
        protected DistanceManager(Executor dispatcher, Executor mainThreadExecutor) {
            super(dispatcher, mainThreadExecutor);
        }

        @Override
        protected boolean isChunkToRemove(long chunkPos) {
            return ChunkMap.this.toDrop.contains(chunkPos);
        }

        @Nullable
        @Override
        protected ChunkHolder getChunk(long chunkPos) {
            return ChunkMap.this.getUpdatingChunkIfPresent(chunkPos);
        }

        @Nullable
        @Override
        protected ChunkHolder updateChunkScheduling(long chunkPos, int newLevel, @Nullable ChunkHolder holder, int oldLevel) {
            return ChunkMap.this.updateChunkScheduling(chunkPos, newLevel, holder, oldLevel);
        }
    }

    class TrackedEntity {
        final ServerEntity serverEntity;
        final Entity entity;
        private final int range;
        SectionPos lastSectionPos;
        private final Set<ServerPlayerConnection> seenBy = Sets.newIdentityHashSet();

        public TrackedEntity(Entity entity, int range, int updateInterval, boolean trackDelta) {
            this.serverEntity = new ServerEntity(ChunkMap.this.level, entity, updateInterval, trackDelta, this::broadcast);
            this.entity = entity;
            this.range = range;
            this.lastSectionPos = SectionPos.of(entity);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof ChunkMap.TrackedEntity ? ((ChunkMap.TrackedEntity)other).entity.getId() == this.entity.getId() : false;
        }

        @Override
        public int hashCode() {
            return this.entity.getId();
        }

        public void broadcast(Packet<?> packet) {
            for (ServerPlayerConnection serverPlayerConnection : this.seenBy) {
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
            for (ServerPlayerConnection serverPlayerConnection : this.seenBy) {
                this.serverEntity.removePairing(serverPlayerConnection.getPlayer());
            }
        }

        public void removePlayer(ServerPlayer player) {
            if (this.seenBy.remove(player.connection)) {
                this.serverEntity.removePairing(player);
            }
        }

        public void updatePlayer(ServerPlayer player) {
            if (player != this.entity) {
                Vec3 vec3 = player.position().subtract(this.entity.position());
                double d = Math.min(this.getEffectiveRange(), ChunkMap.this.viewDistance * 16);
                double e = vec3.x * vec3.x + vec3.z * vec3.z;
                double f = d * d;
                boolean bl = e <= f && this.entity.broadcastToPlayer(player);
                if (bl) {
                    if (this.seenBy.add(player.connection)) {
                        this.serverEntity.addPairing(player);
                    }
                } else if (this.seenBy.remove(player.connection)) {
                    this.serverEntity.removePairing(player);
                }
            }
        }

        private int scaledRange(int trackingDistance) {
            return ChunkMap.this.level.getServer().getScaledTrackingDistance(trackingDistance);
        }

        private int getEffectiveRange() {
            int i = this.range;

            for (Entity entity : this.entity.getIndirectPassengers()) {
                int j = entity.getType().clientTrackingRange() * 16;
                if (j > i) {
                    i = j;
                }
            }

            return this.scaledRange(i);
        }

        public void updatePlayers(List<ServerPlayer> playersList) {
            for (ServerPlayer serverPlayer : playersList) {
                this.updatePlayer(serverPlayer);
            }
        }
    }
}

