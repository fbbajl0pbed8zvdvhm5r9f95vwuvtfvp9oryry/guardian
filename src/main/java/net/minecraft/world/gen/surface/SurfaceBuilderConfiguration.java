package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class SurfaceBuilderConfiguration extends DefaultSurfaceBuilder {
    private final BlockState topMaterial;
    private final BlockState underMaterial;
    private final BlockState underwaterMaterial;

    public SurfaceBuilderConfiguration(BlockState blockState, BlockState blockState2, BlockState blockState3) {
        this.topMaterial = blockState;
        this.underMaterial = blockState2;
        this.underwaterMaterial = blockState3;
    }

    @Override
    public void build(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, int l, long m) {
        this.build(random, chunkAccess, biome, i, j, k, d, this.topMaterial, this.underMaterial, this.underwaterMaterial, l);
    }
}

