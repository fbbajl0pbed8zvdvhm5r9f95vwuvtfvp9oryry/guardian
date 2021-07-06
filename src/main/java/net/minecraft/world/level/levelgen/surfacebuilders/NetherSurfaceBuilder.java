package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

public class NetherSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
    private static final BlockState SOUL_SAND = Blocks.SOUL_SAND.defaultBlockState();
    protected long seed;
    protected PerlinNoise decorationNoise;

    public NetherSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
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
        int i = seaLevel;
        int j = x & 15;
        int k = z & 15;
        double d = 0.03125;
        boolean bl = this.decorationNoise.getValue(x * 0.03125, z * 0.03125, 0.0) * 75.0 + random.nextDouble() > 0.0;
        boolean bl2 = this.decorationNoise.getValue(x * 0.03125, 109.0, z * 0.03125) * 75.0 + random.nextDouble() > 0.0;
        int l = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int m = -1;
        BlockState blockState = config.getTopMaterial();
        BlockState blockState2 = config.getUnderMaterial();

        for (int n = 127; n >= minSurfaceLevel; n--) {
            mutableBlockPos.set(j, n, k);
            BlockState blockState3 = chunk.getBlockState(mutableBlockPos);
            if (blockState3.isAir()) {
                m = -1;
            } else if (blockState3.is(defaultBlock.getBlock())) {
                if (m == -1) {
                    boolean bl3 = false;
                    if (l <= 0) {
                        bl3 = true;
                        blockState2 = config.getUnderMaterial();
                    } else if (n >= i - 4 && n <= i + 1) {
                        blockState = config.getTopMaterial();
                        blockState2 = config.getUnderMaterial();
                        if (bl2) {
                            blockState = GRAVEL;
                            blockState2 = config.getUnderMaterial();
                        }

                        if (bl) {
                            blockState = SOUL_SAND;
                            blockState2 = SOUL_SAND;
                        }
                    }

                    if (n < i && bl3) {
                        blockState = defaultFluid;
                    }

                    m = l;
                    if (n >= i - 1) {
                        chunk.setBlockState(mutableBlockPos, blockState, false);
                    } else {
                        chunk.setBlockState(mutableBlockPos, blockState2, false);
                    }
                } else if (m > 0) {
                    m--;
                    chunk.setBlockState(mutableBlockPos, blockState2, false);
                }
            }
        }
    }

    /**
     * Initialize this surface builder with the current world seed.
     * This is called prior to {@link #apply}. In general, most subclasses cache the world seed and only re-initialize if the cached seed is different from the provided seed, for performance.
     */
    @Override
    public void initNoise(long seed) {
        if (this.seed != seed || this.decorationNoise == null) {
            this.decorationNoise = new PerlinNoise(new WorldgenRandom(seed), IntStream.rangeClosed(-3, 0));
        }

        this.seed = seed;
    }
}

