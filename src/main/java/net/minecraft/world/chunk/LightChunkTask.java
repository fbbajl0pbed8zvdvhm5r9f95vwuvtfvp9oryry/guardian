package net.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.ChunkBlockLighting;
import net.minecraft.world.gen.chunk.ChunkSkyLighting;

public class LightChunkTask extends ChunkTask {
    @Override
    protected ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ChunkAccess[] chunkAccesss, int i, int j) {
        ChunkAccess chunkAccess = chunkAccesss[chunkAccesss.length / 2];
        WorldGenRegion worldGenRegion = new WorldGenRegion(chunkAccesss, chunkStatus.getRange() * 2 + 1, chunkStatus.getRange() * 2 + 1, i, j, world);
        chunkAccess.addHeightMaps(HeightMap.Type.LIQUID, HeightMap.Type.SOLID, HeightMap.Type.LIGHT);
        if (worldGenRegion.getDimension().hasSkyLight()) {
            new ChunkSkyLighting().lightChunk(worldGenRegion, chunkAccess);
        }

        new ChunkBlockLighting().lightChunk(worldGenRegion, chunkAccess);
        chunkAccess.setStatus(ChunkStatus.LIGHTED);
        return chunkAccess;
    }
}

