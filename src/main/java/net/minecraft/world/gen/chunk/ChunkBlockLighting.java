package net.minecraft.world.gen.chunk;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.WorldGenRegion;

public class ChunkBlockLighting extends ChunkLighting {
    @Override
    public LightType getType() {
        return LightType.BLOCK;
    }

    public void lightChunk(WorldGenRegion worldGenRegion, ChunkAccess chunkAccess) {
        for (BlockPos blockPos : chunkAccess.getLights()) {
            this.setLight(worldGenRegion, blockPos, this.getBlockLight(worldGenRegion, blockPos));
            this.m_90177824(chunkAccess.getPos(), blockPos, this.getLight(worldGenRegion, blockPos));
        }

        this.m_61059285(worldGenRegion, chunkAccess.getPos());
    }
}

