package net.minecraft.world.chunk;

import net.minecraft.world.World;

public class BaseChunkTask extends ChunkTask {
    @Override
    protected ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ProtoChunk[] protoChunks, int i, int j) {
        ProtoChunk protoChunk = protoChunks[protoChunks.length / 2];
        chunkGenerator.generate(protoChunk);
        return protoChunk;
    }
}

