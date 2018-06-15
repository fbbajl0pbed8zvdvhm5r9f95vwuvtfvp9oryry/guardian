package net.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.ChunkBlockLighting;
import net.minecraft.world.gen.chunk.ChunkSkyLighting;

public class LightChunkTask extends ChunkTask {
    @Override
    protected ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ProtoChunk[] protoChunks, int i, int j) {
        ProtoChunk protoChunk = protoChunks[protoChunks.length / 2];
        WorldGenRegion worldGenRegion = new WorldGenRegion(protoChunks, chunkStatus.getRange() * 2 + 1, chunkStatus.getRange() * 2 + 1, i, j, world);
        protoChunk.addHeightMaps(HeightMap.Type.LIGHT_BLOCKING);
        if (worldGenRegion.getDimension().hasSkyLight()) {
            new ChunkSkyLighting().lightChunk(worldGenRegion, protoChunk);
        }

        new ChunkBlockLighting().lightChunk(worldGenRegion, protoChunk);
        protoChunk.setStatus(ChunkStatus.LIGHTED);
        return protoChunk;
    }
}

