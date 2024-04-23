package net.minecraft.world.level.chunk.status;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.Blender;

public class ChunkStatusTasks {
    private static boolean isLighted(ChunkAccess chunk) {
        return chunk.getStatus().isOrAfter(ChunkStatus.LIGHT) && chunk.isLightCorrect();
    }

    static CompletableFuture<ChunkAccess> generateEmpty(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> loadPassThrough(WorldGenContext context, ChunkStatus status, ToFullChunk toFullChunk, ChunkAccess loadingChunk) {
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> generateStructureStarts(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        ServerLevel serverLevel = context.level();
        if (serverLevel.getServer().getWorldData().worldGenOptions().generateStructures()) {
            context.generator()
                .createStructures(
                    serverLevel.registryAccess(),
                    serverLevel.getChunkSource().getGeneratorState(),
                    serverLevel.structureManager(),
                    loadingChunk,
                    context.structureManager()
                );
        }

        serverLevel.onStructureStartsAvailable(loadingChunk);
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> loadStructureStarts(WorldGenContext context, ChunkStatus status, ToFullChunk toFullChunk, ChunkAccess loadingChunk) {
        context.level().onStructureStartsAvailable(loadingChunk);
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> generateStructureReferences(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        ServerLevel serverLevel = context.level();
        WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, -1);
        context.generator().createReferences(worldGenRegion, serverLevel.structureManager().forWorldGenRegion(worldGenRegion), loadingChunk);
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> generateBiomes(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        ServerLevel serverLevel = context.level();
        WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, -1);
        return context.generator()
            .createBiomes(
                executor,
                serverLevel.getChunkSource().randomState(),
                Blender.of(worldGenRegion),
                serverLevel.structureManager().forWorldGenRegion(worldGenRegion),
                loadingChunk
            );
    }

    static CompletableFuture<ChunkAccess> generateNoise(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        ServerLevel serverLevel = context.level();
        WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, 0);
        return context.generator()
            .fillFromNoise(
                executor,
                Blender.of(worldGenRegion),
                serverLevel.getChunkSource().randomState(),
                serverLevel.structureManager().forWorldGenRegion(worldGenRegion),
                loadingChunk
            )
            .thenApply(chunkAccess -> {
                if (chunkAccess instanceof ProtoChunk protoChunk) {
                    BelowZeroRetrogen belowZeroRetrogen = protoChunk.getBelowZeroRetrogen();
                    if (belowZeroRetrogen != null) {
                        BelowZeroRetrogen.replaceOldBedrock(protoChunk);
                        if (belowZeroRetrogen.hasBedrockHoles()) {
                            belowZeroRetrogen.applyBedrockMask(protoChunk);
                        }
                    }
                }

                return (ChunkAccess)chunkAccess;
            });
    }

    static CompletableFuture<ChunkAccess> generateSurface(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        ServerLevel serverLevel = context.level();
        WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, 0);
        context.generator()
            .buildSurface(
                worldGenRegion, serverLevel.structureManager().forWorldGenRegion(worldGenRegion), serverLevel.getChunkSource().randomState(), loadingChunk
            );
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> generateCarvers(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        ServerLevel serverLevel = context.level();
        WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, 0);
        if (loadingChunk instanceof ProtoChunk protoChunk) {
            Blender.addAroundOldChunksCarvingMaskFilter(worldGenRegion, protoChunk);
        }

        context.generator()
            .applyCarvers(
                worldGenRegion,
                serverLevel.getSeed(),
                serverLevel.getChunkSource().randomState(),
                serverLevel.getBiomeManager(),
                serverLevel.structureManager().forWorldGenRegion(worldGenRegion),
                loadingChunk,
                GenerationStep.Carving.AIR
            );
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> generateFeatures(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        ServerLevel serverLevel = context.level();
        Heightmap.primeHeightmaps(
            loadingChunk,
            EnumSet.of(Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE)
        );
        WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, status, 1);
        context.generator().applyBiomeDecoration(worldGenRegion, loadingChunk, serverLevel.structureManager().forWorldGenRegion(worldGenRegion));
        Blender.generateBorderTicks(worldGenRegion, loadingChunk);
        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> generateInitializeLight(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        return initializeLight(context.lightEngine(), loadingChunk);
    }

    static CompletableFuture<ChunkAccess> loadInitializeLight(WorldGenContext context, ChunkStatus status, ToFullChunk toFullChunk, ChunkAccess loadingChunk) {
        return initializeLight(context.lightEngine(), loadingChunk);
    }

    private static CompletableFuture<ChunkAccess> initializeLight(ThreadedLevelLightEngine lightEngine, ChunkAccess loadingChunk) {
        loadingChunk.initializeLightSources();
        ((ProtoChunk)loadingChunk).setLightEngine(lightEngine);
        boolean bl = isLighted(loadingChunk);
        return lightEngine.initializeLight(loadingChunk, bl);
    }

    static CompletableFuture<ChunkAccess> generateLight(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        return lightChunk(context.lightEngine(), loadingChunk);
    }

    static CompletableFuture<ChunkAccess> loadLight(WorldGenContext context, ChunkStatus status, ToFullChunk toFullChunk, ChunkAccess loadingChunk) {
        return lightChunk(context.lightEngine(), loadingChunk);
    }

    private static CompletableFuture<ChunkAccess> lightChunk(ThreadedLevelLightEngine lightEngine, ChunkAccess loadingChunk) {
        boolean bl = isLighted(loadingChunk);
        return lightEngine.lightChunk(loadingChunk, bl);
    }

    static CompletableFuture<ChunkAccess> generateSpawn(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        if (!loadingChunk.isUpgrading()) {
            context.generator().spawnOriginalMobs(new WorldGenRegion(context.level(), cache, status, -1));
        }

        return CompletableFuture.completedFuture(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> generateFull(
        WorldGenContext context, ChunkStatus status, Executor executor, ToFullChunk toFullChunk, List<ChunkAccess> cache, ChunkAccess loadingChunk
    ) {
        return toFullChunk.apply(loadingChunk);
    }

    static CompletableFuture<ChunkAccess> loadFull(WorldGenContext context, ChunkStatus status, ToFullChunk toFullChunk, ChunkAccess loadingChunk) {
        return toFullChunk.apply(loadingChunk);
    }
}

