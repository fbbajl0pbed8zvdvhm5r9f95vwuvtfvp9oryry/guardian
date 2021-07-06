package net.minecraft.world.level.levelgen.surfacebuilders;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.world.level.material.Material;

public class FrozenOceanSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    protected static final BlockState PACKED_ICE = Blocks.PACKED_ICE.defaultBlockState();
    protected static final BlockState SNOW_BLOCK = Blocks.SNOW_BLOCK.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
    private static final BlockState ICE = Blocks.ICE.defaultBlockState();
    private PerlinSimplexNoise icebergNoise;
    private PerlinSimplexNoise icebergRoofNoise;
    private long seed;

    public FrozenOceanSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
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
        double d = 0.0;
        double e = 0.0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        float f = biome.getTemperature(mutableBlockPos.set(x, 63, z));
        double g = Math.min(Math.abs(noise), this.icebergNoise.getValue(x * 0.1, z * 0.1, false) * 15.0);
        if (g > 1.8) {
            double h = 0.09765625;
            double i = Math.abs(this.icebergRoofNoise.getValue(x * 0.09765625, z * 0.09765625, false));
            d = g * g * 1.2;
            double j = Math.ceil(i * 40.0) + 14.0;
            if (d > j) {
                d = j;
            }

            if (f > 0.1F) {
                d -= 2.0;
            }

            if (d > 2.0) {
                e = seaLevel - d - 7.0;
                d += seaLevel;
            } else {
                d = 0.0;
            }
        }

        int k = x & 15;
        int l = z & 15;
        SurfaceBuilderConfiguration surfaceBuilderConfiguration = biome.getGenerationSettings().getSurfaceBuilderConfig();
        BlockState blockState = surfaceBuilderConfiguration.getUnderMaterial();
        BlockState blockState2 = surfaceBuilderConfiguration.getTopMaterial();
        BlockState blockState3 = blockState;
        BlockState blockState4 = blockState2;
        int m = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int n = -1;
        int o = 0;
        int p = 2 + random.nextInt(4);
        int q = seaLevel + 18 + random.nextInt(10);

        for (int r = Math.max(height, (int)d + 1); r >= minSurfaceLevel; r--) {
            mutableBlockPos.set(k, r, l);
            if (chunk.getBlockState(mutableBlockPos).isAir() && r < (int)d && random.nextDouble() > 0.01) {
                chunk.setBlockState(mutableBlockPos, PACKED_ICE, false);
            } else if (chunk.getBlockState(mutableBlockPos).getMaterial() == Material.WATER
                && r > (int)e
                && r < seaLevel
                && e != 0.0
                && random.nextDouble() > 0.15) {
                chunk.setBlockState(mutableBlockPos, PACKED_ICE, false);
            }

            BlockState blockState5 = chunk.getBlockState(mutableBlockPos);
            if (blockState5.isAir()) {
                n = -1;
            } else if (blockState5.is(defaultBlock.getBlock())) {
                if (n == -1) {
                    if (m <= 0) {
                        blockState4 = AIR;
                        blockState3 = defaultBlock;
                    } else if (r >= seaLevel - 4 && r <= seaLevel + 1) {
                        blockState4 = blockState2;
                        blockState3 = blockState;
                    }

                    if (r < seaLevel && (blockState4 == null || blockState4.isAir())) {
                        if (biome.getTemperature(mutableBlockPos.set(x, r, z)) < 0.15F) {
                            blockState4 = ICE;
                        } else {
                            blockState4 = defaultFluid;
                        }
                    }

                    n = m;
                    if (r >= seaLevel - 1) {
                        chunk.setBlockState(mutableBlockPos, blockState4, false);
                    } else if (r < seaLevel - 7 - m) {
                        blockState4 = AIR;
                        blockState3 = defaultBlock;
                        chunk.setBlockState(mutableBlockPos, GRAVEL, false);
                    } else {
                        chunk.setBlockState(mutableBlockPos, blockState3, false);
                    }
                } else if (n > 0) {
                    n--;
                    chunk.setBlockState(mutableBlockPos, blockState3, false);
                    if (n == 0 && blockState3.is(Blocks.SAND) && m > 1) {
                        n = random.nextInt(4) + Math.max(0, r - 63);
                        blockState3 = blockState3.is(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
                    }
                }
            } else if (blockState5.is(Blocks.PACKED_ICE) && o <= p && r > q) {
                chunk.setBlockState(mutableBlockPos, SNOW_BLOCK, false);
                o++;
            }
        }
    }

    /**
     * Initialize this surface builder with the current world seed.
     * This is called prior to {@link #apply}. In general, most subclasses cache the world seed and only re-initialize if the cached seed is different from the provided seed, for performance.
     */
    @Override
    public void initNoise(long seed) {
        if (this.seed != seed || this.icebergNoise == null || this.icebergRoofNoise == null) {
            WorldgenRandom worldgenRandom = new WorldgenRandom(seed);
            this.icebergNoise = new PerlinSimplexNoise(worldgenRandom, IntStream.rangeClosed(-3, 0));
            this.icebergRoofNoise = new PerlinSimplexNoise(worldgenRandom, ImmutableList.of(0));
        }

        this.seed = seed;
    }
}

