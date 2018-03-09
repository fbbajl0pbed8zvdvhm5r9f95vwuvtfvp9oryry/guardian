package net.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;

public class CarveLiquidChunkTask extends ChunkTask {
    @Override
    protected ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ChunkAccess[] chunkAccesss, int i, int j) {
        chunkGenerator.carve(
            new WorldGenRegion(chunkAccesss, chunkStatus.getRange() * 2 + 1, chunkStatus.getRange() * 2 + 1, i, j, world), GenerationStep.Carving.LIQUID
        );
        ChunkAccess chunkAccess = chunkAccesss[chunkAccesss.length / 2];
        chunkAccess.addHeightMaps(HeightMap.Type.SOLID, HeightMap.Type.LIQUID);
        chunkAccess.setStatus(ChunkStatus.LIQUID_CARVED);
        return chunkAccess;
    }
}

