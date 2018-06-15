package net.minecraft.world.chunk;

import net.minecraft.world.World;

public class EmptyChunkTask extends ChunkTask {
    @Override
    protected ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ProtoChunk[] protoChunks, int i, int j) {
        return null;
    }
}

