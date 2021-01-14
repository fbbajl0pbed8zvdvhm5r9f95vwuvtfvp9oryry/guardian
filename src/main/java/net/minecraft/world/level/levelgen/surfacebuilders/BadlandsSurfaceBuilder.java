package net.minecraft.world.level.levelgen.surfacebuilders;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;

public class BadlandsSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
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

    public void apply(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration
    ) {
        int n = i & 15;
        int o = j & 15;
        BlockState blockState3 = WHITE_TERRACOTTA;
        SurfaceBuilderConfiguration surfaceBuilderConfiguration = biome.getGenerationSettings().getSurfaceBuilderConfig();
        BlockState blockState4 = surfaceBuilderConfiguration.getUnderMaterial();
        BlockState blockState5 = surfaceBuilderConfiguration.getTopMaterial();
        BlockState blockState6 = blockState4;
        int p = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int q = -1;
        boolean bl2 = false;
        int r = 0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int s = k; s >= 0; s--) {
            if (r < 15) {
                mutableBlockPos.set(n, s, o);
                BlockState blockState7 = chunkAccess.getBlockState(mutableBlockPos);
                if (blockState7.isAir()) {
                    q = -1;
                } else if (blockState7.is(blockState.getBlock())) {
                    if (q == -1) {
                        bl2 = false;
                        if (p <= 0) {
                            blockState3 = Blocks.AIR.defaultBlockState();
                            blockState6 = blockState;
                        } else if (s >= l - 4 && s <= l + 1) {
                            blockState3 = WHITE_TERRACOTTA;
                            blockState6 = blockState4;
                        }

                        if (s < l && (blockState3 == null || blockState3.isAir())) {
                            blockState3 = blockState2;
                        }

                        q = p + Math.max(0, s - l);
                        if (s >= l - 1) {
                            if (s <= l + 3 + p) {
                                chunkAccess.setBlockState(mutableBlockPos, blockState5, false);
                                bl2 = true;
                            } else {
                                BlockState blockState8;
                                if (s < 64 || s > 127) {
                                    blockState8 = ORANGE_TERRACOTTA;
                                } else if (bl) {
                                    blockState8 = TERRACOTTA;
                                } else {
                                    blockState8 = this.getBand(i, s, j);
                                }

                                chunkAccess.setBlockState(mutableBlockPos, blockState8, false);
                            }
                        } else {
                            chunkAccess.setBlockState(mutableBlockPos, blockState6, false);
                            Block block = blockState6.getBlock();
                            if (block == Blocks.WHITE_TERRACOTTA
                                || block == Blocks.ORANGE_TERRACOTTA
                                || block == Blocks.MAGENTA_TERRACOTTA
                                || block == Blocks.LIGHT_BLUE_TERRACOTTA
                                || block == Blocks.YELLOW_TERRACOTTA
                                || block == Blocks.LIME_TERRACOTTA
                                || block == Blocks.PINK_TERRACOTTA
                                || block == Blocks.GRAY_TERRACOTTA
                                || block == Blocks.LIGHT_GRAY_TERRACOTTA
                                || block == Blocks.CYAN_TERRACOTTA
                                || block == Blocks.PURPLE_TERRACOTTA
                                || block == Blocks.BLUE_TERRACOTTA
                                || block == Blocks.BROWN_TERRACOTTA
                                || block == Blocks.GREEN_TERRACOTTA
                                || block == Blocks.RED_TERRACOTTA
                                || block == Blocks.BLACK_TERRACOTTA) {
                                chunkAccess.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                            }
                        }
                    } else if (q > 0) {
                        q--;
                        if (bl2) {
                            chunkAccess.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                        } else {
                            chunkAccess.setBlockState(mutableBlockPos, this.getBand(i, s, j), false);
                        }
                    }

                    r++;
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

