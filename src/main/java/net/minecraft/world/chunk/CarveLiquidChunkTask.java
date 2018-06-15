package net.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;

public class CarveLiquidChunkTask extends ChunkTask {
    @Override
    protected ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ProtoChunk[] protoChunks, int i, int j) {
        chunkGenerator.carve(
            new WorldGenRegion(protoChunks, chunkStatus.getRange() * 2 + 1, chunkStatus.getRange() * 2 + 1, i, j, world), GenerationStep.Carving.LIQUID
        );
        ProtoChunk protoChunk = protoChunks[protoChunks.length / 2];
        protoChunk.addHeightMaps(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        protoChunk.setStatus(ChunkStatus.LIQUID_CARVED);
        return protoChunk;
    }
}

