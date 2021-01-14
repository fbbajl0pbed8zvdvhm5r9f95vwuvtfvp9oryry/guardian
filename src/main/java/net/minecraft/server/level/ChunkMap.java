package net.minecraft.server.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.util.Collection;
import java.util.List;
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
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.util.ClassInstanceMultiMap;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap extends ChunkStorage implements ChunkHolder.PlayerProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final int MAX_CHUNK_DISTANCE = 33 + ChunkStatus.maxDistance();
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
    private final ServerLevel level;
    private final ThreadedLevelLightEngine lightEngine;
    private final BlockableEventLoop<Runnable> mainThreadExecutor;
    private final ChunkGenerator generator;
    private final Supplier<DimensionDataStorage> overworldDataStorage;
    private final PoiManager poiManager;
    /**
     * Chunks that have been requested to be unloaded, but haven't been unloaded yet.
     */
    private final LongSet toDrop = new LongOpenHashSet();
    /**
     * True if changes have been made to {@link #loadedChunks} and thus a new copy of the collection has to be made into {@link #immutableLoadedChunks}.
     */
    private boolean modified;
    private final ChunkTaskPriorityQueueSorter queueSorter;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> worldgenMailbox;
    private final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> mainThreadMailbox;
    private final ChunkProgressListener progressListener;
    private final ChunkMap.DistanceManager distanceManager;
    private final AtomicInteger tickingGenerated = new AtomicInteger();
    private final StructureManager structureManager;
    private final File storageFolder;
    private final PlayerMap playerMap = new PlayerMap();
    private final Int2ObjectMap<ChunkMap.TrackedEntity> entityMap = new Int2ObjectOpenHashMap<>();
    private final Long2ByteMap chunkTypeCache = new Long2ByteOpenHashMap();
    private final Queue<Runnable> unloadQueue = Queues.newConcurrentLinkedQueue();
    private int viewDistance;

    public ChunkMap(
        ServerLevel serverLevel,
        LevelStorageSource.LevelStorageAccess levelStorageAccess,
        DataFixer dataFixer,
        StructureManager structureManager,
        Executor executor,
        BlockableEventLoop<Runnable> blockableEventLoop,
        LightChunkGetter lightChunkGetter,
        ChunkGenerator chunkGenerator,
        ChunkProgressListener chunkProgressListener,
        Supplier<DimensionDataStorage> supplier,
        int i,
        boolean bl
    ) {
        super(new File(levelStorageAccess.getDimensionPath(serverLevel.dimension()), "region"), dataFixer, bl);
        this.structureManager = structureManager;
        this.storageFolder = levelStorageAccess.getDimensionPath(serverLevel.dimension());
        this.level = serverLevel;
        this.generator = chunkGenerator;
        this.mainThreadExecutor = blockableEventLoop;
        ProcessorMailbox<Runnable> processorMailbox = ProcessorMailbox.create(executor, "worldgen");
        ProcessorHandle<Runnable> processorHandle = ProcessorHandle.of("main", blockableEventLoop::tell);
        this.progressListener = chunkProgressListener;
        ProcessorMailbox<Runnable> processorMailbox2 = ProcessorMailbox.create(executor, "light");
        this.queueSorter = new ChunkTaskPriorityQueueSorter(ImmutableList.of(processorMailbox, processorHandle, processorMailbox2), executor, Integer.MAX_VALUE);
        this.worldgenMailbox = this.queueSorter.getProcessor(processorMailbox, false);
        this.mainThreadMailbox = this.queueSorter.getProcessor(processorHandle, false);
        this.lightEngine = new ThreadedLevelLightEngine(
            lightChunkGetter, this, this.level.dimensionType().hasSkyLight(), processorMailbox2, this.queueSorter.getProcessor(processorMailbox2, false)
        );
        this.distanceManager = new ChunkMap.DistanceManager(executor, blockableEventLoop);
        this.overworldDataStorage = supplier;
        this.poiManager = new PoiManager(new File(this.storageFolder, "poi"), dataFixer, bl);
        this.setViewDistance(i);
    }

    /**
     * Returns the squared distance to the center of the chunk.
     */
    private static double euclideanDistanceSquared(ChunkPos chunkPos, Entity entity) {
        double d = chunkPos.x * 16 + 8;
        double e = chunkPos.z * 16 + 8;
        double f = d - entity.getX();
        double g = e - entity.getZ();
        return f * f + g * g;
    }

    private static int checkerboardDistance(ChunkPos chunkPos, ServerPlayer serverPlayer, boolean bl) {
        int i;
        int j;
        if (bl) {
            SectionPos sectionPos = serverPlayer.getLastSectionPos();
            i = sectionPos.x();
            j = sectionPos.z();
        } else {
            i = Mth.floor(serverPlayer.getX() / 16.0);
            j = Mth.floor(serverPlayer.getZ() / 16.0);
        }

        return checkerboardDistance(chunkPos, i, j);
    }

    private static int checkerboardDistance(ChunkPos chunkPos, int x, int y) {
        int i = chunkPos.x - x;
        int j = chunkPos.z - y;
        return Math.max(Math.abs(i), Math.abs(j));
    }

    protected ThreadedLevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    @Nullable
    protected ChunkHolder getUpdatingChunkIfPresent(long l) {
        return this.updatingChunkMap.get(l);
    }

    @Nullable
    protected ChunkHolder getVisibleChunkIfPresent(long l) {
        return this.visibleChunkMap.get(l);
    }

    protected IntSupplier getChunkQueueLevel(long l) {
        return () -> {
            ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(l);
            return chunkHolder == null
                ? ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1
                : Math.min(chunkHolder.getQueueLevel(), ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1);
        };
    }

    @Environment(EnvType.CLIENT)
    public String getChunkDebugData(ChunkPos pos) {
        ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(pos.toLong());
        if (chunkHolder == null) {
            return "null";
        }

        String string = chunkHolder.getTicketLevel() + "\n";
        ChunkStatus chunkStatus = chunkHolder.getLastAvailableStatus();
        ChunkAccess chunkAccess = chunkHolder.getLastAvailable();
        if (chunkStatus != null) {
            string = string + "St: §" + chunkStatus.getIndex() + chunkStatus + '§' + "r\n";
        }

        if (chunkAccess != null) {
            string = string + "Ch: §" + chunkAccess.getStatus().getIndex() + chunkAccess.getStatus() + '§' + "r\n";
        }

        ChunkHolder.FullChunkStatus fullChunkStatus = chunkHolder.getFullStatus();
        string = string + "§" + fullChunkStatus.ordinal() + fullChunkStatus;
        return string + '§' + "r";
    }

    private CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> getChunkRangeFuture(
        ChunkPos chunkPos, int i, IntFunction<ChunkStatus> intFunction
    ) {
        List<CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> list = Lists.newArrayList();
        int j = chunkPos.x;
        int k = chunkPos.z;

        for (int l = -i; l <= i; l++) {
            for (int m = -i; m <= i; m++) {
                int n = Math.max(Math.abs(m), Math.abs(l));
                final ChunkPos chunkPos2 = new ChunkPos(j + m, k + l);
                long o = chunkPos2.toLong();
                ChunkHolder chunkHolder = this.getUpdatingChunkIfPresent(o);
                if (chunkHolder == null) {
                    return CompletableFuture.completedFuture(Either.right(new ChunkHolder.ChunkLoadingFailure() {
                        @Override
                        public String toString() {
                            return "Unloaded " + chunkPos2.toString();
                        }
                    }));
                }

                ChunkStatus chunkStatus = intFunction.apply(n);
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = chunkHolder.getOrScheduleFuture(chunkStatus, this);
                list.add(completableFuture);
            }
        }

        CompletableFuture<List<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> completableFuture2 = Util.sequence(list);
        return completableFuture2.thenApply(listx -> {
            List<ChunkAccess> list2 = Lists.newArrayList();
            int l = 0;

            for (final Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> either : listx) {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    final int mx = l;
                    return Either.right(new ChunkHolder.ChunkLoadingFailure() {
                        @Override
                        public String toString() {
                            return "Unloaded " + new ChunkPos(j + mx % (i * 2 + 1), k + mx / (i * 2 + 1)) + " " + either.right().get().toString();
                        }
                    });
                }

                list2.add(optional.get());
                l++;
            }

            return Either.left(list2);
        });
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> getEntityTickingRangeFuture(ChunkPos chunkPos) {
        return this.getChunkRangeFuture(chunkPos, 2, i -> ChunkStatus.FULL)
            .thenApplyAsync(either -> either.mapLeft(list -> (LevelChunk)list.get(list.size() / 2)), this.mainThreadExecutor);
    }

    /**
     * Sets level and loads/unloads chunk. Used by {@link net.minecraft.world.server.ChunkManager.ProxyTicketManager} to set chunk level.
     * 
     * @param holder The {@link net.minecraft.world.server.ChunkHolder} of the chunk if it is loaded, and null otherwise.
     */
    @Nullable
    private ChunkHolder updateChunkScheduling(long chunkPos, int newLevel, @Nullable ChunkHolder holder, int oldLevel) {
        if (oldLevel > MAX_CHUNK_DISTANCE && newLevel > MAX_CHUNK_DISTANCE) {
            return holder;
        }

        if (holder != null) {
            holder.setTicketLevel(newLevel);
        }

        if (holder != null) {
            if (newLevel > MAX_CHUNK_DISTANCE) {
                this.toDrop.add(chunkPos);
            } else {
                this.toDrop.remove(chunkPos);
            }
        }

        if (newLevel <= MAX_CHUNK_DISTANCE && holder == null) {
            holder = this.pendingUnloads.remove(chunkPos);
            if (holder != null) {
                holder.setTicketLevel(newLevel);
            } else {
                holder = new ChunkHolder(new ChunkPos(chunkPos), newLevel, this.lightEngine, this.queueSorter, this);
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
            LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.storageFolder.getName());
        } else {
            this.visibleChunkMap.values().stream().filter(ChunkHolder::wasAccessibleSinceLastSave).forEach(chunkHolder -> {
                ChunkAccess chunkAccess = chunkHolder.getChunkToSave().getNow(null);
                if (chunkAccess instanceof ImposterProtoChunk || chunkAccess instanceof LevelChunk) {
                    this.save(chunkAccess);
                    chunkHolder.refreshAccessibility();
                }
            });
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

        Runnable runnable;
        while ((hasMoreTime.getAsBoolean() || this.unloadQueue.size() > 2000) && (runnable = this.unloadQueue.poll()) != null) {
            runnable.run();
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
                    if (this.entitiesInLevel.remove(chunkPos) && chunkAccess instanceof LevelChunk) {
                        LevelChunk levelChunk = (LevelChunk)chunkAccess;
                        this.level.unload(levelChunk);
                    }

                    this.lightEngine.updateChunkStatus(chunkAccess.getPos());
                    this.lightEngine.tryScheduleUpdate();
                    this.progressListener.onStatusChange(chunkAccess.getPos(), null);
                }
            }
        }, this.unloadQueue::add).whenComplete((void_, throwable) -> {
            if (throwable != null) {
                LOGGER.error("Failed to save chunk " + chunkHolder.getPos(), throwable);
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

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> schedule(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        if (chunkStatus == ChunkStatus.EMPTY) {
            return this.scheduleChunkLoad(chunkPos);
        }

        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = chunkHolder.getOrScheduleFuture(
            chunkStatus.getParent(), this
        );
        return completableFuture.thenComposeAsync(
            either -> {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    return CompletableFuture.completedFuture((Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>)either);
                }

                if (chunkStatus == ChunkStatus.LIGHT) {
                    this.distanceManager.addTicket(TicketType.LIGHT, chunkPos, 33 + ChunkStatus.getDistance(ChunkStatus.FEATURES), chunkPos);
                }

                ChunkAccess chunkAccess = optional.get();
                if (chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuturex;
                    if (chunkStatus == ChunkStatus.LIGHT) {
                        completableFuturex = this.scheduleChunkGeneration(chunkHolder, chunkStatus);
                    } else {
                        completableFuturex = chunkStatus.load(
                            this.level, this.structureManager, this.lightEngine, chunkAccessx -> this.protoChunkToFullChunk(chunkHolder), chunkAccess
                        );
                    }

                    this.progressListener.onStatusChange(chunkPos, chunkStatus);
                    return completableFuturex;
                } else {
                    return this.scheduleChunkGeneration(chunkHolder, chunkStatus);
                }
            },
            this.mainThreadExecutor
        );
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> scheduleChunkLoad(ChunkPos chunkPos) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                this.level.getProfiler().incrementCounter("chunkLoad");
                CompoundTag compoundTag = this.readChunk(chunkPos);
                if (compoundTag != null) {
                    boolean bl = compoundTag.contains("Level", 10) && compoundTag.getCompound("Level").contains("Status", 8);
                    if (bl) {
                        ChunkAccess chunkAccess = ChunkSerializer.read(this.level, this.structureManager, this.poiManager, chunkPos, compoundTag);
                        chunkAccess.setLastSaveTime(this.level.getGameTime());
                        this.markPosition(chunkPos, chunkAccess.getStatus().getChunkType());
                        return Either.left(chunkAccess);
                    }

                    LOGGER.error("Chunk file at {} is missing level data, skipping", chunkPos);
                }
            } catch (ReportedException reportedException) {
                Throwable throwable = reportedException.getCause();
                if (!(throwable instanceof IOException)) {
                    this.markPositionReplaceable(chunkPos);
                    throw reportedException;
                }

                LOGGER.error("Couldn't load chunk {}", chunkPos, throwable);
            } catch (Exception exception) {
                LOGGER.error("Couldn't load chunk {}", chunkPos, exception);
            }

            this.markPositionReplaceable(chunkPos);
            return Either.left(new ProtoChunk(chunkPos, UpgradeData.EMPTY));
        }, this.mainThreadExecutor);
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
            chunkPos, chunkStatus.getRange(), i -> this.getDependencyStatus(chunkStatus, i)
        );
        this.level.getProfiler().incrementCounter(() -> "chunkGenerate " + chunkStatus.getName());
        return completableFuture.thenComposeAsync(
            either -> either.map(
                list -> {
                    try {
                        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuturex = chunkStatus.generate(
                            this.level,
                            this.generator,
                            this.structureManager,
                            this.lightEngine,
                            chunkAccess -> this.protoChunkToFullChunk(chunkHolder),
                            (List<ChunkAccess>)list
                        );
                        this.progressListener.onStatusChange(chunkPos, chunkStatus);
                        return completableFuturex;
                    } catch (Exception exception) {
                        CrashReport crashReport = CrashReport.forThrowable(exception, "Exception generating new chunk");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                        crashReportCategory.setDetail("Location", String.format("%d,%d", chunkPos.x, chunkPos.z));
                        crashReportCategory.setDetail("Position hash", ChunkPos.asLong(chunkPos.x, chunkPos.z));
                        crashReportCategory.setDetail("Generator", this.generator);
                        throw new ReportedException(crashReport);
                    }
                },
                chunkLoadingFailure -> {
                    this.releaseLightTicket(chunkPos);
                    return CompletableFuture.completedFuture(Either.right(chunkLoadingFailure));
                }
            ),
            runnable -> this.worldgenMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable))
        );
    }

    protected void releaseLightTicket(ChunkPos chunkPos) {
        this.mainThreadExecutor
            .tell(
                Util.name(
                    () -> this.distanceManager.removeTicket(TicketType.LIGHT, chunkPos, 33 + ChunkStatus.getDistance(ChunkStatus.FEATURES), chunkPos),
                    () -> "release light ticket " + chunkPos
                )
            );
    }

    private ChunkStatus getDependencyStatus(ChunkStatus chunkStatus, int i) {
        ChunkStatus chunkStatus2;
        if (i == 0) {
            chunkStatus2 = chunkStatus.getParent();
        } else {
            chunkStatus2 = ChunkStatus.getStatus(ChunkStatus.getDistance(chunkStatus) + i);
        }

        return chunkStatus2;
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> protoChunkToFullChunk(ChunkHolder chunkHolder) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = chunkHolder.getFutureIfPresentUnchecked(
            ChunkStatus.FULL.getParent()
        );
        return completableFuture.thenApplyAsync(either -> {
            ChunkStatus chunkStatus = ChunkHolder.getStatus(chunkHolder.getTicketLevel());
            return !chunkStatus.isOrAfter(ChunkStatus.FULL) ? ChunkHolder.UNLOADED_CHUNK : either.mapLeft(chunkAccess -> {
                ChunkPos chunkPos = chunkHolder.getPos();
                LevelChunk levelChunk;
                if (chunkAccess instanceof ImposterProtoChunk) {
                    levelChunk = ((ImposterProtoChunk)chunkAccess).getWrapped();
                } else {
                    levelChunk = new LevelChunk(this.level, (ProtoChunk)chunkAccess);
                    chunkHolder.replaceProtoChunk(new ImposterProtoChunk(levelChunk));
                }

                levelChunk.setFullStatus(() -> ChunkHolder.getFullChunkStatus(chunkHolder.getTicketLevel()));
                levelChunk.runPostLoad();
                if (this.entitiesInLevel.add(chunkPos.toLong())) {
                    levelChunk.setLoaded(true);
                    this.level.addAllPendingBlockEntities(levelChunk.getBlockEntities().values());
                    List<Entity> list = null;
                    ClassInstanceMultiMap[] var6 = levelChunk.getEntitySections();
                    int var7 = var6.length;

                    for (int var8 = 0; var8 < var7; var8++) {
                        for (Entity entity : var6[var8]) {
                            if (!(entity instanceof Player) && !this.level.loadFromChunk(entity)) {
                                if (list == null) {
                                    list = Lists.newArrayList(entity);
                                } else {
                                    list.add(entity);
                                }
                            }
                        }
                    }

                    if (list != null) {
                        list.forEach(levelChunk::removeEntity);
                    }
                }

                return levelChunk;
            });
        }, runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(runnable, chunkHolder.getPos().toLong(), chunkHolder::getTicketLevel)));
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> postProcess(ChunkHolder chunkHolder) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.ChunkLoadingFailure>> completableFuture = this.getChunkRangeFuture(
            chunkPos, 1, i -> ChunkStatus.FULL
        );
        CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> completableFuture2 = completableFuture.thenApplyAsync(
            either -> either.flatMap(list -> {
                LevelChunk levelChunk = (LevelChunk)list.get(list.size() / 2);
                levelChunk.postProcessGeneration();
                return Either.left(levelChunk);
            }), runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable))
        );
        completableFuture2.thenAcceptAsync(either -> either.mapLeft(levelChunk -> {
            this.tickingGenerated.getAndIncrement();
            Packet<?>[] packets = new Packet[2];
            this.getPlayers(chunkPos, false).forEach(serverPlayer -> this.playerLoadedChunk(serverPlayer, packets, levelChunk));
            return Either.left(levelChunk);
        }), runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable)));
        return completableFuture2;
    }

    public CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> unpackTicks(ChunkHolder chunkHolder) {
        return chunkHolder.getOrScheduleFuture(ChunkStatus.FULL, this).thenApplyAsync(either -> either.mapLeft(chunkAccess -> {
            LevelChunk levelChunk = (LevelChunk)chunkAccess;
            levelChunk.unpackTicks();
            return levelChunk;
        }), runnable -> this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(chunkHolder, runnable)));
    }

    public int getTickingGenerated() {
        return this.tickingGenerated.get();
    }

    private boolean save(ChunkAccess chunk) {
        this.poiManager.flush(chunk.getPos());
        if (!chunk.isUnsaved()) {
            return false;
        }

        chunk.setLastSaveTime(this.level.getGameTime());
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
            compoundTag = this.readChunk(chunkPos);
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
        int i = Mth.clamp(viewDistance + 1, 3, 33);
        if (i != this.viewDistance) {
            int j = this.viewDistance;
            this.viewDistance = i;
            this.distanceManager.updatePlayerTickets(this.viewDistance);

            for (ChunkHolder chunkHolder : this.updatingChunkMap.values()) {
                ChunkPos chunkPos = chunkHolder.getPos();
                Packet<?>[] packets = new Packet[2];
                this.getPlayers(chunkPos, false).forEach(serverPlayer -> {
                    int jx = checkerboardDistance(chunkPos, serverPlayer, true);
                    boolean bl = jx <= j;
                    boolean bl2 = jx <= this.viewDistance;
                    this.updateChunkTracking(serverPlayer, chunkPos, packets, bl, bl2);
                });
            }
        }
    }

    /**
     * Sends the chunk to the client, or tells it to unload it.
     */
    protected void updateChunkTracking(ServerPlayer player, ChunkPos chunkPos, Packet<?>[] packetCache, boolean wasLoaded, boolean load) {
        if (player.level == this.level) {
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

    protected ChunkMap.DistanceManager getDistanceManager() {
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
            .addColumn("entity_count")
            .addColumn("block_entity_count")
            .build(writer);

        for (Entry<ChunkHolder> entry : this.visibleChunkMap.long2ObjectEntrySet()) {
            ChunkPos chunkPos = new ChunkPos(entry.getLongKey());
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
                this.distanceManager.getTicketDebugString(entry.getLongKey()),
                !this.noPlayersCloseForSpawning(chunkPos),
                optional2.<Integer>map(levelChunk -> Stream.of(levelChunk.getEntitySections()).mapToInt(ClassInstanceMultiMap::size).sum()).orElse(0),
                optional2.<Integer>map(levelChunk -> levelChunk.getBlockEntities().size()).orElse(0)
            );
        }
    }

    private static String printFuture(CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> completableFuture) {
        try {
            Either<LevelChunk, ChunkHolder.ChunkLoadingFailure> either = completableFuture.getNow(null);
            return either != null ? either.map(levelChunk -> "done", chunkLoadingFailure -> "unloaded") : "not completed";
        } catch (CompletionException completionException) {
            return "failed " + completionException.getCause().getMessage();
        } catch (CancellationException cancellationException) {
            return "cancelled";
        }
    }

    @Nullable
    private CompoundTag readChunk(ChunkPos pos) throws IOException {
        CompoundTag compoundTag = this.read(pos);
        return compoundTag == null ? null : this.upgradeChunkTag(this.level.dimension(), this.overworldDataStorage, compoundTag);
    }

    boolean noPlayersCloseForSpawning(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        return !this.distanceManager.hasPlayersNearby(l)
            ? true
            : this.playerMap.getPlayers(l).noneMatch(serverPlayer -> !serverPlayer.isSpectator() && euclideanDistanceSquared(chunkPos, serverPlayer) < 16384.0);
    }

    private boolean skipPlayer(ServerPlayer player) {
        return player.isSpectator() && !this.level.getGameRules().getBoolean(GameRules.RULE_SPECTATORSGENERATECHUNKS);
    }

    void updatePlayerStatus(ServerPlayer player, boolean track) {
        boolean bl = this.skipPlayer(player);
        boolean bl2 = this.playerMap.ignoredOrUnknown(player);
        int i = Mth.floor(player.getX()) >> 4;
        int j = Mth.floor(player.getZ()) >> 4;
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

        for (int k = i - this.viewDistance; k <= i + this.viewDistance; k++) {
            for (int l = j - this.viewDistance; l <= j + this.viewDistance; l++) {
                ChunkPos chunkPos = new ChunkPos(k, l);
                this.updateChunkTracking(player, chunkPos, new Packet[2], !track, track);
            }
        }
    }

    private SectionPos updatePlayerPos(ServerPlayer serverPlayer) {
        SectionPos sectionPos = SectionPos.of(serverPlayer);
        serverPlayer.setLastSectionPos(sectionPos);
        serverPlayer.connection.send(new ClientboundSetChunkCacheCenterPacket(sectionPos.x(), sectionPos.z()));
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

        int i = Mth.floor(player.getX()) >> 4;
        int j = Mth.floor(player.getZ()) >> 4;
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
        if (Math.abs(k - i) <= this.viewDistance * 2 && Math.abs(n - j) <= this.viewDistance * 2) {
            int o = Math.min(i, k) - this.viewDistance;
            int p = Math.min(j, n) - this.viewDistance;
            int q = Math.max(i, k) + this.viewDistance;
            int r = Math.max(j, n) + this.viewDistance;

            for (int s = o; s <= q; s++) {
                for (int t = p; t <= r; t++) {
                    ChunkPos chunkPos = new ChunkPos(s, t);
                    boolean bl4 = checkerboardDistance(chunkPos, k, n) <= this.viewDistance;
                    boolean bl5 = checkerboardDistance(chunkPos, i, j) <= this.viewDistance;
                    this.updateChunkTracking(player, chunkPos, new Packet[2], bl4, bl5);
                }
            }
        } else {
            for (int u = k - this.viewDistance; u <= k + this.viewDistance; u++) {
                for (int v = n - this.viewDistance; v <= n + this.viewDistance; v++) {
                    ChunkPos chunkPos2 = new ChunkPos(u, v);
                    boolean bl6 = true;
                    boolean bl7 = false;
                    this.updateChunkTracking(player, chunkPos2, new Packet[2], true, false);
                }
            }

            for (int w = i - this.viewDistance; w <= i + this.viewDistance; w++) {
                for (int x = j - this.viewDistance; x <= j + this.viewDistance; x++) {
                    ChunkPos chunkPos3 = new ChunkPos(w, x);
                    boolean bl8 = false;
                    boolean bl9 = true;
                    this.updateChunkTracking(player, chunkPos3, new Packet[2], false, true);
                }
            }
        }
    }

    /**
     * Returns the players tracking the given chunk.
     */
    @Override
    public Stream<ServerPlayer> getPlayers(ChunkPos pos, boolean boundaryOnly) {
        return this.playerMap.getPlayers(pos.toLong()).filter(serverPlayer -> {
            int i = checkerboardDistance(pos, serverPlayer, true);
            return i > this.viewDistance ? false : !boundaryOnly || i == this.viewDistance;
        });
    }

    protected void addEntity(Entity entity) {
        if (!(entity instanceof EnderDragonPart)) {
            EntityType<?> entityType = entity.getType();
            int i = entityType.clientTrackingRange() * 16;
            int j = entityType.updateInterval();
            if (this.entityMap.containsKey(entity.getId())) {
                throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Entity is already tracked!"));
            }

            ChunkMap.TrackedEntity trackedEntity = new ChunkMap.TrackedEntity(entity, i, j, entityType.trackDeltas());
            this.entityMap.put(entity.getId(), trackedEntity);
            trackedEntity.updatePlayers(this.level.players());
            if (entity instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)entity;
                this.updatePlayerStatus(serverPlayer, true);

                for (ChunkMap.TrackedEntity trackedEntity2 : this.entityMap.values()) {
                    if (trackedEntity2.entity != serverPlayer) {
                        trackedEntity2.updatePlayer(serverPlayer);
                    }
                }
            }
        }
    }

    protected void removeEntity(Entity entity) {
        if (entity instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)entity;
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
            if (!Objects.equals(sectionPos, sectionPos2)) {
                trackedEntity.updatePlayers(list2);
                Entity entity = trackedEntity.entity;
                if (entity instanceof ServerPlayer) {
                    list.add((ServerPlayer)entity);
                }

                trackedEntity.lastSectionPos = sectionPos2;
            }

            trackedEntity.serverEntity.sendChanges();
        }

        if (!list.isEmpty()) {
            for (ChunkMap.TrackedEntity trackedEntity2 : this.entityMap.values()) {
                trackedEntity2.updatePlayers(list);
            }
        }
    }

    protected void broadcast(Entity entity, Packet<?> packet) {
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

    private void playerLoadedChunk(ServerPlayer player, Packet<?>[] packetCache, LevelChunk chunk) {
        if (packetCache[0] == null) {
            packetCache[0] = new ClientboundLevelChunkPacket(chunk, 65535);
            packetCache[1] = new ClientboundLightUpdatePacket(chunk.getPos(), this.lightEngine, true);
        }

        player.trackChunk(chunk.getPos(), packetCache[0], packetCache[1]);
        DebugPackets.sendPoiPacketsForChunk(this.level, chunk.getPos());
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();

        for (ChunkMap.TrackedEntity trackedEntity : this.entityMap.values()) {
            Entity entity = trackedEntity.entity;
            if (entity != player && entity.xChunk == chunk.getPos().x && entity.zChunk == chunk.getPos().z) {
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

    public CompletableFuture<Void> packTicks(LevelChunk levelChunk) {
        return this.mainThreadExecutor.submit(() -> levelChunk.packTicks(this.level));
    }

    class DistanceManager extends net.minecraft.server.level.DistanceManager {
        protected DistanceManager(Executor executor, Executor executor2) {
            super(executor, executor2);
        }

        @Override
        protected boolean isChunkToRemove(long l) {
            return ChunkMap.this.toDrop.contains(l);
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
        private final ServerEntity serverEntity;
        private final Entity entity;
        private final int range;
        private SectionPos lastSectionPos;
        private final Set<ServerPlayer> seenBy = Sets.newHashSet();

        public TrackedEntity(Entity entity, int i, int j, boolean bl) {
            this.serverEntity = new ServerEntity(ChunkMap.this.level, entity, j, bl, this::broadcast);
            this.entity = entity;
            this.range = i;
            this.lastSectionPos = SectionPos.of(entity);
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof ChunkMap.TrackedEntity ? ((ChunkMap.TrackedEntity)object).entity.getId() == this.entity.getId() : false;
        }

        @Override
        public int hashCode() {
            return this.entity.getId();
        }

        public void broadcast(Packet<?> packet) {
            for (ServerPlayer serverPlayer : this.seenBy) {
                serverPlayer.connection.send(packet);
            }
        }

        public void broadcastAndSend(Packet<?> packet) {
            this.broadcast(packet);
            if (this.entity instanceof ServerPlayer) {
                ((ServerPlayer)this.entity).connection.send(packet);
            }
        }

        public void broadcastRemoved() {
            for (ServerPlayer serverPlayer : this.seenBy) {
                this.serverEntity.removePairing(serverPlayer);
            }
        }

        public void removePlayer(ServerPlayer player) {
            if (this.seenBy.remove(player)) {
                this.serverEntity.removePairing(player);
            }
        }

        public void updatePlayer(ServerPlayer player) {
            if (player != this.entity) {
                Vec3 vec3 = player.position().subtract(this.serverEntity.sentPos());
                int i = Math.min(this.getEffectiveRange(), (ChunkMap.this.viewDistance - 1) * 16);
                boolean bl = vec3.x >= -i && vec3.x <= i && vec3.z >= -i && vec3.z <= i && this.entity.broadcastToPlayer(player);
                if (bl) {
                    boolean bl2 = this.entity.forcedLoading;
                    if (!bl2) {
                        ChunkPos chunkPos = new ChunkPos(this.entity.xChunk, this.entity.zChunk);
                        ChunkHolder chunkHolder = ChunkMap.this.getVisibleChunkIfPresent(chunkPos.toLong());
                        if (chunkHolder != null && chunkHolder.getTickingChunk() != null) {
                            bl2 = ChunkMap.checkerboardDistance(chunkPos, player, false) <= ChunkMap.this.viewDistance;
                        }
                    }

                    if (bl2 && this.seenBy.add(player)) {
                        this.serverEntity.addPairing(player);
                    }
                } else if (this.seenBy.remove(player)) {
                    this.serverEntity.removePairing(player);
                }
            }
        }

        private int scaledRange(int i) {
            return ChunkMap.this.level.getServer().getScaledTrackingDistance(i);
        }

        private int getEffectiveRange() {
            Collection<Entity> collection = this.entity.getIndirectPassengers();
            int i = this.range;

            for (Entity entity : collection) {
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

