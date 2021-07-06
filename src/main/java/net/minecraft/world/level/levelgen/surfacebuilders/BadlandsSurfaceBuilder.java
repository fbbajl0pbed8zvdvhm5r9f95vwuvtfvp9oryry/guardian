package net.minecraft.world.level.levelgen.surfacebuilders;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;

public class BadlandsSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    protected static final int MAX_CLAY_DEPTH = 15;
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultBlockState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
    private static final BlockState TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();
    private static final BlockState YELLOW_TERRACOTTA = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
    private static final BlockState BROWN_TERRACOTTA = Blocks.BROWN_TERRACOTTA.defaultBlockState();
    private static final BlockState RED_TERRACOTTA = Blocks.RED_TERRACOTTA.defaultBlockState();
    private static final BlockState LIGHT_GRAY_TERRACOTTA = Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
    protected BlockState[] clayBands;
    protected long seed;
    protected PerlinSimplexNoise pillarNoise;
    protected PerlinSimplexNoise pillarRoofNoise;
    protected PerlinSimplexNoise clayBandsOffsetNoise;

    public BadlandsSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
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
        int i = x & 15;
        int j = z & 15;
        BlockState blockState = WHITE_TERRACOTTA;
        SurfaceBuilderConfiguration surfaceBuilderConfiguration = biome.getGenerationSettings().getSurfaceBuilderConfig();
        BlockState blockState2 = surfaceBuilderConfiguration.getUnderMaterial();
        BlockState blockState3 = surfaceBuilderConfiguration.getTopMaterial();
        BlockState blockState4 = blockState2;
        int k = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(noise / 3.0 * Math.PI) > 0.0;
        int l = -1;
        boolean bl2 = false;
        int m = 0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int n = height; n >= minSurfaceLevel; n--) {
            if (m < 15) {
                mutableBlockPos.set(i, n, j);
                BlockState blockState5 = chunk.getBlockState(mutableBlockPos);
                if (blockState5.isAir()) {
                    l = -1;
                } else if (blockState5.is(defaultBlock.getBlock())) {
                    if (l == -1) {
                        bl2 = false;
                        if (k <= 0) {
                            blockState = Blocks.AIR.defaultBlockState();
                            blockState4 = defaultBlock;
                        } else if (n >= seaLevel - 4 && n <= seaLevel + 1) {
                            blockState = WHITE_TERRACOTTA;
                            blockState4 = blockState2;
                        }

                        if (n < seaLevel && (blockState == null || blockState.isAir())) {
                            blockState = defaultFluid;
                        }

                        l = k + Math.max(0, n - seaLevel);
                        if (n >= seaLevel - 1) {
                            if (n <= seaLevel + 3 + k) {
                                chunk.setBlockState(mutableBlockPos, blockState3, false);
                                bl2 = true;
                            } else {
                                BlockState blockState6;
                                if (n < 64 || n > 127) {
                                    blockState6 = ORANGE_TERRACOTTA;
                                } else if (bl) {
                                    blockState6 = TERRACOTTA;
                                } else {
                                    blockState6 = this.getBand(x, n, z);
                                }

                                chunk.setBlockState(mutableBlockPos, blockState6, false);
                            }
                        } else {
                            chunk.setBlockState(mutableBlockPos, blockState4, false);
                            if (blockState4.is(Blocks.WHITE_TERRACOTTA)
                                || blockState4.is(Blocks.ORANGE_TERRACOTTA)
                                || blockState4.is(Blocks.MAGENTA_TERRACOTTA)
                                || blockState4.is(Blocks.LIGHT_BLUE_TERRACOTTA)
                                || blockState4.is(Blocks.YELLOW_TERRACOTTA)
                                || blockState4.is(Blocks.LIME_TERRACOTTA)
                                || blockState4.is(Blocks.PINK_TERRACOTTA)
                                || blockState4.is(Blocks.GRAY_TERRACOTTA)
                                || blockState4.is(Blocks.LIGHT_GRAY_TERRACOTTA)
                                || blockState4.is(Blocks.CYAN_TERRACOTTA)
                                || blockState4.is(Blocks.PURPLE_TERRACOTTA)
                                || blockState4.is(Blocks.BLUE_TERRACOTTA)
                                || blockState4.is(Blocks.BROWN_TERRACOTTA)
                                || blockState4.is(Blocks.GREEN_TERRACOTTA)
                                || blockState4.is(Blocks.RED_TERRACOTTA)
                                || blockState4.is(Blocks.BLACK_TERRACOTTA)) {
                                chunk.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                            }
                        }
                    } else if (l > 0) {
                        l--;
                        if (bl2) {
                            chunk.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                        } else {
                            chunk.setBlockState(mutableBlockPos, this.getBand(x, n, z), false);
                        }
                    }

                    m++;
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
        if (this.seed != seed || this.clayBands == null) {
            this.generateBands(seed);
        }

        if (this.seed != seed || this.pillarNoise == null || this.pillarRoofNoise == null) {
            WorldgenRandom worldgenRandom = new WorldgenRandom(seed);
            this.pillarNoise = new PerlinSimplexNoise(worldgenRandom, IntStream.rangeClosed(-3, 0));
            this.pillarRoofNoise = new PerlinSimplexNoise(worldgenRandom, ImmutableList.of(0));
        }

        this.seed = seed;
    }

    /**
     * Generates an array of block states representing the colored clay bands in Badlands biomes.
     * The bands are then sampled via {@link #getBand(int, int, int)}, which additionally offsets the bands a little vertically based on the local x and z position.
     */
    protected void generateBands(long seed) {
        this.clayBands = new BlockState[64];
        Arrays.fill(this.clayBands, TERRACOTTA);
        WorldgenRandom worldgenRandom = new WorldgenRandom(seed);
        this.clayBandsOffsetNoise = new PerlinSimplexNoise(worldgenRandom, ImmutableList.of(0));

        for (int i = 0; i < 64; i++) {
            i += worldgenRandom.nextInt(5) + 1;
            if (i < 64) {
                this.clayBands[i] = ORANGE_TERRACOTTA;
            }
        }

        int j = worldgenRandom.nextInt(4) + 2;

        for (int k = 0; k < j; k++) {
            int l = worldgenRandom.nextInt(3) + 1;
            int m = worldgenRandom.nextInt(64);

            for (int n = 0; m + n < 64 && n < l; n++) {
                this.clayBands[m + n] = YELLOW_TERRACOTTA;
            }
        }

        int o = worldgenRandom.nextInt(4) + 2;

        for (int p = 0; p < o; p++) {
            int q = worldgenRandom.nextInt(3) + 2;
            int r = worldgenRandom.nextInt(64);

            for (int s = 0; r + s < 64 && s < q; s++) {
                this.clayBands[r + s] = BROWN_TERRACOTTA;
            }
        }

        int t = worldgenRandom.nextInt(4) + 2;

        for (int u = 0; u < t; u++) {
            int v = worldgenRandom.nextInt(3) + 1;
            int w = worldgenRandom.nextInt(64);

            for (int x = 0; w + x < 64 && x < v; x++) {
                this.clayBands[w + x] = RED_TERRACOTTA;
            }
        }

        int y = worldgenRandom.nextInt(3) + 3;
        int z = 0;

        for (int ab = 0; ab < y; ab++) {
            int bb = 1;
            z += worldgenRandom.nextInt(16) + 4;

            for (int cb = 0; z + cb < 64 && cb < 1; cb++) {
                this.clayBands[z + cb] = WHITE_TERRACOTTA;
                if (z + cb > 1 && worldgenRandom.nextBoolean()) {
                    this.clayBands[z + cb - 1] = LIGHT_GRAY_TERRACOTTA;
                }

                if (z + cb < 63 && worldgenRandom.nextBoolean()) {
                    this.clayBands[z + cb + 1] = LIGHT_GRAY_TERRACOTTA;
                }
            }
        }
    }

    /**
     * Samples the clay band at the given position.
     */
    protected BlockState getBand(int x, int y, int z) {
        int i = (int)Math.round(this.clayBandsOffsetNoise.getValue(x / 512.0, z / 512.0, false) * 2.0);
        return this.clayBands[(y + i + 64) % 64];
    }
}

