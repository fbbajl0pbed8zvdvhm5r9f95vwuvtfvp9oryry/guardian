package net.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.gen.WorldGenRegion;

public class SpawnMobsChunkTask extends ChunkTask {
    @Override
    protected ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ChunkAccess[] chunkAccesss, int i, int j) {
        WorldGenRegion worldGenRegion = new WorldGenRegion(chunkAccesss, chunkStatus.getRange() * 2 + 1, chunkStatus.getRange() * 2 + 1, i, j, world);
        ChunkAccess chunkAccess = chunkAccesss[chunkAccesss.length / 2];
        chunkGenerator.populate(worldGenRegion);
        chunkAccess.setStatus(ChunkStatus.MOBS_SPAWNED);
        return chunkAccess;
    }
}

