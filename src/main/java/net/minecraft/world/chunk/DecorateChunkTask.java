package net.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.gen.WorldGenRegion;

public class DecorateChunkTask extends ChunkTask {
    @Override
    protected ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ProtoChunk[] protoChunks, int i, int j) {
        chunkGenerator.decorate(new WorldGenRegion(protoChunks, chunkStatus.getRange() * 2 + 1, chunkStatus.getRange() * 2 + 1, i, j, world));
        ProtoChunk protoChunk = protoChunks[protoChunks.length / 2];
        protoChunk.setStatus(ChunkStatus.DECORATED);
        return protoChunk;
    }
}

