package net.minecraft.world.chunk;

import net.minecraft.world.World;

public class FinalizeChunkTask extends ChunkTask {
    @Override
    protected ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ChunkAccess[] chunkAccesss, int i, int j) {
        ChunkAccess chunkAccess = chunkAccesss[chunkAccesss.length / 2];
        chunkAccess.setStatus(ChunkStatus.FINALIZED);
        chunkAccess.addHeightMaps(HeightMap.Type.RAIN, HeightMap.Type.LIGHT);
        return chunkAccess;
    }
}

