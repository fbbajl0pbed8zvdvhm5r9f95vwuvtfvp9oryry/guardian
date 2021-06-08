package net.minecraft.world.level.levelgen.placement;

import java.util.BitSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;

public class DecorationContext implements WorldGenerationContext {
    private final WorldGenLevel level;
    private final ChunkGenerator generator;

    public DecorationContext(WorldGenLevel level, ChunkGenerator generator) {
        this.level = level;
        this.generator = generator;
    }

    public int getHeight(Heightmap.Types heightmap, int x, int z) {
        return this.level.getHeight(heightmap, x, z);
    }

    @Override
    public int getMinGenY() {
        return this.generator.getMinY();
    }

    @Override
    public int getGenDepth() {
        return this.generator.getGenDepth();
    }

    public BitSet getCarvingMask(ChunkPos chunkPos, GenerationStep.Carving carving) {
        return ((ProtoChunk)this.level.getChunk(chunkPos.x, chunkPos.z)).getOrCreateCarvingMask(carving);
    }

    public BlockState getBlockState(BlockPos pos) {
        return this.level.getBlockState(pos);
    }

    public int getMinBuildHeight() {
        return this.level.getMinBuildHeight();
    }

    public WorldGenLevel getLevel() {
        return this.level;
    }
}

