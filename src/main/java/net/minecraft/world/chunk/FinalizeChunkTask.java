package net.minecraft.world.chunk;

import net.minecraft.world.World;

public class FinalizeChunkTask extends ChunkTask {
    @Override
    protected ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ProtoChunk[] protoChunks, int i, int j) {
        ProtoChunk protoChunk = protoChunks[protoChunks.length / 2];
        protoChunk.setStatus(ChunkStatus.FINALIZED);
        protoChunk.addHeightMaps(
            HeightMap.Type.MOTION_BLOCKING,
            HeightMap.Type.MOTION_BLOCKING_NO_LEAVES,
            HeightMap.Type.LIGHT_BLOCKING,
            HeightMap.Type.OCEAN_FLOOR,
            HeightMap.Type.WORLD_SURFACE
        );
        return protoChunk;
    }
}

