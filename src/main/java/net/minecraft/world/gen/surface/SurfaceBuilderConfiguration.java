package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class SurfaceBuilderConfiguration extends DefaultSurfaceBuilder {
    private final BlockState topMaterial;
    private final BlockState underwaterMaterial;

    public SurfaceBuilderConfiguration(BlockState blockState, BlockState blockState2) {
        this.topMaterial = blockState;
        this.underwaterMaterial = blockState2;
    }

    @Override
    public void build(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, int l, long m) {
        this.build(random, chunkAccess, biome, i, j, k, d, this.topMaterial, this.underwaterMaterial, l);
    }
}

