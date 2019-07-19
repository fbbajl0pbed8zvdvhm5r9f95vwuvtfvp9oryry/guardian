package net.minecraft;

import com.mojang.datafixers.util.Either;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.server.world.ChunkHolder;
import net.minecraft.server.world.ServerLightingProvider;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;

interface class_2806$class_4305 {
    CompletableFuture<Either<Chunk, ChunkHolder.Unloaded>> doWork(
        ChunkStatus chunkStatus,
        ServerWorld serverWorld,
        StructureManager structureManager,
        ServerLightingProvider serverLightingProvider,
        Function<Chunk, CompletableFuture<Either<Chunk, ChunkHolder.Unloaded>>> function,
        Chunk chunk
    );
}

