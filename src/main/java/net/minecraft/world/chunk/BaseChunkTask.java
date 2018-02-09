package net.minecraft.world.chunk;

import net.minecraft.world.World;

public class BaseChunkTask extends ChunkTask {
    @Override
    protected ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ChunkAccess[] chunkAccesss, int i, int j) {
        ChunkAccess chunkAccess = chunkAccesss[chunkAccesss.length / 2];
        chunkGenerator.generate(chunkAccess);
        return chunkAccess;
    }
}

