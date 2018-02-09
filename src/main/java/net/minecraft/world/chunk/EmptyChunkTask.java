package net.minecraft.world.chunk;

import net.minecraft.world.World;

public class EmptyChunkTask extends ChunkTask {
    @Override
    protected ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ChunkAccess[] chunkAccesss, int i, int j) {
        return null;
    }
}

