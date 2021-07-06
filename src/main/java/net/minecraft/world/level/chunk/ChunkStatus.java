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
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

/**
 * The statuses that chunks go through during different phases of generation and loading.
 * Each status has an asynchronous task that is completed to generate a chunk, and one to load a chunk up to that status.
 * Chunks are generated in sequential stages, some of which rely on nearby chunks from the previous stage. To this respect, tasks define a "range" that they require chunks to be generated up to the previous stage. This is responsible for the concentric squares seen in the chunk loading screen.
 */
public class ChunkStatus {
    private static final EnumSet<Heightmap.Types> PRE_FEATURES = EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG);
    private static final EnumSet<Heightmap.Types> POST_FEATURES = EnumSet.of(
        Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE, Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES
    );
    private static final ChunkStatus.LoadingTask PASSTHROUGH_LOAD_TASK = (status, level, structureManager, lightEngine, task, loadingChunk) -> {
        if (loadingChunk instanceof ProtoChunk && !loadingChunk.getStatus().isOrAfter(status)) {
            ((ProtoChunk)loadingChunk).setStatus(status);
        }

        return CompletableFuture.completedFuture(Either.left(loadingChunk));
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
        (status, executor, level, chunkGenerator, structureManager, lightEngine, task, neighboringChunks, loadingChunk) -> {
            if (!loadingChunk.getStatus().isOrAfter(status)) {
                if (level.getServer().getWorldData().worldGenSettings().generateFeatures()) {
                    chunkGenerator.createStructures(level.registryAccess(), level.structureFeatureManager(), loadingChunk, structureManager, level.getSeed());
                }

                if (loadingChunk instanceof ProtoChunk) {
                    ((ProtoChunk)loadingChunk).setStatus(status);
                }
            }

            return CompletableFuture.completedFuture(Either.left(loadingChunk));
        }
    );
    public static final ChunkStatus STRUCTURE_REFERENCES = registerSimple(
        "structure_references",
        STRUCTURE_STARTS,
        8,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, level, chunkGenerator, neighboringChunks, loadingChunk) -> {
            WorldGenRegion worldGenRegion = new WorldGenRegion(level, neighboringChunks, status, -1);
            chunkGenerator.createReferences(worldGenRegion, level.structureFeatureManager().forWorldGenRegion(worldGenRegion), loadingChunk);
        }
    );
    public static final ChunkStatus BIOMES = registerSimple(
        "biomes",
        STRUCTURE_REFERENCES,
        0,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, level, chunkGenerator, neighboringChunks, loadingChunk) -> chunkGenerator.createBiomes(
            level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY), loadingChunk
        )
    );
    public static final ChunkStatus NOISE = register(
        "noise",
        BIOMES,
        8,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, executor, level, chunkGenerator, structureManager, lightEngine, task, neighboringChunks, loadingChunk) -> {
            if (!loadingChunk.getStatus().isOrAfter(status)) {
                WorldGenRegion worldGenRegion = new WorldGenRegion(level, neighboringChunks, status, 0);
                return chunkGenerator.fillFromNoise(executor, level.structureFeatureManager().forWorldGenRegion(worldGenRegion), loadingChunk)
                    .thenApply(chunk -> {
                        if (chunk instanceof ProtoChunk) {
                            ((ProtoChunk)chunk).setStatus(status);
                        }

                        return Either.left(chunk);
                    });
            } else {
                return CompletableFuture.completedFuture(Either.left(loadingChunk));
            }
        }
    );
    public static final ChunkStatus SURFACE = registerSimple(
        "surface",
        NOISE,
        0,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, level, chunkGenerator, neighboringChunks, loadingChunk) -> chunkGenerator.buildSurfaceAndBedrock(
            new WorldGenRegion(level, neighboringChunks, status, 0), loadingChunk
        )
    );
    public static final ChunkStatus CARVERS = registerSimple(
        "carvers",
        SURFACE,
        0,
        PRE_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, level, chunkGenerator, neighboringChunks, loadingChunk) -> chunkGenerator.applyCarvers(
            level.getSeed(), level.getBiomeManager(), loadingChunk, GenerationStep.Carving.AIR
        )
    );
    public static final ChunkStatus LIQUID_CARVERS = registerSimple(
        "liquid_carvers",
        CARVERS,
        0,
        POST_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, level, chunkGenerator, neighboringChunks, loadingChunk) -> chunkGenerator.applyCarvers(
            level.getSeed(), level.getBiomeManager(), loadingChunk, GenerationStep.Carving.LIQUID
        )
    );
    public static final ChunkStatus FEATURES = register(
        "features",
        LIQUID_CARVERS,
        8,
        POST_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, executor, level, chunkGenerator, structureManager, lightEngine, task, neighboringChunks, loadingChunk) -> {
            ProtoChunk protoChunk = (ProtoChunk)loadingChunk;
            protoChunk.setLightEngine(lightEngine);
            if (!loadingChunk.getStatus().isOrAfter(status)) {
                Heightmap.primeHeightmaps(
                    loadingChunk,
                    EnumSet.of(
                        Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE
                    )
                );
                WorldGenRegion worldGenRegion = new WorldGenRegion(level, neighboringChunks, status, 1);
                chunkGenerator.applyBiomeDecoration(worldGenRegion, level.structureFeatureManager().forWorldGenRegion(worldGenRegion));
                protoChunk.setStatus(status);
            }

            return CompletableFuture.completedFuture(Either.left(loadingChunk));
        }
    );
    public static final ChunkStatus LIGHT = register(
        "light",
        FEATURES,
        1,
        POST_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, executor, level, chunkGenerator, structureManager, lightEngine, task, neighboringChunks, loadingChunk) -> lightChunk(
            status, lightEngine, loadingChunk
        ),
        (status, level, structureManager, lightEngine, task, loadingChunk) -> lightChunk(status, lightEngine, loadingChunk)
    );
    public static final ChunkStatus SPAWN = registerSimple(
        "spawn",
        LIGHT,
        0,
        POST_FEATURES,
        ChunkStatus.ChunkType.PROTOCHUNK,
        (status, level, chunkGenerator, task, loadingChunk) -> chunkGenerator.spawnOriginalMobs(new WorldGenRegion(level, task, status, -1))
    );
    public static final ChunkStatus HEIGHTMAPS = registerSimple(
        "heightmaps", SPAWN, 0, POST_FEATURES, ChunkStatus.ChunkType.PROTOCHUNK, (status, level, chunkGenerator, neighboringChunks, loadingChunk) -> {}
    );
    public static final ChunkStatus FULL = register(
        "full",
        HEIGHTMAPS,
        0,
        POST_FEATURES,
        ChunkStatus.ChunkType.LEVELCHUNK,
        (status, executor, level, chunkGenerator, structureManager, lightEngine, task, neighboringChunks, loadingChunk) -> task.apply(loadingChunk),
        (status, level, structureManager, lightEngine, task, loadingChunk) -> task.apply(loadingChunk)
    );
    private static final List<ChunkStatus> STATUS_BY_RANGE = ImmutableList.of(
        FULL,
        FEATURES,
        LIQUID_CARVERS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS
    );
    private static final IntList RANGE_BY_STATUS = Util.make(new IntArrayList(getStatusList().size()), list -> {
        int i = 0;

        for (int j = getStatusList().size() - 1; j >= 0; j--) {
            while (i + 1 < STATUS_BY_RANGE.size() && j <= STATUS_BY_RANGE.get(i + 1).getIndex()) {
                i++;
            }

            list.add(0, i);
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
        StructureManager structureManager,
        ThreadedLevelLightEngine lightEngine,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
        List<ChunkAccess> loadingChunk
    ) {
        return this.generationTask
            .doWork(this, executor, level, generator, structureManager, lightEngine, task, loadingChunk, loadingChunk.get(loadingChunk.size() / 2));
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> load(
        ServerLevel level,
        StructureManager structureManager,
        ThreadedLevelLightEngine lightEngine,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
        ChunkAccess loadingChunk
    ) {
        return this.loadingTask.doWork(this, level, structureManager, lightEngine, task, loadingChunk);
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
            StructureManager structureManager,
            ThreadedLevelLightEngine lightEngine,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
            List<ChunkAccess> neighboringChunks,
            ChunkAccess loadingChunk
        );
    }

    interface LoadingTask {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> doWork(
            ChunkStatus status,
            ServerLevel level,
            StructureManager structureManager,
            ThreadedLevelLightEngine lightEngine,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
            ChunkAccess loadingChunk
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
            StructureManager structureManager,
            ThreadedLevelLightEngine lightEngine,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> task,
            List<ChunkAccess> neighboringChunks,
            ChunkAccess loadingChunk
        ) {
            if (!loadingChunk.getStatus().isOrAfter(status)) {
                this.doWork(status, level, generator, neighboringChunks, loadingChunk);
                if (loadingChunk instanceof ProtoChunk) {
                    ((ProtoChunk)loadingChunk).setStatus(status);
                }
            }

            return CompletableFuture.completedFuture(Either.left(loadingChunk));
        }

        void doWork(ChunkStatus status, ServerLevel level, ChunkGenerator generator, List<ChunkAccess> chunks, ChunkAccess loadingChunk);
    }
}

