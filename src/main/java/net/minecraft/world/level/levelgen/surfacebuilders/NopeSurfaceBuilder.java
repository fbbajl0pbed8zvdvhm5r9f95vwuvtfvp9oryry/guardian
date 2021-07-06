package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * A no-op surface builder that does nothing.
 */
public class NopeSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    public NopeSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    /**
     * Applies this surface builder. Surface builders are ran for each x/z position within a chunk, and only have access to the single chunk (and in general, do not process anything other than the x/z column they are considering).
     * At this point during level generation, the chunk (in general) will consist just of air, the {@code defaultBlock} and {@code defaultFluid}.
     * 
     * @param random A seeded random to use during surface placement
     * @param x The x position, in global block coordinates.
     * @param z The z position, in global block coordinates
     * @param height The initial height to place surfaces from. Some surface builders may place above this (i.e. icebergs) for extra surface decoration.
     * @param noise A noise value which is sampled once per x/z position. Used to place patches of different surface material.
     * @param defaultBlock The default block state used by the chunk generator
     * @param defaultFluid The default fluid state used by the chunk generator
     * @param seaLevel The chunk generator's sea level
     * @param seed The world seed.
     * @param config The individual surface builder's configuration
     */
    public void apply(
        Random random,
        ChunkAccess chunk,
        Biome biome,
        int x,
        int z,
        int height,
        double noise,
        BlockState defaultBlock,
        BlockState defaultFluid,
        int seaLevel,
        int minSurfaceLevel,
        long seed,
        SurfaceBuilderBaseConfiguration config
    ) {
    }
}

