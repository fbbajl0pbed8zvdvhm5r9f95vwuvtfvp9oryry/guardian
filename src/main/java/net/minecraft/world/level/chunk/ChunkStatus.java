package net.minecraft.world.level.chunk;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * The statuses that chunks go through during different phases of generation and loading.
 * Each status has an asynchronous task that is completed to generate a chunk, and one to load a chunk up to that status.
 * Chunks are generated in sequential stages, some of which rely on nearby chunks from the previous stage. To this respect, tasks define a "range" that they require chunks to be generated up to the previous stage. This is responsible for the concentric squares seen in the chunk loading screen.
 */
public class ChunkStatus {
    public static final int MAX_STRUCTURE_DISTANCE = 8;
    private static final EnumSet<Heightmap.Types> PRE_FEATURES = EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG);
    public static final EnumSet<Heightmap.Types> POST_FEATURES = EnumSet.of(
        Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE, Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES
    );
    private static final ChunkStatus.LoadingTask PASSTHROUGH_LOAD_TASK = (chunkStatus, serverLevel, structureTemplateManager, threadedLevelLightEngine, function, chunkAccess) -> {
        if (chunkAccess instanceof ProtoChunk protoChunk && !chunkAccess.getStatus().isOrAfter(chunkStatus)) {
            protoChunk.setStatus(chunkStatus);
        }

        return CompletableFuture.completedFuture(Either.left(chunkAccess));
    };
    public static final ChunkStatus EMPTY = registerSimple(
        "empty", null, -1, PRE_FEATURES, ChunkStatus.ChunkType.PROTOCHUNK, (status, level, chunkGenerator, neighboringChunks, loadingChunk) -> {}
    );
    public static final ChunkStatus STRUCTURE_STARTS = register(
        "structure_starts",
        EMPTY,
        0,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (chunkStatus, executor, serverLevel, chunkGenerator, structureTemplateManager, threadedLevelLightEngine, function, list, chunkAccess, bl) -> {
            if (!chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                if (serverLevel.getServer().getWorldData().worldGenSettings().generateStructures()) {
                    chunkGenerator.createStructures(
                        serverLevel.registryAccess(),
                        serverLevel.getChunkSource().randomState(),
                        serverLevel.structureManager(),
                        chunkAccess,
                        structureTemplateManager,
                        serverLevel.getSeed()
                    );
                }

                if (chunkAccess instanceof ProtoChunk protoChunk) {
                    protoChunk.setStatus(chunkStatus);
                }

                serverLevel.onStructureStartsAvailable(chunkAccess);
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        },
        (chunkStatus, serverLevel, structureTemplateManager, threadedLevelLightEngine, function, chunkAccess) -> {
            if (!chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                if (chunkAccess instanceof ProtoChunk protoChunk) {
                    protoChunk.setStatus(chunkStatus);
                }

                serverLevel.onStructureStartsAvailable(chunkAccess);
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        }
    );
    public static final ChunkStatus STRUCTURE_REFERENCES = registerSimple(
        "structure_references",
        STRUCTURE_STARTS,
        8,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, serverLevel, chunkGenerator, cache, loadingChunk) -> {
            WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, -1);
            chunkGenerator.createReferences(worldGenRegion, serverLevel.structureManager().forWorldGenRegion(worldGenRegion), loadingChunk);
        }
    );
    public static final ChunkStatus BIOMES = register(
        "biomes",
        STRUCTURE_REFERENCES,
        8,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (chunkStatus, executor, serverLevel, chunkGenerator, structureTemplateManager, threadedLevelLightEngine, function, list, chunkAccess, bl) -> {
            if (!bl && chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                return CompletableFuture.completedFuture(Either.left(chunkAccess));
            }

            WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, list, chunkStatus, -1);
            return chunkGenerator.createBiomes(
                    serverLevel.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY),
                    executor,
                    serverLevel.getChunkSource().randomState(),
                    Blender.of(worldGenRegion),
                    serverLevel.structureManager().forWorldGenRegion(worldGenRegion),
                    chunkAccess
                )
                .thenApply(chunk -> {
                    if (chunk instanceof ProtoChunk) {
                        ((ProtoChunk)chunk).setStatus(chunkStatus);
                    }

                    return Either.left(chunk);
                });
        }
    );
    public static final ChunkStatus NOISE = register(
        "noise",
        BIOMES,
        8,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (chunkStatus, executor, serverLevel, chunkGenerator, structureTemplateManager, threadedLevelLightEngine, function, list, chunkAccess, bl) -> {
            if (!bl && chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                return CompletableFuture.completedFuture(Either.left(chunkAccess));
            }

            WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, list, chunkStatus, 0);
            return chunkGenerator.fillFromNoise(
                    executor,
                    Blender.of(worldGenRegion),
                    serverLevel.getChunkSource().randomState(),
                    serverLevel.structureManager().forWorldGenRegion(worldGenRegion),
                    chunkAccess
                )
                .thenApply(proto -> {
                    if (proto instanceof ProtoChunk protoChunk) {
                        BelowZeroRetrogen belowZeroRetrogen = protoChunk.getBelowZeroRetrogen();
                        if (belowZeroRetrogen != null) {
                            BelowZeroRetrogen.replaceOldBedrock(protoChunk);
                            if (belowZeroRetrogen.hasBedrockHoles()) {
                                belowZeroRetrogen.applyBedrockMask(protoChunk);
                            }
                        }

                        protoChunk.setStatus(chunkStatus);
                    }

                    return Either.left(proto);
                });
        }
    );
    public static final ChunkStatus SURFACE = registerSimple(
        "surface",
        NOISE,
        8,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, serverLevel, chunkGenerator, cache, loadingChunk) -> {
            WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, 0);
            chunkGenerator.buildSurface(
                worldGenRegion, serverLevel.structureManager().forWorldGenRegion(worldGenRegion), serverLevel.getChunkSource().randomState(), loadingChunk
            );
        }
    );
    public static final ChunkStatus CARVERS = registerSimple(
        "carvers",
        SURFACE,
        8,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, serverLevel, chunkGenerator, cache, loadingChunk) -> {
            WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, 0);
            if (loadingChunk instanceof ProtoChunk protoChunk) {
                Blender.addAroundOldChunksCarvingMaskFilter(worldGenRegion, protoChunk);
            }

            chunkGenerator.applyCarvers(
                worldGenRegion,
                serverLevel.getSeed(),
                serverLevel.getChunkSource().randomState(),
                serverLevel.getBiomeManager(),
                serverLevel.structureManager().forWorldGenRegion(worldGenRegion),
                loadingChunk,
                GenerationStep.Carving.AIR
            );
        }
    );
    public static final ChunkStatus LIQUID_CARVERS = registerSimple(
        "liquid_carvers", CARVERS, 8, POST_FEATURES, ChunkStatus.ChunkType.PROTOCHUNK, (status, level, chunkGenerator, neighbouringChunks, loadingChunk) -> {}
    );
    public static final ChunkStatus FEATURES = register(
        "features",
        LIQUID_CARVERS,
        8,
        POST_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (chunkStatus, executor, serverLevel, chunkGenerator, structureTemplateManager, threadedLevelLightEngine, function, list, chunkAccess, bl) -> {
            ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
            protoChunk.setLightEngine(threadedLevelLightEngine);
            if (bl || !chunkAccess.getStatus().isOrAfter(chunkStatus)) {
                Heightmap.primeHeightmaps(
                    chunkAccess,
                    EnumSet.of(
                        Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE
                    )
                );
                WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, list, chunkStatus, 1);
                chunkGenerator.applyBiomeDecoration(worldGenRegion, chunkAccess, serverLevel.structureManager().forWorldGenRegion(worldGenRegion));
                Blender.generateBorderTicks(worldGenRegion, chunkAccess);
                protoChunk.setStatus(chunkStatus);
            }

            return threadedLevelLightEngine.retainData(chunkAccess).thenApply(Either::left);
        },
        (chunkStatus, serverLevel, structureTemplateManager, threadedLevelLightEngine, function, chunkAccess) -> threadedLevelLightEngine.retainData(
                chunkAccess
            )
            .thenApply(Either::left)
    );
    public static final ChunkStatus LIGHT = register(
        "light",
        FEATURES,
        1,
        POST_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (chunkStatus, executor, serverLevel, chunkGenerator, structureTemplateManager, threadedLevelLightEngine, function, list, chunkAccess, bl) -> lightChunk(
            chunkStatus, threadedLevelLightEngine, chunkAccess
        ),
        (chunkStatus, serverLevel, structureTemplateManager, threadedLevelLightEngine, function, chunkAccess) -> lightChunk(
            chunkStatus, threadedLevelLightEngine, chunkAccess
        )
    );
    public static final ChunkStatus SPAWN = registerSimple(
        "spawn", LIGHT, 0, POST_FEATURES, ChunkStatus.ChunkType.PROTOCHUNK, (status, serverLevel, generator, cache, loadingChunk) -> {
            if (!loadingChunk.isUpgrading()) {
                generator.spawnOriginalMobs(new WorldGenRegion(serverLevel, cache, status, -1));
            }
        }
    );
    public static final ChunkStatus HEIGHTMAPS = registerSimple(
        "heightmaps", SPAWN, 0, POST_FEATURES, ChunkStatus.ChunkType.PROTOCHUNK, (chunkStatus, serverLevel, chunkGenerator, list, chunkAccess) -> {}
    );
    public static final ChunkStatus FULL = register(
        "full",
        HEIGHTMAPS,
        0,
        POST_FEATURES,
        ChunkStatus.ChunkType.LEVELCHUNK,
        (chunkStatus, executor, serverLevel, chunkGenerator, structureTemplateManager, threadedLevelLightEngine, function, list, chunkAccess, bl) -> function.apply(
            chunkAccess
        ),
        (chunkStatus, serverLevel, structureTemplateManager, threadedLevelLightEngine, function, chunkAccess) -> function.apply(chunkAccess)
    );
    private static final List<ChunkStatus> STATUS_BY_RANGE = ImmutableList.of(
        FULL,
        FEATURES,
        LIQUID_CARVERS,
        BIOMES,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS
    );
    private static final IntList RANGE_BY_STATUS = Util.make(new IntArrayList(getStatusList().size()), intArrayList -> {
        int i = 0;

        for (int j = getStatusList().size() - 1; j >= 0; j--) {
            while (i + 1 < STATUS_BY_RANGE.size() && j <= STATUS_BY_RANGE.get(i + 1).getIndex()) {
                i++;
            }

            intArrayList.add(0, i);
        }
    });
    private final String name;
    private final int index;
    private final ChunkStatus parent;
    private final ChunkStatus.GenerationTask generationTask;
    private final ChunkStatus.LoadingTask loadingTask;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final EnumSet<Heightmap.Types> heightmapsAfter;

    private static CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> lightChunk(
        ChunkStatus status, ThreadedLevelLightEngine lightEngine, ChunkAccess chunk
    ) {
        boolean bl = isLighted(status, chunk);
        if (!chunk.getStatus().isOrAfter(status)) {
            ((ProtoChunk)chunk).setStatus(status);
        }

        return lightEngine.lightChunk(chunk, bl).thenApply(Either::left);
    }

    private static ChunkStatus registerSimple(
        String key,
        @Nullable ChunkStatus parent,
        int taskRange,
        EnumSet<Heightmap.Types> heightmaps,
        ChunkStatus.ChunkType type,
        ChunkStatus.SimpleGenerationTask generationTask
    ) {
        return register(key, parent, taskRange, heightmaps, type, generationTask);
    }

    private static ChunkStatus register(
        String key,
        @Nullable ChunkStatus parent,
        int taskRange,
        EnumSet<Heightmap.Types> heightmaps,
        ChunkStatus.ChunkType type,
        ChunkStatus.GenerationTask generationTask
    ) {
        return register(key, parent, taskRange, heightmaps, type, generationTask, PASSTHROUGH_LOAD_TASK);
    }

    private static ChunkStatus register(
        String key,
        @Nullable ChunkStatus parent,
        int taskRange,
        EnumSet<Heightmap.Types> heightmaps,
        ChunkStatus.ChunkType type,
        ChunkStatus.GenerationTask generationTask,
        ChunkStatus.LoadingTask loadingTask
    ) {
        return Registry.register(Registry.CHUNK_STATUS, key, new ChunkStatus(key, parent, taskRange, heightmaps, type, generationTask, loadingTask));
    }

    public static List<ChunkStatus> getStatusList() {
        List<ChunkStatus> list = Lists.newArrayList();

        ChunkStatus chunkStatus;
        for (chunkStatus = FULL; chunkStatus.getParent() != chunkStatus; chunkStatus = chunkStatus.getParent()) {
            list.add(chunkStatus);
        }

        list.add(chunkStatus);
        Collections.reverse(list);
        return list;
    }

    private static boolean isLighted(ChunkStatus status, ChunkAccess chunk) {
        return chunk.getStatus().isOrAfter(status) && chunk.isLightCorrect();
    }

    public static ChunkStatus getStatusAroundFullChunk(int radius) {
        if (radius >= STATUS_BY_RANGE.size()) {
            return EMPTY;
        } else {
            return radius < 0 ? FULL : STATUS_BY_RANGE.get(radius);
        }
    }

    public static int maxDistance() {
        return STATUS_BY_RANGE.size();
    }

    public static int getDistance(ChunkStatus status) {
        return RANGE_BY_STATUS.getInt(status.getIndex());
    }

    ChunkStatus(
        String name,
        @Nullable ChunkStatus parent,
        int range,
        EnumSet<Heightmap.Types> heightmapsAfter,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.GenerationTask generationTask,
        ChunkStatus.LoadingTask loadingTask
    ) {
        this.name = name;
        this.parent = parent == null ? this : parent;
        this.generationTask = generationTask;
        this.loadingTask = loadingTask;
        this.range = range;
        this.chunkType = chunkType;
        this.heightmapsAfter = heightmapsAfter;
        this.index = parent == null ? 0 : parent.getIndex() + 1;
    }

    public int getIndex() {
        return this.index;
    }

    public String getName() {
        return this.name;
    }

    public ChunkStatus getParent() {
        return this.parent;
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> generate(
        Executor executor,
        ServerLevel level,
        ChunkGenerator generator,
        StructureTemplateManager structureTemplateManager,
        ThreadedLevelLightEngine lightEngine,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
        List<ChunkAccess> neighboringChunks,
        boolean bl
    ) {
        ChunkAccess chunkAccess = neighboringChunks.get(neighboringChunks.size() / 2);
        ProfiledDuration profiledDuration = JvmProfiler.INSTANCE.onChunkGenerate(chunkAccess.getPos(), level.dimension(), this.name);
        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completableFuture = this.generationTask
            .doWork(this, executor, level, generator, structureTemplateManager, lightEngine, task, neighboringChunks, chunkAccess, bl);
        return profiledDuration != null ? completableFuture.thenApply(either -> {
            profiledDuration.finish();
            return either;
        }) : completableFuture;
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> load(
        ServerLevel level,
        StructureTemplateManager structureTemplateManager,
        ThreadedLevelLightEngine lightEngine,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
        ChunkAccess loadingChunk
    ) {
        return this.loadingTask.doWork(this, level, structureTemplateManager, lightEngine, task, loadingChunk);
    }

    /**
     * Distance in chunks between the edge of the center chunk and the edge of the chunk region needed for the task. The task will only affect the center chunk, only reading from the chunks in the margin.
     */
    public int getRange() {
        return this.range;
    }

    public ChunkStatus.ChunkType getChunkType() {
        return this.chunkType;
    }

    public static ChunkStatus byName(String key) {
        return Registry.CHUNK_STATUS.get(ResourceLocation.tryParse(key));
    }

    public EnumSet<Heightmap.Types> heightmapsAfter() {
        return this.heightmapsAfter;
    }

    public boolean isOrAfter(ChunkStatus status) {
        return this.getIndex() >= status.getIndex();
    }

    @Override
    public String toString() {
        return Registry.CHUNK_STATUS.getKey(this).toString();
    }

    public enum ChunkType {
        PROTOCHUNK,
        LEVELCHUNK;
    }

    interface GenerationTask {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> doWork(
            ChunkStatus status,
            Executor executor,
            ServerLevel level,
            ChunkGenerator generator,
            StructureTemplateManager structureTemplateManager,
            ThreadedLevelLightEngine lightEngine,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
            List<ChunkAccess> neighboringChunks,
            ChunkAccess chunk,
            boolean bl
        );
    }

    interface LoadingTask {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> doWork(
            ChunkStatus status,
            ServerLevel level,
            StructureTemplateManager structureTemplateManager,
            ThreadedLevelLightEngine lightEngine,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
            ChunkAccess chunk
        );
    }

    /**
     * A {@link GenerationTask} which completes all work synchronously.
     */
    interface SimpleGenerationTask extends ChunkStatus.GenerationTask {
        @Override
        default CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> doWork(
            ChunkStatus status,
            Executor executor,
            ServerLevel level,
            ChunkGenerator generator,
            StructureTemplateManager structureTemplateManager,
            ThreadedLevelLightEngine lightEngine,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
            List<ChunkAccess> neighboringChunks,
            ChunkAccess chunk,
            boolean bl
        ) {
            if (bl || !chunk.getStatus().isOrAfter(status)) {
                this.doWork(status, level, generator, neighboringChunks, chunk);
                if (chunk instanceof ProtoChunk protoChunk) {
                    protoChunk.setStatus(status);
                }
            }

            return CompletableFuture.completedFuture(Either.left(chunk));
        }

        void doWork(ChunkStatus status, ServerLevel level, ChunkGenerator generator, List<ChunkAccess> cache, ChunkAccess loadingChunk);
    }
}

