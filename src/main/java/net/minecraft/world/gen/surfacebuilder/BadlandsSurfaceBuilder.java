package net.minecraft.world.gen.surfacebuilder;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.IntStream;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.noise.OctaveSimplexNoiseSampler;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.BlockColumn;
import net.minecraft.world.gen.random.AtomicSimpleRandom;
import net.minecraft.world.gen.random.ChunkRandom;

public class BadlandsSurfaceBuilder extends SurfaceBuilder<TernarySurfaceConfig> {
    protected static final int field_31699 = 15;
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.getDefaultState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.getDefaultState();
    private static final BlockState TERRACOTTA = Blocks.TERRACOTTA.getDefaultState();
    private static final BlockState YELLOW_TERRACOTTA = Blocks.YELLOW_TERRACOTTA.getDefaultState();
    private static final BlockState BROWN_TERRACOTTA = Blocks.BROWN_TERRACOTTA.getDefaultState();
    private static final BlockState RED_TERRACOTTA = Blocks.RED_TERRACOTTA.getDefaultState();
    private static final BlockState LIGHT_GRAY_TERRACOTTA = Blocks.LIGHT_GRAY_TERRACOTTA.getDefaultState();
    protected BlockState[] layerBlocks;
    protected long seed;
    protected OctaveSimplexNoiseSampler heightCutoffNoise;
    protected OctaveSimplexNoiseSampler heightNoise;
    protected OctaveSimplexNoiseSampler layerNoise;

    public BadlandsSurfaceBuilder(Codec<TernarySurfaceConfig> codec) {
        super(codec);
    }

    public void generate(
        Random random,
        BlockColumn blockColumn,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        int m,
        long n,
        TernarySurfaceConfig ternarySurfaceConfig
    ) {
        BlockState blockState3 = WHITE_TERRACOTTA;
        SurfaceConfig surfaceConfig = biome.getGenerationSettings().getSurfaceConfig();
        BlockState blockState4 = surfaceConfig.getUnderMaterial();
        BlockState blockState5 = surfaceConfig.getTopMaterial();
        BlockState blockState6 = blockState4;
        int o = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int p = -1;
        boolean bl2 = false;
        int q = 0;

        for (int r = k; r >= m; r--) {
            if (q < 15) {
                BlockState blockState7 = blockColumn.getState(r);
                if (blockState7.isAir()) {
                    p = -1;
                } else if (blockState7.isOf(blockState.getBlock())) {
                    if (p == -1) {
                        bl2 = false;
                        if (o <= 0) {
                            blockState3 = Blocks.AIR.getDefaultState();
                            blockState6 = blockState;
                        } else if (r >= l - 4 && r <= l + 1) {
                            blockState3 = WHITE_TERRACOTTA;
                            blockState6 = blockState4;
                        }

                        if (r < l && (blockState3 == null || blockState3.isAir())) {
                            blockState3 = blockState2;
                        }

                        p = o + Math.max(0, r - l);
                        if (r >= l - 1) {
                            if (r <= l + 10 + o) {
                                blockColumn.setState(r, blockState5);
                                bl2 = true;
                            } else {
                                BlockState blockState8;
                                if (r < 64 || r > 159) {
                                    blockState8 = ORANGE_TERRACOTTA;
                                } else if (bl) {
                                    blockState8 = TERRACOTTA;
                                } else {
                                    blockState8 = this.calculateLayerBlockState(i, r, j);
                                }

                                blockColumn.setState(r, blockState8);
                            }
                        } else {
                            blockColumn.setState(r, blockState6);
                            if (blockState6.isOf(Blocks.WHITE_TERRACOTTA)
                                || blockState6.isOf(Blocks.ORANGE_TERRACOTTA)
                                || blockState6.isOf(Blocks.MAGENTA_TERRACOTTA)
                                || blockState6.isOf(Blocks.LIGHT_BLUE_TERRACOTTA)
                                || blockState6.isOf(Blocks.YELLOW_TERRACOTTA)
                                || blockState6.isOf(Blocks.LIME_TERRACOTTA)
                                || blockState6.isOf(Blocks.PINK_TERRACOTTA)
                                || blockState6.isOf(Blocks.GRAY_TERRACOTTA)
                                || blockState6.isOf(Blocks.LIGHT_GRAY_TERRACOTTA)
                                || blockState6.isOf(Blocks.CYAN_TERRACOTTA)
                                || blockState6.isOf(Blocks.PURPLE_TERRACOTTA)
                                || blockState6.isOf(Blocks.BLUE_TERRACOTTA)
                                || blockState6.isOf(Blocks.BROWN_TERRACOTTA)
                                || blockState6.isOf(Blocks.GREEN_TERRACOTTA)
                                || blockState6.isOf(Blocks.RED_TERRACOTTA)
                                || blockState6.isOf(Blocks.BLACK_TERRACOTTA)) {
                                blockColumn.setState(r, ORANGE_TERRACOTTA);
                            }
                        }
                    } else if (p > 0) {
                        p--;
                        if (bl2) {
                            blockColumn.setState(r, ORANGE_TERRACOTTA);
                        } else {
                            blockColumn.setState(r, this.calculateLayerBlockState(i, r, j));
                        }
                    }

                    q++;
                }
            }
        }
    }

    @Override
    public void initSeed(long seed) {
        if (this.seed != seed || this.layerBlocks == null) {
            this.initLayerBlocks(seed);
        }

        if (this.seed != seed || this.heightCutoffNoise == null || this.heightNoise == null) {
            ChunkRandom chunkRandom = new ChunkRandom(new AtomicSimpleRandom(seed));
            this.heightCutoffNoise = new OctaveSimplexNoiseSampler(chunkRandom, IntStream.rangeClosed(-3, 0));
            this.heightNoise = new OctaveSimplexNoiseSampler(chunkRandom, ImmutableList.of(0));
        }

        this.seed = seed;
    }

    /**
     * Seeds the layers by creating multiple bands of colored terracotta. The yellow and red terracotta bands are one block thick while the brown
     * terracotta band is 2 blocks thick. Then, a gradient band is created with white terracotta in the center and light gray terracotta on the top and bottom.
     */
    protected void initLayerBlocks(long seed) {
        this.layerBlocks = new BlockState[64];
        Arrays.fill(this.layerBlocks, TERRACOTTA);
        ChunkRandom chunkRandom = new ChunkRandom(new AtomicSimpleRandom(seed));
        this.layerNoise = new OctaveSimplexNoiseSampler(chunkRandom, ImmutableList.of(0));

        for (int i = 0; i < 64; i++) {
            i += chunkRandom.nextInt(5) + 1;
            if (i < 64) {
                this.layerBlocks[i] = ORANGE_TERRACOTTA;
            }
        }

        int j = chunkRandom.nextInt(4) + 2;

        for (int k = 0; k < j; k++) {
            int l = chunkRandom.nextInt(3) + 1;
            int m = chunkRandom.nextInt(64);

            for (int n = 0; m + n < 64 && n < l; n++) {
                this.layerBlocks[m + n] = YELLOW_TERRACOTTA;
            }
        }

        int o = chunkRandom.nextInt(4) + 2;

        for (int p = 0; p < o; p++) {
            int q = chunkRandom.nextInt(3) + 2;
            int r = chunkRandom.nextInt(64);

            for (int s = 0; r + s < 64 && s < q; s++) {
                this.layerBlocks[r + s] = BROWN_TERRACOTTA;
            }
        }

        int t = chunkRandom.nextInt(4) + 2;

        for (int u = 0; u < t; u++) {
            int v = chunkRandom.nextInt(3) + 1;
            int w = chunkRandom.nextInt(64);

            for (int x = 0; w + x < 64 && x < v; x++) {
                this.layerBlocks[w + x] = RED_TERRACOTTA;
            }
        }

        int y = chunkRandom.nextInt(3) + 3;
        int z = 0;

        for (int ab = 0; ab < y; ab++) {
            int bb = 1;
            z += chunkRandom.nextInt(16) + 4;

            for (int cb = 0; z + cb < 64 && cb < 1; cb++) {
                this.layerBlocks[z + cb] = WHITE_TERRACOTTA;
                if (z + cb > 1 && chunkRandom.nextBoolean()) {
                    this.layerBlocks[z + cb - 1] = LIGHT_GRAY_TERRACOTTA;
                }

                if (z + cb < 63 && chunkRandom.nextBoolean()) {
                    this.layerBlocks[z + cb + 1] = LIGHT_GRAY_TERRACOTTA;
                }
            }
        }
    }

    protected BlockState calculateLayerBlockState(int x, int y, int z) {
        int i = (int)Math.round(this.layerNoise.sample(x / 512.0, z / 512.0, false) * 2.0);
        return this.layerBlocks[(y + i + 64) % 64];
    }
}

